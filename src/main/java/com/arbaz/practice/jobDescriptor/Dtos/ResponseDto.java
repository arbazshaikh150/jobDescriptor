package com.arbaz.practice.jobDescriptor.Dtos;

import com.arbaz.practice.jobDescriptor.Enums.StatusDetails;
import lombok.AllArgsConstructor;
import lombok.Data;

import java.util.UUID;

@Data
@AllArgsConstructor
public class ResponseDto {
    private UUID runId;
    private StatusDetails status;

    public ResponseDto(UUID runId) {
        this.runId = runId;
    }
}
