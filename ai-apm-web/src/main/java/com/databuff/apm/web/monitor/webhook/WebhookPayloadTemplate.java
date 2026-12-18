package com.databuff.apm.web.monitor.webhook;

import java.util.List;
import java.util.Map;

/**
 * Renders a batch as either the default envelope with {@code batchId}, {@code count}
 * and {@code events}, or a Feishu text message with {@code msg_type} and {@code content}.
 */
public interface WebhookPayloadTemplate {

    /** Stable template id referenced from channel config, e.g. {@code default}. */
    String id();

    /** Human-readable template name for config UIs. */
    String name();

    /** Renders one POST body from the assembled alerts in delivery order. */
    Map<String, Object> render(String batchId, List<Map<String, Object>> alertPayloads);
}
