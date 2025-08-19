package com.api.efa.domain;

import com.api.efa.util.Industry;
import com.api.efa.util.VerificationStatus;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a company that offers investment instruments.
 * A company can have multiple users with different roles and multiple investment instruments.
 */
@Entity
@Table(name = "companies")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Company extends BaseEntity<UUID> {
    
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
    
    /**
     * The company's legal name.
     */
    @Column(nullable = false, unique = true)
    private String legalName;

    @Column(nullable = true)
    private String companyWebsiteUrl;

    @Column(nullable = true)
    private String companyLogoUrl;
    
    /**
     * The company's registration number (e.g., tax ID, business registration number).
     */
    @Column(unique = true)
    private String registrationNumber;
    
    /**
     * The company's industry.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Industry industry;
    
    /**
     * The company's verification status.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VerificationStatus verificationStatus;
    
    /**
     * The company's contact email address.
     */
//    @Column(nullable = false)
//    private String contactEmail;
    
    /**
     * The company's webhook URL.
     */
    private String webhookUrl;

    @OneToMany(mappedBy = "companyEmail", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "companyEmailDetails")
    private Set<EmailDetail> emailDetails = new HashSet<>();

    @OneToMany(mappedBy = "companyPhoneNumber", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "companyPhoneNumberDetails")
    private Set<PhoneNumber> phoneNumbers = new HashSet<>();

    /**
     * The investment instruments offered by this company.
     */
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<ApplicationInvestment> instruments = new HashSet<>();
    
    /**
     * The users who have access to this company and their roles.
     */
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<CompanyUser> companyUsers = new HashSet<>();
    
//    /**
//     * The admins of this company.
//     */
//    @OneToMany(mappedBy = "company")
//    @Builder.Default
//    private Set<CompanyAdmin> admins = new HashSet<>();
    
    /**
     * The investment requests for this company.
     */
    @OneToMany(mappedBy = "company")
    @Builder.Default
    private Set<InvestmentRequest> investmentRequests = new HashSet<>();
    
    /**
     * The webhook configurations for this company.
     */
    @OneToMany(mappedBy = "company", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    private Set<WebhookConfig> webhookConfigs = new HashSet<>();
    
    /**
     * Adds an investment instrument to this company.
     * 
     * @param instrument the instrument to add
     */
    public void addInstrument(ApplicationInvestment instrument) {
        instruments.add(instrument);
        instrument.setCompany(this);
    }
    
    /**
     * Removes an investment instrument from this company.
     * 
     * @param instrument the instrument to remove
     */
    public void removeInstrument(ApplicationInvestment instrument) {
        instruments.remove(instrument);
        instrument.setCompany(null);
    }
    
//    /**
//     * Adds a user to this company with the specified role.
//     *
//     * @param user the user to add
//     * @param role the user's role within the company
//     * @return the created CompanyUser association
//     */
//    public CompanyUser addUser(User user, CompanyRole role) {
//        CompanyUser companyUser = CompanyUser.builder()
//                .company(this)
//                .user(user)
//                .role(role)
//                .build();
//        companyUsers.add(companyUser);
////        user.getCompanyUsers().add(companyUser);
//        return companyUser;
//    }
    
    /**
     * Removes a user from this company.
     * 
     * @param user the user to remove
     */
//    public void removeUser(User user) {
//        companyUsers.removeIf(cu -> cu.getUser().equals(user));
//        user.getCompanyUsers().removeIf(cu -> cu.getCompany().equals(this));
//    }
}

