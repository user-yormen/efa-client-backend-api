package com.api.efa.domain;

import com.api.efa.util.InstrumentType;
import com.api.efa.util.RiskCategory;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents an investment instrument offered by a company.
 * This could be a bond, stock, mutual fund, or other investment product.
 */
@Entity
@Table(name = "application_investment")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ApplicationInvestment extends BaseEntity<UUID> {
    /**
     * The name of the application that provides this instrument.
     */
    @Column(nullable = false)
    private String appName;

    /**
     * The logo URL of the application that provides this instrument.
     */
    @Column(nullable = false)
    private String logoUrl;
    
    /**
     * The type of investment instrument the application provides.
     */
    @ElementCollection(fetch = FetchType.EAGER)
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
//    @Builder.Default
    private Set<InstrumentType> types = new HashSet<>();
    /**
     * The risk level of the instrument, from 1 (lowest) to 5 (highest).
     */
    @Min(1) @Max(5)
    @Column(nullable = false)
    private int riskLevel;

    /**
     * The risk category of the instrument.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RiskCategory riskCategory;
    
    /**
     * The minimum amount required to invest in this instrument.
     */
    @DecimalMin(value = "0.00", message = "Minimum investment amount must be 0 or greater")
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal minInvestmentAmount;
    
    /**
     * The expected annual return rate as a percentage (APR).
     */
    @DecimalMin(value = "0.00", message = "Expected return rate must be 0 or greater")
    @Column(precision = 5, scale = 2)
    private BigDecimal expectedReturnRate;
    
    /**
     * Additional details about the instrument.
     */
    @Embedded
    private InstrumentDetail details;
    
    /**
     * Whether this instrument is currently available for investment.
     */
    @Column(nullable = false)
    @Builder.Default
    private boolean isActive = true;
    
    /**
     * The company that offers this investment instrument.
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "company_id", nullable = false)
    @NotNull
    private Company company;
    
    /**
     * The investment requests made for this instrument.
     */
    @OneToMany(mappedBy = "instrument", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<InvestmentRequest> investmentRequests = new HashSet<>();

    @JoinColumn(name = "app_webhook_config_id", nullable = true)
    @OneToOne(cascade = CascadeType.ALL)
    private WebhookConfig appWebhookConfig;

    private boolean active = true;

    /**
     * Adds an investment request to this instrument.
     *
     * @param request the investment request to add
     */
    public void addInvestmentRequest(InvestmentRequest request) {
        investmentRequests.add(request);
        request.setInstrument(this);
    }

    /**
     * Removes an investment request from this instrument.
     * 
     * @param request the investment request to remove
     */
    public void removeInvestmentRequest(InvestmentRequest request) {
        investmentRequests.remove(request);
        request.setInstrument(null);
    }

//    @CreationTimestamp
//    @Column(updatable = false, nullable = false)
//    private Instant createdAt;
//
//    @UpdateTimestamp
//    private Instant updatedAt;
    

}