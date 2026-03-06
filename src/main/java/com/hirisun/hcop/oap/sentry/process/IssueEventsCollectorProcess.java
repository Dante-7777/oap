package com.hirisun.hcop.oap.sentry.process;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hirisun.hcop.alarm.vo.IssueApmAlarmRuleVO;
import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.api.exception.ApmException;
import com.hirisun.hcop.api.indicator.SubSentryIndicatorType;
import com.hirisun.hcop.api.result.ApiResult;
import com.hirisun.hcop.oap.constant.AlarmConstant;
import com.hirisun.hcop.oap.constant.AlarmRuleConstant;
import com.hirisun.hcop.oap.enums.ApmAlarmRulesEnableStatusEnum;
import com.hirisun.hcop.oap.enums.DataProcessorErrorEnum;
import com.hirisun.hcop.oap.feign.ApmAlarmRulesFeignClient;
import com.hirisun.hcop.oap.process.WorkerMessage;
import com.hirisun.hcop.starter.redis.service.RedisCacheService;
import com.hirisun.hcop.web.entity.IssueEvents;
import com.hirisun.hcop.web.entity.Issues;
import com.hirisun.hcop.web.enums.IssueStatusEnum;
import okhttp3.*;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.io.IOException;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.hirisun.hcop.oap.sentry.utils.IssueEventUtils.transformIssueEvent;


/**
 * @author: baiMl
 * @title: TransactionEventsCollectorProcess
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 16:43 (星期二)
 * @since V2.0
 */
@Service
public class IssueEventsCollectorProcess extends AbstractEventsCollectorProcess {
    private final Logger LOGGER = LoggerFactory.getLogger(IssueEventsCollectorProcess.class);

    private final RedisCacheService redisCacheService;

    @Resource
    private ApmAlarmRulesFeignClient apmAlarmRulesFeignClient;

    private final OkHttpClient CLIENT = new OkHttpClient.Builder()
              .connectTimeout(120, TimeUnit.SECONDS)//设置连接超时时间
              .readTimeout(120, TimeUnit.SECONDS)//设置读取超时时间
            .build();

    public IssueEventsCollectorProcess(RedisCacheService redisCacheService) {
        this.redisCacheService = redisCacheService;
    }

    @Override
    public boolean match(CollectorMessage message) {
        boolean match = super.match(message);
        if (!match) {
            return false;
        }
        String subIndicator = message.getSubIndicator();
        return SubSentryIndicatorType.ISSUE_EVENTS.getIndicator().equals(subIndicator);
    }

    @Override
    public void process(WorkerMessage message) {
        try {
            CollectorMessage collectorMessage = message.getMessage();
            Long startProcessTime = System.currentTimeMillis();

            JSONArray allIssueEvents = JSON.parseObject(collectorMessage.getMessage().toString(), JSONArray.class);

            List<IssueEvents> allIssueEventsList =
                    new ArrayList<>(this.sentryConfig.getInitialIssueEventListSize());
            HashMap<String, Issues> issuesUpsertMap = new HashMap<>();
            HashMap<String, Issues> resourceIssuesUpsertMap = new HashMap<>();

            for (int i = 0; i < allIssueEvents.size(); i++) {
                JSONObject jsonObject = allIssueEvents.getJSONObject(i);
                IssueEvents newIssueEvents = transformIssueEvent(jsonObject);
                allIssueEventsList.add(newIssueEvents);

                /**
                 * 记录更新Issues表需要的信息，初始化Issue状态为0，即未解决，未查看
                 */
                if (issuesUpsertMap.containsKey(newIssueEvents.getIssueId())) {
                    Issues newIssue = issuesUpsertMap.get(newIssueEvents.getIssueId());
                    Date lastTimestamp = newIssue.getEndTimestamp();
                    Date newTimestamp = newIssueEvents.getTimestamp();
                    if (newTimestamp.after(lastTimestamp)) {
                        newIssue.setEndTimestamp(newTimestamp);
                    }
                } else if (resourceIssuesUpsertMap.containsKey(newIssueEvents.getIssueId())) {
                    Issues newIssue = resourceIssuesUpsertMap.get(newIssueEvents.getIssueId());
                    Date lastTimestamp = newIssue.getEndTimestamp();
                    Date newTimestamp = newIssueEvents.getTimestamp();
                    if (newTimestamp.after(lastTimestamp)) {
                        newIssue.setEndTimestamp(newTimestamp);
                    }
                } else {
                    Issues newIssue = new Issues();
                    newIssue.setId(newIssueEvents.getIssueId());
                    newIssue.setSentryProjectId(newIssueEvents.getSentryProjectId());
                    newIssue.setType(newIssueEvents.getType());
                    newIssue.setCulprit(newIssueEvents.getCulprit());
                    newIssue.setValue(newIssueEvents.getValue());
                    newIssue.setStartTimestamp(newIssueEvents.getTimestamp());
                    newIssue.setEndTimestamp(newIssueEvents.getTimestamp());
                    newIssue.setHandlers(new ArrayList<>());
                    newIssue.setStatus(IssueStatusEnum.FIRING);

                    // 对fileName字段做特殊处理
                    if ("ResourceError".equals(newIssueEvents.getType().get(0).toString())) {
                        newIssue.setFileName(newIssueEvents.getTags().get("resource_name").toString());
                        resourceIssuesUpsertMap.put(newIssueEvents.getIssueId(), newIssue);
                    } else {
                        newIssue.setFileName(newIssueEvents.getTags().get("file_name").toString());
                        issuesUpsertMap.put(newIssueEvents.getIssueId(), newIssue);
                    }
                }
            }
            ThreadPoolExecutor executor = message.getExecutor();
            int size = allIssueEventsList.size();
            LOGGER.info("IssueEvents数据处理总耗时：" + (System.currentTimeMillis() - startProcessTime));
            LOGGER.info("待入库IssueEvents数据规模：" + size);

            if (size <= ONCE_NUMBER) {
                executor.execute(() -> this.taskHandler.issueEventsHandler(allIssueEventsList));
            } else {
                List<List<IssueEvents>> splitList = Stream
                        .iterate(0, n -> n + 1)
                        .limit(ONCE_NUMBER)
                        .parallel()
                        .map(a -> allIssueEventsList.stream().skip((long) a * ONCE_NUMBER)
                                .limit(ONCE_NUMBER)
                                .parallel()
                                .collect(Collectors.toList()))
                        .collect(Collectors.toList());

                for (List<IssueEvents> events : splitList) {
                    executor.execute(() -> this.taskHandler.issueEventsHandler(events));
                }
            }
            ArrayList<Issues> allIssuesUpsertList = new ArrayList<>();
            allIssuesUpsertList.addAll(issuesUpsertMap.values());
            allIssuesUpsertList.addAll(resourceIssuesUpsertMap.values());
            if (allIssuesUpsertList.size() <= ONCE_NUMBER) {
                executor.execute(() -> this.taskHandler.issuesHandler(allIssuesUpsertList));
            } else {
                List<List<Issues>> splitList = Stream
                        .iterate(0, n -> n + 1)
                        .limit(ONCE_NUMBER)
                        .parallel()
                        .map(a -> allIssuesUpsertList.stream().skip((long) a * ONCE_NUMBER)
                                .limit(ONCE_NUMBER)
                                .parallel()
                                .collect(Collectors.toList()))
                        .collect(Collectors.toList());

                for (List<Issues> events : splitList) {
                    executor.execute(() -> this.taskHandler.issuesHandler(events));
                }
            }
            transformAndTransmitIssueAlert(issuesUpsertMap.values());
            //LOGGER.info("已发送给Alertmanager的Issue的Alerts数据总规模:" + totalIssueAlertsNum);
            transformAndTransmitResourceIssueAlert(resourceIssuesUpsertMap.values());
           // LOGGER.info("已发送给Alertmanager的静态资源Issue的Alerts数据总规模:" + totalResourceIssueAlertsNum);
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }
    public void transformAndTransmitIssueAlert(Collection<Issues> issuesCollection) {
        try {
            JSONArray alertManagerMessages = new JSONArray();
            /**
             * 记录缺少的Sentry project的前端Issue对应的APM告警规则的ID、告警等级映射关系的Sentry Project ID 的 Set
             */
            Set<String> lackIssueApmAlarmRuleIdSet = new HashSet<>();

            /**
             * 补全缺少的对应关系
             */
            HashMap<String, IssueApmAlarmRuleVO> issueApmAlarmRuleVOHashMap = new HashMap<>();
            for (Issues issue : issuesCollection) {
                Map<String, String> issueApmRule = (Map<String, String>) redisCacheService
                        .getRedisTemplate().opsForHash()
                        .get(AlarmRuleConstant.REDIS_SENTRY_ISSUE_ALARM_RULE_KEY, issue.getSentryProjectId());
                if (issueApmRule == null) {
                    LOGGER.info("lack issueApmRule message : {}", issue.getSentryProjectId());
                    lackIssueApmAlarmRuleIdSet.add(issue.getSentryProjectId());
                } else {
                    IssueApmAlarmRuleVO issueApmAlarmRuleVO = new IssueApmAlarmRuleVO();
                    issueApmAlarmRuleVO.setApmAlarmRuleId(issueApmRule.get("alarmRuleId"));
                    issueApmAlarmRuleVO.setSentryProjectId(issue.getSentryProjectId());
                    issueApmAlarmRuleVO.setSeverity(Integer.valueOf(issueApmRule.get("severity")));
                    issueApmAlarmRuleVO.setMonitorScope(
                            JSONArray.parseArray(issueApmRule.get("monitorScope"), String.class));
                    issueApmAlarmRuleVO.setEnableStatus(Integer.valueOf(issueApmRule.get("enableStatus")));
                    issueApmAlarmRuleVO.setApmProjectId(issueApmRule.get("apmProjectId"));
                    issueApmAlarmRuleVOHashMap.put(issue.getSentryProjectId(), issueApmAlarmRuleVO);
                }
            }

            List<String> lackIssueApmAlarmRuleIdList = new ArrayList<>(lackIssueApmAlarmRuleIdSet);
            if (lackIssueApmAlarmRuleIdList.size() > 0) {
                ApiResult<List<IssueApmAlarmRuleVO>> apiResult = apmAlarmRulesFeignClient.
                        queryIssueApmAlarmRulesBySentryProjectIdList(lackIssueApmAlarmRuleIdList);
                if (null == apiResult || !apiResult.checkResult()) {
                    throw new ApmException(
                            DataProcessorErrorEnum.QUERY_ISSUE_APM_ALARM_RULES_BY_SENTRY_PROJECT_ID_LIST_FAILED);
                }
                List<IssueApmAlarmRuleVO> issueApmAlarmRuleVOList = apiResult.getData();
                for (IssueApmAlarmRuleVO issueApmAlarmRuleVO : issueApmAlarmRuleVOList) {
                    issueApmAlarmRuleVOHashMap.put(issueApmAlarmRuleVO.getSentryProjectId(), issueApmAlarmRuleVO);
                }
            }

            /**
             * 进行告警信息生成
             */
            Map<String, JSONArray> alarmDescriptionsMap = new HashMap<>();
            List<String> issueIdList = new ArrayList<>();

            for (Issues issue : issuesCollection) {
                List<String> monitorScope =
                        issueApmAlarmRuleVOHashMap.get(issue.getSentryProjectId()).getMonitorScope();
                if (monitorScope.isEmpty() || monitorScope.contains(issue.getFileName())) {
                    if (!alarmDescriptionsMap.containsKey(issue.getSentryProjectId())) {
                        alarmDescriptionsMap.put(issue.getSentryProjectId(), new JSONArray());
                    }

                    JSONArray descriptionJSONArray = alarmDescriptionsMap.get(issue.getSentryProjectId());
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("issueID", issue.getId());
                    issueIdList.add(issue.getId());
                    jsonObject.put("value", issue.getValue());
                    descriptionJSONArray.add(jsonObject);
                    alarmDescriptionsMap.put(issue.getSentryProjectId(), descriptionJSONArray);
                }
            }

            for (Map.Entry<String, JSONArray> entry : alarmDescriptionsMap.entrySet()) {
                JSONArray descriptionJSONArray = entry.getValue();
                JSONObject alterManagerMessageJsonObject = new JSONObject();
                IssueApmAlarmRuleVO issueApmAlarmRuleVO = issueApmAlarmRuleVOHashMap.get(entry.getKey());
                if (issueApmAlarmRuleVO != null) {
                    /**
                     * 只对启用的告警规则生成并转发告警信息
                     */
                    if (issueApmAlarmRuleVO.getEnableStatus().equals(ApmAlarmRulesEnableStatusEnum.ENABLE.getValue())) {
                        JSONObject labels = new JSONObject();
                        labels.put("alertname", issueApmAlarmRuleVO.getApmAlarmRuleId());
                        labels.put("severity", issueApmAlarmRuleVO.getSeverity().toString());
                        labels.put("job", AlarmConstant.ISSUE_ALARM_JOB);
                        labels.put("type", AlarmConstant.ISSUE_ALARM_TYPE);
                        labels.put("sentryIssueIdList", issueIdList.toString());
                        labels.put("instance", issueApmAlarmRuleVO.getApmProjectId());

                        alterManagerMessageJsonObject.put("labels", labels);
                        JSONObject annotations = new JSONObject();
                        annotations.put("description", descriptionJSONArray.toString());
                        annotations.put("summary",
                                AlarmConstant.ISSUE_ALARM_BASE_DESCRIPTION + descriptionJSONArray.size());
                        alterManagerMessageJsonObject.put("annotations", annotations);

                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
                        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                        Date now = new Date();
                        String nowTime = sdf.format(now);
                        alterManagerMessageJsonObject.put("startsAt", nowTime);
                        alterManagerMessageJsonObject.put("status", AlarmConstant.ALARM_FIRING);

                        alertManagerMessages.add(alterManagerMessageJsonObject);
                    }
                }
            }

            LOGGER.info("issue alertManagerMessages: " + alertManagerMessages);

            MediaType mediaType = MediaType.parse("application/json;charset=UTF-8");
            RequestBody requestBody = RequestBody.create(mediaType, alertManagerMessages.toString());
            Request request =
                    new Request.Builder().post(requestBody).url(this.sentryConfig.getAlertManagerUrl())
                            .build();
            try (Response response = CLIENT.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("unexpected code.." + response);
                }
             //   totalIssueAlertsNum += alertManagerMessages.size();
            } catch (IOException e) {
                LOGGER.error(e.getMessage(), e);
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }

    public void transformAndTransmitResourceIssueAlert(Collection<Issues> resourceIssuesCollection) {
        try {
            JSONArray alertManagerMessages = new JSONArray();
            /**
             * 记录缺少的Sentry project的前端Resource Issue对应的APM告警规则的ID、告警等级映射关系的Sentry Project ID 的 Set
             */
            Set<String> lackResourceIssueApmAlarmRuleIdSet = new HashSet<>();

            /**
             * 补全缺少的对应关系
             */
            HashMap<String, IssueApmAlarmRuleVO> resourceIssueApmAlarmRuleVOHashMap = new HashMap<>();
            for (Issues issue : resourceIssuesCollection) {
                Map<String, String> issueApmRule =
                        (Map<String, String>) redisCacheService.getRedisTemplate().opsForHash()
                                .get(AlarmRuleConstant.REDIS_SENTRY_RESOURCE_ISSUE_ALARM_RULE_KEY,
                                        issue.getSentryProjectId());
                if (issueApmRule == null) {
                    LOGGER.info("lack resourceIssueApmRule message : {}", issue.getSentryProjectId());
                    lackResourceIssueApmAlarmRuleIdSet.add(issue.getSentryProjectId());
                } else {
                    IssueApmAlarmRuleVO issueApmAlarmRuleVO = new IssueApmAlarmRuleVO();
                    issueApmAlarmRuleVO.setApmAlarmRuleId(issueApmRule.get("alarmRuleId"));
                    issueApmAlarmRuleVO.setSentryProjectId(issue.getSentryProjectId());
                    issueApmAlarmRuleVO.setSeverity(Integer.valueOf(issueApmRule.get("severity")));
                    issueApmAlarmRuleVO.setMonitorScope(
                            JSONArray.parseArray(issueApmRule.get("monitorScope"), String.class));
                    issueApmAlarmRuleVO.setEnableStatus(Integer.valueOf(issueApmRule.get("enableStatus")));
                    issueApmAlarmRuleVO.setApmProjectId(issueApmRule.get("apmProjectId"));
                    resourceIssueApmAlarmRuleVOHashMap.put(issue.getSentryProjectId(), issueApmAlarmRuleVO);
                }
            }

            List<String> lackResourceIssueApmAlarmRuleIdList = new ArrayList<>(lackResourceIssueApmAlarmRuleIdSet);
            if (lackResourceIssueApmAlarmRuleIdList.size() > 0) {
                ApiResult<List<IssueApmAlarmRuleVO>> apiResult = apmAlarmRulesFeignClient
                        .queryResourceIssueApmAlarmRulesBySentryProjectIdList(lackResourceIssueApmAlarmRuleIdList);
                if (null == apiResult || !apiResult.checkResult()) {
                    throw new ApmException(
                            DataProcessorErrorEnum.QUERY_RESOURCE_ISSUE_APM_ALARM_RULES_BY_SENTRY_PROJECT_ID_LIST_FAILED);
                }
                List<IssueApmAlarmRuleVO> resourceIssueApmAlarmRuleVOList = apiResult.getData();
                for (IssueApmAlarmRuleVO resourceIssueApmAlarmRuleVO : resourceIssueApmAlarmRuleVOList) {
                    resourceIssueApmAlarmRuleVOHashMap.put(resourceIssueApmAlarmRuleVO.getSentryProjectId(),
                            resourceIssueApmAlarmRuleVO);
                }
            }

            /**
             * 进行告警信息生成
             */
            Map<String, JSONArray> alarmDescriptionsMap = new HashMap<>();
            List<String> issueIdList = new ArrayList<>();

            for (Issues issue : resourceIssuesCollection) {
                List<String> monitorScope =
                        resourceIssueApmAlarmRuleVOHashMap.get(issue.getSentryProjectId()).getMonitorScope();
                if (monitorScope.isEmpty() || monitorScope.contains(issue.getFileName())) {
                    if (!alarmDescriptionsMap.containsKey(issue.getSentryProjectId())) {
                        alarmDescriptionsMap.put(issue.getSentryProjectId(), new JSONArray());
                    }

                    JSONArray descriptionJSONArray = alarmDescriptionsMap.get(issue.getSentryProjectId());
                    JSONObject jsonObject = new JSONObject();
                    jsonObject.put("issueID", issue.getId());
                    issueIdList.add(issue.getId());
                    jsonObject.put("value", issue.getValue());
                    descriptionJSONArray.add(jsonObject);
                    alarmDescriptionsMap.put(issue.getSentryProjectId(), descriptionJSONArray);
                } else {
                    LOGGER.info("不满足监控范围限制:" + issue.getFileName());
                }
            }

            for (Map.Entry<String, JSONArray> entry : alarmDescriptionsMap.entrySet()) {
                JSONArray descriptionJSONArray = entry.getValue();
                JSONObject alterManagerMessageJsonObject = new JSONObject();
                IssueApmAlarmRuleVO issueApmRule = resourceIssueApmAlarmRuleVOHashMap.get(entry.getKey());
                if (issueApmRule != null) {
                    /**
                     * 只对启用的告警规则生成并转发告警信息
                     */
                    if (issueApmRule.getEnableStatus().equals(ApmAlarmRulesEnableStatusEnum.ENABLE.getValue())) {
                        JSONObject labels = new JSONObject();
                        labels.put("alertname", issueApmRule.getApmAlarmRuleId());
                        labels.put("severity", issueApmRule.getSeverity().toString());
                        labels.put("job", AlarmConstant.RESOURCE_ISSUE_ALARM_JOB);
                        labels.put("type", AlarmConstant.RESOURCE_ISSUE_ALARM_TYPE);
                        labels.put("sentryIssueIdList", issueIdList.toString());
                        labels.put("instance", issueApmRule.getApmProjectId());

                        alterManagerMessageJsonObject.put("labels", labels);
                        JSONObject annotations = new JSONObject();
                        annotations.put("description", descriptionJSONArray.toString());
                        annotations.put("summary",
                                AlarmConstant.RESOURCE_ISSUE_ALARM_BASE_DESCRIPTION + descriptionJSONArray.size());
                        alterManagerMessageJsonObject.put("annotations", annotations);

                        SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSS'Z'");
                        sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
                        Date now = new Date();
                        String nowTime = sdf.format(now);
                        alterManagerMessageJsonObject.put("startsAt", nowTime);
                        alterManagerMessageJsonObject.put("status", AlarmConstant.ALARM_FIRING);

                        alertManagerMessages.add(alterManagerMessageJsonObject);
                    }
                }
            }

            LOGGER.info("resource issue alertManagerMessages: " + alertManagerMessages);

            MediaType mediaType = MediaType.parse("application/json;charset=UTF-8");
            RequestBody requestBody = RequestBody.create(mediaType, alertManagerMessages.toString());
            Request request =
                    new Request.Builder().post(requestBody).url(this.sentryConfig.getAlertManagerUrl())
                            .build();
            try (Response response = CLIENT.newCall(request).execute()) {
                if (!response.isSuccessful()) {
                    throw new IOException("unexpected code.." + response);
                }
               // totalResourceIssueAlertsNum += alertManagerMessages.size();
            } catch (IOException e) {
                LOGGER.error(e.getMessage(), e);
            }
        } catch (Exception e) {
            LOGGER.error(e.getMessage(), e);
        }
    }
}
