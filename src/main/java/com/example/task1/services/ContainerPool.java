package com.example.task1.services;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.atomic.AtomicInteger;

@Component
public class ContainerPool {

    private final DockerService dockerService;
    private final BlockingQueue<String> pool = new LinkedBlockingQueue<>();
    private final AtomicInteger busyCount = new AtomicInteger(0);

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
        String containerId = pool.take();
        busyCount.incrementAndGet();
        return containerId;
    }

    public void releaseContainer() {
        busyCount.decrementAndGet();
        new Thread(this::addContainerToPool).start();
    }

    public void addContainer() {
        new Thread(this::addContainerToPool).start();
    }

    public void removeContainer() {
        String containerId = pool.poll();
        if (containerId != null) {
            dockerService.stopContainer(containerId);
        }
    }

    private void addContainerToPool() {
        try {
            String containerId = dockerService.startContainer(1);
            pool.offer(containerId);
        } catch (Exception e) {
            System.err.println(">>> failed to add container to pool: " + e.getMessage());
        }
    }

    public int getIdleCount() {
        return pool.size();
    }

    public int getBusyCount() {
        return busyCount.get();
    }

    @PreDestroy
    public void cleanup() {
        pool.forEach(dockerService::stopContainer);
        pool.clear();
    }
}