package com.databuff.apm.web.monitor.webhook;

import com.fasterxml.jackson.core.io.JsonStringEncoder;

import java.util.List;
import java.util.Map;

/** Feishu custom bot text messages. */
public class FeishuWebhookPayloadTemplate implements WebhookPayloadTemplate {

    public static final String ID = "feishu";
    // Reserve space within the 20 KB request limit for JSON framing and the omission notice.
    private static final int TEXT_BUDGET = 20_000 - 128;

    @Override
    public String id() {
        return ID;
    }

    @Override
    public String name() {
        return "飞书自定义机器人";
    }

    @Override
    public Map<String, Object> render(String batchId, List<Map<String, Object>> alertPayloads) {
        StringBuilder text = new StringBuilder();
        int remaining = TEXT_BUDGET;
        int included = 0;
        for (Map<String, Object> alert : alertPayloads) {
            String entry = (included == 0 ? "" : "\n\n") + format(alert);
            int bytes = encodedSize(entry);
            if (bytes > remaining) {
                if (included == 0) {
                    text.append(truncate(entry)).append("… [truncated]");
                    included++;
                }
                break;
            }
            text.append(entry);
            remaining -= bytes;
            included++;
        }
        if (included < alertPayloads.size()) {
            text.append("\n\n").append(alertPayloads.size() - included).append(" alert(s) omitted");
        }
        return Map.of("msg_type", "text", "content", Map.of("text", text.toString()));
    }

    private static String format(Map<String, Object> alert) {
        StringBuilder entry = new StringBuilder("[DataBuff]");
        for (String key : List.of("status", "severity")) {
            if (alert.get(key) instanceof String value && !value.isBlank()) {
                entry.append(" [").append(value).append(']');
            }
        }
        if (alert.get("service") instanceof String service && !service.isBlank()) {
            entry.append("\nService: ").append(service);
        }
        if (alert.get("description") instanceof String description && !description.isBlank()) {
            entry.append('\n').append(description);
        }
        if (alert.get("occurredAt") instanceof String time && !time.isBlank()) {
            entry.append("\nTime: ").append(time);
        }
        return entry.toString();
    }

    private static int encodedSize(String text) {
        return JsonStringEncoder.getInstance().quoteAsUTF8(text).length;
    }

    private static String truncate(String entry) {
        int low = 0;
        int high = Math.min(TEXT_BUDGET, entry.codePointCount(0, entry.length()));
        while (low < high) {
            int mid = (low + high + 1) / 2;
            if (encodedSize(entry.substring(0, entry.offsetByCodePoints(0, mid))) <= TEXT_BUDGET) {
                low = mid;
            } else {
                high = mid - 1;
            }
        }
        return entry.substring(0, entry.offsetByCodePoints(0, low));
    }
}
