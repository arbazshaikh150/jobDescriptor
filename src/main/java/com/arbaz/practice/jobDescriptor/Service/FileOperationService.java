package com.arbaz.practice.jobDescriptor.Service;

import org.springframework.stereotype.Service;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.UUID;
import java.util.stream.Stream;

@Service
public class FileOperationService {
    // Used for sending the logs file and using the runId
    static final Path OUTPUT_DIRECTORY = Path.of("job-output");

    public List<Path> getAllChunks(UUID runId) throws IOException {
        Path runDirectory = OUTPUT_DIRECTORY.resolve(runId.toString());

//        System.out.println("runDirectory: " + runDirectory);
//        System.out.println("Current working directory: " + Path.of("").toAbsolutePath());
//        System.out.println("Run directory absolute path: " + runDirectory.toAbsolutePath());

        if (!Files.exists(runDirectory)) {
            throw new IOException("run directory doesn't exist");
        }
        try (Stream<Path> files = Files.list(runDirectory)) {
            return files
                    .filter(Files::isRegularFile)
                    .toList();
        }
        catch(Exception e) {
            throw new IOException(e);
        }
    }

    public Path getChunk(UUID runId, Long chunkId) throws IOException {
        if (chunkId == null || chunkId < 1) {
            throw new IOException("invalid chunk id");
        }

        Path runDirectory = OUTPUT_DIRECTORY.resolve(runId.toString());
        Path chunkPath = runDirectory.resolve("chunk_" + chunkId + ".txt");

        if (!Files.exists(chunkPath) || !Files.isRegularFile(chunkPath)) {
            throw new IOException("chunk file doesn't exist");
        }

        return chunkPath;
    }

}
