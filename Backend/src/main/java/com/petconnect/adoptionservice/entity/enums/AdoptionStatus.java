package com.petconnect.adoptionservice.entity.enums;

/**
 * PENDING  – awaiting shelter review.
 * APPROVED – shelter accepted; triggers pet status → ADOPTED.
 * REJECTED – shelter declined or auto-rejected when another request was approved.
 */
public enum AdoptionStatus {
    PENDING,
    APPROVED,
    REJECTED
}
