package com.api.efa.repository;

import com.api.efa.domain.Company;
import com.api.efa.domain.User;
import com.api.efa.repository.common.BaseRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

/**
 * Repository for user-related queries.
 *
 * Note: User authentication and management is handled by Keycloak.
 * This repository is used for querying user references in our system.
 */
@Repository
public interface UserRepository extends BaseRepository<User, UUID> {

//    existsByKeycloakUserId
    boolean existsByKeycloakUserId(String keycloakUserId);

    Optional<User> findByKeycloakUserId(String keycloakUserId);

//    Page<User> findAllByCompany(Company company, Pageable pageable);
    /**
     * Check if a user with the given Keycloak ID exists in our system.
     *
     * @param keycloakUserId the Keycloak user ID to check
     * @return true if the user exists, false otherwise
     */
//    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM InvestmentRequest u WHERE u.user.userId = :keycloakUserId")
//    boolean existsByKeycloakUserId(@Param("keycloakUserId") String keycloakUserId);

    /**
     * Find a user's KYC status by their Keycloak ID.
     *
     * @param keycloakUserId the Keycloak user ID
     * @return an Optional containing the KYC status if found
     */
//    @Query("SELECT u.kycStatus FROM InvestmentRequest u WHERE u.user.userId = :keycloakUserId ORDER BY u.createdAt DESC")
//    Optional<String> findKycStatusByKeycloakUserId(@Param("keycloakUserId") String keycloakUserId);

    /**
     * Find a user's risk profile by their Keycloak ID.
     *
     * @param keycloakUserId the Keycloak user ID
     * @return an Optional containing the risk profile if found
     */
//    @Query("SELECT u.riskProfile FROM InvestmentRequest u WHERE u.user.userId = :keycloakUserId ORDER BY u.createdAt DESC")
//    Optional<String> findRiskProfileByKeycloakUserId(@Param("keycloakUserId") String keycloakUserId);

    /**
     * Check if a user has completed KYC verification.
     *
     * @param keycloakUserId the Keycloak user ID
     * @return true if the user has completed KYC, false otherwise
     */
//    @Query("SELECT CASE WHEN COUNT(u) > 0 THEN true ELSE false END FROM InvestmentRequest u WHERE u.user.userId = :keycloakUserId AND u.kycStatus = 'APPROVED'")
//    boolean isKycVerified(@Param("keycloakUserId") String keycloakUserId);
}
