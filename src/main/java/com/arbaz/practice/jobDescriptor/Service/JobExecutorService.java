package com.arbaz.practice.jobDescriptor.Service;

import com.arbaz.practice.jobDescriptor.Dtos.Job;
import com.arbaz.practice.jobDescriptor.Entity.JobEntity;
import com.arbaz.practice.jobDescriptor.Enums.StatusDetails;
import jakarta.annotation.PostConstruct;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

@Service
public class JobExecutorService {
    private final DbOperationService dbOperationService;
    private final ExecutorService executorService;
    private static final long MAX_CHUNK_SIZE_BYTES = 128 * 1024; // 128 KB
    private static final int OUTPUT_BUFFER_SIZE_BYTES = 1;
    private static final Path OUTPUT_DIRECTORY = Paths.get("job-output");

    // I can use postConstruct method and then can add all the data from the database
    public JobExecutorService(DbOperationService dbOperationService) {
        this.dbOperationService = dbOperationService;
        // Checking whether how much threads can make
        int cores = Runtime.getRuntime().availableProcessors();
        System.out.printf("Cores: %d\n", cores);
        this.executorService = Executors.newFixedThreadPool(2 * cores);
    }

    // PostConstruct Call
    @PostConstruct
    public void init() {
        // Adding from the Queue
        List<JobEntity> toBeAdded = dbOperationService.getAllJobsFromDbWithStatus();
        for (JobEntity job : toBeAdded) {
            Job current = new Job(job.getRunId() , job.getPythonScript());
            addJobInBackground(current);
        }
    }

    public void addJobInBackground(Job job){
        executorService.submit(()->{
            try {
                executeJob(job);
            } catch (Exception e) {
                throw new RuntimeException(e);
            }
        });
    }

    private void executeJob(Job job) throws Exception {
        UUID runId = job.getRunId();
        try{
            String pythonScript = job.getPythonScript();

            // Now running the pythonScript
            dbOperationService.updateJobStatus(runId , StatusDetails.RUNNING);

            // Executing the Python Script
            ProcessBuilder processBuilder = new ProcessBuilder(
                    "python3",
                    "-c",
                    pythonScript
            );
            processBuilder.redirectErrorStream(true);
            Process process = processBuilder.start();

            int totalChunks = writeProcessOutputToChunks(runId, process.getInputStream());
            dbOperationService.saveTotalChunks(runId, totalChunks);

            // Updating the status
            int exitCode = process.waitFor();
            if (exitCode == 0) {
                dbOperationService.updateJobStatus(runId, StatusDetails.COMPLETED);
            }
            else {
                dbOperationService.updateJobStatus(runId, StatusDetails.ERROR);
            }
        }
        catch (Exception e){
            dbOperationService.updateJobStatus(runId , StatusDetails.ERROR);
            throw new RuntimeException(e);
        }
    }

    private int writeProcessOutputToChunks(UUID runId, InputStream processOutput) throws IOException {
        Path outputDirectory = Path.of(OUTPUT_DIRECTORY.toUri());
        Path runDirectory = outputDirectory.resolve(String.valueOf(runId));
        Files.createDirectories(runDirectory);

        byte[] buffer = new byte[OUTPUT_BUFFER_SIZE_BYTES];
        int chunkNumber = 1;
        long currentChunkSize = 0;
        OutputStream currentChunkOutput = openChunkFile(runId, chunkNumber , runDirectory);

        try {
            int bytesRead;
            while ((bytesRead = processOutput.read(buffer)) != -1) {
                int offset = 0;

                while (offset < bytesRead) {
                    long remainingChunkSpace = MAX_CHUNK_SIZE_BYTES - currentChunkSize;

                    if (remainingChunkSpace == 0) {
                        currentChunkOutput.close();
                        chunkNumber++;
                        currentChunkSize = 0;
                        currentChunkOutput = openChunkFile(runId, chunkNumber , runDirectory);
                        remainingChunkSpace = MAX_CHUNK_SIZE_BYTES;
                    }

                    int bytesToWrite = (int) Math.min(remainingChunkSpace, bytesRead - offset);
                    currentChunkOutput.write(buffer, offset, bytesToWrite);

                    offset += bytesToWrite;
                    currentChunkSize += bytesToWrite;
                }
            }
        }
        finally {
            currentChunkOutput.close();
        }

        return chunkNumber;
    }

    private OutputStream openChunkFile(UUID runId, int chunkNumber , Path runDirectory) throws IOException {
        String fileName = "chunk_" + chunkNumber + ".txt";
        Path chunkPath = runDirectory.resolve(fileName);
        return Files.newOutputStream(chunkPath);
    }
}
