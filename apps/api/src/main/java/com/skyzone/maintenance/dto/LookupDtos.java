package com.skyzone.maintenance.dto;

import com.skyzone.maintenance.domain.Area;
import com.skyzone.maintenance.domain.Asset;
import jakarta.validation.constraints.NotBlank;

import java.util.UUID;

public class LookupDtos {

    public record AreaResponse(UUID id, String name) {
        public static AreaResponse from(Area area) {
            return new AreaResponse(area.getId(), area.getName());
        }
    }

    public record CreateAreaRequest(@NotBlank String name) {
    }

    public record AssetResponse(UUID id, String name, UUID areaId) {
        public static AssetResponse from(Asset asset) {
            return new AssetResponse(
                    asset.getId(),
                    asset.getName(),
                    asset.getArea() != null ? asset.getArea().getId() : null);
        }
    }

    public record CreateAssetRequest(@NotBlank String name, UUID areaId, String notes) {
    }
}
