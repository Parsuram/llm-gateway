package com.vupico.llmgateway.api;

import com.vupico.llmgateway.core.LlmService;
import org.springframework.web.bind.annotation.*;

/**
 * REST controller for LLM text generation.
 */
@RestController
@RequestMapping("/")
public class GenerateController {

    private final LlmService llmService;

    public GenerateController(LlmService llmService) {
        this.llmService = llmService;
    }

    /**
     * POST endpoint for generating text based on a prompt.
     * 
     * @param request the request containing the prompt
     * @return the response containing the generated text
     */
    @PostMapping("/generate")
    public GenerateResponse generate(@RequestBody GenerateRequest request) {
        String response = llmService.generate(request.getPrompt());
        return new GenerateResponse(response);
    }

    /**
     * Request DTO for the generate endpoint.
     */
    public static class GenerateRequest {
        private String prompt;

        public String getPrompt() {
            return prompt;
        }

        public void setPrompt(String prompt) {
            this.prompt = prompt;
        }
    }

    /**
     * Response DTO for the generate endpoint.
     */
    public static class GenerateResponse {
        private String response;

        public GenerateResponse(String response) {
            this.response = response;
        }

        public String getResponse() {
            return response;
        }

        public void setResponse(String response) {
            this.response = response;
        }
    }
}

