package com.petconnect.userservice.entity;

/**
 * Application roles shared across all PetConnect microservices.
 * The JWT carries this value so downstream services can authorise without
 * calling the User Service on every request.
 */
public enum Role {
    USER,
    SHELTER,
    VETERINARIAN,
    ADMIN
}
