package com.lhm.treatment;

/**
 * The status of a treatment course. Using an enum means only these four
 * values can ever be stored.
 */
public enum TreatmentStatus {
    ACTIVE, SUSPENDED, COMPLETED, CANCELLED
}