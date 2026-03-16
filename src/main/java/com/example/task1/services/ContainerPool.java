package com.example.task1.services;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

@Component
public class ContainerPool {

    private final DockerService dockerService;
    private final BlockingQueue<String> pool = new LinkedBlockingQueue<>();

    @Value("${pool.size:3}")
    private int poolSize;

    public ContainerPool(DockerService dockerService) {
        this.dockerService = dockerService;
    }

    @PostConstruct
    public void init() {
        for (int i = 0; i < poolSize; i++) {
            addContainerToPool();
        }
    }

    public String acquireContainer() throws InterruptedException {
        return pool.take();
    }

    public void releaseContainer() {
        new Thread(() -> {
            addContainerToPool();
        }).start();
    }

    private void addContainerToPool() {
        try {
            String containerId = dockerService.startContainer(1);
            pool.offer(containerId);
        } catch (Exception e) {
            System.err.println(">>> failed to add container to pool: " + e.getMessage());
        }
    }

    public int getPoolSize() {
        return pool.size();
    }

    @PreDestroy
    public void cleanup() {
        pool.forEach(dockerService::stopContainer);
        pool.clear();
    }
}