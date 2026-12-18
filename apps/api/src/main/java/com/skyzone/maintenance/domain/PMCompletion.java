package com.skyzone.maintenance.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

// Append-only: one row per PM occurrence actually performed.
@Entity
@Table(name = "pm_completions")
@Getter
@Setter
@NoArgsConstructor
public class PMCompletion {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "pm_task_id", nullable = false)
    private PMTask pmTask;

    @ManyToOne(optional = false)
    @JoinColumn(name = "completed_by_id", nullable = false)
    private User completedBy;

    @Column(name = "completed_at", nullable = false)
    private Instant completedAt = Instant.now();

    @Column(columnDefinition = "text")
    private String notes;

    @ManyToOne
    @JoinColumn(name = "work_order_id")
    private WorkOrder workOrder;
}
