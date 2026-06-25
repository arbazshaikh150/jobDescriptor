package com.arbaz.practice.jobDescriptor.Dtos;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class Job {
    private UUID runId;
    private String pythonScript;
}
