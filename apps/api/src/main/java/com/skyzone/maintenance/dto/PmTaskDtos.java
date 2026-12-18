package com.skyzone.maintenance.dto;

import com.skyzone.maintenance.domain.PMCompletion;
import com.skyzone.maintenance.domain.PMFrequency;
import com.skyzone.maintenance.domain.PMStatus;
import com.skyzone.maintenance.domain.PMTask;
import com.skyzone.maintenance.dto.LookupDtos.AreaResponse;
import com.skyzone.maintenance.dto.LookupDtos.AssetResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class PmTaskDtos {

    public record CreatePmTaskRequest(
            UUID areaId,
            UUID assetId,
            @NotBlank String plannedActivity,
            @NotNull PMFrequency frequency,
            UUID responsibleUserId,
            String procedureReference,
            String vendorContact,
            String notes) {
    }

    public record CompletePmTaskRequest(String notes, UUID workOrderId) {
    }

    public record CompletionResponse(Instant completedAt) {
        public static CompletionResponse from(PMCompletion c) {
            return new CompletionResponse(c.getCompletedAt());
        }
    }

    public record PmTaskResponse(
            UUID id,
            String plannedActivity,
            PMFrequency frequency,
            PMStatus status,
            Instant nextDue,
            AreaResponse area,
            AssetResponse asset,
            List<CompletionResponse> completions) {

        public static PmTaskResponse from(PMTask t, List<PMCompletion> completions) {
            return new PmTaskResponse(
                    t.getId(),
                    t.getPlannedActivity(),
                    t.getFrequency(),
                    t.getStatus(),
                    t.getNextDue(),
                    t.getArea() != null ? AreaResponse.from(t.getArea()) : null,
                    t.getAsset() != null ? AssetResponse.from(t.getAsset()) : null,
                    completions.stream().map(CompletionResponse::from).toList());
        }
    }
}
