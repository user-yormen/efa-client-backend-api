package com.api.efa.dto.webhook;

import com.api.efa.util.WebhookEventType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Set;

@Data
public class WebhookConfigRequest {
    
    @NotBlank(message = "Webhook URL is required")
    private String url;
    
    @NotBlank(message = "Secret key is required for HMAC signing")
    private String secretKey;
    
    @NotEmpty(message = "At least one event type must be specified")
    private Set<WebhookEventType> events;
    
    @NotNull(message = "Active status must be specified")
    private Boolean active;
}
