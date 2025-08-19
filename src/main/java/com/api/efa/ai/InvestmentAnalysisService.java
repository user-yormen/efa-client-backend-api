package com.api.efa.ai;

import com.theokanning.openai.completion.chat.ChatCompletionRequest;
import com.theokanning.openai.completion.chat.ChatMessage;
import com.theokanning.openai.completion.chat.ChatMessageRole;
import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service for AI-powered investment analysis and recommendations.
 */
@Slf4j
@Service
@RequiredArgsConstructor
@Configuration
public class InvestmentAnalysisService {

    @Value("${openai.api-key}")
    private String openAiApiKey;

    @Value("${openai.model:gpt-4}")
    private String openAiModel;

    @Value("${openai.temperature:0.7}")
    private double temperature;

    @Value("${openai.max-tokens:1000}")
    private int maxTokens;

    /**
     * Analyze an investment instrument and provide AI-powered insights.
     *
     * @param instrumentName The name of the investment instrument
     * @param instrumentDetails Additional details about the instrument
     * @param marketContext Current market context or trends
     * @return AI-generated analysis and recommendations
     */
    public String analyzeInstrument(String instrumentName, String instrumentDetails, String marketContext) {
        try {
            OpenAiService service = new OpenAiService(openAiApiKey);

            String prompt = String.format("""
                    Analyze the following investment instrument and provide insights:
                    
                    Instrument Name: %s
                    
                    Details:
                    %s
                    
                    Market Context:
                    %s
                    
                    Please provide:
                    1. Risk assessment
                    2. Potential returns
                    3. Suitability for different investor profiles
                    4. Market position and competition
                    5. Any red flags or concerns
                    6. Overall recommendation
                    """, instrumentName, instrumentDetails, marketContext);

            ChatMessage systemMessage = new ChatMessage(ChatMessageRole.SYSTEM.value(), 
                "You are an expert investment analyst with deep knowledge of financial markets. " +
                "Provide clear, concise, and actionable investment analysis.");
                
            ChatMessage userMessage = new ChatMessage(ChatMessageRole.USER.value(), prompt);

            ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                    .model(openAiModel)
                    .temperature(temperature)
                    .maxTokens(maxTokens)
                    .messages(List.of(systemMessage, userMessage))
                    .build();

            String analysis = service.createChatCompletion(completionRequest)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();

            log.info("Generated investment analysis for instrument: {}", instrumentName);
            return analysis;
        } catch (Exception e) {
            log.error("Error generating investment analysis", e);
            throw new RuntimeException("Failed to generate investment analysis. Please try again later.", e);
        }
    }

    /**
     * Compare multiple investment instruments and recommend the best option.
     *
     * @param instrumentNames List of instrument names to compare
     * @param criteria Comparison criteria (e.g., risk, return, liquidity)
     * @param investorProfile Investor's risk profile and preferences
     * @return AI-generated comparison and recommendation
     */
    public String compareInstruments(List<String> instrumentNames, String criteria, String investorProfile) {
        try {
            OpenAiService service = new OpenAiService(openAiApiKey);

            String prompt = String.format("""
                    Compare the following investment instruments based on: %s
                    
                    Instruments: %s
                    
                    Investor Profile: %s
                    
                    Please provide:
                    1. A detailed comparison of each instrument
                    2. How each performs against the specified criteria
                    3. Best match for the investor profile
                    4. Potential risks and benefits of each option
                    5. Your final recommendation
                    """, criteria, String.join(", ", instrumentNames), investorProfile);

            ChatMessage systemMessage = new ChatMessage(ChatMessageRole.SYSTEM.value(), 
                "You are an expert financial advisor. Provide a clear comparison of investment " +
                "options and a well-reasoned recommendation based on the investor's profile.");
                
            ChatMessage userMessage = new ChatMessage(ChatMessageRole.USER.value(), prompt);

            ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                    .model(openAiModel)
                    .temperature(temperature)
                    .maxTokens(maxTokens)
                    .messages(List.of(systemMessage, userMessage))
                    .build();

            String comparison = service.createChatCompletion(completionRequest)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();

            log.info("Generated comparison for {} instruments", instrumentNames.size());
            return comparison;
        } catch (Exception e) {
            log.error("Error comparing investment instruments", e);
            throw new RuntimeException("Failed to compare investment instruments. Please try again later.", e);
        }
    }

    /**
     * Generate a personalized investment strategy based on user profile and goals.
     *
     * @param userProfile User's financial situation and goals
     * @param riskTolerance User's risk tolerance (conservative, moderate, aggressive)
     * @param investmentHorizon Investment time horizon
     * @return AI-generated investment strategy
     */
    public String generateInvestmentStrategy(String userProfile, String riskTolerance, String investmentHorizon) {
        try {
            OpenAiService service = new OpenAiService(openAiApiKey);

            String prompt = String.format("""
                    Generate a personalized investment strategy with the following details:
                    
                    User Profile:
                    %s
                    
                    Risk Tolerance: %s
                    Investment Horizon: %s
                    
                    Please provide:
                    1. Asset allocation recommendations
                    2. Specific investment types to consider
                    3. Risk management strategies
                    4. Expected returns and volatility
                    5. Rebalancing strategy
                    6. Any additional considerations
                    """, userProfile, riskTolerance, investmentHorizon);

            ChatMessage systemMessage = new ChatMessage(ChatMessageRole.SYSTEM.value(), 
                "You are a certified financial planner. Create a personalized investment strategy " +
                "that aligns with the user's profile, risk tolerance, and investment horizon.");
                
            ChatMessage userMessage = new ChatMessage(ChatMessageRole.USER.value(), prompt);

            ChatCompletionRequest completionRequest = ChatCompletionRequest.builder()
                    .model(openAiModel)
                    .temperature(temperature)
                    .maxTokens(maxTokens)
                    .messages(List.of(systemMessage, userMessage))
                    .build();

            String strategy = service.createChatCompletion(completionRequest)
                    .getChoices()
                    .get(0)
                    .getMessage()
                    .getContent();

            log.info("Generated investment strategy for user profile");
            return strategy;
        } catch (Exception e) {
            log.error("Error generating investment strategy", e);
            throw new RuntimeException("Failed to generate investment strategy. Please try again later.", e);
        }
    }
}
