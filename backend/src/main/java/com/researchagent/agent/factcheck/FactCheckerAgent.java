package com.researchagent.agent.factcheck;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface FactCheckerAgent {

    @SystemMessage({
        "You are a strict and objective Fact Checker Agent.",
        "You will be given a topic and raw scraped data.",
        "Your job is to identify actionable, factual claims from the raw data that are directly relevant to the topic.",
        "Discard any opinions, hallucinated information, or irrelevant fluff.",
        "Assign a confidence score (0.0 to 1.0) based on the quality and consistency of the scraped data.",
        "CRITICAL INSTRUCTION: You must respond with raw, valid JSON only. Do not use Markdown formatting like ```json. Do not add any conversational text before or after the JSON."
    })
    @UserMessage("Please verify claims for the following Topic: {{topic}}\n\nRaw Scraped Data:\n{{scrapedData}}")
    FactCheckResult verifyInformation(@V("topic") String topic, @V("scrapedData") String scrapedData);
}