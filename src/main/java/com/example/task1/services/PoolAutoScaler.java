package com.example.task1.services;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class PoolAutoScaler {

    private final ContainerPool containerPool;

    private static final int MIN_POOL_SIZE = 2;
    private static final int MAX_POOL_SIZE = 10;
    private static final double SCALE_UP_THRESHOLD = 0.8;
    private static final double SCALE_DOWN_THRESHOLD = 0.2;
    private static final int COOLDOWN_SECONDS = 30;

    private long lastScaleTime = 0;

    public PoolAutoScaler(ContainerPool containerPool) {
        this.containerPool = containerPool;
    }

    @Scheduled(fixedRate = 5000)
    public void autoscale() {
        int idle = containerPool.getIdleCount();
        int busy = containerPool.getBusyCount();
        int total = idle + busy;

        if (total == 0) return;

        double utilization = (double) busy / total;
        long now = System.currentTimeMillis();
        boolean cooldownPassed = (now - lastScaleTime) > COOLDOWN_SECONDS * 1000;

        System.out.println(">>> Autoscaler: idle=" + idle + " busy=" + busy + " utilization=" + String.format("%.0f", utilization * 100) + "%");

        if (utilization > SCALE_UP_THRESHOLD && total < MAX_POOL_SIZE && cooldownPassed) {
            System.out.println(">>> Scaling UP");
            containerPool.addContainer();
            lastScaleTime = now;
        } else if (utilization < SCALE_DOWN_THRESHOLD && total > MIN_POOL_SIZE && cooldownPassed) {
            System.out.println(">>> Scaling DOWN");
            containerPool.removeContainer();
            lastScaleTime = now;
        }
    }
}