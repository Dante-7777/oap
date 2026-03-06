package com.hirisun.hcop.oap.constant;

/**
 * @author: 商旭文
 * @title: TransactionEventUtilsConstant
 * @projectName: 海联APM应用性能监控系统V2.0-RELEASE
 * @depart 北邮
 * @description:
 * @date: 2023/4/10 16:45
 */
public class TransactionEventUtilsConstant {
    /**
     * TransactionEventUtils相关常量定义
     */

    public static final String CURRENT_VISIT_UUID = "current_visit_uuid";

    public static final String[] TAGS_KEY_LIST = {"TraceUuid", "parentTraceUuid", "os", "browser", "browser.name",
            "pageUrl", "ua", "resourceName", "nextHopProtocol", "transactionTitle", "current_visit_uuid"};
    public static final String[] TAGS_MONGO_KEY_LIST = {"trace_uuid", "parent_trace_uuid", "os", "browser",
            "browser_name", "page_url", "ua", "resource_name", "next_hop_protocol", "transaction_title",
            "current_visit_uuid"};

    public static final String[] MEASUREMENTS_KEY_LIST = {"fp", "fcp", "lcp", "load", "connectstart", "connectend",
            "domainlookupstart", "domainlookupend", "duration", "fetchstart", "redirectstart", "redirectend",
            "requeststart", "responsestart", "responseend", "secureconnectionstart", "starttime", "encodedbodysize",
            "transfersize", "workerstart"};
    public static final String[] MEASUREMENTS_MONGO_KEY_LIST = {"fp", "fcp", "lcp", "load", "connect_start",
            "connect_end", "domain_lookup_start", "domain_lookup_end", "duration", "fetch_start", "redirect_start",
            "redirect_end", "request_start", "response_start", "response_end", "secure_connection_start",
            "start_time", "encoded_body_size", "transfer_size", "worker_start"};
    public static final Integer[] MEASUREMENTS_UNIT_CONVERSION = {1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000,
            1000, 1000, 1000, 1000, 1000, 1000, 1000, 1000, 1, 1, 1000};
}
