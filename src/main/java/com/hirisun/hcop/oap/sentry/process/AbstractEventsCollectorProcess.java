package com.hirisun.hcop.oap.sentry.process;


import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.api.indicator.IndicatorCategory;
import com.hirisun.hcop.oap.process.CollectorProcess;
import com.hirisun.hcop.starter.common.plugin.SentryConfig;

import javax.annotation.Resource;

/**
 * @author: baiMl
 * @title: AbstractEventsCollectorProcess
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 16:44 (星期二)
 * @since V2.0
 */
public abstract class AbstractEventsCollectorProcess implements CollectorProcess {

    @Resource
    protected TaskHandler taskHandler;
    @Resource
    protected SentryConfig sentryConfig;
    protected static final Integer ONCE_NUMBER = 500;



    @Override
    public boolean match(CollectorMessage message) {
        IndicatorCategory indicator = message.getIndicator();
        return indicator == IndicatorCategory.SENTRY;
    }

    @Override
    public IndicatorCategory category() {
        return IndicatorCategory.SENTRY;
    }
}
