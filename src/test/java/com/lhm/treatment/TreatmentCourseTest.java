package com.lhm.treatment;

import com.lhm.patientmanagement.DeliveryPreference;
import com.lhm.patientmanagement.Patient;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for TreatmentCourse: the course-patient association (OCL 5),
 * the starting status (OCL 10) and the status change rules (OCL 9).
 */
class TreatmentCourseTest {

    private Patient john;
    private Patient amy;
    private TreatmentCourse course;

    @BeforeEach
    void setUp() {
        john = new Patient("P001", "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL);
        amy = new Patient("P002", "Amy Lee", "+447700900789", DeliveryPreference.SMS);
        course = new TreatmentCourse("TC001", john, "Physiotherapy - knee");
    }

    // ---------- Creation and association (OCL 5, OCL 10) ----------

    @Test
    @DisplayName("UT13: OCL 10 StartsActive - a new course starts as ACTIVE")
    void newCourseIsActive() {
        assertEquals(TreatmentStatus.ACTIVE, course.getStatus());
        assertTrue(course.isActive());
    }

    @Test
    @DisplayName("UT14: OCL 5 ConsistentLink - course is linked to its patient in both directions")
    void courseLinkedBothWays() {
        assertSame(john, course.getPatient());
        assertTrue(john.getTreatmentCourses().contains(course));
        assertTrue(john.hasActiveTreatmentCourse());
    }

    @Test
    @DisplayName("UT15: OCL 5 OneOwner - a course cannot be created without a patient")
    void courseWithoutPatientRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new TreatmentCourse("TC002", null, "Dental check-up"));
    }

    @Test
    @DisplayName("UT16: A course cannot be created with a blank id")
    void blankCourseIdRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new TreatmentCourse(" ", john, "Dental check-up"));
    }

    @Test
    @DisplayName("UT17: OCL 5 - a course cannot be added to another patient or added twice")
    void courseCannotBelongToTwoPatients() {
        assertThrows(IllegalArgumentException.class, () -> amy.addTreatmentCourse(course));

        john.addTreatmentCourse(course);   // already linked by the constructor

        assertEquals(1, john.getTreatmentCourses().size());
        assertTrue(amy.getTreatmentCourses().isEmpty());
    }

    // ---------- Status changes (OCL 9) ----------

    @Test
    @DisplayName("UT18: OCL 9 StatusChanged - an open course can change status")
    void openCourseCanChangeStatus() {
        course.updateStatus(TreatmentStatus.SUSPENDED);
        assertEquals(TreatmentStatus.SUSPENDED, course.getStatus());

        course.updateStatus(TreatmentStatus.ACTIVE);
        assertEquals(TreatmentStatus.ACTIVE, course.getStatus());
    }

    @Test
    @DisplayName("UT19: OCL 9 NotClosed - a COMPLETED course cannot change status")
    void completedCourseIsClosed() {
        course.updateStatus(TreatmentStatus.COMPLETED);

        assertThrows(IllegalStateException.class,
                () -> course.updateStatus(TreatmentStatus.ACTIVE));
        assertEquals(TreatmentStatus.COMPLETED, course.getStatus());
    }

    @Test
    @DisplayName("UT20: OCL 9 NotClosed - a CANCELLED course cannot change status")
    void cancelledCourseIsClosed() {
        course.updateStatus(TreatmentStatus.CANCELLED);

        assertThrows(IllegalStateException.class,
                () -> course.updateStatus(TreatmentStatus.SUSPENDED));
        assertEquals(TreatmentStatus.CANCELLED, course.getStatus());
    }

    @Test
    @DisplayName("UT21: OCL 9 NotNull - status cannot be set to null")
    void nullStatusRejected() {
        assertThrows(IllegalArgumentException.class, () -> course.updateStatus(null));
        assertEquals(TreatmentStatus.ACTIVE, course.getStatus());
    }
}