package com.vupico.llmgateway.provider.local;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class LocalStubLlmServiceTest {

    private LocalStubLlmService localStubLlmService;

    @BeforeEach
    void setUp() {
        localStubLlmService = new LocalStubLlmService();
    }

    @Test
    void testGenerate_WithValidPrompt() {
        String prompt = "What is Spring AI?";
        String response = localStubLlmService.generate(prompt);

        assertNotNull(response);
        assertTrue(response.contains(prompt));
        assertTrue(response.contains("stub response"));
    }

    @Test
    void testGenerate_WithEmptyPrompt() {
        String prompt = "";
        String response = localStubLlmService.generate(prompt);

        assertNotNull(response);
        assertTrue(response.contains("stub response"));
    }

    @Test
    void testGenerate_WithNullPrompt() {
        String response = localStubLlmService.generate(null);

        assertNotNull(response);
        assertTrue(response.contains("stub response"));
    }

    @Test
    void testGenerate_WithSpecialCharacters() {
        String prompt = "Test with special chars: !@#$%^&*()";
        String response = localStubLlmService.generate(prompt);

        assertNotNull(response);
        assertTrue(response.contains(prompt));
    }
}

