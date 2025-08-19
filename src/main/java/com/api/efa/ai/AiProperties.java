package com.api.efa.ai;

import lombok.Data;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration properties for AI services.
 */
@Data
@Configuration
@ConfigurationProperties(prefix = "openai")
public class AiProperties {
    /**
     * OpenAI API key for authentication.
     */
    private String apiKey;
    
    /**
     * The AI model to use for completions.
     */
    private String model = "gpt-4";
    
    /**
     * Controls randomness in the AI's responses (0.0 to 1.0).
     */
    private double temperature = 0.7;
    
    /**
     * Maximum number of tokens to generate in a response.
     */
    private int maxTokens = 1000;
    
    /**
     * Whether AI features are enabled.
     */
    private boolean enabled = true;
    
    /**
     * Maximum number of instruments to compare at once.
     */
    private int maxInstrumentsToCompare = 5;
    
    /**
     * Maximum length of analysis responses in characters.
     */
    private int maxResponseLength = 10000;
}
