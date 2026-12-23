package com.javatalentnetwork.hrleave.domain;

public enum LeaveRequestStatus {
    DRAFT,
    SUBMITTED,
    PENDING_MANAGER,
    PENDING_HR,
    APPROVED,
    REJECTED,
    CANCELLED
}