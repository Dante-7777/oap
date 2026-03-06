package com.hirisun.hcop.oap.prometheus.process;


import com.hirisun.hcop.api.collector.CollectorMessage;
import com.hirisun.hcop.api.indicator.IndicatorCategory;
import com.hirisun.hcop.api.indicator.SubPrometheusIndicatorType;
import com.hirisun.hcop.oap.process.CollectorProcess;

/**
 * @author: baiMl
 * @title: AbstractPrometheusCollectorProcess
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/2 15:02 (星期二)
 * @since V2.0
 */
public abstract class AbstractPrometheusCollectorProcess implements CollectorProcess {
    @Override
    public boolean match(CollectorMessage message) {
        IndicatorCategory indicator = message.getIndicator();
        if (indicator != IndicatorCategory.PROMETHEUS) {
            return false;
        }
        String subIndicator = message.getSubIndicator();
        return subIndicator.equals(SubPrometheusIndicatorType.STATUS.getIndicator());
    }

    @Override
    public IndicatorCategory category() {
        return IndicatorCategory.PROMETHEUS;
    }
}
