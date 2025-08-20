package com.api.efa.controller;

import com.api.efa.domain.ApplicationInvestment;
import com.api.efa.domain.Company;
import com.api.efa.domain.CompanyUser;
import com.api.efa.dto.BaseResponse;
import com.api.efa.dto.instrument.InstrumentRequest;
import com.api.efa.dto.instrument.InstrumentResponse;
import com.api.efa.dto.investment.InvestmentResponse;
import com.api.efa.exception.NotFoundException;
import com.api.efa.mapper.CompanyMapper;
import com.api.efa.service.common.BaseService;
import com.api.efa.service.impl.ApplicationInvestmentService;
import com.api.efa.service.impl.CompanyService;
import com.api.efa.service.impl.CompanyUserService;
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
 * REST controller for managing applications in the FINCAP Investment Hub.
 * Provides endpoints for creating, retrieving, updating, and deleting companies,
 * as well as managing application verification status.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/applications")
@Tag(
    name = "applications",
    description = "APIs for managing companies in the EFA Investment Hub"
)
//@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class ApplicationInvestmentController extends BaseController<ApplicationInvestment, UUID, InstrumentResponse> {

    private final ApplicationInvestmentService applicationInvestmentService;
    private final UserService userService;
    private final CompanyService companyService;
    private final CompanyUserService companyUserService;
//    private final CompanyMapper companyMapper;

    @Override
    protected BaseService<ApplicationInvestment, UUID, InstrumentResponse> getService() {
        return applicationInvestmentService;
    }


    @GetMapping("/all")
//    public ResponseEntity<BaseResponse<Page<ApplicationInvestment>>> allApplications(Pageable pageable) {
    public ResponseEntity<Page<InstrumentResponse>> allApplications(String search, Pageable pageable) {
        log.debug("REST request to get all applications");
        Page<InstrumentResponse> applications = applicationInvestmentService.searchForApplications(search, pageable);
//        return success("Applications retrieved successfully", applications);
        return ResponseEntity.ok(applications);
    }

    /**
     * Get all applications by company. findAllByCompany
     *
     */
//    @GetMapping("/company")
    @Override
//    public ResponseEntity<BaseResponse<Page<ApplicationInvestment>>> list(Pageable pageable) {
    public ResponseEntity<Page<InstrumentResponse>> list(Pageable pageable) {
        log.debug("REST request to get all applications by company");
        Company company = companyService.findCompanyByLoginUser();
        Page<InstrumentResponse> applications = applicationInvestmentService.findAllByCompany(company, Pageable.unpaged());
//        return success("Applications retrieved successfully", applications);
        return ResponseEntity.ok(applications);
    }

    /**
     * Create a new application.
     *
     * @param request the application creation request
     * @return the created application
     */
    @Operation(
        summary = "Create a new application",
        description = "Creates a new application with the provided details. Requires ADMIN role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "201",
            description = "application created successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = InstrumentResponse.class)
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
            responseCode = "409",
            description = "Conflict - application with the same registration number or email already exists"
        )
    })
    @PostMapping(
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<BaseResponse<InstrumentResponse>> create(@Parameter(description = "application details to create", required = true) @Valid @RequestBody InstrumentRequest request) {
        log.info("Creating new application: {}", request);
        Company company = companyService.findCompanyByLoginUser();
        ApplicationInvestment application = applicationInvestmentService.createInstrument(company, request);
        InstrumentResponse response = InstrumentResponse.fromEntity(application);
        
        URI location = ServletUriComponentsBuilder
                .fromCurrentRequest()
                .path("/{id}")
                .buildAndExpand(application.getId())
                .toUri();
        
        return created(location.toString(), response);
    }

    /**
     * Get a application by ID.
     *
     * @param id the ID of the application to retrieve
     * @return the application
     */
    @Operation(
        summary = "Get a application by ID",
        description = "Retrieves a application by its unique identifier. Requires USER role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "application found and returned",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = InstrumentResponse.class)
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
            description = "application not found"
        )
    })
    @GetMapping("/show/{id}")
//    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<InstrumentResponse>> getApplicationDetails(
            @Parameter(description = "ID of the application to retrieve", required = true)
            @PathVariable UUID id) {
        log.info("Fetching application with ID: {}", id);
        Company company = companyService.findCompanyByLoginUser();

        ApplicationInvestment application = applicationInvestmentService.findByIdAndCompany(id, company);
        if (application == null) {
            throw new NotFoundException("application not found with ID: " + id);
        }

        return success("response", InstrumentResponse.fromEntity(application));
    }

    /**
     * Update a application.
     *
     * @param id      the ID of the application to update
     * @param request the application update request
     * @return the updated application
     */
    @Operation(
        summary = "Update a application",
        description = "Updates an existing application's details. Requires ADMIN role or being an admin of the application.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "application updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = InstrumentResponse.class)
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
            description = "application not found"
        )
    })
    @PutMapping(
        value = "updateApplication/{id}",
        consumes = MediaType.APPLICATION_JSON_VALUE
    )
    public ResponseEntity<BaseResponse<InstrumentResponse>> updateApplication(
            @Parameter(description = "ID of the application to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "Updated application details", required = true)
            @Valid @RequestBody InstrumentRequest request) {
        log.info("Updating application with ID: {}", id);
        ApplicationInvestment application = applicationInvestmentService.updateInstrument(id, request);

        return success("application updated successfully", InstrumentResponse.fromEntity(application));
    }

    /**
     * Delete a application.
     *
     * @param id the ID of the application to delete
     * @return no content
     */
    @Operation(
        summary = "Delete a application",
        description = "Deletes a application by its ID. Requires ADMIN role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "204",
            description = "application deleted successfully"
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
            description = "application not found"
        )
    })
    @DeleteMapping("deleteCompany/{id}")
    @PreAuthorize("hasRole('ADMIN')")
//    @Override
    public ResponseEntity<Void> deleteCompany(
            @Parameter(description = "ID of the application to delete", required = true)
            @PathVariable UUID id) {
        log.info("Deleting application with ID: {}", id);
        
//        companyService.deleteCompany(id);
        return noContent();
    }
//
//    /**
//     * Get all companies with pagination.
//     *
//     * @param pageable pagination information
//     * @return a page of companies
//     */
//    @Operation(
//        summary = "Get all companies",
//        description = "Retrieves a paginated list of all companies. Requires USER role.",
//        tags = { "Companies" }
//    )
//    @ApiResponses({
//        @ApiResponse(
//            responseCode = "200",
//            description = "List of companies",
//            content = @Content(
//                mediaType = "application/json",
//                schema = @Schema(implementation = Page.class)
//            )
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
//    @GetMapping("/all")
//    @PreAuthorize("hasRole('USER')")
//    public ResponseEntity<BaseResponse<Page<InstrumentResponse>>> getAllCompanies(UUID id, @ParameterObject Pageable pageable) {
//        log.info("Fetching all companies");
//
//        Page<AapplicationIn> companies = companyService.findAll(pageable);
//        Page<InstrumentResponse> response = companies.map(new CompanyMapper()::toResponse);
//
//        return success(response);
//    }


//    /**
//     * Get companies by industry.
//     *
//     * @param industry the industry to filter by
//     * @param pageable pagination information
//     * @return a page of companies in the specified industry
//     */
//    @Operation(
//        summary = "Get companies by industry",
//        description = "Retrieves companies filtered by industry. Requires USER role.",
//        tags = { "Companies" }
//    )
//    @ApiResponses({
//        @ApiResponse(
//            responseCode = "200",
//            description = "List of companies in the specified industry",
//            content = @Content(
//                mediaType = "application/json",
//                schema = @Schema(implementation = Page.class)
//            )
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
//    @GetMapping("/industry/{industry}")
//    @PreAuthorize("hasRole('USER')")
//    public ResponseEntity<BaseResponse<Page<InstrumentResponse>>> listCompanyApplications(
//            @Parameter(description = "Industry to filter by", required = true)
//            @PathVariable Industry industry,
//            @ParameterObject Pageable pageable) {
//        log.info("Fetching companies in industry: {}", industry);
//
//        Page<ApplicationInvestment> companies = applicationInvestmentService.findByIndustry(industry, pageable);
//        Page<InstrumentResponse> response = companies.map(new CompanyMapper()::toResponse);
//
//        return success(response);
//    }

    /**
     * Update the verification status of a application.
     *
     * @param id     the ID of the application
     * @param status the new verification status
     * @return the updated application
     */
    @Operation(
        summary = "Update application verification status",
        description = "Updates the verification status of a application. Requires ADMIN role.",
        tags = { "Companies" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Verification status updated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = InstrumentResponse.class)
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
            description = "application not found"
        )
    })
    @PatchMapping("/{id}/verification-status")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<BaseResponse<InstrumentResponse>> updateVerificationStatus(
            @Parameter(description = "ID of the application to update", required = true)
            @PathVariable UUID id,
            @Parameter(description = "New verification status (PENDING, VERIFIED, REJECTED)", required = true)
            @RequestParam VerificationStatus status) {
        log.info("Updating verification status for application ID: {} to {}", id, status);
        return success("Verification status updated successfully", null);
    }
}
