package com.skyzone.maintenance.web;

import com.skyzone.maintenance.domain.WorkOrderStatus;
import com.skyzone.maintenance.repository.PMTaskRepository;
import com.skyzone.maintenance.repository.WorkOrderRepository;
import com.skyzone.maintenance.security.AuthPrincipal;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;

@RestController
@RequestMapping("/api/dashboard")
public class DashboardController {

    private final WorkOrderRepository workOrderRepository;
    private final PMTaskRepository pmTaskRepository;

    public DashboardController(WorkOrderRepository workOrderRepository, PMTaskRepository pmTaskRepository) {
        this.workOrderRepository = workOrderRepository;
        this.pmTaskRepository = pmTaskRepository;
    }

    public record DashboardSnapshot(
            long totalWorkItems,
            long open,
            long inProgress,
            long waitingOnParts,
            long waitingOnVendor,
            long completed,
            long outstandingSafetyHolds,
            double totalLaborHours,
            long overduePmTasks) {
    }

    // Live query, computed on every request. Replaces the spreadsheet's
    // hand-maintained COUNTIF formulas on the Dashboard tab.
    @GetMapping
    public DashboardSnapshot snapshot(@AuthenticationPrincipal AuthPrincipal principal) {
        var locationId = principal.locationId();
        return new DashboardSnapshot(
                workOrderRepository.countByLocationId(locationId),
                workOrderRepository.countByLocationIdAndStatus(locationId, WorkOrderStatus.OPEN),
                workOrderRepository.countByLocationIdAndStatus(locationId, WorkOrderStatus.IN_PROGRESS),
                workOrderRepository.countByLocationIdAndStatus(locationId, WorkOrderStatus.WAITING_ON_PARTS),
                workOrderRepository.countByLocationIdAndStatus(locationId, WorkOrderStatus.WAITING_ON_VENDOR),
                workOrderRepository.countByLocationIdAndStatus(locationId, WorkOrderStatus.COMPLETED),
                workOrderRepository.countByLocationIdAndSafetyHoldTrueAndSafetyHoldApprovalIsNull(locationId),
                workOrderRepository.sumLaborHours(locationId).doubleValue(),
                pmTaskRepository.countOverdue(locationId, Instant.now()));
    }
}
