//package com.api.efa.controller;
//
//import com.api.efa.domain.ApplicationInvestment;
//import com.api.efa.domain.Company;
//import com.api.efa.domain.User;
//import com.api.efa.dto.BaseResponse;
//import com.api.efa.dto.instrument.InstrumentResponse;
//import com.api.efa.dto.user.UserKycDto;
//import com.api.efa.dto.user.UserKycRequest;
//import com.api.efa.exception.NotFoundException;
//import com.api.efa.mapper.UserMapper;
//import com.api.efa.service.common.BaseService;
//import com.api.efa.service.impl.CompanyService;
//import com.api.efa.service.impl.UserService;
//import lombok.RequiredArgsConstructor;
//import lombok.extern.slf4j.Slf4j;
//import org.springframework.beans.factory.annotation.Autowired;
//import org.springframework.data.domain.Page;
//import org.springframework.data.domain.Pageable;
//import org.springframework.data.web.PageableDefault;
//import org.springframework.http.ResponseEntity;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.UUID;
//
///**
// * REST controller for managing users.
// */
//@RestController
//@RequestMapping("/api/v1/users")
//@Slf4j
//@RequiredArgsConstructor
//public class UserController extends BaseController<User, UUID, UserKycRequest> {
//
//    private final UserService userService;
//
//    @Autowired
//    private CompanyService companyService;
//
//    @Override
//    protected BaseService<User, UUID, UserKycRequest> getService() {
//        return userService;
//    }
//
//    @Override
//    public ResponseEntity<BaseResponse<Page<UserKycDto>>> list(Pageable pageable) {
//        log.debug("REST request to get all users");
//        return success("Users retrieved successfully", null);
//    }
//
//    @GetMapping("/company/{companyId}")
//    public ResponseEntity<BaseResponse<Page<UserKycDto>>> getAll(@PathVariable UUID companyId, @PageableDefault Pageable pageable) {
//        log.debug("REST request to get all users from a company");
//        Company company = companyService.findById(companyId);
//        if (company == null) {
//            throw new NotFoundException("Company not found with ID: " + companyId);
//        }
//        return success("Users retrieved successfully",
//                userService.findAllUserByCompanyId(company, pageable).map(user -> userMapper.toDto(user)
//                )
//        );
//    }
//
//    /**
//     * Get a user by ID.
//     *
//     * @param userId the ID of the user to retrieve
//     * @return the user details
//     */
//    @GetMapping("/{userId}")
//    public ResponseEntity<BaseResponse<User>> getUserById(@PathVariable UUID userId) {
//        log.debug("REST request to get user by ID: {}", userId);
//        User user = userService.findById(userId);
//        return success("User retrieved successfully", user);
//    }
//
//    @GetMapping("/me")
//    public ResponseEntity<BaseResponse<User>> me() {
//        log.debug("REST request to get user by ID: {}", userService.getAuthenticationPrincipal().getName());
//        return userService.getUserByKeycloakUserId(userService.getAuthenticationPrincipal().getName())
//                .map(user -> success("User retrieved successfully", user))
//                .orElseThrow(() -> new NotFoundException("User not found with ID: " + userService.getAuthenticationPrincipal().getName()));
//    }
////
////    /**
////     * Get a user by email.
////     *
////     * @param email the email of the user to retrieve
////     * @return the user details
////     */
////    @GetMapping("/email/{email}")
////    public ResponseEntity<BaseResponse<User>> getUserByEmail(@PathVariable String email) {
////        log.debug("REST request to get user by email: {}", email);
////        return userService.findByUsername(email)
////                .map(user -> success("User retrieved successfully", user))
////                .orElseThrow(() -> new NotFoundException("User not found with email: " + email));
////    }
////
////    /**
////     * Create a new user.
////     *
////     * @param userKycRequest the user details to create
////     * @return the created user
////     */
////    @PostMapping
////    @ResponseStatus(HttpStatus.CREATED)
////    public ResponseEntity<BaseResponse<UserKycResponse>> createUser(@Valid @RequestBody UserKycRequest userKycRequest) {
////        log.debug("REST request to create user with email: {}", userKycRequest.getEmail());
////        UserKycResponse user = userService.submitKyc(UUID.randomUUID(), userKycRequest);
////        return created("User created successfully", user);
////    }
////
////    /**
////     * Update an existing user.
////     *
////     * @param userId the ID of the user to update
////     * @param userKycRequest the updated user details
////     * @return the updated user
////     */
////    @PutMapping("/{userId}")
////    public ResponseEntity<BaseResponse<UserKycResponse>> updateUser(
////            @PathVariable UUID userId,
////            @Valid @RequestBody UserKycRequest userKycRequest) {
////        log.debug("REST request to update user with ID: {}", userId);
//////        User updatedUser = userService.submitKyc(userId, userKycRequest);
////        UserKycResponse updatedUser = userService.submitKyc(userId, userKycRequest);
////        return success("User updated successfully", updatedUser);
////    }
////
////    /**
////     * Delete a user.
////     *
////     * @param userId the ID of the user to delete
////     * @return a success response
////     */
////    @DeleteMapping("/{userId}")
////    public ResponseEntity<BaseResponse<Void>> deleteUser(@PathVariable UUID userId) {
////        log.debug("REST request to delete user with ID: {}", userId);
////        userService.deleteUser(userId);
////        return success("User deleted successfully");
////    }
////
////    /**
////     * Submit KYC information for a user.
////     *
////     * @param userId the ID of the user submitting KYC
////     * @param kycRequest the KYC information
////     * @return the updated user with KYC status
////     */
////    @PostMapping("/{userId}/kyc")
////    public ResponseEntity<BaseResponse<UserKycResponse>> submitKyc(
////            @PathVariable UUID userId,
////            @Valid @RequestBody UserKycRequest kycRequest) {
////        log.debug("REST request to submit KYC for user ID: {}", userId);
////        UserKycResponse response = userService.submitKyc(userId, kycRequest);
////        return success("KYC submitted successfully", response);
////    }
////
////    /**
////     * Update a user's KYC status.
////     *
////     * @param userId the ID of the user to update
////     * @param status the new KYC status
////     * @param notes optional notes about the status change
////     * @return the updated user
////     */
////    @PutMapping("/{userId}/kyc/status")
////    public ResponseEntity<BaseResponse<UserKycDto>> updateKycStatus(
////            @PathVariable UUID userId,
////            @RequestParam KycStatus status,
////            @RequestParam(required = false) String notes) {
////        log.debug("REST request to update KYC status for user ID: {} to {}", userId, status);
////        UserKycDto user = userService.updateKycStatus(userId.toString(), status, notes);
////        return success("KYC status updated successfully", user);
////    }
////
////    /**
////     * Get a user's KYC information.
////     *
////     * @param userId the ID of the user
////     * @return the user's KYC information
////     */
////    @GetMapping("/{userId}/kyc")
////    public ResponseEntity<BaseResponse<UserKycResponse>> getKycInfo(@PathVariable UUID userId) {
////        log.debug("REST request to get KYC info for user ID: {}", userId);
////        UserKycDto kycInfo = userService.getKycInfo(userId.toString());
////        return success("KYC information retrieved successfully", kycInfo);
////    }
////
////    /**
////     * Get all users with pagination.
////     *
////     * @param pageable pagination information
////     * @return a page of users
////     */
////    @GetMapping
////    public ResponseEntity<BaseResponse<Page<User>>> getAllUsers(
////            @PageableDefault(size = 20) Pageable pageable) {
////        log.debug("REST request to get all users");
////        // Note: In a real application, you might want to return a DTO instead of the entity
////        // and add filtering/sorting capabilities
////        Page<User> users = userService.findAll(pageable);
////        return success( "Users retrieved successfully", users);
////    }
//}
