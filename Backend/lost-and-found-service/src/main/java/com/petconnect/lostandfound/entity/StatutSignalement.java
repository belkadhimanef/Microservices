package com.petconnect.lostandfound.entity;

/**
 * Lifecycle state of a report.  An OPEN report is visible and searchable;
 * a CLOSED report has been resolved (animal found / owner identified).
 */
public enum StatutSignalement {
    OPEN,
    CLOSED
}
