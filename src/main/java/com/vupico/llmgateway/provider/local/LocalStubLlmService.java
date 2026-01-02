package com.vupico.llmgateway.provider.local;

import com.vupico.llmgateway.core.LlmService;
import org.springframework.stereotype.Service;

/**
 * Local stub implementation of the LlmService interface.
 * Returns a mock response for testing purposes without calling any external API.
 */
@Service
public class LocalStubLlmService implements LlmService {

    @Override
    public String generate(String prompt) {
        return String.format("This is a stub response for prompt: '%s'. " +
                "In a real implementation, this would call a local LLM model.", prompt);
    }
}

