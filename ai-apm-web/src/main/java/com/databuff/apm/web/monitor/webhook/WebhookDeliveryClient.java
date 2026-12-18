package com.databuff.apm.web.monitor.webhook;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.DeserializationFeature;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Map;

/** Shared HTTP client for webhook delivery (one client, reused across sends). */
public class WebhookDeliveryClient {

    public static final String DELIVERY_ID_HEADER = "X-BuffOps-Delivery-Id";

    private static final ObjectMapper MAPPER = new ObjectMapper()
            .enable(DeserializationFeature.FAIL_ON_TRAILING_TOKENS);

    public record DeliveryResult(boolean success, int statusCode, String error, long durationMillis) {
    }

    private final HttpClient client = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(3))
            .build();

    private final boolean feishu;

    public WebhookDeliveryClient() {
        this(false);
    }

    public WebhookDeliveryClient(boolean feishu) {
        this.feishu = feishu;
    }

    public DeliveryResult post(
            String url,
            Map<String, String> headers,
            String jsonBody,
            String deliveryId) {
        long start = System.currentTimeMillis();
        try {
            HttpRequest.Builder builder = HttpRequest.newBuilder(URI.create(url))
                    .timeout(Duration.ofSeconds(5))
                    .header("Content-Type", "application/json")
                    .POST(HttpRequest.BodyPublishers.ofString(jsonBody, StandardCharsets.UTF_8));
            if (headers != null) {
                for (Map.Entry<String, String> header : headers.entrySet()) {
                    if (header.getKey() != null && !header.getKey().isBlank()
                            && header.getValue() != null && !header.getValue().isBlank()
                            && !DELIVERY_ID_HEADER.equalsIgnoreCase(header.getKey().trim())) {
                        builder.setHeader(header.getKey().trim(), header.getValue().trim());
                    }
                }
            }
            if (deliveryId != null && !deliveryId.isBlank()) {
                builder.header(DELIVERY_ID_HEADER, deliveryId.trim());
            }
            HttpResponse.BodyHandler<String> handler = feishu
                    ? HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8)
                    : HttpResponse.BodyHandlers.replacing("");
            HttpResponse<String> response = client.send(builder.build(), handler);
            int status = response.statusCode();
            boolean httpSuccess = status >= 200 && status < 300;
            String error = feishu && httpSuccess ? feishuError(response.body()) : null;
            return new DeliveryResult(httpSuccess && error == null, status, error,
                    System.currentTimeMillis() - start);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return new DeliveryResult(false, -1, "delivery interrupted", System.currentTimeMillis() - start);
        } catch (Exception e) {
            // URI and HTTP exceptions can include the bot token in the request path.
            String error = feishu ? "Feishu delivery failed: " + e.getClass().getSimpleName() : e.toString();
            return new DeliveryResult(false, -1, error, System.currentTimeMillis() - start);
        }
    }

    private static String feishuError(String body) {
        try {
            JsonNode response = MAPPER.readTree(body);
            JsonNode code = response.has("code") ? response.get("code") : response.path("StatusCode");
            if (code.isIntegralNumber() && code.canConvertToInt()) {
                return code.intValue() == 0 ? null : "Feishu error code " + code.intValue();
            }
        } catch (JsonProcessingException ignored) {
            // Never include response content in logs or delivery history.
        }
        return "Invalid Feishu response";
    }
}
