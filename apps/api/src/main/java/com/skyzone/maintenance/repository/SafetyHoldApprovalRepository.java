package com.skyzone.maintenance.repository;

import com.skyzone.maintenance.domain.SafetyHoldApproval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SafetyHoldApprovalRepository extends JpaRepository<SafetyHoldApproval, UUID> {
    Optional<SafetyHoldApproval> findByWorkOrderId(UUID workOrderId);
}
