package com.hirisun.hcop.oap.enums;

import com.hirisun.hcop.api.exception.IErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum DataProcessorErrorEnum implements IErrorCode {
    QUERY_ISSUE_APM_ALARM_RULES_BY_SENTRY_PROJECT_ID_LIST_FAILED(1001, "按Sentry项目ID列表查询前端告警规则配置失败"),
    QUERY_RESOURCE_ISSUE_APM_ALARM_RULES_BY_SENTRY_PROJECT_ID_LIST_FAILED(1002, "按Sentry项目ID列表查询前端静态资源告警规则配置失败"),
    QUERY_SENTRY_APM_ALARM_RULES_BY_SENTRY_ALERT_RULE_ID_LIST_FAILED(1003, "按Sentry告警规则ID列表查询告警规则配置失败");


    private final int code;

    private final String message;
}
