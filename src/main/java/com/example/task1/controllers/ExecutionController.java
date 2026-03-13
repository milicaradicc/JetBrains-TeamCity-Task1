package com.example.task1.controllers;

import com.example.task1.dto.ExecutionRequest;
import com.example.task1.dto.ExecutionResponse;
import com.example.task1.models.Execution;
import com.example.task1.services.ExecutionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
public class ExecutionController {

    @Autowired
    private ExecutionService executionService;

    @PostMapping("/execute")
    public ResponseEntity<ExecutionResponse> execute(@RequestBody ExecutionRequest request) {
        Execution execution = executionService.createExecution(request);

        executionService.runExecution(execution.getId());

        ExecutionResponse response = ExecutionResponse.builder()
                .id(execution.getId())
                .command(execution.getCommand())
                .status(execution.getStatus())
                .createdAt(execution.getCreatedAt())
                .build();

        return ResponseEntity.accepted().body(response);
    }

    @GetMapping("/status/{id}")
    public ResponseEntity<Map<String, String>> getStatus(@PathVariable String id) {
        Execution execution = executionService.getExecution(id);
        return ResponseEntity.ok(Map.of(
                "id", execution.getId(),
                "status", execution.getStatus().name(),
                "output", execution.getOutput() != null ? execution.getOutput() : ""
        ));
    }
}