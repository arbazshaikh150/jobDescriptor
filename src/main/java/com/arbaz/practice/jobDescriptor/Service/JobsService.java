package com.arbaz.practice.jobDescriptor.Service;

import com.arbaz.practice.jobDescriptor.Dtos.Job;
import com.arbaz.practice.jobDescriptor.Dtos.ResponseDto;
import com.arbaz.practice.jobDescriptor.Entity.JobEntity;
import com.arbaz.practice.jobDescriptor.Enums.StatusDetails;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.File;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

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

    public SseEmitter getLogs(UUID runId){
        try{
            List<Path> allChunksPath = fileOperationService.getAllChunks(runId);
            SseEmitter emitter = new SseEmitter();
            // I do not want to send the data in out of ordering manner
            // If i have a frontend also then i can send the data in any manner
            // and in frontend --> it will sort and display accordingly
            // Slow Process hai
            ExecutorService executorService = Executors.newSingleThreadExecutor();
            executorService.submit(() -> {
                try {
                    // Opens all the file and then send it to the client
                    for (Path path : allChunksPath) {
                        String content = Files.readString(path);
                        emitter.send(SseEmitter.event()
                                .name("log")
                                .data(content));
                    }

                    emitter.complete();

                } catch (Exception e) {
                    emitter.completeWithError(e);
                }
            });

            return emitter;
        }
        catch(Exception e){
            throw new RuntimeException(e.getMessage());
        }
    }


}
