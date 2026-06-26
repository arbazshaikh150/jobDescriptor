package com.arbaz.practice.jobDescriptor.Repository;

import com.arbaz.practice.jobDescriptor.Entity.IdChunk;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.UUID;

@Repository
public interface IdChunkRepositrory extends JpaRepository<IdChunk, UUID> {
}
