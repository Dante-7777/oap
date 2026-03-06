package com.hirisun.hcop.oap.prometheus.process;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.oap.process.WorkerMessage;
import com.hirisun.hcop.prometheus.PrometheusData;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.LinkedList;

/**
 * @author: baiMl
 * @title: StatusPrometheusCollectorProcess
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/29 14:23 (星期五)
 * @since V2.0
 */
@Service
public class NormalPrometheusCollectorProcess extends AbstractPrometheusCollectorProcess {

    private final MongoTemplate mongoTemplate;

    public NormalPrometheusCollectorProcess(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }
    @Override
    public boolean match(CollectorMessage message) {
        return !super.match(message);
    }

    @Override
    public void process(WorkerMessage message) {
        CollectorMessage collectorMessage = message.getMessage();
        String content = collectorMessage.getMessage().toString();
        JSONObject jsonObject = JSONObject.parseObject(content);
        JSONArray resultArray = jsonObject.getJSONArray("result");
        BigDecimal mul = new BigDecimal(60);
        LinkedList<PrometheusData> list = new LinkedList<>();
        for (Object object : resultArray) {
            JSONObject result = JSONObject.parseObject(object.toString());
            JSONObject metric = result.getJSONObject("metric");
            JSONArray value = result.getJSONArray("value");
            PrometheusData prometheusData = new PrometheusData();
            if (metric != null) {
                prometheusData.setName(metric.getString("__name__"));
                prometheusData.setInstance(metric.getString("instance"));
                prometheusData.setJob(metric.getString("job"));
                prometheusData.setState(metric.getString("state"));
                prometheusData.setCommand(metric.getString("command"));
                prometheusData.setColor(metric.getString("color"));
                prometheusData.setArea(metric.getString("area"));
                prometheusData.setType(metric.getString("type"));
                prometheusData.setTm_id(metric.getString("tm_id"));
                prometheusData.setDatname(metric.getString("datname"));
                prometheusData.setMode(metric.getString("mode"));
                prometheusData.setTopic(metric.getString("topic"));
                prometheusData.setDevice(metric.getString("device"));
                prometheusData.setStatus(metric.getString("status"));
                prometheusData.setDatid(metric.getString("datid"));
                prometheusData.setCmd(metric.getString("cmd"));
            }
            Double doubleValue = Math.floor(value.getBigDecimal(0).divide(mul).doubleValue()) * 60;
            prometheusData.setTime(doubleValue.longValue());
            prometheusData.setValue(value.getString(1));
            list.add(prometheusData);
        }
        if(list.isEmpty()){
            return;
        }
        mongoTemplate.insert(list, collectorMessage.getSubIndicator());
        list.clear();
    }
}
