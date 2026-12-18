package com.skyzone.maintenance.config;

import com.skyzone.maintenance.domain.*;
import com.skyzone.maintenance.repository.*;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Component
public class DataSeeder implements CommandLineRunner {

    private final LocationRepository locationRepository;
    private final UserRepository userRepository;
    private final AreaRepository areaRepository;
    private final AssetRepository assetRepository;
    private final WorkOrderRepository workOrderRepository;
    private final PMTaskRepository pmTaskRepository;
    private final PasswordEncoder passwordEncoder;

    public DataSeeder(
            LocationRepository locationRepository,
            UserRepository userRepository,
            AreaRepository areaRepository,
            AssetRepository assetRepository,
            WorkOrderRepository workOrderRepository,
            PMTaskRepository pmTaskRepository,
            PasswordEncoder passwordEncoder) {
        this.locationRepository = locationRepository;
        this.userRepository = userRepository;
        this.areaRepository = areaRepository;
        this.assetRepository = assetRepository;
        this.workOrderRepository = workOrderRepository;
        this.pmTaskRepository = pmTaskRepository;
        this.passwordEncoder = passwordEncoder;
    }

    @Override
    public void run(String... args) {
        if (userRepository.count() > 0) {
            return;
        }

        Location location = new Location();
        location.setName("Sky Zone Owings Mills");
        locationRepository.save(location);

        String passwordHash = passwordEncoder.encode("skyzone123");

        User admin = newUser(location, "Alex Admin", "admin@skyzone-owingsmills.test", passwordHash, Role.ADMIN);
        User lead = newUser(location, "Lee Leadership", "leadership@skyzone-owingsmills.test", passwordHash, Role.LEADERSHIP);
        User tech = newUser(location, "Tyler Tech", "tech@skyzone-owingsmills.test", passwordHash, Role.MAINTENANCE);
        userRepository.saveAll(java.util.List.of(admin, lead, tech));

        Area mainCourt = newArea(location, "Main Court");
        Area ninjaCourse = newArea(location, "Ninja Course");
        areaRepository.saveAll(java.util.List.of(
                mainCourt, ninjaCourse, newArea(location, "Foam Pit"), newArea(location, "Café"), newArea(location, "Party Rooms")));

        Asset trampolineBed = newAsset(location, mainCourt, "Trampoline bed #12");
        Asset warpedWall = newAsset(location, ninjaCourse, "Warped wall");
        assetRepository.saveAll(java.util.List.of(trampolineBed, warpedWall));

        // A sample safety-hold work order, left unapproved, to exercise the
        // approval workflow immediately after seeding.
        WorkOrder holdOrder = new WorkOrder();
        holdOrder.setLocation(location);
        holdOrder.setTaskNumber(1);
        holdOrder.setArea(mainCourt);
        holdOrder.setAsset(trampolineBed);
        holdOrder.setWorkType(WorkType.CORRECTIVE_REPAIR);
        holdOrder.setDescription("Torn trampoline bed spotted during walkthrough");
        holdOrder.setPriority(Priority.CRITICAL);
        holdOrder.setSafetyHold(true);
        holdOrder.setStatus(WorkOrderStatus.ON_HOLD);
        holdOrder.setReportedBy(tech);
        holdOrder.setAssignedTo(tech);
        workOrderRepository.save(holdOrder);

        // A routine, already-completed work order for dashboard counts.
        WorkOrder completedOrder = new WorkOrder();
        completedOrder.setLocation(location);
        completedOrder.setTaskNumber(2);
        completedOrder.setArea(ninjaCourse);
        completedOrder.setAsset(warpedWall);
        completedOrder.setWorkType(WorkType.CLEANING);
        completedOrder.setDescription("Monthly deep clean of warped wall padding");
        completedOrder.setPriority(Priority.LOW);
        completedOrder.setStatus(WorkOrderStatus.COMPLETED);
        completedOrder.setReportedBy(tech);
        completedOrder.setAssignedTo(tech);
        completedOrder.setLaborHours(new java.math.BigDecimal("1.5"));
        completedOrder.setCompletedDate(Instant.now());
        workOrderRepository.save(completedOrder);

        PMTask pmTask = new PMTask();
        pmTask.setLocation(location);
        pmTask.setArea(mainCourt);
        pmTask.setAsset(trampolineBed);
        pmTask.setPlannedActivity("Inspect trampoline springs and bed stitching");
        pmTask.setFrequency(PMFrequency.MONTHLY);
        pmTask.setResponsibleUserId(tech.getId());
        pmTask.setNextDue(Instant.now().minus(2, ChronoUnit.DAYS));
        pmTask.setStatus(PMStatus.DUE);
        pmTaskRepository.save(pmTask);

        System.out.println("Seed complete. All seeded users share the password: skyzone123");
    }

    private User newUser(Location location, String name, String email, String passwordHash, Role role) {
        User user = new User();
        user.setLocation(location);
        user.setName(name);
        user.setEmail(email);
        user.setPasswordHash(passwordHash);
        user.setRole(role);
        return user;
    }

    private Area newArea(Location location, String name) {
        Area area = new Area();
        area.setLocation(location);
        area.setName(name);
        return area;
    }

    private Asset newAsset(Location location, Area area, String name) {
        Asset asset = new Asset();
        asset.setLocation(location);
        asset.setArea(area);
        asset.setName(name);
        return asset;
    }
}
