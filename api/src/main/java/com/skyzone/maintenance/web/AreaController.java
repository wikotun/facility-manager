package com.skyzone.maintenance.web;

import com.skyzone.maintenance.domain.Area;
import com.skyzone.maintenance.dto.LookupDtos.AreaResponse;
import com.skyzone.maintenance.dto.LookupDtos.CreateAreaRequest;
import com.skyzone.maintenance.repository.AreaRepository;
import com.skyzone.maintenance.repository.LocationRepository;
import com.skyzone.maintenance.security.AuthPrincipal;
import com.skyzone.maintenance.web.ApiException;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/areas")
public class AreaController {

    private final AreaRepository areaRepository;
    private final LocationRepository locationRepository;

    public AreaController(AreaRepository areaRepository, LocationRepository locationRepository) {
        this.areaRepository = areaRepository;
        this.locationRepository = locationRepository;
    }

    @GetMapping
    public Map<String, List<AreaResponse>> list(@AuthenticationPrincipal AuthPrincipal principal) {
        var areas = areaRepository.findByLocationIdOrderByNameAsc(principal.locationId())
                .stream().map(AreaResponse::from).toList();
        return Map.of("areas", areas);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, AreaResponse> create(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody CreateAreaRequest request) {
        Area area = new Area();
        area.setLocation(locationRepository.getReferenceById(principal.locationId()));
        area.setName(request.name());
        areaRepository.save(area);
        return Map.of("area", AreaResponse.from(area));
    }
}
