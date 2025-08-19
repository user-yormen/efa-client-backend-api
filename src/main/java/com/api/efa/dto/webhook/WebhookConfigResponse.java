package com.api.efa.dto.webhook;

import com.api.efa.domain.WebhookConfig;
import com.api.efa.dto.BaseResponse;
import com.api.efa.util.WebhookEventType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Response DTO for webhook configuration.
 */
@Data
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
public class WebhookConfigResponse extends BaseResponse<WebhookConfigResponse> {

    private UUID id;
    private String url;
    private Set<WebhookEventType> events;
    private boolean active;
    private CompanyInfo company;
    private Instant createdAt;
    private Instant updatedAt;
    
    @Data
    @lombok.Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class CompanyInfo {
        private UUID id;
        private String legalName;
    }
    
    /**
     * Creates a WebhookConfigResponse from a WebhookConfig entity.
     * 
     * @param config the WebhookConfig entity to convert
     * @return a new WebhookConfigResponse instance
     */
    public static WebhookConfigResponse fromEntity(WebhookConfig config) {
        WebhookConfigResponse response = WebhookConfigResponse.builder()
                .id(config.getId())
                .url(config.getUrl())
                .events(config.getEvents())
                .active(config.isActive())
                .company(CompanyInfo.builder()
                        .id(config.getCompany().getId())
                        .legalName(config.getCompany().getLegalName())
                        .build())
                .createdAt(config.getCreatedAt())
                .updatedAt(config.getUpdatedAt())
                .build();
        
        response.setSuccess(true);
        response.setTimestamp(Instant.now());
        return response;
    }
}
