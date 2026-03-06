package com.hirisun.hcop.oap.constant;

/**
 * @author: 商旭文
 * @title: IssueEventUtilsConstant
 * @projectName: 海联APM应用性能监控系统V2.0-RELEASE
 * @depart 北邮
 * @description:
 * @date: 2023/4/10 17:03
 */
public class IssueEventUtilsConstant {
    /**
     * IssueEventUtils相关常量定义
     */

    public static final String CURRENT_VISIT_UUID = "current_visit_uuid";
    public static final String[] TAGS_KEY_LIST = {"filename", "os", "level", "errorType", "sentry:user", "resourceName",
            "transactionName", "url", "browser.name", "environment", "browser", "handled", "osName", "resourceSuccess",
            "mechanism", "transaction", "current_visit_uuid"};
    public static final String[] TAGS_MONGO_KEY_LIST = {"file_name", "os", "level", "error_type", "sentry_user",
            "resource_name", "transaction_name", "url", "browser_name", "environment", "browser", "handled", "os_name",
            "resource_success", "mechanism", "transaction", "current_visit_uuid"};
    public static final String[] CONTEXTS_KEY_LIST = {"browser.name", "browser.version", "os.name", "os.version",
            "trace.trace_id", "trace.span_id", "trace.op", "trace.status"};
    public static final String[] CONTEXTS_MONGO_KEY_LIST = {"browser_name", "browser_version", "os_name", "os_version",
            "trace_trace_id", "trace_span_id", "trace_op", "trace_status"};
}
