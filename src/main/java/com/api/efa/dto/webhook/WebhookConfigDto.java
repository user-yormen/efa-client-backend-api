package com.api.efa.dto.webhook;

import com.api.efa.util.WebhookEventType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.HashSet;
import java.util.Set;

/**
 * DTO for webhook configuration.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "Webhook configuration details")
public class WebhookConfigDto {

    @Schema(description = "Webhook URL where events will be sent", example = "https://example.com/webhook")
    @NotBlank(message = "URL is required")
    private String url;

    @Schema(description = "Set of event types to subscribe to")
    @NotNull(message = "At least one event type is required")
    private Set<WebhookEventType> eventTypes;

    @Schema(description = "Optional secret for signing webhook payloads", example = "your-secret-key")
    private String secret;

    @Schema(description = "Whether the webhook is active", example = "true")
    @Builder.Default
    private boolean active = true;

    @Schema(description = "Maximum number of retry attempts for failed deliveries", example = "3")
    @Builder.Default
    private int maxRetryAttempts = 3;

    @Schema(description = "Retry interval in seconds", example = "300")
    @Builder.Default
    private int retryIntervalSeconds = 300; // 5 minutes

    @Schema(description = "Description", example = "Description of the webhook")
    private String description;

    @Schema(description = "Secret key for signing webhook payloads")
    private String secretKey;

    @Schema(description = "Set of events to subscribe to")
    private Set<WebhookEventType> events = new HashSet<>();

    // Explicit getters for fields used in WebhookService
    public String getUrl() {
        return url;
    }

    public String getDescription() {
        return description;
    }

    public boolean isActive() {
        return active;
    }

    public Set<WebhookEventType> getEvents() {
        return events != null ? events : eventTypes;
    }

    public String getSecretKey() {
        return secretKey != null ? secretKey : secret;
    }
}
