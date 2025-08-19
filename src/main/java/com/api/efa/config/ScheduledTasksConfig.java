package com.api.efa.config;

import com.api.efa.service.impl.WebhookService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.TaskScheduler;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.scheduling.concurrent.ThreadPoolTaskScheduler;

import java.time.Duration;
import java.time.Instant;

/**
 * Configuration for scheduled tasks.
 */
@Slf4j
@Configuration
@EnableScheduling
@RequiredArgsConstructor
public class ScheduledTasksConfig {

    /**
     * The webhook service.
     */
    private final WebhookService webhookService;

    /**
     * Configure the task scheduler with a thread pool.
     *
     * @return the task scheduler
     */
    @Bean
    public TaskScheduler taskScheduler() {
        ThreadPoolTaskScheduler scheduler = new ThreadPoolTaskScheduler();
        scheduler.setPoolSize(5);
        scheduler.setThreadNamePrefix("scheduled-task-");
        scheduler.setAwaitTerminationSeconds(60);
        scheduler.setWaitForTasksToCompleteOnShutdown(true);
        scheduler.setErrorHandler(t -> log.error("Error in scheduled task", t));
        return scheduler;
    }

    /**
     * Process pending webhook retries every minute.
     * This task is enabled by default but can be disabled via configuration.
     */
    @Scheduled(fixedDelayString = "${app.webhook.retry.interval:60000}")
    @ConditionalOnProperty(name = "app.webhook.retry.enabled", havingValue = "true", matchIfMissing = true)
    public void processWebhookRetries() {
        try {
            log.debug("Starting webhook retry processing");
            webhookService.processPendingWebhookRetries();
        } catch (Exception e) {
            log.error("Error processing webhook retries", e);
        }
    }

    /**
     * Clean up old webhook logs daily at 2 AM.
     * This task is enabled by default but can be disabled via configuration.
     */
    @Scheduled(cron = "${app.webhook.log-cleanup.cron:0 0 2 * * ?}")
    @ConditionalOnProperty(name = "app.webhook.log-cleanup.enabled", havingValue = "true", matchIfMissing = true)
    public void cleanupOldWebhookLogs() {
        try {
            log.info("Starting webhook log cleanup");
            // Keep logs for 30 days by default
            int daysToKeep = 30;
            Instant cutoffDate = Instant.now().minus(Duration.ofDays(daysToKeep));
            
            int deletedCount = webhookService.cleanupOldWebhookLogs(cutoffDate);
            
            log.info("Cleaned up {} old webhook logs older than {} days", 
                    deletedCount, daysToKeep);
        } catch (Exception e) {
            log.error("Error cleaning up old webhook logs", e);
        }
    }

    /**
     * Monitor webhook queue size and log statistics hourly.
     * This is useful for monitoring and alerting.
     */
    @Scheduled(cron = "0 0 * * * ?") // Every hour
    @ConditionalOnProperty(name = "app.monitoring.enabled", havingValue = "true", matchIfMissing = true)
    public void logWebhookQueueStats() {
        try {
            // This is a placeholder for actual monitoring logic
            // In a real application, you would query your database for queue statistics
            // and log them or send them to a monitoring system
            log.debug("Webhook queue statistics: [placeholder]");
        } catch (Exception e) {
            log.error("Error logging webhook queue stats", e);
        }
    }
}
