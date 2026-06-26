package com.arbaz.practice.jobDescriptor.Controller;

import com.arbaz.practice.jobDescriptor.Dtos.RequestDto;
import com.arbaz.practice.jobDescriptor.Dtos.ResponseDto;
import com.arbaz.practice.jobDescriptor.Enums.StatusDetails;
import com.arbaz.practice.jobDescriptor.Service.JobsService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.UUID;

@RestController
public class JobsController {
    private final JobsService jobsService;

    public JobsController(JobsService jobsService) {
        this.jobsService = jobsService;
    }
    // Adding the URLs and finding the answer
    @GetMapping("/tasks/{id}")
    public ResponseEntity<?> getTask(@PathVariable UUID id) {
        try {
            return ResponseEntity.ok(jobsService.getJob(id));
        } catch (RuntimeException e) {
            return ResponseEntity.status(404).body(Map.of(
                    "error", "job not found",
                    "id", id
            ));
        }
    }

    // Finding the details based on the ids
    @GetMapping("/tasks/{id}/status")
    public ResponseEntity<StatusDetails>  getStatus(@PathVariable("id") UUID id){
        // Checking and handling the errors
        return ResponseEntity.ok( jobsService.getStatus(id) );
    }

    @PostMapping("/tasks")
    public @ResponseBody ResponseEntity<ResponseDto> addScriptIntoDb(
            @RequestBody RequestDto request
    ){
        try {
            return ResponseEntity.ok(jobsService.addJob(request.getPythonScript()));
        }
        catch (RuntimeException e) {
            return ResponseEntity.status(404).build();
        }
    }

    @GetMapping("/tasks/{id}/logs/metadata")
    public @ResponseBody ResponseEntity<?> getLogsMetadata(@PathVariable("id") UUID runId) {
        return jobsService.getLogsMetadata(runId);
    }

    @GetMapping(value = "/tasks/{id}/logs/{chunk}")
    public @ResponseBody ResponseEntity<?> getLogs(@PathVariable("id") UUID runId , @PathVariable("chunk") Long chunkId) {
            return jobsService.getLogs(runId , chunkId);
    }

}
