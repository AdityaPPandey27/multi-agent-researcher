package com.researchagent.service;

import com.researchagent.agent.coordinator.JobProgressEvent;
import com.researchagent.dto.response.JobResponseDto;
import com.researchagent.model.enums.JobStatus;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.event.EventListener;
import org.springframework.http.codec.ServerSentEvent;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Sinks;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Slf4j
@Service
public class SseNotificationService {

    private final Map<String, Sinks.Many<JobResponseDto>> sinks = new ConcurrentHashMap<>();

    @EventListener
    public void onJobProgressEvent(JobProgressEvent event) {
        String jobId = event.getJobId();
        
        // FIX: Create the sink immediately with "replay().latest()" 
        // so if the UI connects late, it instantly receives this dropped event.
        Sinks.Many<JobResponseDto> sink = sinks.computeIfAbsent(jobId, id -> 
            Sinks.many().replay().latest()
        );
        
        JobResponseDto payload = JobResponseDto.builder()
                .jobId(jobId)
                .status(event.getStatus())
                .message(event.getMessage())
                .build();

        sink.tryEmitNext(payload);

        // Terminate the stream cleanly if the job is finished or failed
        if (event.getStatus() == JobStatus.COMPLETED || event.getStatus() == JobStatus.FAILED) {
            sink.tryEmitComplete();
            sinks.remove(jobId);
            log.info("Closed SSE stream for Job ID: {}", jobId);
        }
    }

    public Flux<ServerSentEvent<JobResponseDto>> subscribeToJob(String jobId) {
        // Ensure the frontend connects to the same replay sink
        Sinks.Many<JobResponseDto> sink = sinks.computeIfAbsent(jobId, id -> 
            Sinks.many().replay().latest()
        );

        return sink.asFlux()
                .map(data -> ServerSentEvent.<JobResponseDto>builder()
                        .id(data.getJobId())
                        .event("job-progress")
                        .data(data)
                        .build())
                .doOnCancel(() -> log.info("Client disconnected from Job ID: {}", jobId));
    }
}