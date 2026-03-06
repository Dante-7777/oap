package com.hirisun.hcop.oap.sentry.utils;

import com.alibaba.fastjson.JSONObject;
import com.hirisun.hcop.oap.constant.TransactionEventUtilsConstant;
import com.hirisun.hcop.web.entity.TransactionEvents;

import java.net.MalformedURLException;
import java.net.URL;
import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.TimeZone;


/**
 * @author: 商旭文
 * @title: TransactionEventUtils
 * @projectName: 海联APM应用性能监控系统V2.0-RELEASE
 * @depart 北邮
 * @description:
 * @date: 2022/12/6 15:13
 */
public class TransactionEventUtils {
    public static TransactionEvents transformTransactionEvent(JSONObject jsonObject)
            throws ParseException, MalformedURLException {
        TransactionEvents newTransactionEvent = new TransactionEvents();
        if (jsonObject.containsKey("event_id")) {
            newTransactionEvent.setId(jsonObject.getString("event_id"));
        }
        if (jsonObject.containsKey("trace_id")) {
            newTransactionEvent.setTraceId(jsonObject.getString("trace_id"));
        }
        if (jsonObject.containsKey("title")) {
            if (jsonObject.containsKey("transaction.op") &&
                    jsonObject.getString("transaction.op").equals(TransactionEvents.RESOURCE_LOAD_OPERATION)) {
                try {
                    URL url = new URL(jsonObject.getString("title"));
                    newTransactionEvent.setTitle(url.getProtocol() + "://" + url.getHost() +
                            (url.getPort() == -1 ? "" : ":" + url.getPort()) + url.getPath());
                } catch (MalformedURLException e) {
                    newTransactionEvent.setTitle(jsonObject.getString("title"));
                }
            } else {
                newTransactionEvent.setTitle(jsonObject.getString("title"));
            }
        }
        if (jsonObject.containsKey("transaction.op")) {
            newTransactionEvent.setOperation(jsonObject.getString("transaction.op"));
        }
        if (jsonObject.containsKey("project")) {
            newTransactionEvent.setProjectId(jsonObject.getString("project"));
        }
        if (jsonObject.containsKey("platform")) {
            newTransactionEvent.setPlatform(jsonObject.getString("platform"));
        }
        if (jsonObject.containsKey("user.ip")) {
            newTransactionEvent.setIp(jsonObject.getString("user.ip"));
        }
        if (jsonObject.containsKey("transaction.duration")) {
            newTransactionEvent.setDuration(jsonObject.getDouble("transaction.duration") / 1000);
        }

        SimpleDateFormat simpleDateFormatter = new SimpleDateFormat("yyyy-MM-dd' 'hh:mm:ss'.'SSS");
        simpleDateFormatter.setTimeZone(TimeZone.getTimeZone("UTC"));
        if (jsonObject.containsKey("start_timestamp")) {
            String startTimeString = jsonObject.getString("start_timestamp");
            Date startTimeDate = simpleDateFormatter.parse(startTimeString);
            newTransactionEvent.setStartTimestamp(startTimeDate);
        }
        if (jsonObject.containsKey("end_timestamp")) {
            Date endTimeDate = simpleDateFormatter.parse(jsonObject.getString("end_timestamp"));
            newTransactionEvent.setEndTimestamp(endTimeDate);
        }

        JSONObject tags = new JSONObject();
        for (int i = 0; i < TransactionEventUtilsConstant.TAGS_KEY_LIST.length; i++) {
            if (jsonObject.containsKey(TransactionEventUtilsConstant.TAGS_KEY_LIST[i])) {
                tags.put(TransactionEventUtilsConstant.TAGS_MONGO_KEY_LIST[i],
                        jsonObject.getString(TransactionEventUtilsConstant.TAGS_KEY_LIST[i]));
                if (TransactionEventUtilsConstant.TAGS_KEY_LIST[i].equals(
                        TransactionEventUtilsConstant.CURRENT_VISIT_UUID)) {
                    newTransactionEvent.setCurrentVisitUuid(
                            jsonObject.getString(TransactionEventUtilsConstant.TAGS_KEY_LIST[i]));
                }
            }
        }
        newTransactionEvent.setTags(tags);


        JSONObject measurements = new JSONObject();
        for (int i = 0; i < TransactionEventUtilsConstant.MEASUREMENTS_KEY_LIST.length; i++) {
            if (jsonObject.containsKey(TransactionEventUtilsConstant.MEASUREMENTS_KEY_LIST[i])) {
                Double value = jsonObject.getDouble(TransactionEventUtilsConstant.MEASUREMENTS_KEY_LIST[i]);
                measurements.put(TransactionEventUtilsConstant.MEASUREMENTS_MONGO_KEY_LIST[i], value != null ?
                        value / TransactionEventUtilsConstant.MEASUREMENTS_UNIT_CONVERSION[i] : null);
            } else {
                measurements.put(TransactionEventUtilsConstant.MEASUREMENTS_MONGO_KEY_LIST[i], null);
            }
        }

        newTransactionEvent.setMeasurements(measurements);

        return newTransactionEvent;
    }
}
