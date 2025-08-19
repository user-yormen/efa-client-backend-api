package com.api.efa.controller;

import com.api.efa.domain.Company;
import com.api.efa.domain.User;
import com.api.efa.exception.NotFoundException;
import com.api.efa.service.common.BaseService;
import com.api.efa.service.impl.CompanyService;
import com.api.efa.dto.BaseResponse;
import com.api.efa.dto.company.CompanyRequest;
import com.api.efa.dto.company.CompanyResponse;
import com.api.efa.mapper.CompanyMapper;
import com.api.efa.service.impl.UserService;
import com.api.efa.util.Industry;
import com.api.efa.util.VerificationStatus;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.keycloak.representations.idm.UserRepresentation;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import java.net.URI;
import java.util.UUID;

/**
 * REST controller for managing companies in the FINCAP Investment Hub.
 * Provides endpoints for creating, retrieving, updating, and deleting companies,
 * as well as managing company verification status.
 */
@Slf4j
@RestController
@RequestMapping(
    value = "/api/v1/companies",
    produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(
    name = "Companies",
    description = "APIs for managing companies in the EFA Investment Hub"
)
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class CompanyController extends BaseController<Company, UUID, CompanyResponse> {

    private final CompanyService companyService;
    private final UserService userService;
//    private final CompanyMapper companyMapper;

    @Override
    protected BaseService<Company, UUID, CompanyResponse> getService() {
        return companyService;
    }

    @GetMapping("/me")
    public ResponseEntity<BaseResponse<Company>> myCompany(){
        String userKeycloakId = userService.getAuthenticationPrincipal().getName();
        Company company = companyService.findCompanyByLoginUser();
        return success(company);
    }

//    public CompanyController(CompanyService companyService, CompanyMapper companyMapper) {
//        this.companyService = companyService;
//        this.companyMapper = companyMapper;
//    }

//    @Override
//    protected BaseService<Company, UUID, ?> getService() {
//        return companyService;
//    }
//    protected BaseService<EmailDetail, String, EmailDetailResponse> getService() {
//        return emailDetailService;
//    }

//    @Override
//    protected BaseMapper<Company, CompanyRequest> getMapper() {
//        return companyMapper;
//    }

    /**
     * Create a new company.
     *
     * @param request the company creation request
     * @return the created company
     */
//    @Operation(
//        summary = "Create a new company",
//        description = "Creates a new company with the provided details. Requires ADMIN role.",
//        tags = { "Companies" }
//    )
//    @ApiResponses({
//        @ApiResponse(
//            responseCode = "201",
//            description = "Company created successfully",
//            content = @Content(
//                mediaType = "application/json",
//                schema = @Schema(implementation = CompanyResponse.class)
//            )
//        ),
//        @ApiResponse(
//            responseCode = "400",
//            description = "Invalid input"
//        ),
//        @ApiResponse(
//            responseCode = "401",
//            description = "Unauthorized"
//        ),
//        @ApiResponse(
//            responseCode = "403",
//            description = "Forbidden - Insufficient permissions"
//        ),
//        @ApiResponse(
//            responseCode = "409",
//            description = "Conflict - Company with the same registration number or email already exists"
//        )
//    })
//    @PostMapping(
//        consumes = MediaType.APPLICATION_JSON_VALUE
//    )
////    @PreAuthorize("hasRole(CompanyRole.COMPANY_ADMIN)")
//    public ResponseEntity<BaseResponse<CompanyResponse>> createCompany(@Parameter(description = "Company details to create", required = true) @Valid @RequestBody CompanyRequest request) {
//        log.info("Creating new company: {}", request.getLegalName());
//        UserRepresentation user = new UserRepresentation();
//
////        Company company = companyService.createCompany(companyMapper.toEntity(request));
//        Company company = companyService.createCompany(user, request);
//        CompanyResponse response = new CompanyMapper().toResponse(company);
//
//        URI location = ServletUriComponentsBuilder
//                .fromCurrentRequest()
//                .path("/{id}")
//                .buildAndExpand(company.getId())
//                .toUri();
//
//        return created(location.toString(), response);
//    }

    /**
     * Get a company by ID.
     *
     * @param id the ID of the company to retrieve
     * @return the company
     */
    @Operation(
        summary = "Get a company by ID",
        description = "Retrieves a company by its unique identifier. Requires USER role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Company found and returned",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CompanyResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient permissions"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Company not found"
        )
    })
    @GetMapping("/show/{id}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<CompanyResponse>> getCompany(
            @Parameter(description = "ID of the company to retrieve", required = true)
            @PathVariable UUID id) {
        log.info("Fetching company with ID: {}", id);
        
        Company company = companyService.findById(id);
        if (company == null) {
            var userAccount = userService.getUserByKeycloakUserId(userService.getAuthenticationPrincipal().getName())
                    .map(user -> success("User retrieved successfully", user))
                    .orElseThrow(() -> new NotFoundException("User not found with ID: " + userService.getAuthenticationPrincipal().getName()));
            throw new NotFoundException("Company not found with ID: " + id);
//            company = companyService.findById(userAccount.getBody().getData().getCompanyUsers().);
        }
        CompanyResponse response = new CompanyMapper().toResponse(company);
        
        return success(response);
    }

    /**
     * Update a company.
     *
     * @param id      the ID of the company to update
     * @param request the company update request
     * @return the updated company
     */
    @Operation(
        summary = "Update a company",
        description = "Updates an existing company's details. Requires ADMIN role or being an admin of the company.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Company updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CompanyResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient permissions"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Company not found"
        )
    })
    @PutMapping(
        value = "updateCompany/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    @PreAuthorize("hasRole('ADMIN') or @securityService.isCompanyAdmin(#id)")
    public ResponseEntity<BaseResponse<CompanyResponse>> updateCompany(
            @Parameter(description = "ID of the company to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated company details", required = true)
            @Valid @RequestBody CompanyRequest request) {
        log.info("Updating company with ID: {}", id);

//        ObjectMapper mapper = new ObjectMapper();
//        mapper.registerModule(new JavaTimeModule());
//         basicDetailResponse = mapper.convertValue(newAccount.personalDetail(), BasicDetailResponse.class);
//        Company company = companyService.updateCompany(id, companyMapper.toEntity(request));
        Company company = companyService.updateCompany(id, request);
        CompanyResponse response = new CompanyMapper().toResponse(company);
        
        return success("Company updated successfully", response);
    }

    /**
     * Delete a company.
     *
     * @param id the ID of the company to delete
     * @return no content
     */
    @Operation(
        summary = "Delete a company",
        description = "Deletes a company by its ID. Requires ADMIN role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "Company deleted successfully"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient permissions"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Company not found"
        )
    })
    @DeleteMapping("deleteCompany/{id}")
    @PreAuthorize("hasRole('ADMIN')")
//    @Override
    public ResponseEntity<Void> deleteCompany(
            @Parameter(description = "ID of the company to delete", required = true)
            @PathVariable UUID id) {
        log.info("Deleting company with ID: {}", id);
        
//        companyService.deleteCompany(id);
        return noContent();
    }

    /**
     * Get all companies with pagination.
     *
     * @param pageable pagination information
     * @return a page of companies
     */
    @Operation(
        summary = "Get all companies",
        description = "Retrieves a paginated list of all companies. Requires USER role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "List of companies",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient permissions"
        )
    })
    @GetMapping("/all")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Page<CompanyResponse>>> getAllCompanies(UUID id, @ParameterObject Pageable pageable) {
        log.info("Fetching all companies");

        Page<Company> companies = companyService.findAll(pageable);
        Page<CompanyResponse> response = companies.map(new CompanyMapper()::toResponse);

        return success(response);
    }

//    /**
//     * Search companies by name or registration number.
//     *
//     * @param query    the search query
//     * @param pageable pagination information
//     * @return a page of matching companies
//     */
//    @Operation(
//        summary = "Search companies",
//        description = "Searches companies by name or registration number. Requires USER role.",
//        tags = { "Companies" }
//    )
//    @ApiResponses({
//        @ApiResponse(
//            responseCode = "200",
//            description = "List of matching companies",
//            content = @Content(
//                mediaType = "application/json",
//                schema = @Schema(implementation = Page.class)
//            )
//        ),
//        @ApiResponse(
//            responseCode = "400",
//            description = "Invalid search query"
//        ),
//        @ApiResponse(
//            responseCode = "401",
//            description = "Unauthorized"
//        ),
//        @ApiResponse(
//            responseCode = "403",
//            description = "Forbidden - Insufficient permissions"
//        )
//    })
//    @GetMapping("/search")
//    @PreAuthorize("hasRole('USER')")
//    public ResponseEntity<BaseResponse<Page<CompanyResponse>>> searchCompanies(
//            @Parameter(description = "Search query (name or registration number)", required = true)
//            @RequestParam String query,
//            @ParameterObject Pageable pageable) {
//        log.info("Searching companies with query: {}", query);
//
//        Page<Company> companies = companyService.search(query, pageable);
//        Page<CompanyResponse> response = companies.map(companyMapper::toResponse);
//
//        return success(response);
//    }

    /**
     * Get companies by industry.
     *
     * @param industry the industry to filter by
     * @param pageable pagination information
     * @return a page of companies in the specified industry
     */
    @Operation(
        summary = "Get companies by industry",
        description = "Retrieves companies filtered by industry. Requires USER role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "List of companies in the specified industry",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = Page.class)
            )
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient permissions"
        )
    })
    @GetMapping("/industry/{industry}")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<Page<CompanyResponse>>> getCompaniesByIndustry(
            @Parameter(description = "Industry to filter by", required = true)
            @PathVariable Industry industry,
            @ParameterObject Pageable pageable) {
        log.info("Fetching companies in industry: {}", industry);
        
        Page<Company> companies = companyService.findByIndustry(industry, pageable);
        Page<CompanyResponse> response = companies.map(new CompanyMapper()::toResponse);
        
        return success(response);
    }

    /**
     * Update the verification status of a company.
     *
     * @param id     the ID of the company
     * @param status the new verification status
     * @return the updated company
     */
    @Operation(
        summary = "Update company verification status",
        description = "Updates the verification status of a company. Requires ADMIN role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Verification status updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = CompanyResponse.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid status"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "403",
            description = "Forbidden - Insufficient permissions"
        ),
        @ApiResponse(
            responseCode = "404",
            description = "Company not found"
        )
    })
    @PatchMapping("/{id}/verification-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<CompanyResponse>> updateVerificationStatus(
            @Parameter(description = "ID of the company to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "New verification status (PENDING, VERIFIED, REJECTED)", required = true)
            @RequestParam VerificationStatus status) {
        log.info("Updating verification status for company ID: {} to {}", id, status);
        
//        Company company = companyService.updateVerificationStatus(id, status);
//        CompanyResponse response = new CompanyMapper().toResponse(company);
        
        return success("Verification status updated successfully", null);
    }
}
