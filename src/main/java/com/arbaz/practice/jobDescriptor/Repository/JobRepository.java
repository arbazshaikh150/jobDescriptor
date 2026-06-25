package com.arbaz.practice.jobDescriptor.Repository;

import com.arbaz.practice.jobDescriptor.Entity.JobEntity;
import com.arbaz.practice.jobDescriptor.Enums.StatusDetails;
import jakarta.transaction.Transactional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;

@Repository
public interface JobRepository extends JpaRepository<JobEntity, UUID> {
//    @Query(
//            value = "SELECT * FROM job WHERE status IN ('NOTSTARTED', 'RUNNING')",
//            nativeQuery = true
//    )
//    List<JobEntity> findAllWhenServerIsStarted();

    List<JobEntity> findByStatusIn(List<StatusDetails> statuses);

    @Modifying
    @Transactional
    @Query("UPDATE JobEntity j SET j.status = :status WHERE j.runId = :id")
    void updateStatus(@Param("id") UUID id,
                     @Param("status") StatusDetails status);
}
