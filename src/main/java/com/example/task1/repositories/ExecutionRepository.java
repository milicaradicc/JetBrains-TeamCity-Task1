package com.example.task1.repositories;

import com.example.task1.models.Execution;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExecutionRepository extends JpaRepository<Execution, String> {
}