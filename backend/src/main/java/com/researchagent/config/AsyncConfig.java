package com.researchagent.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.task.AsyncTaskExecutor;
import org.springframework.core.task.support.TaskExecutorAdapter;
import org.springframework.scheduling.annotation.EnableAsync;

import java.util.concurrent.Executors;

@Configuration
@EnableAsync
public class AsyncConfig {

    @Bean
    public AsyncTaskExecutor applicationTaskExecutor() {
        // Leverages Java 21 Virtual Threads for high-throughput, blocking I/O (LLM calls)
        return new TaskExecutorAdapter(Executors.newVirtualThreadPerTaskExecutor());
    }
}