package com.example.task1.dto;

import lombok.*;
import com.example.task1.models.Status;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ExecutionResponse {
    private String id;
    private String command;
    private Status status;
    private String output;
    private LocalDateTime createdAt;
}