package com.hirisun.hcop.oap.sentry.utils;

import com.alibaba.fastjson.JSONObject;
import com.hirisun.hcop.oap.constant.IssueEventUtilsConstant;
import com.hirisun.hcop.web.entity.IssueEvents;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;

/**
 * @author: 商旭文
 * @title: IssueEventUtils
 * @projectName: 海联APM应用性能监控系统V2.0-RELEASE
 * @depart 北邮
 * @description:
 * @date: 2022/12/6 15:13
 */
public class IssueEventUtils {
    public static IssueEvents transformIssueEvent(JSONObject jsonObject) throws ParseException {
        SimpleDateFormat simpleDateFormatter = new SimpleDateFormat("yyyy-MM-dd' 'hh:mm:ss");
        simpleDateFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        SimpleDateFormat simpleDateFormatterWithMillisecond = new SimpleDateFormat("yyyy-MM-dd' 'hh:mm:ss'.'SSS");
        simpleDateFormatterWithMillisecond.setTimeZone(TimeZone.getTimeZone("UTC"));
        IssueEvents newIssueEvents = new IssueEvents();

        if (jsonObject.containsKey("event_id")) {
            newIssueEvents.setId(jsonObject.getString("event_id"));
        }
        if (jsonObject.containsKey("trace_id")) {
            newIssueEvents.setTraceId(jsonObject.getString("trace_id"));
        }
        if (jsonObject.containsKey("timestamp")) {
            String timestampString = jsonObject.getString("timestamp");
            Date timestampDate = simpleDateFormatter.parse(timestampString);
            newIssueEvents.setTimestamp(timestampDate);
        }
        if (jsonObject.containsKey("project_id")) {
            newIssueEvents.setSentryProjectId(jsonObject.getString("project_id"));
        }
        if (jsonObject.containsKey("issue_id")) {
            newIssueEvents.setIssueId(jsonObject.getString("issue_id"));
        }
        if (jsonObject.containsKey("type")) {
            newIssueEvents.setType(jsonObject.getJSONArray("type"));
        }
        if (jsonObject.containsKey("value")) {
            newIssueEvents.setValue(jsonObject.getJSONArray("value"));
        }
        if (jsonObject.containsKey("title")) {
            newIssueEvents.setTitle(jsonObject.getString("title"));
        }
        if (jsonObject.containsKey("location")) {
            newIssueEvents.setLocation(jsonObject.getString("location"));
        }
        if (jsonObject.containsKey("user")) {
            newIssueEvents.setUser(jsonObject.getString("user"));
        }
        if (jsonObject.containsKey("platform")) {
            newIssueEvents.setPlatform(jsonObject.getString("platform"));
        }
        if (jsonObject.containsKey("date_received")) {
            newIssueEvents.setDateReceived(simpleDateFormatter.parse(jsonObject.getString("date_received")));
        }
        if (jsonObject.containsKey("culprit")) {
            newIssueEvents.setCulprit(jsonObject.getString("culprit"));
        }
        if (jsonObject.containsKey("created_at")) {
            newIssueEvents.setDateCreated(simpleDateFormatterWithMillisecond.parse(jsonObject.getString("created_at")));
        }
        if (jsonObject.containsKey("offset")) {
            newIssueEvents.setOffset(jsonObject.getLong("offset"));
        }

        JSONObject tags = new JSONObject();

        for (int i = 0; i < IssueEventUtilsConstant.TAGS_KEY_LIST.length; i++) {
            if (jsonObject.containsKey(IssueEventUtilsConstant.TAGS_KEY_LIST[i])) {
                tags.put(IssueEventUtilsConstant.TAGS_MONGO_KEY_LIST[i],
                        jsonObject.getString(IssueEventUtilsConstant.TAGS_KEY_LIST[i]));
                if (IssueEventUtilsConstant.TAGS_KEY_LIST[i].equals(IssueEventUtilsConstant.CURRENT_VISIT_UUID)) {
                    newIssueEvents.setCurrentVisitUuid(jsonObject.getString(IssueEventUtilsConstant.TAGS_KEY_LIST[i]));
                }
            }
        }

        JSONObject contexts = new JSONObject();
        for (int i = 0; i < IssueEventUtilsConstant.CONTEXTS_KEY_LIST.length; i++) {
            if (jsonObject.containsKey(IssueEventUtilsConstant.CONTEXTS_KEY_LIST[i])) {
                contexts.put(IssueEventUtilsConstant.CONTEXTS_MONGO_KEY_LIST[i],
                        jsonObject.getString(IssueEventUtilsConstant.CONTEXTS_KEY_LIST[i]));
            }
        }

        /**
         * 对静态资源错误进行额外处理，修改culprit为静态资源名称
         */
        if (tags.containsKey("resource_name")) {
            newIssueEvents.setCulprit(tags.getString("resource_name"));
        }

        newIssueEvents.setTags(tags);
        newIssueEvents.setContexts(contexts);
        return newIssueEvents;
    }
}
