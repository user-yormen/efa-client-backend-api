package com.api.efa.dto.webhook;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.util.Map;

@Data
public class WebhookLogRequest {
    
    @NotBlank(message = "Event type is required")
    private String eventType;
    
    @NotNull(message = "Payload is required")
    private Map<String, Object> payload;
    
    private Integer maxAttempts;
    
    // Additional metadata can be added here if needed
    private String sourceIp;
    private Map<String, String> headers;
}
