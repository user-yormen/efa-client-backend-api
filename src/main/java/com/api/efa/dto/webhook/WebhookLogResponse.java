package com.api.efa.dto.webhook;

import com.api.efa.domain.WebhookLog;
import com.api.efa.dto.BaseResponse;
import com.api.efa.util.Status;
import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

/**
 * Response DTO for webhook log entries.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@JsonInclude(JsonInclude.Include.NON_NULL)
public class WebhookLogResponse extends BaseResponse<WebhookLogResponse> {
    
    private UUID id;
    private String eventType;
    private Map<String, Object> payload;
    private Integer responseCode;
    private String responseBody;
    private String errorMessage;
    private Integer deliveryAttempts;
    private Integer maxAttempts;
    private Instant lastAttemptAt;
    private Instant nextRetryAt;
    private Status status;
    private WebhookConfigInfo webhookConfig;
    private Instant createdAt;
    private Instant updatedAt;
    
    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class WebhookConfigInfo {
        private UUID id;
        private String url;
    }

    /**
     * Creates a WebhookLogResponse from a WebhookLog entity.
     *
     * @param log the WebhookLog entity to convert
     * @return a new WebhookLogResponse instance
     */
    public static WebhookLogResponse fromEntity(WebhookLog log) {
        WebhookLogResponse response = WebhookLogResponse.builder()
                .id(log.getId())
                .eventType(log.getEventType())
                .payload(log.getPayload())
                .responseCode(log.getResponseCode())
                .responseBody(log.getResponseBody())
                .errorMessage(log.getErrorMessage())
                .deliveryAttempts(log.getDeliveryAttempts())
                .maxAttempts(log.getMaxAttempts())
                .lastAttemptAt(log.getLastAttemptAt())
                .nextRetryAt(log.getNextRetryAt())
                .status(Status.valueOf(log.getStatus().name()))
                .webhookConfig(WebhookConfigInfo.builder()
                        .id(log.getWebhookConfig().getId())
                        .url(log.getWebhookConfig().getUrl())
                        .build())
                .createdAt(log.getCreatedAt())
                .updatedAt(log.getUpdatedAt())
                .build();
        
        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }
}
