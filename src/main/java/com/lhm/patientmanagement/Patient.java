package com.lhm.patientmanagement;

import com.lhm.treatment.TreatmentCourse;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A registered client of LHM receiving care. Keeps a medical history where
 * successful notifications are recorded.
 */
public class Patient extends Person {

    private final List<String> medicalHistory = new ArrayList<>();
    private final List<TreatmentCourse> treatmentCourses = new ArrayList<>();
    private Practitioner assignedPractitioner;

    /**
     * Creates a patient.
     *
     * @param id unique patient id
     * @param name full name
     * @param contactInfo email or phone number
     * @param preferredChannel EMAIL or SMS
     */
    public Patient(String id, String name, String contactInfo, DeliveryPreference preferredChannel) {
        super(id, name, contactInfo, preferredChannel);
    }

    /**
     * Adds an entry to the patient's medical history.
     *
     * @param entry text to record, must not be blank
     * @throws IllegalArgumentException if entry is null or blank
     */
    public void addMedicalHistoryEntry(String entry) {
        if (entry == null || entry.isBlank()) {
            throw new IllegalArgumentException("Entry must not be blank");
        }
        medicalHistory.add(entry);
    }

    /**
     * Links a treatment course to this patient. Called automatically by
     * TreatmentCourse's constructor.
     *
     * @param course the course to add, must not be null
     * @throws IllegalArgumentException if course is null
     */
    public void addTreatmentCourse(TreatmentCourse course) {
        if (course == null) {
            throw new IllegalArgumentException("Course must not be null");
        }
        if (course.getPatient() != this) {
            throw new IllegalArgumentException("Course " + course.getCourseId() + " belongs to another patient");
        }
        if (!treatmentCourses.contains(course)) {
            treatmentCourses.add(course);
        }
    }

    /**
     * @return read-only list of this patient's treatment courses
     */
    public List<TreatmentCourse> getTreatmentCourses() {
        return Collections.unmodifiableList(treatmentCourses);
    }

    /**
     * Checks the use case pre-condition: the patient must have at least one
     * active course.
     *
     * @return true if any of the patient's courses is active
     */
    public boolean hasActiveTreatmentCourse() {
        for (TreatmentCourse c : treatmentCourses) {
            if (c.isActive()) {
                return true;
            }
        }
        return false;
    }

    /**
     * Returns a read-only view of the history, so outside code cannot clear or
     * edit it.
     *
     * @return unmodifiable list of history entries
     */
    public List<String> getMedicalHistory() {
        return Collections.unmodifiableList(medicalHistory);
    }

    @Override
    public String getRole() {
        return "Patient";
    }

    /**
     * @return the practitioner allocated to this patient, or null if none
     */
    public Practitioner getAssignedPractitioner() {
        return assignedPractitioner;
    }

    /**
     * Allocates a practitioner to this patient.
     *
     * @param assignedPractitioner the responsible practitioner
     */
    public void setAssignedPractitioner(Practitioner assignedPractitioner) {
        this.assignedPractitioner = assignedPractitioner;
    }
}
