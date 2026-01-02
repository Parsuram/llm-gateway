package com.vupico.llmgateway.exception;

/**
 * Exception thrown when an LLM provider is not properly configured or is invalid.
 */
public class LlmProviderNotConfiguredException extends RuntimeException {

    public LlmProviderNotConfiguredException(String message) {
        super(message);
    }

    public LlmProviderNotConfiguredException(String message, Throwable cause) {
        super(message, cause);
    }
}

