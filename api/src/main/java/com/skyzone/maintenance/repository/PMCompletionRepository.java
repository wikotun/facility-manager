package com.skyzone.maintenance.repository;

import com.skyzone.maintenance.domain.PMCompletion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface PMCompletionRepository extends JpaRepository<PMCompletion, UUID> {
    List<PMCompletion> findByPmTaskIdOrderByCompletedAtDesc(UUID pmTaskId);
}
