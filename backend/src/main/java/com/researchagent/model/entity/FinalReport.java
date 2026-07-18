package com.researchagent.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Table(name = "final_reports")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinalReport {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(columnDefinition = "TEXT", nullable = false)
    private String markdownContent;

    @Column(nullable = false)
    private Double confidenceScore;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "report_citations", joinColumns = @JoinColumn(name = "report_id"))
    @Column(name = "url", length = 1000)
    @Builder.Default
    private List<String> citations = new ArrayList<>();

    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;
}