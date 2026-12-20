package com.lhm.patientmanagement;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A healthcare professional at LHM who receives notifications and handles
 * manual follow-ups when automated delivery fails.
 */
public class Practitioner extends Person {

    private String specialty;
    private final List<String> followUpTasks = new ArrayList<>();
    
    /**
     * Creates a practitioner.
     *
     * @param id unique practitioner id
     * @param name full name
     * @param contactInfo email or phone number
     * @param preferredChannel EMAIL or SMS
     * @param specialty specific field of expertise 
     * @throws IllegalArgumentException for null or blank specialty
     */

    public Practitioner(String id, String name, String contactInfo, DeliveryPreference preferredChannel, String specialty) {
        super(id, name, contactInfo, preferredChannel);
        if (specialty == null || specialty.isBlank()) {
            throw new IllegalArgumentException("Practitioner specialty must not be blank");
        }
        this.specialty = specialty;
    }

    public String getSpecialty() {
        return specialty;
    }

    @Override
    public String getRole() {
        return "Practitioner";
    }

    /**
     * Flags a patient for manual follow-up after automated delivery failed.
     *
     * @param task description of what to do, must not be blank
     * @throws IllegalArgumentException if task is null or blank
     */
    public void addFollowUpTask(String task) {
        if (task == null || task.isBlank()) {
            throw new IllegalArgumentException("Task must not be blank");
        }
        followUpTasks.add(task);
    }

    /**
     * @return read-only list of pending follow-up tasks
     */
    public List<String> getFollowUpTasks() {
        return Collections.unmodifiableList(followUpTasks);
    }
}
