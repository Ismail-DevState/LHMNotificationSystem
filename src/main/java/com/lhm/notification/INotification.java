package com.lhm.notification;

/**
 * Lets TreatmentCourseManager trigger notifications without knowing how they
 * are formatted, retried or logged.
 */
public interface INotification {

    /**
     * @param patientId id of the patient to notify
     * @param details what changed
     * @return true if delivered, false otherwise
     * @throws IllegalArgumentException if no patient has that id
     */
    boolean triggerNotification(String patientId, String details);
}
