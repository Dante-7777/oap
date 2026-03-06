package com.hirisun.hcop.oap.subscriber;

import com.hirisun.hcop.oap.event.CollectorProcessAsyncEvent;
import com.hirisun.hcop.oap.process.WorkerMessage;
import com.hirisun.hcop.tools.notify.Event;
import com.hirisun.hcop.tools.notify.subscriber.EventSubscriber;
import org.springframework.stereotype.Component;

/**
 * @author: baiMl
 * @title: CollectorProcessAsyncSubscriber
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 15:59 (星期二)
 * @since V2.0
 */
@Component
public class CollectorProcessAsyncSubscriber implements EventSubscriber<CollectorProcessAsyncEvent> {
    @Override
    public void onEvent(CollectorProcessAsyncEvent event) {
        event.getProcess().process(new WorkerMessage(event.getMessage(),event.getExecutor()));
    }

    @Override
    public Class<? extends Event> subscribeType() {
        return CollectorProcessAsyncEvent.class;
    }
}
