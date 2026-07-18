package com.researchagent.agent.factcheck;

import dev.langchain4j.model.output.structured.Description;
import java.util.List;

public record FactCheckResult(
    @Description("A list of factual claims that were successfully verified against the provided source data. Exclude false or unverified claims.")
    List<String> verifiedClaims,
    
    @Description("A confidence score between 0.0 and 1.0 representing how well the source data supports the topic.")
    Double confidenceScore
) {}