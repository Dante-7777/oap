package com.hirisun.hcop.oap.prometheus.subscriber;

import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.oap.process.CollectorProcessFactory;
import com.hirisun.hcop.oap.process.ProcessType;
import com.hirisun.hcop.oap.process.ProcessWrapper;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

/**
 * @author: baiMl
 * @title: PrometheusSubscriber
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/29 10:36 (星期五)
 * @since V2.0
 */
@Component
public class PrometheusSubscriber {
    private final Logger logger = LoggerFactory.getLogger(PrometheusSubscriber.class);


    private final CollectorProcessFactory processFactory;

    public PrometheusSubscriber(CollectorProcessFactory processFactory) {
        this.processFactory = processFactory;
    }

    /**
     * 批量消费
     *
     * @param record 消息
     */
    @KafkaListener(topics = "#{kafkaTopicConfig.getTopic('prometheus')?.toArray(new String[0])}")
    public void subscriber(ConsumerRecord<String, CollectorMessage> record) {
        if (this.logger.isDebugEnabled()) {
            this.logger.debug("prometheus接受消息处理。。。");
        }
        CollectorMessage value = record.value();
        if (value == null) {
            return;
        }
        this.processFactory.process(ProcessWrapper.builder()
                .type(ProcessType.ASYNC)
                .message(value)
                .build());
    }
}
