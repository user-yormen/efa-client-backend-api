package com.api.efa.service.impl;

import com.api.efa.domain.ApplicationInvestment;
import com.api.efa.domain.Company;
import com.api.efa.domain.InvestmentRequest;
import com.api.efa.domain.User;
import com.api.efa.dto.investment.InvestmentStatusUpdateDto;
import com.api.efa.dto.user.UserKycDto;
import com.api.efa.repository.CompanyRepository;
import com.api.efa.repository.ApplicationInvestmentRepository;
import com.api.efa.repository.InvestmentRequestRepository;
import com.api.efa.dto.investment.InvestmentRequestDto;
import com.api.efa.util.InvestmentStatus;
import com.api.efa.exception.NotFoundException;
import com.api.efa.exception.ValidationException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

/**
 * Service class for managing investment requests.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class InvestmentRequestService {

    private final InvestmentRequestRepository investmentRequestRepository;
    private final ApplicationInvestmentRepository instrumentRepository;
    private final CompanyRepository companyRepository;
    private final ApplicationInvestmentService instrumentService;
    private final CompanyService companyService;

    /**
     * Create a new investment request.
     *
     * @param companyId the ID of the company
     * @param userId    the ID of the user making the request
     * @param request   the investment request details
     * @return the created investment request
     */
    @Transactional
    public InvestmentRequest createInvestmentRequest(UUID companyId, UUID userId, InvestmentRequestDto request) {
        // Validate company and instrument
        Company company = companyService.findById(companyId);
        ApplicationInvestment instrument = instrumentService.findById(request.getInstrumentId());
        
        // Verify the instrument belongs to the company
        if (!instrument.getCompany().getId().equals(companyId)) {
            throw new ValidationException("The specified instrument does not belong to this company");
        }
        
        // Verify the instrument is active
        if (!instrument.isActive()) {
            throw new ValidationException("The specified instrument is not currently available for investment");
        }
        
        // Verify the investment amount meets the minimum requirement
        if (request.getAmount().compareTo(instrument.getMinInvestmentAmount()) < 0) {
            throw new ValidationException("Investment amount must be at least " + instrument.getMinInvestmentAmount());
        }
        
        // Create the investment request
        InvestmentRequest investmentRequest = new InvestmentRequest();
        investmentRequest.setCompany(company);
        investmentRequest.setInstrument(instrument);
        investmentRequest.setAmount(request.getAmount());
        investmentRequest.setStatus(InvestmentStatus.PENDING);
        
        // Set user KYC information
//        User userKyc = mapUserKycDtoToEntity(request.getUserKyc());
//        investmentRequest.setUser(userKyc);
        
        // Additional validation based on KYC information
//        validateUserKyc(userKyc, instrument);
        
        return investmentRequestRepository.save(investmentRequest);
    }
    
    /**
     * Update the status of an investment request.
     *
     * @param companyId the ID of the company
     * @param requestId the ID of the request to update
     * @param update    the status update details
     * @return the updated investment request
     */
    @Transactional
    public InvestmentRequest updateInvestmentStatus(UUID companyId, UUID requestId, InvestmentStatusUpdateDto update) {
        InvestmentRequest request = findByIdAndCompanyId(requestId, companyId);
        
        // Validate status transition
        if (!isValidStatusTransition(request.getStatus(), update.getStatus())) {
            throw new ValidationException("Invalid status transition from " + request.getStatus() + " to " + update.getStatus());
        }
        
        // Update status and notes
        request.setStatus(update.getStatus());
        request.setReviewNotes(update.getReviewNotes());
        
        // Set completion date if the request is completed
        if (update.getStatus() == InvestmentStatus.COMPLETED ||
            update.getStatus() == InvestmentStatus.REJECTED) {
            request.setCompletedAt(Instant.now());
        }
        
        return investmentRequestRepository.save(request);
    }
    
    /**
     * Find an investment request by ID and company ID.
     *
     * @param id        the ID of the request
     * @param companyId the ID of the company
     * @return the found investment request
     * @throws NotFoundException if the request is not found or doesn't belong to the company
     */
    public InvestmentRequest findByIdAndCompanyId(UUID id, UUID companyId) {
        return investmentRequestRepository.findByIdAndCompanyId(id, companyId)
                .orElseThrow(() -> new NotFoundException("Investment request not found with ID: " + id));
    }
    
    /**
     * Find all investment requests for a specific company with pagination.
     *
     * @param companyId the ID of the company
     * @param status    the status to filter by (optional)
     * @param pageable  pagination information
     * @return a page of investment requests
     */
    public Page<InvestmentRequest> findByCompanyId(UUID companyId, InvestmentStatus status, Pageable pageable) {
        if (status != null) {
            return investmentRequestRepository.findByCompanyIdAndStatus(companyId, status, pageable);
        }
        return investmentRequestRepository.findByCompanyId(companyId, pageable);
    }

//    /**
//     * Find all investment requests for a specific user with pagination.
//     *
//     * @param userId   the ID of the user
//     * @param status   the status to filter by (optional)
//     * @param pageable pagination information
//     * @return a page of investment requests
//     */
//    public Page<InvestmentRequest> findByUserId(UUID userId, InvestmentStatus status, Pageable pageable) {
//        if (status != null) {
//            return investmentRequestRepository.findByUserIdAndStatus(userId, status, pageable);
//        }
//        return investmentRequestRepository.findByUserId(userId, pageable);
//    }
    
    // Helper methods
    
    private User mapUserKycDtoToEntity(UserKycDto dto) {
        User user = new User();
//        user.setUserId(dto.getUserId());
//        user.setFullName(dto.getFullName());
//        user.setEmail(dto.getEmail());
//        user.setPhoneNumber(dto.getPhoneNumber());
//        user.setDateOfBirth(dto.getDateOfBirth());
//        user.setNationalId(dto.getNationalId());
//        user.setKycStatus(dto.getKycStatus());
//        user.setRiskProfile(dto.getRiskProfile());
//        user.setAddress(dto.getAddress());
//        user.setCity(dto.getCity());
//        user.setCountry(dto.getCountry());
//        user.setPostalCode(dto.getPostalCode());
        return user;
    }
    
    private void validateUserKyc(User user, ApplicationInvestment instrument) {
        // Check if user's KYC is verified
//        if (user.getKycStatus() != KycStatus.VERIFIED) {
//            throw new ValidationException("User KYC must be verified to make an investment");
//        }
//
//        // Check if user meets the minimum age requirement (18 years)
//        if (user.getDateOfBirth() != null) {
//            int age = Period.between(user.getDateOfBirth(), LocalDate.now()).getYears();
//            if (age < 18) {
//                throw new ValidationException("User must be at least 18 years old to invest");
//            }
//        }
//
//        // Check if user's risk profile is compatible with the instrument's risk level
//        if (user.getRiskProfile() != null){
////        if (user.getRiskProfile() != null &&
////            user.getRiskProfile().getRiskLevel() < instrument.getRiskLevel().getRiskLevel()) {
//            throw new ValidationException("User's risk profile is not compatible with the selected instrument");
//        }
    }
    
    private boolean isValidStatusTransition(InvestmentStatus currentStatus, 
                                          InvestmentStatus newStatus) {
        // Define valid status transitions
        switch (currentStatus) {
            case PENDING:
                return newStatus == InvestmentStatus.UNDER_REVIEW || 
                       newStatus == InvestmentStatus.REJECTED;
            case UNDER_REVIEW:
                return newStatus == InvestmentStatus.APPROVED || 
                       newStatus == InvestmentStatus.REJECTED;
            case APPROVED:
                return newStatus == InvestmentStatus.COMPLETED || 
                       newStatus == InvestmentStatus.CANCELLED;
            case COMPLETED:
            case REJECTED:
            case CANCELLED:
                return false; // Terminal states, no further transitions allowed
            default:
                return false;
        }
    }
    
    /**
     * Calculate the total investment amount for a user across all companies.
     *
     * @param userId the ID of the user
     * @return the total investment amount
     */
//    public BigDecimal calculateTotalInvestmentByUser(UUID userId) {
//        return investmentRequestRepository.calculateTotalInvestmentByUser(userId)
//                .orElse(BigDecimal.ZERO);
//    }
    
    /**
     * Calculate the total investment amount for a specific company.
     *
     * @param companyId the ID of the company
     * @return the total investment amount
     */
//    public BigDecimal calculateTotalInvestmentByCompany(UUID companyId) {
//        return investmentRequestRepository.calculateTotalInvestmentByCompany(companyId)
//                .orElse(BigDecimal.ZERO);
//    }
}
