package com.hirisun.hcop.oap.initializer;

import com.hirisun.hcop.starter.common.initializer.EnvInitializer;
import org.springframework.stereotype.Component;

/**
 * @author: baiMl
 * @title: OapWorkerInitializer
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2023/12/29 14:49 (星期五)
 * @since V2.0
 */
@Component
public class OapWorkerInitializer extends EnvInitializer {
    @Override
    protected int workerCount() {
        return 5;
    }
}
