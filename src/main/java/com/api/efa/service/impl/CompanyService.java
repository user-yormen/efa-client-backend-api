package com.api.efa.service.impl;

import com.api.efa.domain.*;
import com.api.efa.dto.company.CompanyResponse;
import com.api.efa.exception.NotFoundException;
import com.api.efa.repository.CompanyRepository;
import com.api.efa.dto.company.CompanyRequest;
import com.api.efa.exception.DuplicateResourceException;
import com.api.efa.repository.common.BaseRepository;
import com.api.efa.service.common.BaseService;
import com.api.efa.util.CompanyRole;
import com.api.efa.util.ContactType;
import com.api.efa.util.Industry;
import com.api.efa.util.VerificationStatus;
import jakarta.ws.rs.core.Response;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.admin.client.Keycloak;
import org.keycloak.admin.client.resource.UserResource;
import org.keycloak.representations.idm.CredentialRepresentation;
import org.keycloak.representations.idm.GroupRepresentation;
import org.keycloak.representations.idm.RoleRepresentation;
import org.keycloak.representations.idm.UserRepresentation;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.net.URI;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.UUID;

/**
 * Service class for managing companies.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CompanyService extends BaseService<Company, UUID, CompanyResponse> {

    private final CompanyRepository companyRepository;

    @Value("${keycloak.auth-server-url}")
    private String serverUrl;

    @Value("${keycloak.realm}")
    private String realm;

    @Value("${keycloak.auth-server-url}") // Make sure this is in your properties
    private String authServerUrl;

    @Value("${keycloak.resource}") // clientId
    private String clientId;

    @Value("${keycloak.credentials.secret}")
    private String clientSecret;

    // For the user service
    @Value("${keycloak.user-realm}")
    private String userRealm;

    @Autowired
    private Keycloak keycloakAdmin;

    @Autowired
    private CompanyUserService companyUserService;

    @Autowired
    private UserService userService;

    @Override
    protected BaseRepository<Company, UUID> getRepository() {
        return companyRepository;
    }


//    public CompanyService(CompanyRepository companyRepository) {
////        super(companyRepository, "Company");
//        this.companyRepository = companyRepository;
//    }

    /**
     * Create a new company.
     *
     * @param request the company creation request
     * @return the created company
     * @throws DuplicateResourceException if a company with the same registration number or email already exists
     */
    @Transactional
    public Company createCompany(UserRepresentation user, CompanyRequest request) {
        String keycloakUserId = null;
        try (Response response = keycloakAdmin.realm(userRealm).users().create(user)) {
            // Check if company with the same registration number exists
            if (companyRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
                throw new DuplicateResourceException("Company with registration number " +
                        request.getRegistrationNumber() + " already exists");
            }

            if (response.getStatus() != 201) {
                throw new RuntimeException("Failed to create Keycloak user: " + response.getStatusInfo());
            }

            // 3. Extract the user ID from the response
            String userId = extractUserIdFromLocation(response.getLocation());
            keycloakUserId = userId;

            // 4. Set the password for the user
            setUserPassword(userId, request.getPassword());

            // 5. Assign role to the user
//            assignRoleToUser(userId, "CLIENT_KYC_USER");
            assignRoleToUser(userId, CompanyRole.COMPANY_ADMIN.toString());

            // Create and save the new company
            Company company = new Company();
            company.setLegalName(request.getLegalName());
            company.setRegistrationNumber(request.getRegistrationNumber());
            company.setIndustry(request.getIndustry());
            company.setVerificationStatus(VerificationStatus.PENDING);
//            company = companyRepository.save(company);

            EmailDetail emailDetails = new EmailDetail();
            emailDetails.setEmail(request.getContactEmail());
            emailDetails.setEmailDetailVerificationStatus(VerificationStatus.PENDING);
            emailDetails.setEmailContactType(ContactType.PRIMARY);
            emailDetails.setCompanyEmail(company);
            company.setEmailDetails(Collections.singleton(emailDetails));

            PhoneNumber phoneNumber = new PhoneNumber();
            phoneNumber.setZipCode(request.getZipCode());
            phoneNumber.setPhoneNumber(request.getPhoneNumber());
            phoneNumber.setDefaultPhoneNumber(true);
            phoneNumber.setPhoneContactType(ContactType.PRIMARY);
            phoneNumber.setCompanyPhoneNumber(company);
            phoneNumber.setPhoneNumberVerificationStatus(VerificationStatus.PENDING);
            company.setPhoneNumbers(Collections.singleton(phoneNumber));

            company.setWebhookUrl(request.getWebhookUrl());

            CompanyUser companyUser = new CompanyUser();
            companyUser.setKeycloakUserId(userId);
            companyUser.setFirstName(user.getFirstName());
            companyUser.setLastName(user.getLastName());
            companyUser.setRole(CompanyRole.COMPANY_ADMIN);
            companyUser.setCompany(company);
            company.setCompanyUsers(Collections.singleton(companyUser));

          return companyRepository.save(company);
        }
        catch (Exception e) {
            keycloakAdmin.realm(userRealm).users().get(keycloakUserId).remove();
            log.error("Failed to create Keycloak user: " + e.getMessage());
            return null;
        }

    }

    public Company findById(UUID id) {
        return companyRepository.findById(id).orElseThrow(() -> new NotFoundException("Company not found"));
    }
//    public Company findByInstrument(ApplicationInvestment app) {
//        return companyRepository.findByInstrumentOptional(app).orElseThrow(() -> new NotFoundException("App not found"));
//    }
    public Page<Company> findAll(Pageable pageable) {
        return companyRepository.findAll(pageable);//.orElseThrow(() -> new NotFoundException("Company not found"));
    }

    public Company findCompanyByLoginUser() {
        CompanyUser companyUser = companyUserService.findByLogin();
        return companyRepository.findByCompanyUsers(Set.of(companyUser)).orElseThrow(() -> new NotFoundException("Company not found"));
    }

    /**
     * Update an existing company.
     *
     * @param id      the ID of the company to update
     * @param request the company update request
     * @return the updated company
     * @throws com.api.efa.exception.NotFoundException if no company is found with the given ID
     */
    @Transactional
    public Company updateCompany(UUID id, CompanyRequest request) {
        Company company = findById(id);

        // Check if the registration number is being changed and if it's already taken
        if (!company.getRegistrationNumber().equals(request.getRegistrationNumber()) &&
            companyRepository.existsByRegistrationNumber(request.getRegistrationNumber())) {
            throw new DuplicateResourceException("Company with registration number " + 
                request.getRegistrationNumber() + " already exists");
        }

        // Check if the email is being changed and if it's already taken
//        if (!company.getEmailDetails().equals(request.getContactEmail()) &&
//            companyRepository.existsByContactEmail(request.getContactEmail())) {
//            throw new DuplicateResourceException("Company with email " +
//                request.getContactEmail() + " already exists");
//        }

        // Update company details
        company.setLegalName(request.getLegalName());
        company.setRegistrationNumber(request.getRegistrationNumber());
        company.setIndustry(request.getIndustry());
//        company.setContactEmail(request.getContactEmail());
        company.setWebhookUrl(request.getWebhookUrl());

        return companyRepository.save(company);
    }

    /**
     * Update the verification status of a company.
     *
     * @param id     the ID of the company
     * @param status the new verification status
     * @return the updated company
     * @throws com.api.efa.exception.NotFoundException if no company is found with the given ID
     */
//    @Transactional
//    public CompanyResponse updateVerificationStatus(UUID id, VerificationStatus status) {
//        CompanyResponse company = companyRepository.findById(id);
//        company.setVerificationStatus(status);
//        return companyRepository.save(company);
//    }

    /**
     * Find companies by industry with pagination.
     *
     * @param industry the industry to filter by
     * @param pageable pagination information
     * @return a page of companies in the given industry
     */
    public Page<Company> findByIndustry(Industry industry, Pageable pageable) {
        return companyRepository.findByIndustry(industry, pageable);
    }

    /**
     * Search companies by name or registration number with pagination.
     *
     * @param query    the search query
     * @param pageable pagination information
     * @return a page of companies matching the search criteria
     */
//    public Page<Company> search(String query, Pageable pageable) {
//        return companyRepository.search(query, pageable);
//    }

    /**
     * Check if a company is verified.
     *
     * @param companyId the ID of the company
     * @return true if the company is verified, false otherwise
     * @throws com.api.efa.exception.NotFoundException if no company is found with the given ID
     */
    public boolean isCompanyVerified(UUID companyId) {
        Company company = findById(companyId);
        return company.getVerificationStatus() == VerificationStatus.APPROVED;
    }

    public void deleteCompany(UUID id) {
        companyRepository.deleteById(id);
    }

    private String extractUserIdFromLocation(URI location) {
        String path = location.getPath();
        return path.substring(path.lastIndexOf('/') + 1);
    }

    private void setUserPassword(String userId, String password) {
        UserResource userResource = keycloakAdmin.realm(userRealm).users().get(userId);

        CredentialRepresentation credential = new CredentialRepresentation();
        credential.setType(CredentialRepresentation.PASSWORD);
        credential.setValue(password);
        credential.setTemporary(false);

        userResource.resetPassword(credential);
    }

    private void assignRoleToUser(String userId, String roleName) {
        try {
            // Get client ID for the specific client
            String clientUUID = keycloakAdmin.realm(userRealm)
                    .clients()
                    .findByClientId(clientId)
                    .get(0)
                    .getId();

            // Get the role
            RoleRepresentation role = keycloakAdmin.realm(userRealm)
                    .clients()
                    .get(clientUUID)
                    .roles()
                    .get(roleName)
                    .toRepresentation();

            // Assign role to user
            keycloakAdmin.realm(userRealm)
                    .users()
                    .get(userId)
                    .roles()
                    .clientLevel(clientUUID)
                    .add(List.of(role));

//            WIP
//            // Get group ID for the realm
//            GroupRepresentation group = keycloakAdmin.realm(userRealm)
//                    .groups()
//                    .query("COMPANY_USER_GROUP")
//                    .get(0);
//
//            // Assign role to group
//            keycloakAdmin.realm(userRealm)
//                    .users()
//                    .get(userId)
//                    .joinGroup(group.getId());

//            log.info("User with ID {} has been assigned role {} and added to group {}", userId, roleName, group.getName());
            log.info("User with ID {} has been assigned role {} and added to group {}", userId, roleName);

        } catch (Exception e) {
            throw new RuntimeException("Failed to assign role to user: " + e.getMessage(), e);
        }
    }

    @Override
    public CompanyResponse convertToDto(Company company) {
        return CompanyResponse.fromEntity(company);
    }

    @Override
    public Company convertToEntity(CompanyResponse dto) {
        Company company = Company.builder()
//                .id(dto.getId())
                .legalName(dto.getLegalName())
                .registrationNumber(dto.getRegistrationNumber())
                .industry(dto.getIndustry())
                .verificationStatus(dto.getVerificationStatus())
//                .contactEmail(dto.getContactEmail())
                .webhookUrl(dto.getWebhookUrl())
//                .createdAt(dto.getCreatedAt())
//                .updatedAt(dto.getUpdatedAt())
                .build();

        // Manually set the ID if needed
        company.setId(dto.getId());
        return company;
    }

}
