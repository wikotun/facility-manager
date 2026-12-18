package com.skyzone.maintenance.web;

import com.skyzone.maintenance.domain.WorkOrder;
import com.skyzone.maintenance.dto.WorkOrderDtos.*;
import com.skyzone.maintenance.repository.WorkOrderRepository;
import com.skyzone.maintenance.security.AuthPrincipal;
import com.skyzone.maintenance.service.WorkOrderService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/work-orders")
public class WorkOrderController {

    private final WorkOrderRepository workOrderRepository;
    private final WorkOrderService workOrderService;

    public WorkOrderController(WorkOrderRepository workOrderRepository, WorkOrderService workOrderService) {
        this.workOrderRepository = workOrderRepository;
        this.workOrderService = workOrderService;
    }

    @GetMapping
    public Map<String, List<WorkOrderResponse>> list(@AuthenticationPrincipal AuthPrincipal principal) {
        var orders = workOrderRepository.findByLocationIdOrderByReportedAtDesc(principal.locationId())
                .stream().map(WorkOrderResponse::from).toList();
        return Map.of("workOrders", orders);
    }

    @GetMapping("/{id}")
    public Map<String, WorkOrderResponse> get(@AuthenticationPrincipal AuthPrincipal principal, @PathVariable UUID id) {
        WorkOrder order = workOrderRepository.findByIdAndLocationId(id, principal.locationId())
                .orElseThrow(() -> ApiException.notFound("Work order not found"));
        return Map.of("workOrder", WorkOrderResponse.from(order));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, WorkOrderResponse> create(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody CreateWorkOrderRequest request) {
        WorkOrder order = workOrderService.create(principal, request);
        return Map.of("workOrder", WorkOrderResponse.from(order));
    }

    @PatchMapping("/{id}")
    public Map<String, WorkOrderResponse> update(
            @AuthenticationPrincipal AuthPrincipal principal,
            @PathVariable UUID id,
            @RequestBody UpdateWorkOrderRequest request) {
        WorkOrder order = workOrderService.update(principal, id, request);
        return Map.of("workOrder", WorkOrderResponse.from(order));
    }

    @PostMapping("/{id}/safety-hold-approval")
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasAnyRole('LEADERSHIP', 'ADMIN')")
    public Map<String, SafetyHoldApprovalResponse> approveSafetyHold(
            @AuthenticationPrincipal AuthPrincipal principal,
            @PathVariable UUID id,
            @RequestBody(required = false) SafetyHoldApprovalRequest request) {
        String notes = request != null ? request.notes() : null;
        var approval = workOrderService.approveSafetyHold(principal, id, notes);
        return Map.of("safetyHoldApproval", SafetyHoldApprovalResponse.from(approval));
    }
}
