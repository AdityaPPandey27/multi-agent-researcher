package com.researchagent.service;

import com.researchagent.agent.state.AgentState;
import com.researchagent.model.entity.FinalReport;
import com.researchagent.model.entity.ResearchJob;
import com.researchagent.model.enums.JobStatus;
import com.researchagent.model.enums.ModelType;
import com.researchagent.repository.jpa.ResearchJobRepository;
import com.researchagent.repository.redis.AgentStateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class JobManagementService {

    private final ResearchJobRepository jobRepository;
    private final AgentStateRepository stateRepository;

    @Transactional
    public ResearchJob createJob(String topic, ModelType modelType) {
        ResearchJob job = ResearchJob.builder()
                .topic(topic)
                .modelType(modelType)
                .status(JobStatus.PENDING)
                .build();
        
        ResearchJob savedJob = jobRepository.save(job);
        
        // Initialize the shared state in Redis for the agents
        AgentState initialState = AgentState.builder()
                .jobId(savedJob.getId().toString())
                .topic(topic)
                .build();
        
        stateRepository.save(initialState);
        log.info("Created new research job with ID: {}", savedJob.getId());
        
        return savedJob;
    }

    @Transactional
    public void updateJobStatus(String jobId, JobStatus newStatus) {
        UUID id = UUID.fromString(jobId);
        jobRepository.findById(id).ifPresent(job -> {
            job.setStatus(newStatus);
            jobRepository.save(job);
            log.info("Updated job {} to status: {}", jobId, newStatus);
        });
    }

    @Transactional
    public void markJobFailed(String jobId, String errorMessage) {
        UUID id = UUID.fromString(jobId);
        jobRepository.findById(id).ifPresent(job -> {
            job.setStatus(JobStatus.FAILED);
            job.setErrorMessage(errorMessage);
            jobRepository.save(job);
            log.error("Job {} failed with error: {}", jobId, errorMessage);
        });
    }

    @Transactional
    public void saveFinalReport(String jobId, FinalReport report) {
        UUID id = UUID.fromString(jobId);
        jobRepository.findById(id).ifPresent(job -> {
            job.setFinalReport(report);
            job.setStatus(JobStatus.COMPLETED);
            jobRepository.save(job);
            log.info("Saved final report and completed job {}", jobId);
            
            // Clean up Redis state since the job is done
            stateRepository.deleteById(jobId);
        });
    }

    public ResearchJob getJob(String jobId) {
        return jobRepository.findById(UUID.fromString(jobId))
                .orElseThrow(() -> new IllegalArgumentException("Job not found: " + jobId));
    }
}