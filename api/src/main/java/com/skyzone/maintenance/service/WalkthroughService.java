package com.skyzone.maintenance.service;

import com.skyzone.maintenance.domain.*;
import com.skyzone.maintenance.dto.WalkthroughDtos.CreateWalkthroughRequest;
import com.skyzone.maintenance.repository.*;
import com.skyzone.maintenance.security.AuthPrincipal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class WalkthroughService {

    private final WalkthroughRepository walkthroughRepository;
    private final WorkOrderRepository workOrderRepository;
    private final AreaRepository areaRepository;
    private final AssetRepository assetRepository;
    private final UserRepository userRepository;
    private final LocationRepository locationRepository;

    public WalkthroughService(
            WalkthroughRepository walkthroughRepository,
            WorkOrderRepository workOrderRepository,
            AreaRepository areaRepository,
            AssetRepository assetRepository,
            UserRepository userRepository,
            LocationRepository locationRepository) {
        this.walkthroughRepository = walkthroughRepository;
        this.workOrderRepository = workOrderRepository;
        this.areaRepository = areaRepository;
        this.assetRepository = assetRepository;
        this.userRepository = userRepository;
        this.locationRepository = locationRepository;
    }

    // When a finding is marked NEEDS_ATTENTION and the caller asked for it,
    // a linked work order is created in the same transaction instead of
    // forcing staff to re-key the same issue into the work log separately.
    @Transactional
    public Walkthrough create(AuthPrincipal principal, CreateWalkthroughRequest request) {
        User checkedBy = userRepository.getReferenceById(principal.userId());
        Location location = locationRepository.getReferenceById(principal.locationId());

        WorkOrder linkedWorkOrder = null;
        if (request.createWorkOrder() && request.result() == WalkthroughResult.NEEDS_ATTENTION) {
            linkedWorkOrder = new WorkOrder();
            linkedWorkOrder.setLocation(location);
            linkedWorkOrder.setTaskNumber(workOrderRepository.maxTaskNumber(principal.locationId()) + 1);
            if (request.areaId() != null) linkedWorkOrder.setArea(areaRepository.getReferenceById(request.areaId()));
            if (request.assetId() != null) linkedWorkOrder.setAsset(assetRepository.getReferenceById(request.assetId()));
            linkedWorkOrder.setWorkType(WorkType.INSPECTION);
            linkedWorkOrder.setDescription(
                    request.observation() != null && !request.observation().isBlank()
                            ? request.observation()
                            : request.itemToReview());
            linkedWorkOrder.setPriority(request.areaRestricted() ? Priority.CRITICAL : Priority.MEDIUM);
            linkedWorkOrder.setSafetyHold(request.areaRestricted());
            linkedWorkOrder.setReportedBy(checkedBy);
            workOrderRepository.save(linkedWorkOrder);
        }

        Walkthrough walkthrough = new Walkthrough();
        walkthrough.setLocation(location);
        if (request.areaId() != null) walkthrough.setArea(areaRepository.getReferenceById(request.areaId()));
        if (request.assetId() != null) walkthrough.setAsset(assetRepository.getReferenceById(request.assetId()));
        walkthrough.setCheckedBy(checkedBy);
        walkthrough.setItemToReview(request.itemToReview());
        walkthrough.setResult(request.result());
        walkthrough.setObservation(request.observation());
        walkthrough.setAreaRestricted(request.areaRestricted());
        walkthrough.setEscalatedTo(request.escalatedTo());
        walkthrough.setWorkOrder(linkedWorkOrder);

        walkthroughRepository.save(walkthrough);
        return walkthrough;
    }
}
