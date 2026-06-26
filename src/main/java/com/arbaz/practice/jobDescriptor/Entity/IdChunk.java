package com.arbaz.practice.jobDescriptor.Entity;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;

import java.util.UUID;

@Entity
@Data
public class IdChunk {
    @Id
    private UUID runId;
    private Long totalChunks;
}
