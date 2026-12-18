package com.skyzone.maintenance.domain;

public enum WorkOrderStatus {
    OPEN,
    IN_PROGRESS,
    WAITING_ON_PARTS,
    WAITING_ON_VENDOR,
    ON_HOLD,
    COMPLETED,
    CANCELLED
}
