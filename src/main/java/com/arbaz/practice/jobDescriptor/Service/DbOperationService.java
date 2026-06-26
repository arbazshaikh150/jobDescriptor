package com.arbaz.practice.jobDescriptor.Service;

import com.arbaz.practice.jobDescriptor.Dtos.ResponseDto;
import com.arbaz.practice.jobDescriptor.Entity.IdChunk;
import com.arbaz.practice.jobDescriptor.Entity.JobEntity;
import com.arbaz.practice.jobDescriptor.Enums.StatusDetails;
import com.arbaz.practice.jobDescriptor.Repository.IdChunkRepositrory;
import com.arbaz.practice.jobDescriptor.Repository.JobRepository;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class DbOperationService {
    private final JobRepository jobRepository;
    private final IdChunkRepositrory idChunkRepositrory;

    public DbOperationService(JobRepository jobRepository, IdChunkRepositrory idChunkRepositrory) {
        this.jobRepository = jobRepository;
        this.idChunkRepositrory = idChunkRepositrory;
    }

    public Optional<JobEntity> getJobByIdFromDb(UUID id) {
        return jobRepository.findById(id);
    }

    public List<JobEntity> getAllJobsFromDbWithStatus() {
        List<StatusDetails> statuses = new ArrayList<>();
        statuses.add(StatusDetails.NOTSTARTED);
        statuses.add(StatusDetails.RUNNING);
        return jobRepository.findByStatusIn(statuses);
    }

    public ResponseDto saveJob(String pythonScript) {
        JobEntity jobEntity = new JobEntity();
        jobEntity.setPythonScript(pythonScript);
        jobEntity.setStartTime(new Date());
        jobEntity.setStatus(StatusDetails.NOTSTARTED);
        JobEntity savedJob = jobRepository.save(jobEntity);
        return new ResponseDto(savedJob.getRunId() , jobEntity.getStatus());
    }

    public void updateJobStatus(UUID id , StatusDetails statusDetails) {
         jobRepository.updateStatus(id, statusDetails);
    }

    public void saveTotalChunks(UUID runId, long totalChunks) {
        IdChunk idChunk = new IdChunk();
        idChunk.setRunId(runId);
        idChunk.setTotalChunks(totalChunks);
        idChunkRepositrory.save(idChunk);
    }

    public Optional<IdChunk> getChunkDetails(UUID runId) {
        return idChunkRepositrory.findById(runId);
    }
}
