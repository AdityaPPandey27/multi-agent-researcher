package com.researchagent.agent.research;

import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;

public interface ResearchAgent {

    @SystemMessage({
        "You are an expert Research Agent.",
        "Your goal is to gather extensive, accurate information on the user's topic.",
        "You must use the provided tools to search the web for URLs, and then scrape those URLs.",
        "Synthesize the raw findings into a detailed, comprehensive text.",
        "Ensure you include the source URLs you visited in your response."
    })
    String conductResearch(@UserMessage String topic);
}