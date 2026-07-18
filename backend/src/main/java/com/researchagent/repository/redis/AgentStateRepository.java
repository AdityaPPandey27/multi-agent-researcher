package com.researchagent.repository.redis;

import com.researchagent.agent.state.AgentState;
import org.springframework.data.repository.CrudRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface AgentStateRepository extends CrudRepository<AgentState, String> {
}