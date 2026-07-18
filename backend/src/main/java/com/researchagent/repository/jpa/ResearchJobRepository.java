package com.researchagent.repository.jpa;

import com.researchagent.model.entity.ResearchJob;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface ResearchJobRepository extends JpaRepository<ResearchJob, UUID> {
}