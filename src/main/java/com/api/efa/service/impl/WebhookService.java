package com.api.efa.service.impl;

import com.api.efa.domain.Company;
import com.api.efa.domain.WebhookConfig;
import com.api.efa.domain.WebhookLog;
import com.api.efa.repository.CompanyRepository;
import com.api.efa.repository.WebhookConfigRepository;
import com.api.efa.repository.WebhookLogRepository;
import com.api.efa.dto.webhook.WebhookConfigDto;
import com.api.efa.exception.NotFoundException;
import com.api.efa.exception.ValidationException;
import com.api.efa.util.Status;
import com.api.efa.util.WebhookUtils;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.*;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.client.RestTemplate;

import java.time.Instant;
import java.util.*;
import java.util.concurrent.CompletableFuture;

/**
 * Service class for managing webhooks.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class WebhookService {

    private final WebhookConfigRepository webhookConfigRepository;
    private final WebhookLogRepository webhookLogRepository;
    @Autowired
    private CompanyRepository companyRepository;
    private final RestTemplate restTemplate;
    private final WebhookUtils webhookUtils;

    /**
     * Create a new webhook configuration.
     *
     * @param companyId the ID of the company
     * @param configDto the webhook configuration details
     * @return the created webhook configuration
     */
    @Transactional
    public WebhookConfig createWebhookConfig(UUID companyId, WebhookConfigDto configDto) {
        Company company = companyRepository.findById(companyId)
                .orElseThrow(() -> new NotFoundException("Company not found with ID: " + companyId));

        // Validate webhook URL
        if (!webhookUtils.isValidWebhookUrl(configDto.getUrl())) {
            throw new ValidationException("Invalid webhook URL: " + configDto.getUrl());
        }

        // Check for duplicate URL for the same company
        if (webhookConfigRepository.existsByUrlAndCompany(configDto.getUrl(), company)) {
            throw new ValidationException("A webhook with the same URL already exists for this company");
        }

        // Create and save the webhook configuration
        WebhookConfig config = new WebhookConfig();
        config.setCompany(company);
        config.setUrl(configDto.getUrl());
        config.setDescription(configDto.getDescription());
        config.setActive(configDto.isActive());
        config.setSecretKey(webhookUtils.generateSecretKey());
        config.setEvents(new HashSet<>(configDto.getEvents()));

        return webhookConfigRepository.save(config);
    }

    /**
     * Update an existing webhook configuration.
     *
     * @param configId  the ID of the webhook configuration
     * @param configDto the updated webhook configuration details
     * @return the updated webhook configuration
     */
    @Transactional
    public WebhookConfig updateWebhookConfig(UUID configId, WebhookConfigDto configDto) {
        WebhookConfig config = webhookConfigRepository.findById(configId)
                .orElseThrow(() -> new NotFoundException("Webhook configuration not found with ID: " + configId));

        // Validate webhook URL if it's being updated
        if (!config.getUrl().equals(configDto.getUrl())) {
            if (!webhookUtils.isValidWebhookUrl(configDto.getUrl())) {
                throw new ValidationException("Invalid webhook URL: " + configDto.getUrl());
            }
            
            // Check for duplicate URL for the same company
            if (webhookConfigRepository.existsByUrlAndCompanyIdAndIdNot(
                    configDto.getUrl(), 
                    config.getCompany().getId(), 
                    configId)) {
                throw new ValidationException("A webhook with the same URL already exists for this company");
            }
            
            config.setUrl(configDto.getUrl());
        }

        // Update other fields
        config.setDescription(configDto.getDescription());
        config.setActive(configDto.isActive());
        config.setEvents(new HashSet<>(configDto.getEvents()));

        return webhookConfigRepository.save(config);
    }

    /**
     * Delete a webhook configuration.
     *
     * @param configId the ID of the webhook configuration to delete
     */
    @Transactional
    public void deleteWebhookConfig(UUID configId) {
        if (!webhookConfigRepository.existsById(configId)) {
            throw new NotFoundException("Webhook configuration not found with ID: " + configId);
        }
        webhookConfigRepository.deleteById(configId);
    }

    /**
     * Get a webhook configuration by ID.
     *
     * @param configId the ID of the webhook configuration
     * @return the webhook configuration
     */
    public WebhookConfig getWebhookConfig(UUID configId) {
        return webhookConfigRepository.findById(configId)
                .orElseThrow(() -> new NotFoundException("Webhook configuration not found with ID: " + configId));
    }

    /**
     * Get all webhook configurations for a company.
     *
     * @param companyId the ID of the company
     * @param pageable  pagination information
     * @return a page of webhook configurations
     */
    public Page<WebhookConfig> getWebhookConfigsByCompany(UUID companyId, Pageable pageable) {
        return webhookConfigRepository.findByCompanyId(companyId, pageable);
    }

    public WebhookConfig getWebhookConfigByCompany(Company company) {
        return webhookConfigRepository.findByCompany(company).orElse(null);
    }

    public WebhookConfig findByInstrumentId(UUID applicationId) {
        return webhookConfigRepository.findByApplicableInstrumentId(applicationId).orElse(null);
    }

    /**
     * Trigger a webhook event asynchronously.
     *
     * @param companyId   the ID of the company
     * @param eventType   the type of event
     * @param payload     the event payload
     * @return a CompletableFuture that completes when the webhook has been processed
     */
    @Async
    public CompletableFuture<Void> triggerWebhookEvent(UUID companyId, String eventType, Object payload) {
        // Find all active webhook configurations for this company and event type
        List<WebhookConfig> configs = webhookConfigRepository
                .findByCompanyIdAndActiveTrueAndEventsContaining(companyId, eventType);

        if (configs.isEmpty()) {
            log.debug("No active webhook configurations found for event type: {}", eventType);
            return CompletableFuture.completedFuture(null);
        }

        // Process each webhook configuration in parallel
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (WebhookConfig config : configs) {
            futures.add(processWebhook(config, eventType, payload));
        }

        // Return a CompletableFuture that completes when all webhooks have been processed
        return CompletableFuture.allOf(futures.toArray(new CompletableFuture[0]));
    }

    /**
     * Process a single webhook delivery.
     *
     * @param config    the webhook configuration
     * @param eventType the event type
     * @param payload   the event payload
     * @return a CompletableFuture that completes when the webhook has been processed
     */
    private CompletableFuture<Void> processWebhook(WebhookConfig config, String eventType, Object payload) {
        WebhookLog logEntry = createWebhookLog(config, eventType, payload);
        
        try {
            // Prepare headers
            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);
            headers.setAccept(Collections.singletonList(MediaType.APPLICATION_JSON));
            
            // Add signature header if secret key is configured
            String requestBody = webhookUtils.serializePayload(payload);
            if (config.getSecretKey() != null && !config.getSecretKey().trim().isEmpty()) {
                String signature = webhookUtils.generateSignature(requestBody, config.getSecretKey());
                headers.set("X-Webhook-Signature", signature);
            }
            
            // Add webhook headers
            headers.set("X-Webhook-Event", eventType);
            headers.set("X-Webhook-Delivery", logEntry.getId().toString());
            
            // Create request entity
            HttpEntity<String> requestEntity = new HttpEntity<>(requestBody, headers);
            
            // Send the request
            log.debug("Sending webhook to {} for event {}", config.getUrl(), eventType);
            ResponseEntity<String> response = restTemplate.exchange(
                    config.getUrl(),
                    HttpMethod.POST,
                    requestEntity,
                    String.class);
            
            // Update log entry with response
            updateWebhookLog(logEntry, response);
            
        } catch (Exception e) {
            log.error("Error sending webhook to {}: {}", config.getUrl(), e.getMessage(), e);
            handleWebhookError(logEntry, e);
        }
        
        return CompletableFuture.completedFuture(null);
    }
    
    /**
     * Create a webhook log entry.
     *
     * @param config    the webhook configuration
     * @param eventType the event type
     * @param payload   the event payload
     * @return the created webhook log entry
     */
    private WebhookLog createWebhookLog(WebhookConfig config, String eventType, Object payload) {
        WebhookLog logEntry = new WebhookLog();
        logEntry.setWebhookConfig(config);
        logEntry.setEventType(eventType);
        logEntry.setPayload(webhookUtils.serializePayload(payload));
        logEntry.setStatus(Status.PENDING);
        logEntry.setDeliveryAttempts(0);
        logEntry.setMaxAttempts(3); // Default max attempts
        logEntry.setNextRetryAt(Instant.now().plusSeconds(60)); // First retry after 1 minute
        
        return webhookLogRepository.save(logEntry);
    }
    
    /**
     * Update a webhook log entry with the response.
     *
     * @param logEntry the webhook log entry
     * @param response the HTTP response
     */
    private void updateWebhookLog(WebhookLog logEntry, ResponseEntity<String> response) {
        logEntry.setResponseStatus(response.getStatusCodeValue());
        logEntry.setResponseBody(response.getBody());
        logEntry.setResponseHeaders(webhookUtils.serializeHeaders(response.getHeaders()));
        
        // Determine status based on response status code
        if (response.getStatusCode().is2xxSuccessful()) {
            logEntry.setStatus(Status.DELIVERED);
            logEntry.setDeliveredAt(Instant.now());
        } else if (response.getStatusCode().is5xxServerError() && 
                  logEntry.getDeliveryAttempts() < logEntry.getMaxAttempts()) {
            // Schedule retry for server errors
            logEntry.setStatus(Status.RETRY_SCHEDULED);
            scheduleRetry(logEntry);
        } else {
            // Mark as failed for client errors or after max attempts
            logEntry.setStatus(Status.FAILED);
            logEntry.setErrorMessage("Webhook delivery failed with status: " + response.getStatusCode());
        }
        
        webhookLogRepository.save(logEntry);
    }
    
    /**
     * Handle a webhook delivery error.
     *
     * @param logEntry the webhook log entry
     * @param e        the exception that occurred
     */
    private void handleWebhookError(WebhookLog logEntry, Exception e) {
        logEntry.setStatus(Status.FAILED);
        logEntry.setErrorMessage(e.getMessage());
        
        // If we haven't exceeded max attempts, schedule a retry
        if (logEntry.getDeliveryAttempts() < logEntry.getMaxAttempts()) {
            scheduleRetry(logEntry);
        }
        
        webhookLogRepository.save(logEntry);
    }
    
    /**
     * Schedule a retry for a failed webhook delivery.
     *
     * @param logEntry the webhook log entry
     */
    private void scheduleRetry(WebhookLog logEntry) {
        int attempt = logEntry.getDeliveryAttempts() + 1;
        logEntry.setDeliveryAttempts(attempt);
        
        // Exponential backoff: 1m, 5m, 15m, etc.
        long delayMinutes = (long) Math.min(5 * Math.pow(3, attempt - 1), 1440); // Max 24 hours
        logEntry.setNextRetryAt(Instant.now().plusSeconds(delayMinutes * 60));
        
        if (logEntry.getStatus() != Status.RETRY_SCHEDULED) {
            logEntry.setStatus(Status.RETRY_SCHEDULED);
        }
        
        log.debug("Scheduled retry #{} for webhook {} in {} minutes", 
                attempt, logEntry.getId(), delayMinutes);
    }
    
    /**
     * Process pending webhook retries.
     * This method should be called periodically by a scheduled task.
     */
    @Transactional
    public void processPendingWebhookRetries() {
        Page<WebhookLog> pendingRetries = webhookLogRepository.findPendingRetries(
                Instant.now(), Pageable.ofSize(100));
        
        log.info("Processing {} pending webhook retries", pendingRetries.getNumberOfElements());
        
        for (WebhookLog logEntry : pendingRetries) {
            try {
                // Get the webhook config
                WebhookConfig config = logEntry.getWebhookConfig();
                if (config == null || !config.isActive()) {
                    logEntry.setStatus(Status.FAILED);
                    logEntry.setErrorMessage("Webhook configuration not found or inactive");
                    webhookLogRepository.save(logEntry);
                    continue;
                }
                
                // Process the webhook
                processWebhook(config, logEntry.getEventType(), logEntry.getPayload());
                
            } catch (Exception e) {
                log.error("Error processing webhook retry {}: {}", 
                        logEntry.getId(), e.getMessage(), e);
                handleWebhookError(logEntry, e);
            }
        }
    }
    
    /**
     * Get webhook logs for a specific webhook configuration.
     *
     * @param configId the ID of the webhook configuration
     * @param pageable pagination information
     * @return a page of webhook logs
     */
    public Page<WebhookLog> getWebhookLogs(UUID configId, Pageable pageable) {
        return webhookLogRepository.findAllByWebhookConfigId(configId, pageable);
    }

    public WebhookLog getWebhookLogsById(UUID configId) {
        return webhookLogRepository.findByWebhookConfigId(configId).orElse(null);
    }
    
    /**
     * Get webhook logs for a specific event type.
     *
     * @param eventType the event type
     * @param pageable  pagination information
     * @return a page of webhook logs
     */
    public Page<WebhookLog> getWebhookLogsByEventType(String eventType, Pageable pageable) {
        return webhookLogRepository.findByEventType(eventType, pageable);
    }
    
    /**
     * Clean up old webhook logs.
     * This method should be called periodically by a scheduled task.
     *
     * @param olderThan delete logs older than this timestamp
     * @return the number of logs deleted
     */
    @Transactional
    public int cleanupOldWebhookLogs(Instant olderThan) {
        return webhookLogRepository.deleteLogsOlderThan(olderThan);
    }
}
