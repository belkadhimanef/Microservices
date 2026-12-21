package com.petconnect.adoptionservice.entity.enums;

/**
 * AVAILABLE – listed and open for adoption requests.
 * PENDING    – at least one adoption request is under review.
 * ADOPTED    – successfully adopted; no further requests accepted.
 */
public enum PetStatus {
    AVAILABLE,
    PENDING,
    ADOPTED
}
