package com.lhm.patientmanagement;

import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * In-memory implementation of IPatientData (stands in for a real database).
 */
public class PatientRepository implements IPatientData {

    private final Map<String, Patient> patients = new HashMap<>();   // key = patient id

    /**
     * Registers a patient.
     *
     * @param patient the patient to add, must not be null
     * @throws IllegalArgumentException if patient is null or the id is already
     * used
     */
    public void addPatient(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient must not be null");
        }
        if (patients.containsKey(patient.getId())) {
            throw new IllegalArgumentException("Duplicate patient id: " + patient.getId());
        }
        patients.put(patient.getId(), patient);
    }

    @Override
    public Patient findPatientById(String patientId) {
        return patients.get(patientId);   // Map.get returns null if not found
    }

    @Override
    public String getContactInfo(String patientId) {
        Patient patient = findPatientById(patientId);
        if (patient == null) {
            return null;
        }
        return patient.getContactInfo();
    }

    /**
     * @return read-only view of all registered patients
     */
    public Collection<Patient> getAllPatients() {
        return Collections.unmodifiableCollection(patients.values());
    }
}
