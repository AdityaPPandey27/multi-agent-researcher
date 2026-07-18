package com.researchagent.agent.tools;

import com.researchagent.model.enums.ModelType;
import dev.langchain4j.model.chat.ChatLanguageModel;

public interface LlmProviderStrategy {
    ChatLanguageModel getChatModel();
    ModelType getSupportedType();
}