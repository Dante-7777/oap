package com.hirisun.hcop.oap.process;

import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.api.indicator.IndicatorCategory;
import com.hirisun.hcop.oap.event.CollectorProcessAsyncEvent;
import com.hirisun.hcop.tools.notify.EventCenter;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

/**
 * @author: baiMl
 * @title: CollectorProcessFactory
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 14:52 (星期二)
 * @since V2.0
 */
@Component
public class CollectorProcessFactory implements ApplicationListener<ApplicationReadyEvent> {
    private final Logger logger = LoggerFactory.getLogger(CollectorProcessFactory.class);
    /**
     * 顶多有32个处理器，所以 这里初始化，避免hashmap进行扩容
     */
    private final Map<String, List<CollectorProcess>> processes = new HashMap<>(32);
    /**
     * 执行处理器
     *
     * @param wrapper 消息对象
     */
    public void process(ProcessWrapper wrapper) {
        CollectorMessage message = wrapper.getMessage();
        IndicatorCategory indicator = message.getIndicator();
        List<CollectorProcess> collectionProcesses = processes.get(indicator.name());
        if (collectionProcesses == null || collectionProcesses.isEmpty()) {
            return;
        }
        Consumer<CollectorProcess> call = wrapper.getCall();
        for (CollectorProcess collectionProcess : collectionProcesses) {
            if (collectionProcess.match(message)) {
                switch (wrapper.getType()) {
                    case CALL:
                        if (call != null) {
                            call.accept(collectionProcess);
                        }
                        break;
                    case SYNC:
                        collectionProcess.process(new WorkerMessage(message,wrapper.getWorkerPool()));
                        break;
                    case ASYNC:
                        EventCenter.publishEvent(new CollectorProcessAsyncEvent(collectionProcess,message, wrapper.getWorkerPool()));
                        break;
                    default:
                        logger.error("消息处理类型{}错误", wrapper.getType());
                        break;
                }
                return;
            }
        }
        logger.error("本次{}oap服务未能找到具体的处理", indicator);
    }

    @Override
    public void onApplicationEvent(ApplicationReadyEvent event) {
        if (processes.isEmpty()) {
            synchronized (processes) {
                if (processes.isEmpty()) {
                    ConfigurableApplicationContext ac = event.getApplicationContext();
                    Map<String, CollectorProcess> beans = ac.getBeansOfType(CollectorProcess.class);
                    if (beans.isEmpty()) {
                        return;
                    }
                    for (CollectorProcess value : beans.values()) {
                        IndicatorCategory category = value.category();
                        if (category == null) {
                            continue;
                        }
                        List<CollectorProcess> collectionProcesses = processes.computeIfAbsent(category.name(), k -> new ArrayList<>());
                        collectionProcesses.add(value);
                    }
                }
            }
        }
    }
}
