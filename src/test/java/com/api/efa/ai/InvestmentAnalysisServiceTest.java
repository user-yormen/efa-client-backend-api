package com.api.efa.ai;

import com.api.efa.ai.AiProperties;
import com.api.efa.ai.InvestmentAnalysisService;
import com.theokanning.openai.completion.chat.ChatCompletionResult;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.service.OpenAiService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class InvestmentAnalysisServiceTest {

    @Mock
    private OpenAiService openAiService;

    @Mock
    private AiProperties aiProperties;

    @InjectMocks
    private InvestmentAnalysisService investmentAnalysisService;

    @BeforeEach
    void setUp() {
        // Set up default properties
        when(aiProperties.getModel()).thenReturn("gpt-4");
        when(aiProperties.getTemperature()).thenReturn(0.7);
        when(aiProperties.getMaxTokens()).thenReturn(1000);
        when(aiProperties.isEnabled()).thenReturn(true);
    }

    @Test
    void analyzeInstrument_ShouldReturnAnalysis_WhenInputIsValid() {
        // Arrange
        String instrumentName = "TechCorp Stock";
        String instrumentDetails = "Technology company focused on AI and cloud computing";
        String marketContext = "Tech sector is growing at 5% annually";
        String expectedAnalysis = "Detailed analysis of TechCorp Stock...";

        when(openAiService.createChatCompletion(any()))
                .thenReturn(createMockCompletion(expectedAnalysis));

        // Act
        String result = investmentAnalysisService.analyzeInstrument(
                instrumentName, instrumentDetails, marketContext);

        // Assert
        assertNotNull(result);
        assertEquals(expectedAnalysis, result);
    }

    @Test
    void compareInstruments_ShouldReturnComparison_WhenInputIsValid() {
        // Arrange
        List<String> instrumentNames = List.of("Stock A", "Stock B", "Stock C");
        String criteria = "risk and return";
        String investorProfile = "Moderate risk tolerance, 5-year investment horizon";
        String expectedComparison = "Comparison of the provided instruments...";

        when(openAiService.createChatCompletion(any()))
                .thenReturn(createMockCompletion(expectedComparison));

        // Act
        String result = investmentAnalysisService.compareInstruments(
                instrumentNames, criteria, investorProfile);

        // Assert
        assertNotNull(result);
        assertEquals(expectedComparison, result);
    }

    @Test
    void generateInvestmentStrategy_ShouldReturnStrategy_WhenInputIsValid() {
        // Arrange
        String userProfile = "30 years old, $100k annual income, $50k savings";
        String riskTolerance = "moderate";
        String investmentHorizon = "10 years";
        String expectedStrategy = "Personalized investment strategy...";

        when(openAiService.createChatCompletion(any()))
                .thenReturn(createMockCompletion(expectedStrategy));

        // Act
        String result = investmentAnalysisService.generateInvestmentStrategy(
                userProfile, riskTolerance, investmentHorizon);

        // Assert
        assertNotNull(result);
        assertEquals(expectedStrategy, result);
    }

    @Test
    void analyzeInstrument_ShouldHandleError_WhenAIServiceFails() {
        // Arrange
        when(openAiService.createChatCompletion(any()))
                .thenThrow(new RuntimeException("AI service unavailable"));

        // Act & Assert
        assertThrows(RuntimeException.class, () ->
                investmentAnalysisService.analyzeInstrument("Test", "Details", "Context"));
    }

    @Test
    void analyzeInstrument_ShouldReturnEmpty_WhenAIIsDisabled() {
        // Arrange
        when(aiProperties.isEnabled()).thenReturn(false);
        
        // Act
        String result = investmentAnalysisService.analyzeInstrument(
                "Test", "Details", "Context");
        
        // Assert
        assertNotNull(result);
        assertTrue(result.contains("AI features are currently disabled"));
    }

    // Helper method to create a mock completion response
    private ChatCompletionResult createMockCompletion(String content) {
        ChatMessage message =
                new ChatMessage(
                        com.theokanning.openai.completion.chat.ChatMessageRole.ASSISTANT.value(), 
                        content);
                        
        com.theokanning.openai.completion.chat.ChatCompletionChoice choice = 
                new com.theokanning.openai.completion.chat.ChatCompletionChoice();
        choice.setMessage(message);
        
        ChatCompletionResult completion =
                new ChatCompletionResult();
        completion.setChoices(List.of(choice));
        
        return completion;
    }
}
