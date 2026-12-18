package com.skyzone.maintenance.web;

import com.skyzone.maintenance.domain.Asset;
import com.skyzone.maintenance.dto.LookupDtos.AssetResponse;
import com.skyzone.maintenance.dto.LookupDtos.CreateAssetRequest;
import com.skyzone.maintenance.repository.AreaRepository;
import com.skyzone.maintenance.repository.AssetRepository;
import com.skyzone.maintenance.repository.LocationRepository;
import com.skyzone.maintenance.security.AuthPrincipal;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/assets")
public class AssetController {

    private final AssetRepository assetRepository;
    private final AreaRepository areaRepository;
    private final LocationRepository locationRepository;

    public AssetController(AssetRepository assetRepository, AreaRepository areaRepository,
                            LocationRepository locationRepository) {
        this.assetRepository = assetRepository;
        this.areaRepository = areaRepository;
        this.locationRepository = locationRepository;
    }

    @GetMapping
    public Map<String, List<AssetResponse>> list(@AuthenticationPrincipal AuthPrincipal principal) {
        var assets = assetRepository.findByLocationIdOrderByNameAsc(principal.locationId())
                .stream().map(AssetResponse::from).toList();
        return Map.of("assets", assets);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, AssetResponse> create(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody CreateAssetRequest request) {
        Asset asset = new Asset();
        asset.setLocation(locationRepository.getReferenceById(principal.locationId()));
        asset.setName(request.name());
        asset.setNotes(request.notes());
        if (request.areaId() != null) {
            asset.setArea(areaRepository.getReferenceById(request.areaId()));
        }
        assetRepository.save(asset);
        return Map.of("asset", AssetResponse.from(asset));
    }
}
