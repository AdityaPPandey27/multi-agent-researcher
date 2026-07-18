package com.researchagent.controller;

import com.researchagent.agent.coordinator.CoordinatorWorkflow;
import com.researchagent.dto.request.ResearchRequestDto;
import com.researchagent.dto.response.JobResponseDto;
import com.researchagent.model.entity.ResearchJob;
import com.researchagent.service.JobManagementService;
import com.researchagent.service.SseNotificationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Flux;

@RestController
@RequestMapping("/api/v1/jobs")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class AgentWorkflowController {

    private final JobManagementService jobManagementService;
    private final CoordinatorWorkflow coordinatorWorkflow;
    private final SseNotificationService sseNotificationService;

    @PostMapping
    public ResponseEntity<JobResponseDto> startResearchJob(@Valid @RequestBody ResearchRequestDto request) {
        // 1. Create initial job in DB
        ResearchJob job = jobManagementService.createJob(request.getTopic(), request.getModelType());
        String jobId = job.getId().toString();

        // 2. Trigger the async workflow using Virtual Threads
        coordinatorWorkflow.executeWorkflow(jobId, request.getModelType());

        // 3. Return the Job ID immediately so the frontend can subscribe
        return ResponseEntity.ok(JobResponseDto.builder()
                .jobId(jobId)
                .topic(job.getTopic())
                .status(job.getStatus())
                .message("Job initialized and queued for execution.")
                .build());
    }

    @GetMapping(value = "/{jobId}/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public Flux<ServerSentEvent<JobResponseDto>> streamJobProgress(@PathVariable String jobId) {
        return sseNotificationService.subscribeToJob(jobId);
    }
}