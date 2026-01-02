package com.vupico.llmgateway.config;

import com.vupico.llmgateway.core.LlmService;
import com.vupico.llmgateway.exception.LlmProviderNotConfiguredException;
import com.vupico.llmgateway.provider.local.LocalStubLlmService;
import com.vupico.llmgateway.provider.openai.OpenAiLlmService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static org.junit.jupiter.api.Assertions.*;

@ExtendWith(MockitoExtension.class)
class LlmProviderConfigTest {

    @Mock
    private OpenAiLlmService openAiLlmService;

    @Mock
    private LocalStubLlmService localStubLlmService;

    private LlmProviderConfig config;

    @BeforeEach
    void setUp() {
        config = new LlmProviderConfig();
    }

    @Test
    void testLlmService_WithLocalProvider() {
        ReflectionTestUtils.setField(config, "provider", "local");

        LlmService result = config.llmService(openAiLlmService, localStubLlmService);

        assertNotNull(result);
        assertEquals(localStubLlmService, result);
    }

    @Test
    void testLlmService_WithOpenAiProvider() {
        ReflectionTestUtils.setField(config, "provider", "openai");

        LlmService result = config.llmService(openAiLlmService, localStubLlmService);

        assertNotNull(result);
        assertEquals(openAiLlmService, result);
    }

    @Test
    void testLlmService_WithOpenAiProvider_CaseInsensitive() {
        ReflectionTestUtils.setField(config, "provider", "OPENAI");

        LlmService result = config.llmService(openAiLlmService, localStubLlmService);

        assertNotNull(result);
        assertEquals(openAiLlmService, result);
    }

    @Test
    void testLlmService_WithLocalProvider_CaseInsensitive() {
        ReflectionTestUtils.setField(config, "provider", "LOCAL");

        LlmService result = config.llmService(openAiLlmService, localStubLlmService);

        assertNotNull(result);
        assertEquals(localStubLlmService, result);
    }

    @Test
    void testLlmService_WithInvalidProvider_ThrowsException() {
        ReflectionTestUtils.setField(config, "provider", "invalid");

        LlmProviderNotConfiguredException exception = assertThrows(
            LlmProviderNotConfiguredException.class,
            () -> config.llmService(openAiLlmService, localStubLlmService)
        );

        assertTrue(exception.getMessage().contains("Invalid LLM provider configured"));
        assertTrue(exception.getMessage().contains("invalid"));
    }

    @Test
    void testLlmService_WithNullProvider_ThrowsException() {
        ReflectionTestUtils.setField(config, "provider", null);

        LlmProviderNotConfiguredException exception = assertThrows(
            LlmProviderNotConfiguredException.class,
            () -> config.llmService(openAiLlmService, localStubLlmService)
        );

        assertNotNull(exception);
    }

    @Test
    void testLlmService_WithEmptyProvider_ThrowsException() {
        ReflectionTestUtils.setField(config, "provider", "");

        LlmProviderNotConfiguredException exception = assertThrows(
            LlmProviderNotConfiguredException.class,
            () -> config.llmService(openAiLlmService, localStubLlmService)
        );

        assertTrue(exception.getMessage().contains("Invalid LLM provider configured"));
    }
}

