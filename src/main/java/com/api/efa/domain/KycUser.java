package com.api.efa.domain;

import com.api.efa.util.KycStatus;
import com.api.efa.util.RiskProfile;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Where;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a KYC-verified user who can apply for investment instruments.
 * Authentication is handled by Keycloak; this entity stores application-specific user data.
 */
@Entity
@Table(name = "kyc_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Where(clause = "deleted = false")
public class KycUser extends BaseEntity<UUID> {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    
    /**
     * The Keycloak user ID that this KYC user is associated with.
     * This is the ID returned by Keycloak after user authentication.
     */
    @Column(name = "keycloak_user_id", nullable = false, unique = true, updatable = false)
    private String keycloakUserId;

    /**
     * The user's FINPAS ID.
     */
    @Column(name = "finpas_id", nullable = false)
    private String finpasId;
    
    /**
     * The user's email address.
     * This should match the email in Keycloak.
     */
    @Column(nullable = false, unique = true)
    private String email;
    
    /**
     * The user's full name.
     */
    @Column(name = "full_name", nullable = false)
    private String fullName;
    
    /**
     * The user's phone number.
     */
    @Column(name = "phone_number")
    private String phoneNumber;
    
    /**
     * The user's current KYC status.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "kyc_status", nullable = false)
    private KycStatus kycStatus = KycStatus.NOT_SUBMITTED;
    
    /**
     * The user's risk profile, determined during KYC.
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "risk_profile")
    private RiskProfile riskProfile;
    
    /**
     * The investment requests made by this user.
     */
    @OneToMany(mappedBy = "kycUser", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<InvestmentRequest> investmentRequests = new HashSet<>();
    
    /**
     * Adds an investment request to this user.
     * 
     * @param request the investment request to add
     */
    public void addInvestmentRequest(InvestmentRequest request) {
        investmentRequests.add(request);
        request.setKycUser(this);
    }
    
    /**
     * Removes an investment request from this user.
     * 
     * @param request the investment request to remove
     */
    public void removeInvestmentRequest(InvestmentRequest request) {
        investmentRequests.remove(request);
        request.setKycUser(null);
    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof KycUser)) return false;
        KycUser kycUser = (KycUser) o;
        return keycloakUserId != null && keycloakUserId.equals(kycUser.keycloakUserId);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}
