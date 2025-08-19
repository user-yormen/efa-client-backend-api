package com.api.efa.domain;

import com.api.efa.util.CompanyRole;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

/**
 * Represents a user's role within a company.
 * This is a junction table between Company and User with an additional role field.
 */
@Entity
@Table(name = "company_users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CompanyUser extends BaseEntity<String> {
    /**
     * The company this user belongs to.
     */
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "company_id", nullable = false)
    private Company company;
    
//    /**
//     * The user who has access to the company.
//     */
//    @ManyToOne(fetch = FetchType.LAZY)
//    @JoinColumn(name = "user_id", nullable = false)
//    private User user;


    /**
     * The Keycloak user ID that this user is associated with.
     * This is the ID returned by Keycloak after user authentication.
     */
    @Column(name = "keycloak_user_id", nullable = false, unique = true, updatable = false)
    private String keycloakUserId;

    /**
     * The user's email address.
     * This should match the email in Keycloak.
     */
    @Column(nullable = false, unique = true)
    @OneToMany(mappedBy = "companyUserEmails", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "companyUserEmailDetails")
    private Set<EmailDetail> companyUserEmails = new HashSet<>();

    /**
     * The user's phone number.
     */
    @Column(name = "phone_number",nullable = false, unique = true)
    @OneToMany(mappedBy = "companyUserPhoneNumber", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference(value = "companyUserPhoneNumberDetails")
    private Set<PhoneNumber> phoneNumber = new HashSet<>();

    /**
     * The user's full name.
     */
    @Column(name = "full_name", nullable = true)
    private String otherNames;

    /**
     * The user's first name.
     */
    @Column(name = "first_name", nullable = false)
    private String firstName;

    /**
     * The user's last name.
     */
    @Column(name = "last_name", nullable = false)
    private String lastName;

    /**
     * The user's role within the company.
     */
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CompanyRole role;

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof CompanyUser)) return false;
        CompanyUser that = (CompanyUser) o;
        return company != null && company.getId().equals(that.company.getId()) &&
               firstName.equals(that.firstName) && lastName.equals(that.lastName) && role != null && getId().equals(that.getId());
    }
    
    @Override
    public int hashCode() {
        return Objects.hash(company != null ? company.getId() : null, 
                          firstName, lastName, role != null ? getId() : null);
    }
}
