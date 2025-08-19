package com.api.efa.domain;

import com.api.efa.util.Status;
import com.vladmihalcea.hibernate.type.json.JsonType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.Type;

import java.time.Instant;
import java.util.Map;
import java.util.UUID;

import org.hibernate.annotations.UpdateTimestamp;

/**
 * Entity representing a webhook log entry.
 */
@Entity
@Table(name = "webhook_logs")
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class WebhookLog extends BaseEntity<UUID> {
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "webhook_config_id", nullable = false)
    private WebhookConfig webhookConfig;
    
    @Column(nullable = false)
    private String eventType;
    
    @Type(JsonType.class)
    @Column(columnDefinition = "jsonb")
    private Map<String, Object> payload;
    
    @Column(name = "response_code")
    private Integer responseCode;
    
    @Column(columnDefinition = "TEXT")
    private String responseBody;
    
    @Column(name = "error_message", columnDefinition = "TEXT")
    private String errorMessage;
    
    @Column(name = "delivery_attempts", nullable = false)
    private int deliveryAttempts = 0;
    
    @Column(name = "max_attempts", nullable = false)
    private int maxAttempts = 3;
    
    @Column(name = "last_attempt_at")
    private Instant lastAttemptAt;
    
    @Column(name = "next_retry_at")
    private Instant nextRetryAt;
    
    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private Status status = Status.PENDING;
    
    // Timestamp fields are inherited from BaseEntity
    
    // Additional fields for response handling
    @Column(name = "response_status")
    private Integer responseStatus;
    
    @Column(name = "response_headers", columnDefinition = "TEXT")
    private String responseHeaders;
    
    @Column(name = "delivered_at")
    private Instant deliveredAt;
    
    // Additional getters and setters
//    public UUID getId() {
//        return id;
//    }
//    0204933331
//    public void setId(UUID id) {
//        this.id = id;
//    }
    
    public WebhookConfig getWebhookConfig() {
        return webhookConfig;
    }
    
    public void setWebhookConfig(WebhookConfig webhookConfig) {
        this.webhookConfig = webhookConfig;
    }
    
    public String getEventType() {
        return eventType;
    }
    
    public void setEventType(String eventType) {
        this.eventType = eventType;
    }
    
    public Map<String, Object> getPayload() {
        return payload;
    }
    
    public void setPayload(String payload) {
        this.payload = payload != null ? Map.of("payload", payload) : null;
    }
    
    public void setPayload(Map<String, Object> payload) {
        this.payload = payload;
    }
    
    public Integer getResponseCode() {
        return responseCode;
    }
    
    public void setResponseCode(Integer responseCode) {
        this.responseCode = responseCode;
    }
    
    public String getResponseBody() {
        return responseBody;
    }
    
    public void setResponseBody(String responseBody) {
        this.responseBody = responseBody;
    }
    
    public String getErrorMessage() {
        return errorMessage;
    }
    
    public void setErrorMessage(String errorMessage) {
        this.errorMessage = errorMessage;
    }
    
    public int getDeliveryAttempts() {
        return deliveryAttempts;
    }
    
    public void setDeliveryAttempts(int deliveryAttempts) {
        this.deliveryAttempts = deliveryAttempts;
    }
    
    public int getMaxAttempts() {
        return maxAttempts;
    }
    
    public void setMaxAttempts(int maxAttempts) {
        this.maxAttempts = maxAttempts;
    }
    
    public Instant getLastAttemptAt() {
        return lastAttemptAt;
    }
    
    public void setLastAttemptAt(Instant lastAttemptAt) {
        this.lastAttemptAt = lastAttemptAt;
    }
    
    public Instant getNextRetryAt() {
        return nextRetryAt;
    }
    
    public void setNextRetryAt(Instant nextRetryAt) {
        this.nextRetryAt = nextRetryAt;
    }
    
    public Status getStatus() {
        return status;
    }
    
    public void setStatus(Status status) {
        this.status = status;
    }
    
    // Timestamp getters/setters are inherited from BaseEntity
    
    public Integer getResponseStatus() {
        return responseStatus;
    }
    
    public void setResponseStatus(int responseStatus) {
        this.responseStatus = responseStatus;
    }
    
    public String getResponseHeaders() {
        return responseHeaders;
    }
    
    public void setResponseHeaders(String responseHeaders) {
        this.responseHeaders = responseHeaders;
    }
    
    public Instant getDeliveredAt() {
        return deliveredAt;
    }
    
    public void setDeliveredAt(Instant deliveredAt) {
        this.deliveredAt = deliveredAt;
    }
}
