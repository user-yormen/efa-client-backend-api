package com.api.efa.domain;

import com.api.efa.util.AuthenticationType;
import com.api.efa.util.RequestType;
import com.api.efa.util.WebhookEventType;
import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.net.Authenticator;
import java.time.Instant;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Entity representing a webhook configuration.
 */
@Entity
@Table(name = "webhook_configs")
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Data
public class WebhookConfig extends BaseEntity<UUID> {
    
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
    
    @Column(nullable = false)
    private String url;

    @Column(nullable = false)
    private boolean isAuthenticationRequired;
    
    @Column(name = "secret_key", nullable = false, length = 64)
    private String secretKey; // For HMAC signing

    @Column(name = "app_id", nullable = false, length = 64)
    private String appId; // For HMAC signing

    @Column(name = "authentication_type", nullable = false)
    @Enumerated(EnumType.STRING)
    private AuthenticationType authenticationType; // For HMAC signing

    @Column(name = "request_type", nullable = true)
    @Enumerated(EnumType.STRING)
    private RequestType requestType = RequestType.POST;

    @Column(name = "description", nullable = false)
    private String description;
    
    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(
        name = "webhook_events",
        joinColumns = @JoinColumn(name = "webhook_config_id")
    )
    @Column(name = "event_type", nullable = false)
    @Enumerated(EnumType.STRING)
    @Builder.Default
    private Set<WebhookEventType> events = new HashSet<>();
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
    @Column(nullable = false)
    private boolean active = true;
    
    @CreationTimestamp
    @Column(updatable = false, nullable = false)
    private Instant createdAt;
    
    @UpdateTimestamp
    @Column(nullable = false)
    private Instant updatedAt;
    
    @OneToMany(mappedBy = "webhookConfig", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<WebhookLog> logs = new HashSet<>();

    @OneToOne
    @JoinColumn(name = "applicable_instruments_id")
    @JsonIgnore
    private ApplicationInvestment applicableInstruments;
    
    // Getters and Setters
//    public UUID getId() {
//        return id;
//    }
    
//    public void setId(UUID id) {
//        this.id = id;
//    }
    
    public String getUrl() {
        return url;
    }
    
    public void setUrl(String url) {
        this.url = url;
    }
    
    public String getSecretKey() {
        return secretKey;
    }
    
    public void setSecretKey(String secretKey) {
        this.secretKey = secretKey;
    }
    
    public Set<WebhookEventType> getEvents() {
        return events;
    }
    
    public void setEvents(Set<WebhookEventType> events) {
        this.events = events;
    }
    
    public Company getCompany() {
        return company;
    }
    
    public void setCompany(Company company) {
        this.company = company;
    }
    
    public boolean isActive() {
        return active;
    }
    
    public void setActive(boolean active) {
        this.active = active;
    }
    
    public Instant getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
    
    public Instant getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }
    
    public Set<WebhookLog> getLogs() {
        return logs;
    }
    
    public void setLogs(Set<WebhookLog> logs) {
        this.logs = logs;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }
}
