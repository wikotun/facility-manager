package com.skyzone.maintenance.service;

import com.skyzone.maintenance.domain.*;
import com.skyzone.maintenance.dto.WorkOrderDtos.CreateWorkOrderRequest;
import com.skyzone.maintenance.dto.WorkOrderDtos.UpdateWorkOrderRequest;
import com.skyzone.maintenance.repository.*;
import com.skyzone.maintenance.security.AuthPrincipal;
import com.skyzone.maintenance.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;

@Service
public class WorkOrderService {

    // A work order under a safety hold cannot move into a status that
    // returns an attraction to service until a SafetyHoldApproval row
    // exists for it. This is the one rule in this app that is never
    // relaxed by the UI layer - it is enforced here, in the service, no
    // matter which controller or future entry point calls into it.
    private static final Set<WorkOrderStatus> SERVICE_RESTORING_STATUSES =
            EnumSet.of(WorkOrderStatus.IN_PROGRESS, WorkOrderStatus.COMPLETED);

    private final WorkOrderRepository workOrderRepository;
    private final SafetyHoldApprovalRepository safetyHoldApprovalRepository;
    private final AreaRepository areaRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final AuditLogRepository auditLogRepository;

    public WorkOrderService(
            WorkOrderRepository workOrderRepository,
            SafetyHoldApprovalRepository safetyHoldApprovalRepository,
            AreaRepository areaRepository,
            AssetRepository assetRepository,
            UserRepository userRepository,
            LocationRepository locationRepository,
            AuditLogRepository auditLogRepository) {
        this.workOrderRepository = workOrderRepository;
        this.safetyHoldApprovalRepository = safetyHoldApprovalRepository;
        this.areaRepository = areaRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.auditLogRepository = auditLogRepository;
    }

    @Transactional
    public WorkOrder create(AuthPrincipal principal, CreateWorkOrderRequest request) {
        User reportedBy = userRepository.getReferenceById(principal.userId());

        WorkOrder order = new WorkOrder();
        order.setLocation(locationRepository.getReferenceById(principal.locationId()));
        order.setTaskNumber(workOrderRepository.maxTaskNumber(principal.locationId()) + 1);
        if (request.areaId() != null) order.setArea(areaRepository.getReferenceById(request.areaId()));
        if (request.assetId() != null) order.setAsset(assetRepository.getReferenceById(request.assetId()));
        order.setWorkType(request.workType());
        order.setDescription(request.description());
        order.setPriority(request.priority());
        order.setSafetyHold(request.safetyHold());
        order.setReportedBy(reportedBy);
        if (request.assignedToId() != null) order.setAssignedTo(userRepository.getReferenceById(request.assignedToId()));
        order.setTargetDate(request.targetDate());

        workOrderRepository.save(order);
        writeAudit(order, reportedBy, "CREATED", "safetyHold=" + order.isSafetyHold() + " priority=" + order.getPriority());
        return order;
    }

    @Transactional
    public WorkOrder update(AuthPrincipal principal, UUID id, UpdateWorkOrderRequest request) {
        WorkOrder order = workOrderRepository.findByIdAndLocationId(id, principal.locationId())
                .orElseThrow(() -> ApiException.notFound("Work order not found"));

        boolean hasOpenSafetyHold = order.isSafetyHold() && order.getSafetyHoldApproval() == null;
        if (hasOpenSafetyHold && request.status() != null && SERVICE_RESTORING_STATUSES.contains(request.status())) {
            throw ApiException.conflict(
                    "This work order is under a safety hold. It needs leadership approval before it can move out of hold.");
        }

        if (request.status() != null) order.setStatus(request.status());
        if (request.assignedToId() != null) order.setAssignedTo(userRepository.getReferenceById(request.assignedToId()));
        if (request.actionTaken() != null) order.setActionTaken(request.actionTaken());
        if (request.partsMaterial() != null) order.setPartsMaterial(request.partsMaterial());
        if (request.laborHours() != null) order.setLaborHours(request.laborHours());
        if (request.vendorCost() != null) order.setVendorCost(request.vendorCost());
        if (request.completedDate() != null) order.setCompletedDate(request.completedDate());
        if (request.followUpNotes() != null) order.setFollowUpNotes(request.followUpNotes());

        writeAudit(order, userRepository.getReferenceById(principal.userId()), "UPDATED",
                request.status() != null ? "status=" + request.status() : "fields updated");
        return order;
    }

    // Leadership/Admin only - enforced by the controller's @PreAuthorize.
    // This is the single entry point that can clear a safety hold's
    // approval requirement.
    @Transactional
    public SafetyHoldApproval approveSafetyHold(AuthPrincipal principal, UUID workOrderId, String notes) {
        WorkOrder order = workOrderRepository.findByIdAndLocationId(workOrderId, principal.locationId())
                .orElseThrow(() -> ApiException.notFound("Work order not found"));

        if (!order.isSafetyHold()) {
            throw ApiException.badRequest("This work order is not under a safety hold");
        }

        SafetyHoldApproval approval = safetyHoldApprovalRepository.findByWorkOrderId(order.getId())
                .orElseGet(SafetyHoldApproval::new);
        approval.setWorkOrder(order);
        approval.setApprovedBy(userRepository.getReferenceById(principal.userId()));
        approval.setNotes(notes);
        approval.setApprovedAt(java.time.Instant.now());
        safetyHoldApprovalRepository.save(approval);

        writeAudit(order, userRepository.getReferenceById(principal.userId()), "SAFETY_HOLD_APPROVED", notes);
        return approval;
    }

    private void writeAudit(WorkOrder order, User changedBy, String action, String detail) {
        AuditLog log = new AuditLog();
        log.setEntity("WorkOrder");
        log.setEntityId(order.getId());
        log.setAction(action);
        log.setChangedBy(changedBy);
        log.setDetail(detail);
        auditLogRepository.save(log);
    }
}
