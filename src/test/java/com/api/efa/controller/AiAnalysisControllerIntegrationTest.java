package com.api.efa.controller;

import com.api.efa.ai.InvestmentAnalysisService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.security.test.context.support.WithMockUser;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders;

import static org.hamcrest.Matchers.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@WithMockUser(roles = "USER")
class AiAnalysisControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private InvestmentAnalysisService investmentAnalysisService;

    @Test
    void analyzeInstrument_ShouldReturnOk_WhenInputIsValid() throws Exception {
        // Arrange
        String expectedAnalysis = "Detailed analysis of TechCorp Stock...";
        when(investmentAnalysisService.analyzeInstrument(anyString(), anyString(), anyString()))
                .thenReturn(expectedAnalysis);

        // Act & Assert
        mockMvc.perform(MockMvcRequestBuilders
                .post("/api/v1/ai/analysis/analyze-instrument")
                .param("instrumentName", "TechCorp Stock")
                .param("instrumentDetails", "Technology company")
                .param("marketContext", "Tech sector is growing")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is(expectedAnalysis)));
    }

    @Test
    void analyzeInstrument_ShouldReturnBadRequest_WhenInstrumentNameIsMissing() throws Exception {
        // Act & Assert
        mockMvc.perform(MockMvcRequestBuilders
                .post("/api/v1/ai/analysis/analyze-instrument")
                .param("instrumentDetails", "Technology company")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isBadRequest());
    }

    @Test
    void compareInstruments_ShouldReturnOk_WhenInputIsValid() throws Exception {
        // Arrange
        String expectedComparison = "Comparison of instruments...";
        when(investmentAnalysisService.compareInstruments(anyList(), anyString(), anyString()))
                .thenReturn(expectedComparison);

        // Act & Assert
        mockMvc.perform(MockMvcRequestBuilders
                .post("/api/v1/ai/analysis/compare-instruments")
                .param("instrumentNames", "Stock A", "Stock B")
                .param("criteria", "risk and return")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is(expectedComparison)));
    }

    @Test
    void generateInvestmentStrategy_ShouldReturnOk_WhenInputIsValid() throws Exception {
        // Arrange
        String expectedStrategy = "Personalized investment strategy...";
        when(investmentAnalysisService.generateInvestmentStrategy(anyString(), anyString(), anyString()))
                .thenReturn(expectedStrategy);

        // Act & Assert
        mockMvc.perform(MockMvcRequestBuilders
                .post("/api/v1/ai/analysis/generate-strategy")
                .param("userProfile", "30 years old, $100k income")
                .param("riskTolerance", "moderate")
                .param("investmentHorizon", "10 years")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data", is(expectedStrategy)));
    }

    @Test
    @WithMockUser(roles = "ANONYMOUS")
    void analyzeInstrument_ShouldReturnUnauthorized_WhenNotAuthenticated() throws Exception {
        // Act & Assert
        mockMvc.perform(MockMvcRequestBuilders
                .post("/api/v1/ai/analysis/analyze-instrument")
                .param("instrumentName", "Test")
                .param("instrumentDetails", "Test")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isForbidden());
    }
}
