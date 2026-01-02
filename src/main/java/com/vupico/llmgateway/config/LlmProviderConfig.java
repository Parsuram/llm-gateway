package com.vupico.llmgateway.config;

import com.vupico.llmgateway.core.LlmService;
import com.vupico.llmgateway.exception.LlmProviderNotConfiguredException;
import com.vupico.llmgateway.provider.local.LocalStubLlmService;
import com.vupico.llmgateway.provider.openai.OpenAiLlmService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Primary;

/**
 * Configuration class for LLM provider selection.
 * Selects the appropriate LlmService implementation based on configuration.
 */
@Configuration
public class LlmProviderConfig {

    @Value("${llm.provider:local}")
    private String provider;

    /**
     * Creates the primary LlmService bean based on the configured provider.
     * 
     * @param openAiLlmService the OpenAI implementation
     * @param localStubLlmService the local stub implementation
     * @return the configured LlmService implementation
     */
    @Bean
    @Primary
    public LlmService llmService(OpenAiLlmService openAiLlmService, 
                                 LocalStubLlmService localStubLlmService) {
        return switch (provider.toLowerCase()) {
            case "openai" -> openAiLlmService;
            case "local" -> localStubLlmService;
            default -> throw new LlmProviderNotConfiguredException(
                "Invalid LLM provider configured: '" + provider + "'. " +
                "Supported providers are: 'openai', 'local'");
        };
    }
}

