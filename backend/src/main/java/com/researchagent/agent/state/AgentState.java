package com.researchagent.agent.state;

import lombok.*;
import org.springframework.data.annotation.Id;
import org.springframework.data.redis.core.RedisHash;

import java.util.ArrayList;
import java.util.List;

@RedisHash("AgentState")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AgentState {

    @Id
    private String jobId; // Corresponds to ResearchJob UUID

    private String topic;
    
    @Builder.Default
    private List<String> rawScrapedData = new ArrayList<>();
    
    @Builder.Default
    private List<String> verifiedClaims = new ArrayList<>();
    
    @Builder.Default
    private List<String> visitedUrls = new ArrayList<>();
    
    @Builder.Default
    private Double currentConfidenceScore = 1.0;
}