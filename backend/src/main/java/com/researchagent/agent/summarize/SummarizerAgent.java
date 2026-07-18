package com.researchagent.agent.summarize;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.V;

public interface SummarizerAgent {

    @SystemMessage({
        "You are an expert Summarizer and Technical Writer Agent.",
        "You will receive a list of verified claims regarding a specific topic.",
        "Your task is to write a highly structured, professional report in Markdown format.",
        "Use headers, bullet points, and bold text for readability.",
        "Do not include information that is not present in the verified claims.",
        "Do NOT output anything other than the Markdown report."
    })
    @UserMessage("Write a report on the Topic: {{topic}}\n\nUsing ONLY these Verified Claims:\n{{verifiedClaims}}")
    String generateReport(@V("topic") String topic, @V("verifiedClaims") String verifiedClaims);
}