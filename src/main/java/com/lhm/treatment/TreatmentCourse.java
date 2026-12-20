package com.lhm.treatment;

import com.lhm.patientmanagement.Patient;

public class TreatmentCourse {

    private final String courseId;
    private final Patient patient;
    private String description;
    private TreatmentStatus status;

    /**
     * Creates a new active treatment course and links it to its patient.
     *
     * @param courseId unique course id, must not be blank
     * @param patient the patient this course belongs to, must not be null
     * @param description short description, e.g. "Physiotherapy - knee"
     * @throws IllegalArgumentException if courseId is blank or patient is null
     */
    public TreatmentCourse(String courseId, Patient patient, String description) {
        if (courseId == null || courseId.isBlank()) {
            throw new IllegalArgumentException("CourseId must not be blank");
        }
        if (patient == null) {
            throw new IllegalArgumentException("Patient must not be null");
        }

        this.courseId = courseId;
        this.patient = patient;
        this.description = description;
        this.status = TreatmentStatus.ACTIVE;

        patient.addTreatmentCourse(this);
    }

    /**
     * @return the unique id of this course
     */
    public String getCourseId() {
        return courseId;
    }

    /**
     * @return the patient this course belongs to
     */
    public Patient getPatient() {
        return patient;
    }

    /**
     * @return a short description of the treatment
     */
    public String getDescription() {
        return description;
    }

    public TreatmentStatus getStatus() {
        return status;
    }

    /**
     * @return true if this course is currently active
     */
    public boolean isActive() {
        return status == TreatmentStatus.ACTIVE;
    }

    /**
     * Changes the status of the course. A course that is COMPLETED or CANCELLED
     * is closed and cannot be changed.
     *
     * @param newStatus the new status, must not be null
     * @throws IllegalArgumentException if newStatus is null
     * @throws IllegalStateException if the course is already closed
     */
    public void updateStatus(TreatmentStatus newStatus) {
        if (newStatus == null) {
            throw new IllegalArgumentException("New status must not be null");
        }
        if (status == TreatmentStatus.COMPLETED || status == TreatmentStatus.CANCELLED) {
            throw new IllegalStateException("Course " + courseId + " is closed");
        }

        this.status = newStatus;
    }

    @Override
    public String toString() {
        return "TreatmentCourse[" + courseId + ", " + status + "]";
    }
}
