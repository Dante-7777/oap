package com.hirisun.hcop.oap.config;

import com.hirisun.hcop.api.constants.Constants;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * @author: baiMl
 * @title: FeignConfig
 * @projectName: 海联可观测平台V3.0
 * @depart 软件事业部
 * @description:
 * @date: 2024/1/3 9:46 (星期三)
 * @since V2.0
 */
@Configuration
public class FeignConfig {

    @Bean
    public RequestInterceptor feignFlowRequestInterceptor() {
        return template -> template.header(Constants.LOGIN_IGNORE_CHECK_HEADER_NAME, Constants.LOGIN_IGNORE_CHECK_HEADER_VALUE);
    }
}
