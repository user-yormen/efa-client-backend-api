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
import java.util.UUID;

@Entity
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class PhoneNumber {

    @Id
    @GeneratedValue(generator = "UUID")
    @GenericGenerator(name = "UUID", strategy = "org.hibernate.id.UUIDGenerator")
    @Column(name = "id", updatable = false, nullable = false)
    UUID id;

    @Column(name = "phone_number", nullable = false)
    String phoneNumber;

    @Column(name = "zip_code", nullable = false)
    String zipCode;

    @Column(name = "is_default_phone_number", nullable = false, columnDefinition = "boolean default false")
    boolean isDefaultPhoneNumber = false;

    @Column(name = "pnone_contact_type", nullable = false)
    @Enumerated(EnumType.STRING)
    ContactType phoneContactType = ContactType.PRIMARY;

    @Column(name = "phone_number_approval_state", nullable = true)
    private VerificationStatus phoneNumberVerificationStatus;

    @Column(name = "phone_number_approval_state_remarks", nullable = true)
    private String phoneNumberVerificationStatusRemarks;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_user_phone_number_id", nullable = true)
    @JsonBackReference(value = "companyUserPhoneNumberDetails")
    private CompanyUser companyUserPhoneNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_phone_number_id", nullable = true)
    @JsonBackReference(value = "companyPhoneNumberDetails")
    private Company companyPhoneNumber;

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