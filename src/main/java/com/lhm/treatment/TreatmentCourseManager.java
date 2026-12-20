package com.lhm.treatment;

import com.lhm.notification.INotification;
import com.lhm.patientmanagement.Patient;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Manages treatment courses and triggers notifications when they change.
 * Depends only on the INotification interface, not on the
 * NotificationController class.
 */
public class TreatmentCourseManager {

    private final List<TreatmentCourse> courses = new ArrayList<>();
    private final INotification notifier;

    /**
     * @param notifier the notification service to call on changes, must not be
     * null
     * @throws IllegalArgumentException if notifier is null
     */
    public TreatmentCourseManager(INotification notifier) {
        if (notifier == null) {
            throw new IllegalArgumentException("Notifier must not be null");
        }
        this.notifier = notifier;
    }

    /**
     * Starts a new course for a patient and notifies them.
     * @param courseId 
     * @param patient
     * @param description
     * @return the created course
     */
    public TreatmentCourse startCourse(String courseId, Patient patient, String description) {
        TreatmentCourse course = new TreatmentCourse(courseId, patient, description);
        courses.add(course);
        notifier.triggerNotification(patient.getId(), "Treatment course " + courseId + " (" + description + ") has started");
        return course;
    }

    /**
     * Changes a course's status and notifies the patient if they still have an
     * active course.
     *
     * @param course the course to change
     * @param newStatus the new status
     */
    public void changeStatus(TreatmentCourse course, TreatmentStatus newStatus) {
        course.updateStatus(newStatus);
        Patient patient = course.getPatient();

        if (patient.hasActiveTreatmentCourse()) {
            notifier.triggerNotification(patient.getId(), "Course " + course.getCourseId() + " is now " + newStatus);
        } else {
            System.out.println("  Notification skipped: " + patient.getId() + " has no active course");
        }
    }

    /**
     * @return read-only list of all courses
     */
    public List<TreatmentCourse> getAllCourses() {
        return Collections.unmodifiableList(courses);
    }
}
