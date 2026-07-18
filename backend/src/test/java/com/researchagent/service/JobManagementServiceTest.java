package com.researchagent.service;

import com.researchagent.agent.state.AgentState;
import com.researchagent.model.entity.ResearchJob;
import com.researchagent.model.enums.JobStatus;
import com.researchagent.model.enums.ModelType;
import com.researchagent.repository.jpa.ResearchJobRepository;
import com.researchagent.repository.redis.AgentStateRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.lang.reflect.Proxy;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class JobManagementServiceTest {

    private final Map<UUID, ResearchJob> jobs = new HashMap<>();
    private final Map<String, AgentState> states = new HashMap<>();

    private JobManagementService jobManagementService;

    @BeforeEach
    void setUp() {
        ResearchJobRepository jobRepository = createJobRepository(jobs);
        AgentStateRepository stateRepository = createStateRepository(states);
        jobManagementService = new JobManagementService(jobRepository, stateRepository);
    }

    @Test
    void shouldCreateJobAndInitializeState() {
        String topic = "Quantum Computing";
        ModelType modelType = ModelType.OPENAI;

        ResearchJob result = jobManagementService.createJob(topic, modelType);

        assertNotNull(result);
        assertNotNull(result.getId());
        assertEquals(JobStatus.PENDING, result.getStatus());
        assertEquals(topic, result.getTopic());

        AgentState capturedState = states.get(result.getId().toString());
        assertNotNull(capturedState);
        assertEquals(result.getId().toString(), capturedState.getJobId());
        assertEquals(topic, capturedState.getTopic());
    }

    @Test
    void shouldUpdateJobStatus_WhenJobExists() {
        UUID jobId = UUID.randomUUID();
        ResearchJob existingJob = new ResearchJob();
        existingJob.setId(jobId);
        existingJob.setStatus(JobStatus.PENDING);
        jobs.put(jobId, existingJob);

        jobManagementService.updateJobStatus(jobId.toString(), JobStatus.RESEARCHING);

        ResearchJob savedJob = jobs.get(jobId);
        assertNotNull(savedJob);
        assertEquals(JobStatus.RESEARCHING, savedJob.getStatus());
    }

    private static ResearchJobRepository createJobRepository(Map<UUID, ResearchJob> jobs) {
        return (ResearchJobRepository) Proxy.newProxyInstance(
                ResearchJobRepository.class.getClassLoader(),
                new Class<?>[]{ResearchJobRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "save":
                            ResearchJob entity = (ResearchJob) args[0];
                            if (entity.getId() == null) {
                                entity.setId(UUID.randomUUID());
                            }
                            jobs.put(entity.getId(), entity);
                            return entity;
                        case "findById":
                            return Optional.ofNullable(jobs.get((UUID) args[0]));
                        case "toString":
                            return "FakeResearchJobRepository";
                        case "hashCode":
                            return 0;
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                }
        );
    }

    private static AgentStateRepository createStateRepository(Map<String, AgentState> states) {
        return (AgentStateRepository) Proxy.newProxyInstance(
                AgentStateRepository.class.getClassLoader(),
                new Class<?>[]{AgentStateRepository.class},
                (proxy, method, args) -> {
                    switch (method.getName()) {
                        case "save":
                            AgentState entity = (AgentState) args[0];
                            states.put(entity.getJobId(), entity);
                            return entity;
                        case "deleteById":
                            states.remove(args[0]);
                            return null;
                        case "toString":
                            return "FakeAgentStateRepository";
                        case "hashCode":
                            return 0;
                        case "equals":
                            return proxy == args[0];
                        default:
                            return null;
                    }
                }
        );
    }
}