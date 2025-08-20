package com.api.efa.service.impl;

import com.api.efa.domain.ApplicationInvestment;
import com.api.efa.domain.Company;
import com.api.efa.domain.InstrumentDetail;
import com.api.efa.domain.WebhookConfig;
import com.api.efa.dto.instrument.InstrumentResponse;
import com.api.efa.repository.CompanyRepository;
import com.api.efa.repository.ApplicationInvestmentRepository;
import com.api.efa.dto.instrument.InstrumentRequest;
import com.api.efa.exception.NotFoundException;
import com.api.efa.exception.ValidationException;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.service.common.BaseService;
import com.api.efa.util.VerificationStatus;
import com.api.efa.util.WebhookEventType;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.Hibernate;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.*;

/**
 * Service class for managing investment instruments.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ApplicationInvestmentService extends BaseService<ApplicationInvestment, UUID, InstrumentResponse> {

    private final ApplicationInvestmentRepository instrumentRepository;
    private final CompanyRepository companyRepository;
    private final CompanyService companyService;
    private final WebhookService webhookConfigService;

    protected BaseRepository<ApplicationInvestment, UUID> getRepository() {
        return instrumentRepository;
    }

    /**
     * Create a new investment instrument.
     *
     * @param company the company creating the instrument
     * @param request   the instrument creation request
     * @return the created investment instrument
     * @throws NotFoundException if the company is not found
     */
    @Transactional
    public ApplicationInvestment createInstrument(Company company, InstrumentRequest request) {
        // Verify the company exists and is approved
//        Company company = companyService.findById(companyId);
        if (company.getVerificationStatus() != VerificationStatus.APPROVED) {
            throw new ValidationException("Only approved companies can create investment instruments");
        }

        // Create and save the new instrument
        ApplicationInvestment instrument = convertRequestToEntity(request);
        instrument.setCompany(company);
        if (instrument.getAppWebhookConfig() != null) {
            instrument.getAppWebhookConfig().setCompany(company);
        }

        /*ApplicationInvestment instrument = new ApplicationInvestment();
        instrument.setAppName(request.getName());
        instrument.setTypes(request.getType());
        instrument.setRiskLevel(request.getRiskLevel());
        instrument.setMinInvestmentAmount(request.getMinInvestmentAmount());
        instrument.setExpectedReturnRate(request.getExpectedReturnRate());
        instrument.setCompany(company);
        
        // Set instrument details if provided
        if (request.getDetails() != null) {
            InstrumentRequest.InstrumentDetailDto detailDto = request.getDetails();
            InstrumentDetail details = new InstrumentDetail();
            details.setDescription(detailDto.getDescription());
            details.setTermsAndConditionsUrl(detailDto.getTermsAndConditionsUrl());
            details.setRegulatoryApprovalId(detailDto.getRegulatoryApprovalId());
            details.setRiskDisclosure(detailDto.getRiskDisclosure());
            details.setProspectusUrl(detailDto.getProspectusUrl());
            details.setSecured(detailDto.getSecured());
            details.setEarlyWithdrawalPenalty(detailDto.getEarlyWithdrawalPenalty());
            details.setMaturityPeriodDays(detailDto.getMaturityPeriodDays());
            instrument.setDetails(details);
        }*/

        return instrumentRepository.save(instrument);
    }

    /**
     * Update an existing investment instrument.
     *
     * @param instrumentId the ID of the instrument to update
     * @param request     the update request
     * @return the updated investment instrument
     * @throws NotFoundException if the instrument is not found
     */
    @Transactional
    public ApplicationInvestment updateInstrument(UUID instrumentId, InstrumentRequest request) {
        ApplicationInvestment instrument = findById(instrumentId);
        
        /*// Update basic instrument details
        instrument.setAppName(request.getAppName());
        instrument.setTypes(request.getTypes());
        instrument.setRiskLevel(request.getRiskLevel());
        instrument.setMinInvestmentAmount(request.getMinInvestmentAmount());
        instrument.setExpectedReturnRate(request.getExpectedReturnRate());*/

        instrument = convertRequestToEntity(request);
        
/*
        // Update or create instrument details
        if (instrument.getDetails() == null) {
            instrument.setDetails(new InstrumentDetail());
        }
        
        if (request.getDetails() != null) {
            InstrumentRequest.InstrumentDetailDto detailDto = request.getDetails();
            InstrumentDetail details = instrument.getDetails();
            
            if (detailDto.getDescription() != null) {
                details.setDescription(detailDto.getDescription());
            }
            if (detailDto.getTermsAndConditionsUrl() != null) {
                details.setTermsAndConditionsUrl(detailDto.getTermsAndConditionsUrl());
            }
            if (detailDto.getRegulatoryApprovalId() != null) {
                details.setRegulatoryApprovalId(detailDto.getRegulatoryApprovalId());
            }
            if (detailDto.getRiskDisclosure() != null) {
                details.setRiskDisclosure(detailDto.getRiskDisclosure());
            }
            if (detailDto.getProspectusUrl() != null) {
                details.setProspectusUrl(detailDto.getProspectusUrl());
            }
            if (detailDto.getSecured() != null) {
                details.setSecured(detailDto.getSecured());
            }
            if (detailDto.getEarlyWithdrawalPenalty() != null) {
                details.setEarlyWithdrawalPenalty(detailDto.getEarlyWithdrawalPenalty());
            }
            if (detailDto.getMaturityPeriodDays() != null) {
                details.setMaturityPeriodDays(detailDto.getMaturityPeriodDays());
            }
        }
*/

        return instrumentRepository.save(instrument);
//        return instrument;
    }

    /**
     * Find an investment instrument by ID.
     *
     * @param id the ID of the instrument to find
     * @return the found investment instrument
     * @throws NotFoundException if the instrument is not found
     */
    public ApplicationInvestment findById(UUID id) {
        return instrumentRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Investment instrument not found with ID: " + id));
    }

public ApplicationInvestment findByIdAndCompany(UUID id, @NotNull Company company) {
        ApplicationInvestment instrument = instrumentRepository.findByIdAndCompany(id, company)
                .orElseThrow(() -> new NotFoundException("Investment instrument not found with ID: " + id));
        if (instrument.getCompany() == null) {
            instrument.setCompany(company);
        }
        if (instrument.getAppWebhookConfig() != null && instrument.getAppWebhookConfig().getCompany() == null) {
            instrument.setAppWebhookConfig(webhookConfigService.findByInstrumentId(instrument.getId()));
        }
//        if (instrument.getInvestmentRequests() != null) {
//        }
        return instrument;
    }


    public Page<InstrumentResponse> searchForApplications(String searchQuery, Pageable pageable) {
//        Company company = companyService.findById(companyId);
        return instrumentRepository.search(searchQuery, pageable).map( instrument -> {
//            instrument.setCompany(null);
//            var searchResult = companyService.findByInstrument(instrument);
//            instrument.setCompany(searchResult);
////            return convertToDtoLazy(instrument, company, webhookConfig);
//            Hibernate.initialize(instrument);
            return convertToDto(instrument);
        });
    }

    /**
     * Find all instruments for a specific company with pagination.
     *
     * @param company the user's company
     * @param pageable pagination information
     * @return a page of investment instruments
     */
    public Page<InstrumentResponse> findAllByCompany(Company company, Pageable pageable) {
//        Company company = companyService.findById(companyId);
        return instrumentRepository.findAlByCompany(company, pageable).map( instrument -> {
//            InstrumentResponse appresponse = new InstrumentResponse();
            instrument.setCompany(null);
            instrument.setAppWebhookConfig(null);
//            WebhookConfig webhookConfig = webhookConfigService.getWebhookConfigByCompany(company);
            WebhookConfig webhookConfig = webhookConfigService.findByInstrumentId(instrument.getId());
//            instrumentTypeRepository.findAllById(instrument.getId());
            if (webhookConfig != null) {
                instrument.setAppWebhookConfig(webhookConfig);
//                appresponse = convertToDtoLazy(instrument, company, webhookConfig);
            }
            return convertToDtoLazy(instrument, company, webhookConfig);
        });
    }

    /**
     * Find active instruments for a specific company with pagination.
     *
     * @param companyId the ID of the company
     * @param active   whether the instrument is active
     * @param pageable pagination information
     * @return a page of active/inactive investment instruments
     */
    public Page<ApplicationInvestment> findByCompanyAndActive(UUID companyId, boolean active, Pageable pageable) {
        Company company = companyService.findById(companyId);
        return instrumentRepository.findByCompanyAndActive(company, active, pageable);
    }

    /**
     * Search investment instruments by name or description with pagination.
     *
     * @param query    the search query
     * @param pageable pagination information
     * @return a page of investment instruments matching the search criteria
     */
    public Page<ApplicationInvestment> searchInstruments(String query, Pageable pageable) {
        return instrumentRepository.search(query, pageable);
    }

    /**
     * Toggle the active status of an investment instrument.
     *
     * @param instrumentId the ID of the instrument to toggle
     * @param active      the new active status
     * @return the updated investment instrument
     * @throws NotFoundException if the instrument is not found
     */
    @Transactional
    public ApplicationInvestment setInstrumentActiveStatus(UUID instrumentId, boolean active) {
        ApplicationInvestment instrument = findById(instrumentId);
//        instrument.setActive(active);
        return instrumentRepository.save(instrument);
    }

    /**
     * Calculate the expected return for an investment amount.
     *
     * @param instrumentId the ID of the instrument
     * @param amount       the investment amount
     * @return the expected return amount
     * @throws NotFoundException   if the instrument is not found
     * @throws ValidationException if the amount is below the minimum investment
     */
    public BigDecimal calculateExpectedReturn(UUID instrumentId, BigDecimal amount) {
        ApplicationInvestment instrument = findById(instrumentId);
        
        if (amount.compareTo(instrument.getMinInvestmentAmount()) < 0) {
            throw new ValidationException("Investment amount must be at least " + instrument.getMinInvestmentAmount());
        }
        
        if (instrument.getExpectedReturnRate() == null || instrument.getExpectedReturnRate().compareTo(BigDecimal.ZERO) == 0) {
            return amount; // No return, just the principal
        }
        
        // Simple interest calculation: principal * (1 + rate)
        return amount.multiply(BigDecimal.ONE.add(
            instrument.getExpectedReturnRate().divide(BigDecimal.valueOf(100))));
    }

    @Override
    public InstrumentResponse convertToDto(ApplicationInvestment applicationInvestment) {
        return InstrumentResponse.fromEntity(applicationInvestment);
    }
    public InstrumentResponse convertToDtoLazy(ApplicationInvestment applicationInvestment, Company company) {
        return InstrumentResponse.fromEntity(applicationInvestment, company);
    }

    public InstrumentResponse convertToDtoLazy(ApplicationInvestment applicationInvestment, Company company, WebhookConfig appWebhookConfig) {
        return InstrumentResponse.fromEntity(applicationInvestment, company, appWebhookConfig);
    }

    @Override
    public ApplicationInvestment convertToEntity(InstrumentResponse dto) {
        ApplicationInvestment applicationInvestment = ApplicationInvestment.builder()
                .appName(dto.getAppName())
                .minInvestmentAmount(dto.getMinInvestmentAmount())
                .expectedReturnRate(dto.getExpectedReturnRate())
                .types(dto.getTypes())
                .riskLevel(dto.getRiskLevel())
                .riskCategory(dto.getRiskCategory())
                .minInvestmentAmount(dto.getMinInvestmentAmount())
                .expectedReturnRate(dto.getExpectedReturnRate())
                .active(dto.isActive())


                .details(InstrumentDetail.builder()
                        .description(dto.getDetails().getDescription())
                        .termsAndConditionsUrl(dto.getDetails().getTermsAndConditionsUrl())
                        .regulatoryApprovalId(dto.getDetails().getRegulatoryApprovalId())
                        .riskDisclosure(dto.getDetails().getRiskDisclosure())
                        .prospectusUrl(dto.getDetails().getProspectusUrl())
                        .secured(dto.getDetails().getSecured())
                        .earlyWithdrawalPenalty(dto.getDetails().getEarlyWithdrawalPenalty())
                        .maturityPeriodDays(dto.getDetails().getMaturityPeriodDays())
                        .build())

                .build();

        // Manually set the ID if needed
        if(dto.getCompany() != null) {
            Company company = new Company();
            company.setId(dto.getCompany().getId());
            applicationInvestment.setCompany(company);
        }

        if(dto.getId() != null) {
            applicationInvestment.setId(dto.getId());
        }

        // Manually set the ID if needed
        if(dto.getId() != null) {
            applicationInvestment.setId(dto.getId());
        }
        return applicationInvestment;
    }

    public ApplicationInvestment convertRequestToEntity(InstrumentRequest dtoRequest) {
        if (dtoRequest == null) {
            return null;
        }

//        if (dtoRequest.getTypes() != null && dtoRequest.getId() != null) {
//            dtoRequest.getTypes().removeIf(type -> !type.equals(dtoRequest.getId()));
//        }

        ApplicationInvestment applicationInvestment = ApplicationInvestment.builder()
                .appName(dtoRequest.getAppName())
                .logoUrl(dtoRequest.getLogoUrl())
                .minInvestmentAmount(dtoRequest.getMinInvestmentAmount())
                .expectedReturnRate(dtoRequest.getExpectedReturnRate())
                .types(dtoRequest.getTypes())
                .riskLevel(dtoRequest.getRiskLevel())
                .riskCategory(dtoRequest.getRiskCategory())
                .minInvestmentAmount(dtoRequest.getMinInvestmentAmount())
                .expectedReturnRate(dtoRequest.getExpectedReturnRate())
                .active(dtoRequest.isActive())
                .build();

//        applicationInvestment.setTypes(Collections.EMPTY_SET));
//        applicationInvestment.setTypes(dtoRequest.getTypes()); // update types field here

//        applicationInvestment.setTypes(dtoRequest.getTypes() != null ? dtoRequest.getTypes() : new HashSet<>());
//                .addAll(types(dtoRequest.getTypes() != null ? dtoRequest.getTypes() : new HashSet<>())

        if(dtoRequest.getId() != null) {
            applicationInvestment.setId(dtoRequest.getId());
        }

        if (dtoRequest.getDetails() != null) {
//            applicationInvestment.details(InstrumentDetail.builder()
                    InstrumentDetail detail = InstrumentDetail.builder()
                    .description(dtoRequest.getDetails().getDescription())
                    .termsAndConditionsUrl(dtoRequest.getDetails().getTermsAndConditionsUrl())
                    .regulatoryApprovalId(dtoRequest.getDetails().getRegulatoryApprovalId())
                    .riskDisclosure(dtoRequest.getDetails().getRiskDisclosure())
                    .prospectusUrl(dtoRequest.getDetails().getProspectusUrl())
                    .secured(dtoRequest.getDetails().getSecured())
                    .earlyWithdrawalPenalty(dtoRequest.getDetails().getEarlyWithdrawalPenalty())
                    .maturityPeriodDays(dtoRequest.getDetails().getMaturityPeriodDays())
                    .build();

                    applicationInvestment.setDetails(detail);
        }

        // Manually set the ID if needed
        WebhookConfig webhookConfig = null;
        if (dtoRequest.getWebhookConfig() != null) {

            Set<WebhookEventType> events = Set.of(
                    WebhookEventType.INVESTMENT_CREATED,
                    WebhookEventType.INVESTMENT_UPDATED,
                    WebhookEventType.INVESTMENT_DELETED
            );

            webhookConfig = WebhookConfig.builder()
                    .url(dtoRequest.getWebhookConfig().getWebhookUrl())
                    .isAuthenticationRequired(dtoRequest.getWebhookConfig().isSecured())
                    .secretKey(dtoRequest.getWebhookConfig().getWebhookSecretKey())
                    .appId(dtoRequest.getWebhookConfig().getAppId())
                    .authenticationType(dtoRequest.getWebhookConfig().getAuthType())
                    .description(dtoRequest.getWebhookConfig().getWebhookDescription())
                    .events(events)
                    .active(dtoRequest.getWebhookConfig().isActive())
                    .build();
            if (dtoRequest.getWebhookConfig().getAppId() != null) {
                webhookConfig.setAppId(dtoRequest.getWebhookConfig().getAppId());
            }
            applicationInvestment.setAppWebhookConfig(webhookConfig);
        }
        if(dtoRequest.getCompanyId() != null) {
            Company company = new Company();
            company.setId(dtoRequest.getCompanyId());
            applicationInvestment.setCompany(company);
            if (webhookConfig != null && applicationInvestment.getAppWebhookConfig() != null) {
                webhookConfig.setCompany(company);
            }
        }

//        if(dtoRequest.getCompanyId() != null) {
//            Company company = new Company();
//            company.setId(dtoRequest.getCompanyId());
//            applicationInvestment.setCompany(company);
//            if (webhookConfig != null && applicationInvestment.getAppWebhookConfig() != null) {
//                webhookConfig.setCompany(company);
//            }
//        }

        return applicationInvestment;
    }
}
