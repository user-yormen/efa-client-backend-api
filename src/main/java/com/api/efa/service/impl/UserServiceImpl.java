//package com.api.efa.service;
//
//import com.api.efa.domain.User;
//import com.api.efa.dto.user.UserKycDto;
//import com.api.efa.dto.user.UserKycRequest;
//import com.api.efa.dto.user.UserKycResponse;
//import com.api.efa.exception.NotFoundException;
//import com.api.efa.exception.ValidationException;
//import com.api.efa.mapper.UserMapper;
//import com.api.efa.repository.UserRepository;
//import com.api.efa.util.KycStatus;
//import com.api.efa.util.RiskProfile;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.stereotype.Service;
//import org.springframework.transaction.annotation.Transactional;
//
//import java.time.Instant;
//import java.util.Optional;
//import java.util.UUID;
//
///**
// * Implementation of the UserService interface.
// *
// * This service handles user-related operations, focusing on KYC and user profile
// * management. User authentication is delegated to Keycloak.
// */
//@Service
//@RequiredArgsConstructor
//@Slf4j
//public class UserServiceImpl implements UserService {
//
//    private final UserRepository userRepository;
//    private final UserMapper userMapper;
//
//    @Override
//    public boolean existsByKeycloakUserId(String keycloakUserId) {
//        log.debug("Checking if user exists with Keycloak ID: {}", keycloakUserId);
//        return userRepository.existsByKeycloakUserId(keycloakUserId);
//    }
//
//    @Override
//    public Optional<String> getKycStatus(String keycloakUserId) {
//        log.debug("Getting KYC status for user: {}", keycloakUserId);
//        return userRepository.findKycStatusByKeycloakUserId(keycloakUserId);
//    }
//
//    @Override
//    public Optional<String> getRiskProfile(String keycloakUserId) {
//        log.debug("Getting risk profile for user: {}", keycloakUserId);
//        return userRepository.findRiskProfileByKeycloakUserId(keycloakUserId);
//    }
//
//    @Override
//    public boolean isKycVerified(String keycloakUserId) {
//        log.debug("Checking if user is KYC verified: {}", keycloakUserId);
//        return userRepository.isKycVerified(keycloakUserId);
//    }
//
//    @Override
//    @Transactional
//    public UserKycResponse submitKyc(String keycloakUserId, UserKycRequest kycRequest) {
//        log.info("Submitting KYC for user: {}", keycloakUserId);
//
//        // In a real implementation, we would:
//        // 1. Validate the KYC data
//        // 2. Store the documents securely
//        // 3. Create a KYC verification record
//        // 4. Trigger any necessary workflows
//
//        // For now, we'll just return a success response
////        return UserKycResponse.builder()
////                .success(true)
////                .message("KYC submitted successfully")
////                .kycStatus(KycStatus.PENDING_VERIFICATION.name())
////                .timestamp(Instant.now())
////                .build();
////            existingUser.setUsername(userUpdates.getUsername());
////        }
//
//        if (userUpdates.getPhoneNumber() != null) {
//            existingUser.setPhoneNumber(userUpdates.getPhoneNumber());
//        }
//
//        if (userUpdates.getAddress() != null) {
//            existingUser.setAddress(userUpdates.getAddress());
//        }
//
//        if (userUpdates.getDateOfBirth() != null) {
//            existingUser.setDateOfBirth(userUpdates.getDateOfBirth());
//        }
//
//        if (userUpdates.getNationalId() != null) {
//            existingUser.setNationalId(userUpdates.getNationalId());
//        }
//
//        if (userUpdates.getIdDocumentUrl() != null) {
//            existingUser.setIdDocumentUrl(userUpdates.getIdDocumentUrl());
//        }
//
//        if (userUpdates.getProofOfAddressUrl() != null) {
//            existingUser.setProofOfAddressUrl(userUpdates.getProofOfAddressUrl());
//        }
//
//        if (userUpdates.getRiskProfile() != null) {
//            existingUser.setRiskProfile(userUpdates.getRiskProfile());
//        }
//
//        // Save and return the updated user
//        return userRepository.save(existingUser);
//    }
//
////    @Override
//    @Transactional
//    public void deleteUser(UUID userId) {
//        log.info("Deleting user with ID: {}", userId);
//
//        // Instead of deleting, we'll mark as deleted (soft delete)
//        User user = userRepository.findByUserId(userId)
//                .orElseThrow(() -> new NotFoundException("User not found with ID: " + userId));
//
//        user.setDeleted(true);
//
//        userRepository.save(user);
//    }
//
//    @Override
//    @Transactional
//    public UserKycResponse submitKyc(UUID userId, UserKycRequest kycRequest) {
//        log.info("Submitting KYC for user ID: {}", userId);
//
//        // Check if user exists
//        User user = userRepository.findByUserId(userId)
//                .orElseThrow(() -> new NotFoundException("User not found with ID: " + userId));
//
//        // Map KYC data to user
//        userMapper.updateUserFromRequest(kycRequest, user);
//
//        // Set KYC status to PENDING if not already set
//        if (user.getKycStatus() == null) {
//            user.setKycStatus(KycStatus.PENDING);
//        }
//
//        // Save the updated user
//        User savedUser = userRepository.save(user);
//
//        // Return the response
//        return userMapper.toUserKycResponse(savedUser);
//    }
//
//    @Override
//    @Transactional
//    public User updateKycStatus(UUID userId, KycStatus status, String notes) {
//        log.info("Updating KYC status for user ID: {} to {}", userId, status);
//
//        // Find the user
//        User user = userRepository.findByUserId(userId)
//                .orElseThrow(() -> new NotFoundException("User not found with ID: " + userId));
//
//        // Update status
//        user.setKycStatus(status);
//
//        // Save and return the updated user
//        return userRepository.save(user);
//    }
//
//    @Override
//    public UserKycResponse getKycInfo(UUID userId) {
//        log.debug("Fetching KYC info for user ID: {}", userId);
//
//        // Find the user
//        User user = userRepository.findByUserId(userId)
//                .orElseThrow(() -> new NotFoundException("User not found with ID: " + userId));
//
//        // Convert to response DTO
//        return userMapper.toUserKycResponse(user);
//    }
//
//    @Override
//    public boolean existsByEmail(String email) {
//        return userRepository.existsByUsername(email);
//    }
//
//    @Override
//    public boolean existsById(UUID userId) {
//        return userRepository.existsByUserId(userId);
//    }
//}
