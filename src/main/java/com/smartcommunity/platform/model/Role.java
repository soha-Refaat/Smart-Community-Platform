package com.smartcommunity.platform.model;

/**
 * User roles across the platform.
 * Used by Spring Security to restrict access (e.g. /admin/**, /volunteer/**, /family/**, /ngo/**).
 */
public enum Role {
    ADMIN,
    NGO,
    VOLUNTEER,
    FAMILY
}
