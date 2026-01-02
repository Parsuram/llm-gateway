package com.vupico.llmgateway.api;

import com.vupico.llmgateway.core.LlmService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(GenerateController.class)
class GenerateControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private LlmService llmService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGenerate_Success() throws Exception {
        String prompt = "What is Spring AI?";
        String expectedResponse = "Spring AI is a framework for building AI applications.";

        when(llmService.generate(prompt)).thenReturn(expectedResponse);

        GenerateController.GenerateRequest request = new GenerateController.GenerateRequest();
        request.setPrompt(prompt);

        mockMvc.perform(post("/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.response").value(expectedResponse));
    }

    @Test
    void testGenerate_EmptyPrompt() throws Exception {
        String prompt = "";
        String expectedResponse = "Response for empty prompt";

        when(llmService.generate(prompt)).thenReturn(expectedResponse);

        GenerateController.GenerateRequest request = new GenerateController.GenerateRequest();
        request.setPrompt(prompt);

        mockMvc.perform(post("/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value(expectedResponse));
    }

    @Test
    void testGenerate_LongPrompt() throws Exception {
        String prompt = "A".repeat(1000);
        String expectedResponse = "Response for long prompt";

        when(llmService.generate(anyString())).thenReturn(expectedResponse);

        GenerateController.GenerateRequest request = new GenerateController.GenerateRequest();
        request.setPrompt(prompt);

        mockMvc.perform(post("/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value(expectedResponse));
    }

    @Test
    void testGenerate_MissingPrompt() throws Exception {
        GenerateController.GenerateRequest request = new GenerateController.GenerateRequest();
        // prompt is null

        mockMvc.perform(post("/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk()); // Service will handle null prompt
    }
}

