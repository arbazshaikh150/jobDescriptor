package com.arbaz.practice.jobDescriptor.Entity;

import com.arbaz.practice.jobDescriptor.Enums.StatusDetails;
import jakarta.persistence.*;
import lombok.Data;

import java.util.Date;
import java.util.UUID;

@Entity
@Data
@Table(name = "Job")
public class JobEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.AUTO)
    private UUID runId;
    private String pythonScript;
    private Date startTime;
    @Enumerated(EnumType.STRING)
    private StatusDetails status;
}
