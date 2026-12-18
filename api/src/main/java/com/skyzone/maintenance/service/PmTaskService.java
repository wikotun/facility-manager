package com.skyzone.maintenance.service;

import com.skyzone.maintenance.domain.*;
import com.skyzone.maintenance.dto.PmTaskDtos.CreatePmTaskRequest;
import com.skyzone.maintenance.repository.*;
import com.skyzone.maintenance.security.AuthPrincipal;
import com.skyzone.maintenance.web.ApiException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.UUID;

@Service
public class PmTaskService {

    private final PMTaskRepository pmTaskRepository;
    private final PMCompletionRepository pmCompletionRepository;
    private final WorkOrderRepository workOrderRepository;
    private final AreaRepository areaRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;
    private final NextDueCalculator nextDueCalculator;

    public PmTaskService(
            PMTaskRepository pmTaskRepository,
            PMCompletionRepository pmCompletionRepository,
            WorkOrderRepository workOrderRepository,
            AreaRepository areaRepository,
            AssetRepository assetRepository,
            UserRepository userRepository,
            LocationRepository locationRepository,
            NextDueCalculator nextDueCalculator) {
        this.pmTaskRepository = pmTaskRepository;
        this.pmCompletionRepository = pmCompletionRepository;
        this.workOrderRepository = workOrderRepository;
        this.areaRepository = areaRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
        this.nextDueCalculator = nextDueCalculator;
    }

    @Transactional
    public PMTask create(AuthPrincipal principal, CreatePmTaskRequest request) {
        PMTask task = new PMTask();
        task.setLocation(locationRepository.getReferenceById(principal.locationId()));
        if (request.areaId() != null) task.setArea(areaRepository.getReferenceById(request.areaId()));
        if (request.assetId() != null) task.setAsset(assetRepository.getReferenceById(request.assetId()));
        task.setPlannedActivity(request.plannedActivity());
        task.setFrequency(request.frequency());
        task.setResponsibleUserId(request.responsibleUserId());
        task.setProcedureReference(request.procedureReference());
        task.setVendorContact(request.vendorContact());
        task.setNotes(request.notes());
        task.setNextDue(nextDueCalculator.compute(request.frequency(), null));

        pmTaskRepository.save(task);
        return task;
    }

    // Append-only: logs a new PMCompletion row and recomputes nextDue. The
    // PM task's own "last completed" is never overwritten in place, so
    // history of every occurrence survives.
    @Transactional
    public PMCompletion complete(AuthPrincipal principal, UUID taskId, String notes, UUID workOrderId) {
        PMTask task = pmTaskRepository.findByIdAndLocationId(taskId, principal.locationId())
                .orElseThrow(() -> ApiException.notFound("PM task not found"));

        Instant completedAt = Instant.now();

        PMCompletion completion = new PMCompletion();
        completion.setPmTask(task);
        completion.setCompletedBy(userRepository.getReferenceById(principal.userId()));
        completion.setCompletedAt(completedAt);
        completion.setNotes(notes);
        if (workOrderId != null) completion.setWorkOrder(workOrderRepository.getReferenceById(workOrderId));
        pmCompletionRepository.save(completion);

        task.setStatus(PMStatus.COMPLETED);
        task.setNextDue(nextDueCalculator.compute(task.getFrequency(), completedAt));

        return completion;
    }
}
