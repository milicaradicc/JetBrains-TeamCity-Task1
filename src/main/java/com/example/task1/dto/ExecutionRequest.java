package com.example.task1.dto;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ExecutionRequest {
    private String command;
    private int cpuCount;
}