package com.api.efa.ai;

import com.theokanning.openai.service.OpenAiService;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Configuration for AI services.
 */
@Configuration
@EnableConfigurationProperties(AiProperties.class)
@RequiredArgsConstructor
public class AiConfig {

    private final AiProperties aiProperties;

    /**
     * Creates and configures the OpenAiService bean.
     *
     * @return Configured OpenAiService instance
     */
    @Bean
    public OpenAiService openAiService() {
        return new OpenAiService(aiProperties.getApiKey());
    }
}
