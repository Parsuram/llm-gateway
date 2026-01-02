package com.vupico.llmgateway.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.vupico.llmgateway.api.GenerateController;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("local")
class LlmGatewayIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void testGenerateEndpoint_Integration() throws Exception {
        GenerateController.GenerateRequest request = new GenerateController.GenerateRequest();
        request.setPrompt("What is Spring AI?");

        mockMvc.perform(post("/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(content().contentType(MediaType.APPLICATION_JSON))
                .andExpect(jsonPath("$.response").exists())
                .andExpect(jsonPath("$.response").isString());
    }

    @Test
    void testGenerateEndpoint_WithLocalProvider() throws Exception {
        GenerateController.GenerateRequest request = new GenerateController.GenerateRequest();
        request.setPrompt("Test prompt");

        mockMvc.perform(post("/generate")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.response").value(org.hamcrest.Matchers.containsString("stub response")));
    }
}

