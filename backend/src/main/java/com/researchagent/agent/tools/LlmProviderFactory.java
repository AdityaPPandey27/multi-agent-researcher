package com.researchagent.agent.tools;

import com.researchagent.model.enums.ModelType;
import org.springframework.stereotype.Component;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

@Component
public class LlmProviderFactory {

    private final Map<ModelType, LlmProviderStrategy> strategies;

    public LlmProviderFactory(List<LlmProviderStrategy> strategyList) {
        strategies = new EnumMap<>(ModelType.class);
        for (LlmProviderStrategy strategy : strategyList) {
            strategies.put(strategy.getSupportedType(), strategy);
        }
    }

    public dev.langchain4j.model.chat.ChatLanguageModel getModel(ModelType type) {
        LlmProviderStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("Unsupported ModelType: " + type);
        }
        return strategy.getChatModel();
    }
}