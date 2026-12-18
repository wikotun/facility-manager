package com.skyzone.maintenance.web;

import com.skyzone.maintenance.domain.PMTask;
import com.skyzone.maintenance.dto.PmTaskDtos.*;
import com.skyzone.maintenance.repository.PMCompletionRepository;
import com.skyzone.maintenance.repository.PMTaskRepository;
import com.skyzone.maintenance.security.AuthPrincipal;
import com.skyzone.maintenance.service.PmTaskService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/pm-tasks")
public class PmTaskController {

    private final PMTaskRepository pmTaskRepository;
    private final PMCompletionRepository pmCompletionRepository;
    private final PmTaskService pmTaskService;

    public PmTaskController(PMTaskRepository pmTaskRepository, PMCompletionRepository pmCompletionRepository,
                             PmTaskService pmTaskService) {
        this.pmTaskRepository = pmTaskRepository;
        this.pmCompletionRepository = pmCompletionRepository;
        this.pmTaskService = pmTaskService;
    }

    @GetMapping
    public Map<String, List<PmTaskResponse>> list(@AuthenticationPrincipal AuthPrincipal principal) {
        var tasks = pmTaskRepository.findByLocationIdOrderByNextDueAsc(principal.locationId())
                .stream()
                .map(t -> PmTaskResponse.from(t, pmCompletionRepository.findByPmTaskIdOrderByCompletedAtDesc(t.getId())))
                .toList();
        return Map.of("pmTasks", tasks);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, PmTaskResponse> create(
            @AuthenticationPrincipal AuthPrincipal principal,
            @Valid @RequestBody CreatePmTaskRequest request) {
        PMTask task = pmTaskService.create(principal, request);
        return Map.of("pmTask", PmTaskResponse.from(task, List.of()));
    }

    @PostMapping("/{id}/complete")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> complete(
            @AuthenticationPrincipal AuthPrincipal principal,
            @PathVariable UUID id,
            @RequestBody(required = false) CompletePmTaskRequest request) {
        String notes = request != null ? request.notes() : null;
        UUID workOrderId = request != null ? request.workOrderId() : null;
        var completion = pmTaskService.complete(principal, id, notes, workOrderId);
        var task = pmTaskRepository.findByIdAndLocationId(id, principal.locationId()).orElseThrow();
        return Map.of(
                "completion", CompletionResponse.from(completion),
                "pmTask", PmTaskResponse.from(task, pmCompletionRepository.findByPmTaskIdOrderByCompletedAtDesc(id)));
    }
}
