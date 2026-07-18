package com.researchagent.agent;

import com.researchagent.agent.factcheck.FactCheckerAgent;
import com.researchagent.agent.research.ResearchAgent;
import com.researchagent.agent.summarize.SummarizerAgent;
import com.researchagent.agent.tools.WebSearchTool;
import dev.langchain4j.memory.chat.MessageWindowChatMemory;
import dev.langchain4j.model.chat.ChatLanguageModel;
import dev.langchain4j.service.AiServices;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AgentFactory {

    private final WebSearchTool webSearchTool;

    public ResearchAgent createResearchAgent(ChatLanguageModel chatLanguageModel) {
        return AiServices.builder(ResearchAgent.class)
                .chatLanguageModel(chatLanguageModel)
                .chatMemory(MessageWindowChatMemory.withMaxMessages(10))
                .tools(webSearchTool)
                .build();
    }

    public FactCheckerAgent createFactCheckerAgent(ChatLanguageModel chatLanguageModel) {
        return AiServices.builder(FactCheckerAgent.class)
                .chatLanguageModel(chatLanguageModel)
                // Fact checker is a single-pass extraction, memory is less critical here
                .build();
    }

    public SummarizerAgent createSummarizerAgent(ChatLanguageModel chatLanguageModel) {
        return AiServices.builder(SummarizerAgent.class)
                .chatLanguageModel(chatLanguageModel)
                .build();
    }
}