package com.api.efa.repository;

import com.api.efa.domain.WebhookConfig;
import com.api.efa.domain.WebhookLog;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.util.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for WebhookLog entity.
 */
@Repository
public interface WebhookLogRepository extends BaseRepository<WebhookLog, UUID> {

    /**
     * Find all logs for a specific webhook configuration.
     *
     * @param config   the webhook configuration
     * @param pageable pagination information
     * @return a page of webhook logs for the given configuration
     */
    Page<WebhookLog> findByWebhookConfig(WebhookConfig config, Pageable pageable);

    /**
     * Find logs by status.
     *
     * @param status   the status to filter by
     * @param pageable pagination information
     * @return a page of webhook logs with the given status
     */
    Page<WebhookLog> findByStatus(Status status, Pageable pageable);

    /**
     * Find logs by event type.
     *
     * @param eventType the event type to filter by
     * @param pageable pagination information
     * @return a page of webhook logs for the given event type
     */
    Page<WebhookLog> findByEventType(String eventType, Pageable pageable);

    /**
     * Find logs that need to be retried (failed attempts < max attempts).
     *
     * @param currentTime the current time
     * @param pageable    pagination information
     * @return a page of webhook logs that need to be retried
     */
    @Query("SELECT wl FROM WebhookLog wl WHERE " +
           "wl.status = com.api.efa.util.Status.RETRY_SCHEDULED " +
           "AND (wl.nextRetryAt IS NULL OR wl.nextRetryAt <= :currentTime) " +
           "AND wl.deliveryAttempts < wl.maxAttempts")
    Page<WebhookLog> findPendingRetries(@Param("currentTime") Instant currentTime, Pageable pageable);

    /**
     * Count logs by status for a specific webhook configuration.
     *
     * @param config the webhook configuration
     * @param status the status to count
     * @return the count of logs with the given status
     */
    long countByWebhookConfigAndStatus(WebhookConfig config, Status status);

    /**
     * Delete logs older than the specified date.
     *
     * @param cutoffDate the cutoff date
     * @return the number of logs deleted
     */
    @Modifying
    @Query("DELETE FROM WebhookLog wl WHERE wl.createdAt < :cutoffDate")
    int deleteLogsOlderThan(@Param("cutoffDate") Instant cutoffDate);

    /**
     * Find logs by webhook configuration and status.
     *
     * @param config the webhook configuration
     * @param status the status to filter by
     * @return a list of logs matching the criteria
     */
    List<WebhookLog> findByWebhookConfigAndStatus(WebhookConfig config, Status status);

    /**
     * Find logs by webhook configuration and event type.
     *
     * @param config    the webhook configuration
     * @param eventType the event type to filter by
     * @param pageable pagination information
     * @return a page of logs matching the criteria
     */
    Page<WebhookLog> findByWebhookConfigAndEventType(
            WebhookConfig config,
            String eventType,
            Pageable pageable);

    Page<WebhookLog> findAllByWebhookConfigId(UUID configId, Pageable pageable);

    Optional<WebhookLog> findByWebhookConfigId(UUID configId);
}

