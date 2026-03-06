package com.hirisun.hcop.oap.event;

import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.oap.process.CollectorProcess;
import com.hirisun.hcop.tools.notify.Event;

import java.util.concurrent.ThreadPoolExecutor;

public  class CollectorProcessAsyncEvent extends Event {

    private static final long serialVersionUID = -1376292844560160131L;

    private final CollectorProcess process;
    private final CollectorMessage message;

    private final ThreadPoolExecutor executor;

    public CollectorProcessAsyncEvent(CollectorProcess process, CollectorMessage message, ThreadPoolExecutor executor) {
        this.process = process;
        this.message = message;
        this.executor = executor;
    }

    public ThreadPoolExecutor getExecutor() {
        return executor;
    }

    public CollectorMessage getMessage() {
        return message;
    }

    public CollectorProcess getProcess() {
        return process;
    }
}
