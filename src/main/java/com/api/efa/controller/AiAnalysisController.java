package com.api.efa.controller;

import com.api.efa.ai.InvestmentAnalysisService;
import com.api.efa.dto.BaseResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * REST controller for AI-powered investment analysis features.
 */
@Slf4j
@Validated
@RestController
@RequestMapping(
    value = "/api/v1/ai/analysis",
    produces = MediaType.APPLICATION_JSON_VALUE
)
@Tag(
    name = "AI Analysis",
    description = "AI-powered investment analysis and recommendations"
)
@SecurityRequirement(name = "bearerAuth")
@RequiredArgsConstructor
public class AiAnalysisController extends BaseNonCrudController {

    private final InvestmentAnalysisService investmentAnalysisService;


    @Operation(
        summary = "Analyze an investment instrument",
        description = "Provides AI-powered analysis of an investment instrument",
        tags = { "AI Analysis" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Analysis completed successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = String.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input parameters"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error generating analysis"
        )
    })
    @PostMapping("/analyze-instrument")
    @PreAuthorize("hasRole(CompanyRole.COMPANY_USER.toString())")
    public ResponseEntity<BaseResponse<String>> analyzeInstrument(
            @Parameter(description = "Name of the investment instrument", required = true)
            @RequestParam @NotBlank String instrumentName,
            
            @Parameter(description = "Additional details about the instrument", required = true)
            @RequestParam @NotBlank String instrumentDetails,
            
            @Parameter(description = "Current market context or trends")
            @RequestParam(defaultValue = "") String marketContext) {
        
        log.info("Generating AI analysis for instrument: {}", instrumentName);
        String analysis = investmentAnalysisService.analyzeInstrument(
            instrumentName, 
            instrumentDetails, 
            marketContext
        );
        
        return success(analysis);
    }

    @Operation(
        summary = "Compare multiple investment instruments",
        description = "Compares multiple investment instruments and provides recommendations",
        tags = { "AI Analysis" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Comparison completed successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = String.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input parameters"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error generating comparison"
        )
    })
    @PostMapping("/compare-instruments")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<String>> compareInstruments(
            @Parameter(description = "List of instrument names to compare", required = true)
            @RequestParam @NotNull List<@NotBlank String> instrumentNames,
            
            @Parameter(description = "Comparison criteria (e.g., risk, return, liquidity)", required = true)
            @RequestParam @NotBlank String criteria,
            
            @Parameter(description = "Investor's risk profile and preferences")
            @RequestParam(defaultValue = "") String investorProfile) {
        
        log.info("Generating AI comparison for {} instruments", instrumentNames.size());
        String comparison = investmentAnalysisService.compareInstruments(
            instrumentNames, 
            criteria, 
            investorProfile
        );
        
        return success(comparison);
    }

    @Operation(
        summary = "Generate personalized investment strategy",
        description = "Creates a customized investment strategy based on user profile",
        tags = { "AI Analysis" }
    )
    @ApiResponses({
        @ApiResponse(
            responseCode = "200",
            description = "Strategy generated successfully",
            content = @Content(
                mediaType = "application/json",
                schema = @Schema(implementation = String.class)
            )
        ),
        @ApiResponse(
            responseCode = "400",
            description = "Invalid input parameters"
        ),
        @ApiResponse(
            responseCode = "401",
            description = "Unauthorized"
        ),
        @ApiResponse(
            responseCode = "500",
            description = "Error generating strategy"
        )
    })
    @PostMapping("/generate-strategy")
    @PreAuthorize("hasRole('USER')")
    public ResponseEntity<BaseResponse<String>> generateInvestmentStrategy(
            @Parameter(description = "User's financial situation and goals", required = true)
            @RequestParam @NotBlank String userProfile,
            
            @Parameter(description = "User's risk tolerance (conservative, moderate, aggressive)", required = true)
            @RequestParam @NotBlank String riskTolerance,
            
            @Parameter(description = "Investment time horizon (e.g., '5 years', 'long-term')", required = true)
            @RequestParam @NotBlank String investmentHorizon) {
        
        log.info("Generating investment strategy for user with {} risk tolerance", riskTolerance);
        String strategy = investmentAnalysisService.generateInvestmentStrategy(
            userProfile,
            riskTolerance,
            investmentHorizon
        );
        
        return success(strategy);
    }

//    @Override
//    protected InvestmentAnalysisService getService() {
//        return investmentAnalysisService;
//    }
//
//    @Override
//    protected BaseMapper<Object, String> getMapper() {
//        return null;
//    }
}
