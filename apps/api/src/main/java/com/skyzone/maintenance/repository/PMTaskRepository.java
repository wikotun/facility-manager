package com.skyzone.maintenance.repository;

import com.skyzone.maintenance.domain.PMTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PMTaskRepository extends JpaRepository<PMTask, UUID> {
    List<PMTask> findByLocationIdOrderByNextDueAsc(UUID locationId);
    Optional<PMTask> findByIdAndLocationId(UUID id, UUID locationId);

    @Query("select count(p) from PMTask p where p.location.id = :locationId and p.nextDue < :now and p.status <> com.skyzone.maintenance.domain.PMStatus.COMPLETED")
    long countOverdue(@Param("locationId") UUID locationId, @Param("now") Instant now);
}
