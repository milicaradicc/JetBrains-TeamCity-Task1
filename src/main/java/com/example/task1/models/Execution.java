package com.example.task1.models;

import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Table(name = "executions")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Execution {
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private String id;               // unique ID of the command
    private String command;          // command to execute
    private int cpuCount;            // number of CPUs
    private Status status;           // QUEUED / IN_PROGRESS / FINISHED
    private String output;           // result of the command
    private LocalDateTime createdAt; // creation timestamp
}