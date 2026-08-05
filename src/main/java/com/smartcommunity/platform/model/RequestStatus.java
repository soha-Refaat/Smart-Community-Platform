package com.smartcommunity.platform.model;

/**
 * Lifecycle of a help request:
 * PENDING (just created)  -> Admin approves ->
 * OPEN (visible to volunteers/NGOs) -> Volunteer accepts ->
 * IN_PROGRESS -> proof uploaded ->
 * COMPLETED (family may rate)
 * Any stage can move to REJECTED or CANCELLED.
 */
public enum RequestStatus {
    PENDING,
    OPEN,
    IN_PROGRESS,
    COMPLETED,
    REJECTED,
    CANCELLED
}
