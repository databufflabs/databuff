package com.databuff.apm.web.monitor.webhook;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

class FeishuWebhookPayloadTemplateTest {

    private static final ObjectMapper MAPPER = new ObjectMapper();
    private final FeishuWebhookPayloadTemplate template = new FeishuWebhookPayloadTemplate();

    @Test
    void rendersFiringAndResolvedInOrder() {
        JsonNode body = MAPPER.valueToTree(template.render("B1", List.of(
                Map.of("status", "firing", "severity", "critical", "service", "checkout",
                        "description", "错误率过高", "occurredAt", "2026-01-01T00:00:00Z"),
                Map.of("status", "resolved", "severity", "low", "description", "已恢复"))));

        assertThat(body.path("msg_type").asText()).isEqualTo("text");
        assertThat(body.at("/content/text").asText()).isEqualTo(
                "[DataBuff] [firing] [critical]\nService: checkout\n错误率过高\nTime: 2026-01-01T00:00:00Z"
                        + "\n\n[DataBuff] [resolved] [low]\n已恢复");
    }

    @Test
    void skipsMissingAndBlankFields() {
        JsonNode body = MAPPER.valueToTree(template.render("B2", List.of(Map.of("service", " "))));
        assertThat(body.at("/content/text").asText()).isEqualTo("[DataBuff]");
    }

    @Test
    void boundsEscapedUtf8BodyAndCountsOmittedAlerts() throws Exception {
        Map<String, Object> large = Map.of("description", "告警🚨\n\"".repeat(5000));
        String json = MAPPER.writeValueAsString(template.render("B3", List.of(large, large, large)));
        assertThat(json.getBytes(StandardCharsets.UTF_8).length).isLessThanOrEqualTo(20_000);
        String text = MAPPER.readTree(json).at("/content/text").asText();
        assertThat(text).contains("告警🚨", "[truncated]", "2 alert(s) omitted");
        assertThat(text.codePoints().anyMatch(c -> c >= 0xD800 && c <= 0xDFFF)).isFalse();
    }

    @Test
    void keepsCompleteEntriesWhenNextAlertDoesNotFit() {
        Map<String, Object> alert = Map.of("description", "中".repeat(3000));
        JsonNode body = MAPPER.valueToTree(template.render("B4", List.of(alert, alert, alert)));
        assertThat(body.at("/content/text").asText()).endsWith("1 alert(s) omitted")
                .doesNotContain("[truncated]");
    }
}
