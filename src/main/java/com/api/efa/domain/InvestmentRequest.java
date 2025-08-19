package com.api.efa.domain;

import com.api.efa.util.InvestmentStatus;
import jakarta.persistence.*;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import lombok.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

/**
 * Represents a request from a KYC-verified user to invest in a specific instrument.
 * This entity tracks the investment application process from submission to completion.
 */
@Entity
@Table(name = "investment_requests")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class InvestmentRequest extends BaseEntity<UUID> {
    
    /**
     * The KYC-verified user making the investment request.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "kyc_user_id", nullable = false)
    @NotNull
    private KycUser kycUser;
    
    /**
     * The investment instrument the user is applying for.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "instrument_id", nullable = false)
    @NotNull
    private ApplicationInvestment instrument;
    
    /**
     * The company offering the investment instrument.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false, insertable = false, updatable = false)
    private Company company;
    
    /**
     * The amount the user wishes to invest.
     */
    @DecimalMin(value = "0.00", inclusive = false, message = "Investment amount must be greater than 0")
    @Column(nullable = false, precision = 19, scale = 4)
    private BigDecimal amount;
    
    /**
     * The current status of the investment request.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    @Builder.Default
    private InvestmentStatus status = InvestmentStatus.PENDING;
    
    /**
     * The reason for rejection, if the request was rejected.
     */
    @Column(columnDefinition = "TEXT")
    private String rejectionReason;
    
    /**
     * Additional notes about the investment request.
     */
    @Column(columnDefinition = "TEXT")
    private String reviewNotes;
    
    @Column(name = "submitted_at", updatable = false, nullable = false)
    private Instant submittedAt;
    
    @Column(name = "processed_at")
    private Instant processedAt;

    @Column(name = "completed_at")
    private Instant completedAt;
}
