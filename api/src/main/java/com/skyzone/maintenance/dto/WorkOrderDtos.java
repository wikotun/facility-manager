package com.skyzone.maintenance.dto;

import com.skyzone.maintenance.domain.*;
import com.skyzone.maintenance.dto.AuthDtos.UserResponse;
import com.skyzone.maintenance.dto.LookupDtos.AreaResponse;
import com.skyzone.maintenance.dto.LookupDtos.AssetResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public class WorkOrderDtos {

    public record CreateWorkOrderRequest(
            UUID areaId,
            UUID assetId,
            @NotNull WorkType workType,
            @NotBlank String description,
            @NotNull Priority priority,
            boolean safetyHold,
            UUID assignedToId,
            Instant targetDate) {
    }

    public record UpdateWorkOrderRequest(
            WorkOrderStatus status,
            UUID assignedToId,
            String actionTaken,
            String partsMaterial,
            BigDecimal laborHours,
            BigDecimal vendorCost,
            Instant completedDate,
            String followUpNotes) {
    }

    public record SafetyHoldApprovalRequest(String notes) {
    }

    public record SafetyHoldApprovalResponse(UUID id, UUID workOrderId, Instant approvedAt, String notes) {
        public static SafetyHoldApprovalResponse from(SafetyHoldApproval approval) {
            return new SafetyHoldApprovalResponse(
                    approval.getId(),
                    approval.getWorkOrder().getId(),
                    approval.getApprovedAt(),
                    approval.getNotes());
        }
    }

    public record WorkOrderResponse(
            UUID id,
            int taskNumber,
            AreaResponse area,
            AssetResponse asset,
            WorkType workType,
            String description,
            Priority priority,
            boolean safetyHold,
            WorkOrderStatus status,
            UserResponse reportedBy,
            UserResponse assignedTo,
            String actionTaken,
            String partsMaterial,
            BigDecimal laborHours,
            BigDecimal vendorCost,
            Instant targetDate,
            Instant completedDate,
            String followUpNotes,
            Instant reportedAt,
            SafetyHoldApprovalResponse safetyHoldApproval) {

        public static WorkOrderResponse from(WorkOrder w) {
            return new WorkOrderResponse(
                    w.getId(),
                    w.getTaskNumber(),
                    w.getArea() != null ? AreaResponse.from(w.getArea()) : null,
                    w.getAsset() != null ? AssetResponse.from(w.getAsset()) : null,
                    w.getWorkType(),
                    w.getDescription(),
                    w.getPriority(),
                    w.isSafetyHold(),
                    w.getStatus(),
                    UserResponse.from(w.getReportedBy()),
                    w.getAssignedTo() != null ? UserResponse.from(w.getAssignedTo()) : null,
                    w.getActionTaken(),
                    w.getPartsMaterial(),
                    w.getLaborHours(),
                    w.getVendorCost(),
                    w.getTargetDate(),
                    w.getCompletedDate(),
                    w.getFollowUpNotes(),
                    w.getReportedAt(),
                    w.getSafetyHoldApproval() != null ? SafetyHoldApprovalResponse.from(w.getSafetyHoldApproval()) : null);
        }
    }
}
