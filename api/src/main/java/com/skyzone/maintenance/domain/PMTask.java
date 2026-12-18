package com.skyzone.maintenance.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

// The recurring *definition*. History of each occurrence lives in
// PMCompletion so "last completed" never overwrites itself.
@Entity
@Table(name = "pm_tasks")
@Getter
@Setter
@NoArgsConstructor
public class PMTask {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "location_id", nullable = false)
    private Location location;

    @ManyToOne
    @JoinColumn(name = "area_id")
    private Area area;

    @ManyToOne
    @JoinColumn(name = "asset_id")
    private Asset asset;

    @Column(name = "planned_activity", nullable = false)
    private String plannedActivity;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PMFrequency frequency;

    @Column(name = "responsible_user_id")
    private UUID responsibleUserId;

    @Column(name = "procedure_reference")
    private String procedureReference;

    @Column(name = "vendor_contact")
    private String vendorContact;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PMStatus status = PMStatus.SCHEDULED;

    @Column(name = "next_due")
    private Instant nextDue;

    @Column(columnDefinition = "text")
    private String notes;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();

    @OneToMany(mappedBy = "pmTask")
    private List<PMCompletion> completions = new ArrayList<>();
}
