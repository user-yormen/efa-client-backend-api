package com.api.efa.domain;

import com.api.efa.util.CompanyRole;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.Where;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

/**
 * Represents a system user who can be associated with companies in various roles.
 * This is a JPA entity that represents a user in our system, not to be confused
 * with the KYC user (KycUser) who applies for investment instruments.
 * 
 * Authentication is handled by Keycloak, and this entity stores application-specific
 * user data and company associations.
 */
@Entity
@Table(name = "users")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Where(clause = "deleted = false")
@Builder
public class User extends BaseEntity<UUID> {
    
//    @Id
//    @GeneratedValue(strategy = GenerationType.UUID)
//    private UUID id;
    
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
    private String email;
    
    /**
     * The user's full name.
     */
    @Column(name = "full_name", nullable = true)
    private String fullName;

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
     * The user's phone number.
     */
    @Column(name = "phone_number")
    private String phoneNumber;
    
//    /**
//     * The companies this user is associated with and their roles.
//     */
//    @OneToMany(mappedBy = "user", cascade = CascadeType.ALL, orphanRemoval = true)
//    @Builder.Default
//    private Set<CompanyUser> companyUsers = new HashSet<>();
    
    /**
     * The investment requests made by this user (if they are also a KYC user).
     */
//    @OneToMany(mappedBy = "user")
//    @Builder.Default
//    private Set<InvestmentRequest> investmentRequests = new HashSet<>();
    
//    /**
//     * Adds this user to a company with the specified role.
//     *
//     * @param company the company to add the user to
//     * @param role the user's role within the company
//     * @return the created CompanyUser association
//     */
//    public CompanyUser addToCompany(Company company, CompanyRole role) {
//        return company.addUser(this, role);
//    }
    
//    /**
//     * Removes this user from a company.
//     *
//     * @param company the company to remove the user from
//     */
//    public void removeFromCompany(Company company) {
//        company.removeUser(this);
//    }
    
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof User)) return false;
        User user = (User) o;
        return keycloakUserId != null && keycloakUserId.equals(user.keycloakUserId);
    }
    
    @Override
    public int hashCode() {
        return getClass().hashCode();
    }
}

