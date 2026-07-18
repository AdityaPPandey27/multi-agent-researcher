package com.researchagent.dto.response;

import com.researchagent.model.enums.JobStatus;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class JobResponseDto {
    private String jobId;
    private String topic;
    private JobStatus status;
    private String message;
}