package com.skyzone.maintenance.dto;

import com.skyzone.maintenance.domain.Walkthrough;
import com.skyzone.maintenance.domain.WalkthroughResult;
import com.skyzone.maintenance.dto.AuthDtos.UserResponse;
import com.skyzone.maintenance.dto.LookupDtos.AreaResponse;
import com.skyzone.maintenance.dto.LookupDtos.AssetResponse;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.Instant;
import java.util.UUID;

public class WalkthroughDtos {

    public record CreateWalkthroughRequest(
            UUID areaId,
            UUID assetId,
            @NotBlank String itemToReview,
            @NotNull WalkthroughResult result,
            String observation,
            boolean areaRestricted,
            String escalatedTo,
            boolean createWorkOrder) {
    }

    public record LinkedWorkOrderRef(UUID id, int taskNumber) {
    }

    public record WalkthroughResponse(
            UUID id,
            String itemToReview,
            WalkthroughResult result,
            String observation,
            boolean areaRestricted,
            AreaResponse area,
            AssetResponse asset,
            UserResponse checkedBy,
            Instant checkedAt,
            LinkedWorkOrderRef workOrder) {

        public static WalkthroughResponse from(Walkthrough w) {
            return new WalkthroughResponse(
                    w.getId(),
                    w.getItemToReview(),
                    w.getResult(),
                    w.getObservation(),
                    w.isAreaRestricted(),
                    w.getArea() != null ? AreaResponse.from(w.getArea()) : null,
                    w.getAsset() != null ? AssetResponse.from(w.getAsset()) : null,
                    UserResponse.from(w.getCheckedBy()),
                    w.getCheckedAt(),
                    w.getWorkOrder() != null
                            ? new LinkedWorkOrderRef(w.getWorkOrder().getId(), w.getWorkOrder().getTaskNumber())
                            : null);
        }
    }
}
