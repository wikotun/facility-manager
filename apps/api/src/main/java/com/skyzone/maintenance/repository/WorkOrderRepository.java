package com.skyzone.maintenance.repository;

import com.skyzone.maintenance.domain.WorkOrder;
import com.skyzone.maintenance.domain.WorkOrderStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface WorkOrderRepository extends JpaRepository<WorkOrder, UUID> {

    List<WorkOrder> findByLocationIdOrderByReportedAtDesc(UUID locationId);

    Optional<WorkOrder> findByIdAndLocationId(UUID id, UUID locationId);

    long countByLocationId(UUID locationId);

    long countByLocationIdAndStatus(UUID locationId, WorkOrderStatus status);

    long countByLocationIdAndSafetyHoldTrueAndSafetyHoldApprovalIsNull(UUID locationId);

    @Query("select coalesce(sum(w.laborHours), 0) from WorkOrder w where w.location.id = :locationId")
    BigDecimal sumLaborHours(@Param("locationId") UUID locationId);

    @Query("select coalesce(max(w.taskNumber), 0) from WorkOrder w where w.location.id = :locationId")
    int maxTaskNumber(@Param("locationId") UUID locationId);
}
