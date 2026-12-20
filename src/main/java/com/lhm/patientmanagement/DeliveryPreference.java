package com.lhm.patientmanagement;

/**
 * The delivery channel a person prefers to receive notifications on. Using an
 * enum instead of a String means only valid channels can be stored.
 */
public enum DeliveryPreference {
    EMAIL,
    SMS
}
