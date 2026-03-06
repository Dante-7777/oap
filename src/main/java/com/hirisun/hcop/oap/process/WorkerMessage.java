package com.hirisun.hcop.oap.process;


import com.hirisun.hcop.api.collector.CollectorMessage;

import java.util.concurrent.ThreadPoolExecutor;

/**
 * @author: baiMl
 * @title: WorkerMessage
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 17:23 (星期二)
 * @since V2.0
 */
public class WorkerMessage {

    private final CollectorMessage message;
    private final ThreadPoolExecutor executor;

    public WorkerMessage(CollectorMessage message, ThreadPoolExecutor executor) {
        this.message = message;
        this.executor = executor;
    }

    public CollectorMessage getMessage() {
        return message;
    }

    public ThreadPoolExecutor getExecutor() {
        return executor;
    }
}
