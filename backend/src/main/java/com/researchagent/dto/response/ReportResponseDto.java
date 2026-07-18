package com.researchagent.dto.response;

import lombok.Builder;
import lombok.Data;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Data
@Builder
public class ReportResponseDto {
    private UUID reportId;
    private String markdownContent;
    private Double confidenceScore;
    private List<String> citations;
    private LocalDateTime generatedAt;
}