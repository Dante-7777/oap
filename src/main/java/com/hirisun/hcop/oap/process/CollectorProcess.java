package com.hirisun.hcop.oap.process;


import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.api.indicator.IndicatorCategory;

/**
 * @author: baiMl
 * @title: CollectorProcess
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 14:48 (星期二)
 * @since V2.0
 */
public interface CollectorProcess {

    /**
     * 配置处理器
     * @param message 消息对象
     * @return true=代表满足
     */

    boolean match(CollectorMessage message);

    /**
     * 处理器分类，将分为Prometheus sentry等
     * @return 返回处理器分类，这里通过指标的大分类进行区分
     */
    IndicatorCategory category();

    /**
     * 处理消息
     * @param message 消息对象
     */
    void process(WorkerMessage message);
}
