package com.skyzone.maintenance.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "work_orders")
@Getter
@Setter
@NoArgsConstructor
public class WorkOrder {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Human-readable sequence per location, assigned by WorkOrderService
    // before the first save (see nextTaskNumber query) rather than a JPA
    // @GeneratedValue, since that annotation only applies to @Id fields.
    @Column(name = "task_number", nullable = false)
    private Integer taskNumber;

    @ManyToOne(optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @ManyToOne
    @JoinColumn(name = "area_id")
    private Area area;

    @ManyToOne
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @Enumerated(EnumType.STRING)
    @Column(name = "work_type", nullable = false)
    private WorkType workType;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Priority priority;

    @Column(name = "safety_hold", nullable = false)
    private boolean safetyHold = false;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WorkOrderStatus status = WorkOrderStatus.OPEN;

    @ManyToOne(optional = false)
    @JoinColumn(name = "reported_by_id", nullable = false)
    private User reportedBy;

    @ManyToOne
    @JoinColumn(name = "assigned_to_id")
    private User assignedTo;

    @Column(name = "action_taken", columnDefinition = "text")
    private String actionTaken;

    @Column(name = "parts_material", columnDefinition = "text")
    private String partsMaterial;

    @Column(name = "labor_hours", precision = 6, scale = 2)
    private BigDecimal laborHours;

    @Column(name = "vendor_cost", precision = 10, scale = 2)
    private BigDecimal vendorCost;

    @Column(name = "target_date")
    private Instant targetDate;

    @Column(name = "completed_date")
    private Instant completedDate;

    @Column(name = "follow_up_notes", columnDefinition = "text")
    private String followUpNotes;

    @Column(name = "reported_at", nullable = false)
    private Instant reportedAt = Instant.now();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt = Instant.now();

    @OneToOne(mappedBy = "workOrder")
    private SafetyHoldApproval safetyHoldApproval;

    @PreUpdate
    void onUpdate() {
        this.updatedAt = Instant.now();
    }
}
