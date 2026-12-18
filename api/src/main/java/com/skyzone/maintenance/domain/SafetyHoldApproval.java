package com.skyzone.maintenance.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

// One row per leadership sign-off. A work order with safetyHold=true cannot
// move to a "returned to service" status without one of these existing.
@Entity
@Table(name = "safety_hold_approvals")
@Getter
@Setter
@NoArgsConstructor
public class SafetyHoldApproval {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(optional = false)
    @JoinColumn(name = "work_order_id", nullable = false, unique = true)
    private WorkOrder workOrder;

    @ManyToOne(optional = false)
    @JoinColumn(name = "approved_by_id", nullable = false)
    private User approvedBy;

    @Column(name = "approved_at", nullable = false)
    private Instant approvedAt = Instant.now();

    @Column(columnDefinition = "text")
    private String notes;
}
