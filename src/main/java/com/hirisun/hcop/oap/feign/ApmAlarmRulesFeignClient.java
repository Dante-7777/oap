package com.hirisun.hcop.oap.feign;

import com.hirisun.hcop.alarm.vo.IssueApmAlarmRuleVO;
import com.hirisun.hcop.alarm.vo.SentryApmAlarmRuleVO;
import com.hirisun.hcop.api.result.ApiResult;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

/**
 * @author: 商旭文
 * @title: ApmAlarmRulesFeignClient
 * @projectName: 海联APM应用性能监控系统V2.0-RELEASE
 * @depart 北邮
 * @description:
 * @date: 2023/2/23 11:25
 */
@FeignClient(name = "alarm-server", contextId = "alarm-server-alarm-rules", path = "/apm-api/alarmRules")
public interface ApmAlarmRulesFeignClient {
    @PostMapping(value = "/querySentryApmAlarmRulesBySentryAlertRuleIdList")
    ApiResult<List<SentryApmAlarmRuleVO>> querySentryApmAlarmRulesBySentryAlertRuleIdList(
            @RequestBody List<String> sentryAlertRuleIdList);

    @PostMapping(value = "/queryIssueApmAlarmRulesBySentryProjectIdList")
    ApiResult<List<IssueApmAlarmRuleVO>> queryIssueApmAlarmRulesBySentryProjectIdList(
            @RequestBody List<String> sentryProjectIdList);

    @PostMapping(value = "/queryResourceIssueApmAlarmRulesBySentryProjectIdList")
    ApiResult<List<IssueApmAlarmRuleVO>> queryResourceIssueApmAlarmRulesBySentryProjectIdList(
            @RequestBody List<String> sentryProjectIdList);
}

