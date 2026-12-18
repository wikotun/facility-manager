package com.skyzone.maintenance.web;

import com.skyzone.maintenance.dto.WalkthroughDtos.CreateWalkthroughRequest;
import com.skyzone.maintenance.dto.WalkthroughDtos.WalkthroughResponse;
import com.skyzone.maintenance.repository.WalkthroughRepository;
import com.skyzone.maintenance.security.AuthPrincipal;
import com.skyzone.maintenance.service.WalkthroughService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/walkthroughs")
public class WalkthroughController {

    private final WalkthroughRepository walkthroughRepository;
    private final WalkthroughService walkthroughService;

    public WalkthroughController(WalkthroughRepository walkthroughRepository, WalkthroughService walkthroughService) {
        this.walkthroughRepository = walkthroughRepository;
        this.walkthroughService = walkthroughService;
    }

    @GetMapping
    public Map<String, List<WalkthroughResponse>> list(@AuthenticationPrincipal AuthPrincipal principal) {
        var walkthroughs = walkthroughRepository.findByLocationIdOrderByCheckedAtDesc(principal.locationId())
                .stream().map(WalkthroughResponse::from).toList();
        return Map.of("walkthroughs", walkthroughs);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, WalkthroughResponse> create(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody CreateWalkthroughRequest request) {
        var walkthrough = walkthroughService.create(principal, request);
        return Map.of("walkthrough", WalkthroughResponse.from(walkthrough));
    }
}
