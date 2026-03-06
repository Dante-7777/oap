package com.hirisun.hcop.oap.sentry.subscriber;

import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.oap.process.CollectorProcessFactory;
import com.hirisun.hcop.oap.process.ProcessType;
import com.hirisun.hcop.oap.process.ProcessWrapper;
import com.hirisun.hcop.tools.pool.MTPQThreadPoolExecutor;
import com.hirisun.hcop.tools.pool.TaskThreadFactory;
import com.hirisun.hcop.tools.pool.ThreadTaskQueue;
import org.apache.kafka.clients.consumer.ConsumerRecord;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;

/**
 * @author: baiMl
 * @title: SentrySubscriber
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description: sentry的消息订阅
 * @date: 2023/12/29 17:33 (星期五)
 * @since V2.0
 */
@Component
public class SentrySubscriber implements SmartInitializingSingleton {
    private final Logger logger = LoggerFactory.getLogger(SentrySubscriber.class);

    private ThreadPoolExecutor workerExecutor;

    private final CollectorProcessFactory processFactory;

    public SentrySubscriber(CollectorProcessFactory processFactory) {
        this.processFactory = processFactory;
    }

    @KafkaListener(topics = "#{kafkaTopicConfig.getTopic('sentry')?.toArray(new String[0])}")
    public void subscriber(ConsumerRecord<String, CollectorMessage> record) {
        if (this.logger.isDebugEnabled()) {
            this.logger.debug("sentry接受消息处理。。。");
        }
        CollectorMessage value = record.value();
        if (value == null) {
            return;
        }
        processFactory.process(ProcessWrapper.builder()
                .message(value)
                .type(ProcessType.ASYNC)
                .workerPool(this.workerExecutor)
                .build());
    }

    @Override
    public void afterSingletonsInstantiated() {
        int coreSize = Runtime.getRuntime().availableProcessors();
        ThreadTaskQueue taskQueue = new ThreadTaskQueue(5000);
        TaskThreadFactory threadFactory = new TaskThreadFactory("sentry-events-pool-exec-", false,
                Thread.MAX_PRIORITY);
        this.workerExecutor = new MTPQThreadPoolExecutor(coreSize, coreSize << 3,
                60, TimeUnit.SECONDS,
                taskQueue, threadFactory, (r, executor) -> {
            logger.error("请注意，线程池拒绝了任务");
        });
        taskQueue.setParent((MTPQThreadPoolExecutor) this.workerExecutor);
    }
}
