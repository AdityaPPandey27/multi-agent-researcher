package com.researchagent.agent.coordinator;

import com.researchagent.model.enums.JobStatus;
import lombok.Getter;
import org.springframework.context.ApplicationEvent;

@Getter
public class JobProgressEvent extends ApplicationEvent {
    
    private final String jobId;
    private final JobStatus status;
    private final String message;

    public JobProgressEvent(Object source, String jobId, JobStatus status, String message) {
        super(source);
        this.jobId = jobId;
        this.status = status;
        this.message = message;
    }
}