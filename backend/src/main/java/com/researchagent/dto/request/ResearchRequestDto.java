package com.researchagent.dto.request;

import com.researchagent.model.enums.ModelType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class ResearchRequestDto {
    
    @NotBlank(message = "Topic cannot be blank")
    private String topic;

    @NotNull(message = "Model type must be provided (OPENAI or OLLAMA)")
    private ModelType modelType;
}