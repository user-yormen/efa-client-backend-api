package com.api.efa.domain;

import com.api.efa.util.ContactType;
import com.api.efa.util.VerificationStatus;
import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.GenericGenerator;

import java.sql.Timestamp;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmailDetail {
    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    String id;

    @Column(name = "email", nullable = false)
    String email;

    @Column(name = "is_default_email", nullable = false, columnDefinition = "boolean default false")
    boolean isDefaultEmail;

    @Column(name = "email_contact_type", nullable = false)
    @Enumerated(EnumType.STRING)
    ContactType emailContactType;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_user_email_id", nullable = true)
    @JsonBackReference(value = "companyUserEmailDetails")
    private CompanyUser companyUserEmails;

//    @ManyToOne
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_email_id", nullable = true)
    @JsonBackReference(value = "companyEmailDetails")
    private Company companyEmail;

    @Column(name = "email_detail_approval_state", nullable = true)
    private VerificationStatus emailDetailVerificationStatus;

    @Column(name = "email_detail_approval_state_remarks", nullable = true)
    private String emailDetailVerificationStatusRemarks;

    @Column(name = "verification_reference", nullable = true)
    private String verificationReference;

    @Column(name = "verification_code", nullable = true)
    private String verificationCode;

    @Column(name = "verified_code_expiry", nullable = true)
    Timestamp verifiedCodeExpiry;

    Timestamp createdAt;

    Timestamp updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = new Timestamp(System.currentTimeMillis());
        updatedAt = new Timestamp(System.currentTimeMillis());
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = new Timestamp(System.currentTimeMillis());
    }
}
