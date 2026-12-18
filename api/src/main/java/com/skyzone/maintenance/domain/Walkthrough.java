package com.skyzone.maintenance.domain;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "walkthroughs")
@Getter
@Setter
@NoArgsConstructor
public class Walkthrough {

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

    @ManyToOne(optional = false)
    @JoinColumn(name = "checked_by_id", nullable = false)
    private User checkedBy;

    @Column(name = "item_to_review", nullable = false)
    private String itemToReview;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private WalkthroughResult result;

    @Column(columnDefinition = "text")
    private String observation;

    @Column(name = "area_restricted", nullable = false)
    private boolean areaRestricted = false;

    @Column(name = "escalated_to")
    private String escalatedTo;

    @Column(columnDefinition = "text")
    private String resolution;

    @ManyToOne
    @JoinColumn(name = "work_order_id")
    private WorkOrder workOrder;

    @Column(name = "checked_at", nullable = false)
    private Instant checkedAt = Instant.now();

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt = Instant.now();
}
