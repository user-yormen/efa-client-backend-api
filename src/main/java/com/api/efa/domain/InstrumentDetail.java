package com.api.efa.domain;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;
import java.util.UUID;

/**
 * Embeddable component containing additional details for an ApplicationInvestment.
 * This is not an entity itself but is embedded within the ApplicationInvestment entity.
 */
@Embeddable
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class InstrumentDetail{ //} extends BaseEntity<UUID> {

    @Column(columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "terms_and_conditions_url")
    private String termsAndConditionsUrl;
    
    @Column(name = "regulatory_approval_id")
    private String regulatoryApprovalId;
    
    // Additional metadata fields
    private String riskDisclosure;

    private String prospectusUrl;
    
    @Column(name = "is_secured")
    private boolean secured;
    
    @Column(name = "early_withdrawal_penalty")
    private String earlyWithdrawalPenalty;
    
    @Column(name = "maturity_period_days")
    private Integer maturityPeriodDays;
}