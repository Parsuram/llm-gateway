package com.vupico.llmgateway.core;

/**
 * Interface for LLM (Large Language Model) services.
 * Provides a unified abstraction for different LLM providers.
 */
public interface LlmService {
    
    /**
     * Generates a response based on the given prompt.
     * 
     * @param prompt the input prompt for text generation
     * @return the generated text response
     */
    String generate(String prompt);
}

