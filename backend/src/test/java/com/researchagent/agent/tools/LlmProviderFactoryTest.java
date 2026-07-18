package com.researchagent.agent.tools;

import com.researchagent.model.enums.ModelType;
import dev.langchain4j.model.chat.ChatLanguageModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Arrays;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class LlmProviderFactoryTest {

    @Mock
    private LlmProviderStrategy openAiStrategy;

    @Mock
    private LlmProviderStrategy ollamaStrategy;

    @Mock
    private ChatLanguageModel mockChatModel;

    private LlmProviderFactory factory;

    @BeforeEach
    void setUp() {
        when(openAiStrategy.getSupportedType()).thenReturn(ModelType.OPENAI);
        when(ollamaStrategy.getSupportedType()).thenReturn(ModelType.OLLAMA);

        factory = new LlmProviderFactory(Arrays.asList(openAiStrategy, ollamaStrategy));
    }

    @Test
    void shouldReturnOpenAiModel_WhenOpenAiRequested() {
        when(openAiStrategy.getChatModel()).thenReturn(mockChatModel);
        
        ChatLanguageModel result = factory.getModel(ModelType.OPENAI);
        
        assertNotNull(result);
        assertEquals(mockChatModel, result);
    }

    @Test
    void shouldReturnOllamaModel_WhenOllamaRequested() {
        when(ollamaStrategy.getChatModel()).thenReturn(mockChatModel);
        
        ChatLanguageModel result = factory.getModel(ModelType.OLLAMA);
        
        assertNotNull(result);
        assertEquals(mockChatModel, result);
    }
}