package com.researchagent.agent.coordinator;

import com.researchagent.agent.AgentFactory;
import com.researchagent.agent.factcheck.FactCheckResult;
import com.researchagent.agent.factcheck.FactCheckerAgent;
import com.researchagent.agent.research.ResearchAgent;
import com.researchagent.agent.state.AgentState;
import com.researchagent.agent.summarize.SummarizerAgent;
import com.researchagent.agent.tools.LlmProviderFactory;
import com.researchagent.model.entity.FinalReport;
import com.researchagent.model.enums.JobStatus;
import com.researchagent.model.enums.ModelType;
import com.researchagent.repository.redis.AgentStateRepository;
import com.researchagent.service.JobManagementService;
import dev.langchain4j.model.chat.ChatLanguageModel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Slf4j
@Service
@RequiredArgsConstructor
public class CoordinatorWorkflow {

    private final JobManagementService jobManagementService;
    private final LlmProviderFactory llmProviderFactory;
    private final AgentFactory agentFactory;
    private final AgentStateRepository stateRepository;
    private final ApplicationEventPublisher eventPublisher;

    @Async
    public void executeWorkflow(String jobId, ModelType modelType) {
        log.info("Starting multi-agent workflow for Job ID: {}", jobId);
        
        try {
            // 1. Fetch current runtime state from Redis
            AgentState state = stateRepository.findById(jobId)
                    .orElseThrow(() -> new IllegalStateException("State not found in Redis for Job ID: " + jobId));

            // 2. Resolve the dynamic model selection requested by the user
            ChatLanguageModel chatModel = llmProviderFactory.getModel(modelType);

            // ==========================================
            // STEP 1: RESEARCH AGENT EXECUTION
            // ==========================================
            updateProgress(jobId, JobStatus.RESEARCHING, "Research Agent initialized. Crawling the web and compiling raw intelligence...");
            
            ResearchAgent researchAgent = agentFactory.createResearchAgent(chatModel);
            String rawResearchOutput = researchAgent.conductResearch(state.getTopic());
            
            // Extract visited URLs using a simple regex match out of the agent output text
            List<String> discoveredUrls = extractUrls(rawResearchOutput);
            
            state.getRawScrapedData().add(rawResearchOutput);
            state.setVisitedUrls(discoveredUrls);
            stateRepository.save(state);

            // ==========================================
            // STEP 2: FACT CHECKER AGENT EXECUTION
            // ==========================================
            updateProgress(jobId, JobStatus.FACT_CHECKING, "Fact Checker Agent executing. Isolating valid claims and calculating confidence analytics...");
            
            FactCheckerAgent factCheckerAgent = agentFactory.createFactCheckerAgent(chatModel);
            FactCheckResult factCheckResult = factCheckerAgent.verifyInformation(state.getTopic(), rawResearchOutput);
            
            state.setVerifiedClaims(factCheckResult.verifiedClaims());
            state.setCurrentConfidenceScore(factCheckResult.confidenceScore());
            stateRepository.save(state);

            // ==========================================
            // STEP 3: SUMMARIZER AGENT EXECUTION
            // ==========================================
            updateProgress(jobId, JobStatus.SUMMARIZING, "Summarizer Agent executing. Compiling high-fidelity Markdown report and embedding citations...");
            
            SummarizerAgent summarizerAgent = agentFactory.createSummarizerAgent(chatModel);
            
            // Format verified claims as a bulleted string payload for the Summarizer prompt input context
            String formattedClaims = String.join("\n- ", factCheckResult.verifiedClaims());
            String finalMarkdownReport = summarizerAgent.generateReport(state.getTopic(), "- " + formattedClaims);

            // ==========================================
            // STEP 4: PERSISTENCE & WORKFLOW COMPLETION
            // ==========================================
            FinalReport reportEntity = FinalReport.builder()
                    .markdownContent(finalMarkdownReport)
                    .confidenceScore(factCheckResult.confidenceScore())
                    .citations(discoveredUrls)
                    .build();

            jobManagementService.saveFinalReport(jobId, reportEntity);
            updateProgress(jobId, JobStatus.COMPLETED, "Workflow complete. Final industry-level report fully cataloged.");

        } catch (Exception e) {
            log.error("Fatal exception interrupted agent loop for Job ID: {}", jobId, e);
            jobManagementService.markJobFailed(jobId, e.getMessage());
            eventPublisher.publishEvent(new JobProgressEvent(this, jobId, JobStatus.FAILED, "Workflow tracking execution broken: " + e.getMessage()));
        }
    }

    private void updateProgress(String jobId, JobStatus status, String message) {
        jobManagementService.updateJobStatus(jobId, status);
        eventPublisher.publishEvent(new JobProgressEvent(this, jobId, status, message));
    }

    private List<String> extractUrls(String text) {
        List<String> containedUrls = new ArrayList<>();
        String urlRegex = "((https?|ftp|file)://[-a-zA-Z0-9+&@#/%?=~_|!:,.;]*[-a-zA-Z0-9+&@#/%=~_|])";
        Pattern pattern = Pattern.compile(urlRegex, Pattern.CASE_INSENSITIVE);
        Matcher urlMatcher = pattern.matcher(text);

        while (urlMatcher.find()) {
            String url = text.substring(urlMatcher.start(0), urlMatcher.end(0));
            if (!containedUrls.contains(url)) {
                containedUrls.add(url);
            }
        }
        // Fallback placeholder if agent completely failed to reference raw URLs in text blocks
        if (containedUrls.isEmpty()) {
            containedUrls.add("https://lite.duckduckgo.com");
        }
        return containedUrls;
    }
}