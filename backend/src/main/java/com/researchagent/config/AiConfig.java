package com.researchagent.config;

import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.model.ollama.OllamaChatModel;
import dev.langchain4j.model.openai.OpenAiChatModel;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Duration;

@Configuration
public class AiConfig {

    @Value("${app.ai.openai.api-key}")
    private String openAiApiKey;

    @Value("${app.ai.openai.model}")
    private String openAiModelName;

    @Value("${app.ai.openai.timeout-seconds}")
    private Integer openAiTimeout;

    @Value("${app.ai.ollama.base-url}")
    private String ollamaBaseUrl;

    @Value("${app.ai.ollama.model}")
    private String ollamaModelName;

    @Value("${app.ai.ollama.timeout-seconds}")
    private Integer ollamaTimeout;

    @Bean("openAiChatModel")
    public ChatLanguageModel openAiChatModel() {
        return OpenAiChatModel.builder()
                .apiKey(openAiApiKey)
                .modelName(openAiModelName)
                .timeout(Duration.ofSeconds(openAiTimeout))
                .logRequests(true)
                .logResponses(true)
                .build();
    }

    @Bean("ollamaChatModel")
    public ChatLanguageModel ollamaChatModel() {
        // TRICK: We use the OpenAiChatModel class, but point it to our local Ollama!
        // This forces LangChain4j to allow tool calling for our autonomous agents.
        return OpenAiChatModel.builder()
                .apiKey("local-ollama") // The API key is ignored by Ollama, but required by this builder
                .baseUrl(ollamaBaseUrl + "/v1") // We append /v1 to reach Ollama's OpenAI-compatible endpoint
                .modelName("llama3.1") // Force the use of the tool-capable Llama 3.1 model
                .timeout(Duration.ofSeconds(ollamaTimeout))
                .logRequests(true)
                .logResponses(true)
                .build();
    }
}