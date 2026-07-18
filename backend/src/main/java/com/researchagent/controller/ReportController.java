package com.researchagent.controller;

import com.researchagent.dto.response.ReportResponseDto;
import com.researchagent.model.entity.FinalReport;
import com.researchagent.model.entity.ResearchJob;
import com.researchagent.service.JobManagementService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/reports")
@RequiredArgsConstructor
@CrossOrigin(origins = "http://localhost:3000")
public class ReportController {

    private final JobManagementService jobManagementService;

    @GetMapping("/{jobId}")
    public ResponseEntity<ReportResponseDto> getReportByJobId(@PathVariable String jobId) {
        ResearchJob job = jobManagementService.getJob(jobId);
        
        FinalReport report = job.getFinalReport();
        if (report == null) {
            return ResponseEntity.notFound().build();
        }

        ReportResponseDto response = ReportResponseDto.builder()
                .reportId(report.getId())
                .markdownContent(report.getMarkdownContent())
                .confidenceScore(report.getConfidenceScore())
                .citations(report.getCitations())
                .generatedAt(report.getCreatedAt())
                .build();

        return ResponseEntity.ok(response);
    }
}