package com.api.efa.repository;

import com.api.efa.domain.Company;
import com.api.efa.domain.WebhookConfig;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.util.WebhookEventType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

/**
 * Repository interface for WebhookConfig entity.
 */
@Repository
public interface WebhookConfigRepository extends BaseRepository<WebhookConfig, UUID> {

    /**
     * Find all webhook configurations for a specific company.
     *
     * @param company the company
     * @return a list of webhook configurations for the given company
     */
    Optional<WebhookConfig> findByCompany(Company company);

    /**
     * Find active webhook configurations for a specific company.
     *
     * @param company the company
     * @param active  whether the webhook is active
     * @return a list of active/inactive webhook configurations
     */
    List<WebhookConfig> findByCompanyAndActive(Company company, boolean active);

    /**
     * Find webhook configurations by event type.
     *
     * @param eventType the event type to filter by
     * @return a list of webhook configurations subscribed to the given event type
     */
    /**
     * Find webhook configurations by event type.
     *
     * @param eventType the event type to filter by
     * @return a list of webhook configurations subscribed to the given event type
     */
    @Query("SELECT wc FROM WebhookConfig wc WHERE :eventType MEMBER OF wc.events AND wc.active = true")
    List<WebhookConfig> findByEventType(@Param("eventType") WebhookEventType eventType);
    
    /**
     * Find webhook configurations by company ID with pagination.
     *
     * @param companyId the ID of the company
     * @param pageable  pagination information
     * @return a page of webhook configurations for the given company
     */
    @Query("SELECT wc FROM WebhookConfig wc WHERE wc.company.id = :companyId")
    Page<WebhookConfig> findByCompanyId(@Param("companyId") UUID companyId, Pageable pageable);
    
    /**
     * Find active webhook configurations for a specific company and event type.
     *
     * @param companyId  the ID of the company
     * @param eventType  the event type to filter by
     * @return a list of matching webhook configurations
     */
    @Query("SELECT wc FROM WebhookConfig wc WHERE wc.company.id = :companyId AND wc.active = true AND :eventType MEMBER OF wc.events")
    List<WebhookConfig> findByCompanyIdAndActiveTrueAndEventsContaining(
        @Param("companyId") UUID companyId, 
        @Param("eventType") String eventType
    );
    
    /**
     * Check if a webhook configuration with the given URL and company exists.
     *
     * @param url       the webhook URL
     * @param companyId the ID of the company
     * @return true if a webhook configuration with the given URL and company exists, false otherwise
     */
    @Query("SELECT COUNT(wc) > 0 FROM WebhookConfig wc WHERE wc.url = :url AND wc.company.id = :companyId")
    boolean existsByUrlAndCompanyId(@Param("url") String url, @Param("companyId") UUID companyId);
    
    /**
     * Check if a webhook configuration with the given URL and company exists, excluding a specific ID.
     *
     * @param url       the webhook URL
     * @param companyId the ID of the company
     * @param excludeId the ID to exclude from the search
     * @return true if a webhook configuration with the given URL and company exists (excluding the specified ID), false otherwise
     */
    @Query("SELECT COUNT(wc) > 0 FROM WebhookConfig wc WHERE wc.url = :url AND wc.company.id = :companyId AND wc.id != :excludeId")
    boolean existsByUrlAndCompanyIdAndIdNot(
        @Param("url") String url, 
        @Param("companyId") UUID companyId, 
        @Param("excludeId") UUID excludeId
    );

    /**
     * Find a webhook configuration by URL and company.
     *
     * @param url     the webhook URL
     * @param company the company
     * @return an Optional containing the webhook configuration if found
     */
    Optional<WebhookConfig> findByUrlAndCompany(String url, Company company);

    /**
     * Check if a webhook configuration with the given URL exists for a company.
     *
     * @param url     the webhook URL to check
     * @param company the company
     * @return true if a webhook configuration with the given URL exists for the company
     */
    boolean existsByUrlAndCompany(String url, Company company);

    /**
     * Count active webhook configurations for a company.
     *
     * @param company the company
     * @return the count of active webhook configurations
     */
    long countByCompanyAndActive(Company company, boolean active);

    Optional<WebhookConfig> findByApplicableInstrumentId(UUID instrumentId);

}
