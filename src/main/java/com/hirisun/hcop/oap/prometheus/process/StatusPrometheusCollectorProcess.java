package com.hirisun.hcop.oap.prometheus.process;

import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.oap.process.WorkerMessage;
import org.springframework.data.mongodb.core.MongoTemplate;
import org.springframework.data.mongodb.core.query.Criteria;
import org.springframework.data.mongodb.core.query.Query;
import org.springframework.data.mongodb.core.query.Update;
import org.springframework.stereotype.Service;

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
public class StatusPrometheusCollectorProcess extends AbstractPrometheusCollectorProcess {

    private final MongoTemplate mongoTemplate;

    public StatusPrometheusCollectorProcess(MongoTemplate mongoTemplate) {
        this.mongoTemplate = mongoTemplate;
    }


    @Override
    public boolean match(CollectorMessage message) {
        return super.match(message);
    }

    @Override
    public void process(WorkerMessage message) {
        // content是kafka下的数据格式：两个列表
        CollectorMessage collectorMessage = message.getMessage();
        String content = collectorMessage.getMessage().toString();
        // System.out.println("status:content="+content);
        // 将content转换为JSON格式
        JSONObject jsonObject = JSONObject.parseObject(content);
        // 取出其中的activeTargets列表
        JSONArray resultArray = jsonObject.getJSONArray("activeTargets");
        // 对activeTargets列表中的每一个JSON对象进行分析
        for (Object object : resultArray) {
            // 将每个对象转换为JSON格式
            JSONObject result = JSONObject.parseObject(object.toString());
            // 取出所需要的字段：labels、health
            JSONObject labels = result.getJSONObject("labels");
            String health = result.getString("health");
            // 取出labels中所需要的字段：instance
            //System.out.println("labels="+ labels.toString());
            String instance = labels.getString("instance");
            // 查找mongodb中exporter表中exporter字段和instance相同的项，进行添加health字段
            Query query = new Query(Criteria.where("exporter").is(instance));
            Update update = new Update().set("health", health);
            mongoTemplate.updateFirst(query, update, "exporter");
        }
    }
}
