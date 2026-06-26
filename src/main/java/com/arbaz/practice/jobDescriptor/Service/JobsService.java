package com.arbaz.practice.jobDescriptor.Service;

import com.arbaz.practice.jobDescriptor.Dtos.Job;
import com.arbaz.practice.jobDescriptor.Dtos.LogMetadataResponseDto;
import com.arbaz.practice.jobDescriptor.Dtos.ResponseDto;
import com.arbaz.practice.jobDescriptor.Entity.IdChunk;
import com.arbaz.practice.jobDescriptor.Entity.JobEntity;
import com.arbaz.practice.jobDescriptor.Enums.StatusDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.core.io.PathResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Path;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class JobsService {
    // Contains the method for doing the operations
    // There might be some dependencies,
    // but I am neglecting temporarily --> Afterward I will check what i can do
    private final DbOperationService dbOperationService;
    private final JobExecutorService jobExecutorService;
    private final FileOperationService fileOperationService;

    public ResponseDto addJob(String script){
        // Storing in the database and also adding that values into the queue as well
        // I have to store it into my database and then return the runId for the
        try {
            ResponseDto saved =  dbOperationService.saveJob(script);
            UUID runId = saved.getRunId();
            jobExecutorService.addJobInBackground(new Job(runId , script));
            return saved;
            // Now adding this into our Queue
        }
        catch (Exception e) {
            throw new RuntimeException("Database Saving Not Completed Properly");
        }
    }

    public JobEntity getJob(UUID id){
        Optional<JobEntity> result =  dbOperationService.getJobByIdFromDb(id);
        if(result.isPresent()) {
            return result.get();
        }
        throw new RuntimeException("job not found");
    }

    public StatusDetails getStatus(UUID id){
        // Finding using database repository
        try{
            JobEntity job = getJob(id);
            return job.getStatus();
        }
        catch(Exception e){
            return StatusDetails.INVALID;
        }
    }
    public ResponseEntity<?> getLogs(UUID runId , Long chunkId){
        try{
            Path chunkPath = fileOperationService.getChunk(runId, chunkId);
            Resource resource = new PathResource(chunkPath);

            return ResponseEntity.ok()
                    .contentType(MediaType.TEXT_PLAIN)
                    .header(
                            HttpHeaders.CONTENT_DISPOSITION,
                            "attachment; filename=\"" + chunkPath.getFileName() + "\""
                    )
                    .body(resource);
        }
        catch(IOException e){
            return logsNotCompletedResponse();
        }
    }
    public ResponseEntity<?> getLogsMetadata(UUID runId) {
        Optional<IdChunk> chunkDetails = dbOperationService.getChunkDetails(runId);
        if (chunkDetails.isEmpty()) {
            return logsNotCompletedResponse();
        }

        return ResponseEntity.ok(new LogMetadataResponseDto(
                runId,
                chunkDetails.get().getTotalChunks()
        ));
    }

    private ResponseEntity<Map<String, String>> logsNotCompletedResponse() {
        return ResponseEntity.status(201).body(Map.of(
                "message", "logs are not completed yet"
        ));
    }


}
