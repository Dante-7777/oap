package com.hirisun.hcop.oap.enums;

import lombok.AllArgsConstructor;
import lombok.Getter;

/**
 * @author: 商旭文
 * @title: ApmAlarmRulesEnableStatusEnum
 * @projectName: 海联APM应用性能监控系统V2.0-RELEASE
 * @depart 北邮
 * @description:
 * @date: 2023/2/22 15:11
 */

@AllArgsConstructor
@Getter
public enum ApmAlarmRulesEnableStatusEnum {
    /**
     * Apm告警规则可用状态的枚举
     */
    ENABLE(1, "启用"),
    DISABLE(0, "停用");

    private final Integer value;
    private final String description;
}
