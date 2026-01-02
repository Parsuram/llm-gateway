package com.vupico.llmgateway.provider.openai;

import com.vupico.llmgateway.core.LlmService;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.stereotype.Service;

/**
 * OpenAI implementation of the LlmService interface.
 * Uses Spring AI's ChatClient to interact with OpenAI API.
 */
@Service
public class OpenAiLlmService implements LlmService {

    private final ChatClient chatClient;

    public OpenAiLlmService(ChatClient chatClient) {
        this.chatClient = chatClient;
    }

    @Override
    public String generate(String prompt) {
        return chatClient.call(new Prompt(prompt)).getResult().getOutput().getContent();
    }
}

