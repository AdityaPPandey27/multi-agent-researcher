package com.researchagent.agent.tools;

import com.researchagent.model.enums.ModelType;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.stereotype.Component;

@Component
public class OpenAiStrategy implements LlmProviderStrategy {

    private final ChatLanguageModel chatLanguageModel;

    public OpenAiStrategy(@Qualifier("openAiChatModel") ChatLanguageModel chatLanguageModel) {
        this.chatLanguageModel = chatLanguageModel;
    }

    @Override
    public ChatLanguageModel getChatModel() {
        return chatLanguageModel;
    }

    @Override
    public ModelType getSupportedType() {
        return ModelType.OPENAI;
    }
}