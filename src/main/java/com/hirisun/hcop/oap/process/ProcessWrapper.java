package com.hirisun.hcop.oap.process;

import com.hirisun.hcop.api.collector.CollectorMessage;
import lombok.Builder;
import lombok.Getter;

import java.util.concurrent.ThreadPoolExecutor;
import java.util.function.Consumer;

/**
 * @author: baiMl
 * @title: ProcessWrapper
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 15:37 (星期二)
 * @since V2.0
 */
@Builder
@Getter
public class ProcessWrapper {
    private CollectorMessage message;
    private ProcessType type;
    //回调
    private Consumer<CollectorProcess> call;
    /**
     * 具体的oap的业务线程池，可以不设置，根据实际的组件情况需要
     */
    private ThreadPoolExecutor workerPool;
}
