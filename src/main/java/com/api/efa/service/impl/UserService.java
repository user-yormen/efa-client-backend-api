package com.api.efa.service.impl;

import com.api.efa.domain.Company;
import com.api.efa.domain.CompanyUser;
import com.api.efa.domain.User;
//import com.api.efa.repository.UserRepository;
import com.api.efa.dto.user.UserKycRequest;
import com.api.efa.repository.UserRepository;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.service.common.BaseService;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.Optional;
import java.util.UUID;

/**
 * Service class for user-related operations.
 * 
 * Note: User authentication is handled by Keycloak. This service focuses on
 * KYC and user profile operations within our system.
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class UserService extends BaseService<User, UUID, UserKycRequest> {

    private final UserRepository userRepository;
    @Override
    protected BaseRepository<User, UUID> getRepository() {
        return userRepository;
    }

    /**
     * Check if a user with the given Keycloak ID exists in our system.
     *
     * @param keycloakUserId the Keycloak user ID to check
     * @return true if the user exists, false otherwise
     */
    public boolean existsByKeycloakUserId(String keycloakUserId) {
        return userRepository.existsByKeycloakUserId(keycloakUserId);
    }

    /**
     * Find all users associated with a specific company.
     *
     * @param company the Keycloak user ID
     * @return an Page containing all the users as content and page reference
     */
//    public Page<User> findAllUserByCompanyId(Company company, Pageable pageable) {
//        return userRepository.findAllByCompany(company, pageable);
//    }

    public Optional<User> getUserByKeycloakUserId(String keycloakUserId) {
        return userRepository.findByKeycloakUserId(keycloakUserId);
    }

    /**
     * Check if a user has completed KYC verification.
     *
     * @param keycloakUserId the Keycloak user ID
     * @return true if the user has completed KYC, false otherwise
     */
//    public boolean isKycVerified(String keycloakUserId) {
//        return userRepository.isKycVerified(keycloakUserId);
//    }

    /**
     * Submit KYC information for a user.
     *
     * @param keycloakUserId the Keycloak user ID
     * @param kycRequest the KYC information
     * @return a response containing the KYC submission status
     */
//    public UserKycResponse submitKyc(String keycloakUserId, UserKycRequest kycRequest) {
//        // In a real implementation, we would:
//        // 1. Validate the KYC data
//        // 2. Store the documents securely
//        // 3. Create a KYC verification record
//        // 4. Trigger any necessary workflows
//
//        // For now, we'll just return a success response
//        return UserKycResponse.builder()
//                .success(true)
//                .message("KYC submitted successfully")
//                .kycStatus(KycStatus.PENDING_VERIFICATION.name())
//                .timestamp(Instant.now())
//                .build();
//    }

    /**
     * Update a user's KYC status.
     *
     * @param keycloakUserId the Keycloak user ID
     * @param status the new KYC status
     * @param notes any notes about the status change
     * @return the updated KYC DTO
     */
//    public UserKycDto updateKycStatus(String keycloakUserId, KycStatus status, String notes) {
//        // Find the user
//        User user = userRepository.findByKeycloakUserId(keycloakUserId)
//                .orElseThrow(() -> new RuntimeException("User not found with ID: " + keycloakUserId));
//
//        // Update status
//        user.setKycStatus(status);
//
//        // Save and return the updated user
//        return UserKycDto.fromUser(userRepository.save(user));
//    }

    /**
     * Get KYC information for a user.
     *
     * @param keycloakUserId the Keycloak user ID
     * @return a DTO containing the user's KYC information
     */
//    public UserKycDto getKycInfo(String keycloakUserId) {
//        // Find the user
//        User user = userRepository.findByKeycloakUserId(keycloakUserId)
//                .orElseThrow(() -> new RuntimeException("User not found with ID: " + keycloakUserId));
//
//        // Convert to response DTO
//        return UserKycDto.fromUser(user);
//    }

    /**
     * Get a user's risk profile as an enum value.
     *
     * @param keycloakUserId the Keycloak user ID
     * @return an Optional containing the RiskProfile if found
     */
//    public Optional<RiskProfile> getUserRiskProfile(String keycloakUserId) {
//        return userRepository.findRiskProfileByKeycloakUserId(keycloakUserId)
//                .map(RiskProfile::valueOf);
//    }

    public User convertToEntity(UserKycRequest dto){
        return null;
    }

    public UserKycRequest convertToDto(User entity){
        return null;
    }

}