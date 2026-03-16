package com.example.task1.services;

import com.example.task1.dto.ExecutionRequest;
import com.example.task1.models.Execution;
import com.example.task1.models.Status;
import com.example.task1.repositories.ExecutionRepository;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class ExecutionService {

    private final ExecutionRepository repository;
    private final DockerService dockerService;
    private final ContainerPool containerPool;

    public ExecutionService(ExecutionRepository repository, DockerService dockerService, ContainerPool containerPool) {
        this.repository = repository;
        this.dockerService = dockerService;
        this.containerPool = containerPool;
    }

    public Execution createExecution(ExecutionRequest request) {
        Execution execution = Execution.builder()
                .command(request.getCommand())
                .cpuCount(request.getCpuCount())
                .status(Status.QUEUED)
                .createdAt(LocalDateTime.now())
                .build();

        return repository.save(execution);
    }

    public Execution getExecution(String id) {
        return repository.findById(id)
                .orElseThrow(() -> new RuntimeException("Execution not found: " + id));
    }

    @Async
    public void runExecution(String executionId) {
        Execution execution = repository.findById(executionId)
                .orElseThrow(() -> new RuntimeException("Execution not found"));

        String containerId = null;

        try {
            containerId = containerPool.acquireContainer();

            execution.setStatus(Status.IN_PROGRESS);
            repository.save(execution);

            String output = dockerService.executeCommand(containerId, execution.getCommand());

            execution.setOutput(output);
            execution.setStatus(Status.FINISHED);
            repository.save(execution);

        } catch (Exception e) {
            execution.setStatus(Status.FAILED);
            execution.setOutput("Error: " + e.getMessage());
            repository.save(execution);
        } finally {
            if (containerId != null) {
                dockerService.stopContainer(containerId);
                containerPool.releaseContainer();
            }
        }
    }

    private void waitForContainer(String containerId) throws InterruptedException {
        int retries = 0;
        while (!dockerService.isContainerRunning(containerId) && retries < 10) {
            Thread.sleep(500);
            retries++;
        }
        if (retries == 10) {
            throw new RuntimeException("Container failed to start after 5 seconds");
        }
    }
}