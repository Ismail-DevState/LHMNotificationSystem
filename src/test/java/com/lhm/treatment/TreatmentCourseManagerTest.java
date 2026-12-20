package com.lhm.treatment;

import com.lhm.delivery.FakeChannel;
import com.lhm.notification.INotification;
import com.lhm.notification.NotificationController;
import com.lhm.patientmanagement.DeliveryPreference;
import com.lhm.patientmanagement.Patient;
import com.lhm.patientmanagement.PatientRepository;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for TreatmentCourseManager: the post-conditions of startCourse()
 * (OCL 10), when a status change triggers a notification, and one
 * end-to-end integration test through the real NotificationController.
 */
class TreatmentCourseManagerTest {

    /**
     * Test double for INotification: records every call instead of sending,
     * so the manager can be tested on its own.
     */
    private static class RecordingNotifier implements INotification {

        private final List<String> calls = new ArrayList<>();

        @Override
        public boolean triggerNotification(String patientId, String details) {
            calls.add(patientId + ": " + details);
            return true;
        }
    }

    private RecordingNotifier notifier;
    private TreatmentCourseManager manager;
    private Patient john;

    @BeforeEach
    void setUp() {
        notifier = new RecordingNotifier();
        manager = new TreatmentCourseManager(notifier);
        john = new Patient("P001", "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL);
    }

    // ---------- OCL 10: startCourse() post-conditions ----------

    @Test
    @DisplayName("UT35: OCL 10 - startCourse returns an ACTIVE, linked, stored course and notifies once")
    void startCoursePostConditions() {
        int coursesBefore = manager.getAllCourses().size();

        TreatmentCourse result = manager.startCourse("TC001", john, "Physiotherapy - knee");

        assertEquals(TreatmentStatus.ACTIVE, result.getStatus());              // StartsActive
        assertSame(john, result.getPatient());                                 // Linked
        assertTrue(john.getTreatmentCourses().contains(result));               // Linked
        assertEquals(coursesBefore + 1, manager.getAllCourses().size());       // Stored
        assertEquals(1, notifier.calls.size());
        assertTrue(notifier.calls.get(0).startsWith("P001"));
    }

    @Test
    @DisplayName("UT36: Manager cannot be created without a notifier")
    void managerNeedsNotifier() {
        assertThrows(IllegalArgumentException.class, () -> new TreatmentCourseManager(null));
    }

    // ---------- Status changes ----------

    @Test
    @DisplayName("UT37: Status change is notified while the patient still has an active course")
    void statusChangeNotifiedWhenAnotherCourseActive() {
        TreatmentCourse physio = manager.startCourse("TC001", john, "Physiotherapy - knee");
        manager.startCourse("TC004", john, "Vaccination - flu");

        manager.changeStatus(physio, TreatmentStatus.SUSPENDED);

        assertEquals(3, notifier.calls.size());
        assertTrue(notifier.calls.get(2).contains("SUSPENDED"));
    }

    @Test
    @DisplayName("UT38: Known limitation - completing the last active course is not notified")
    void lastCourseCompletedIsSkipped() {
        TreatmentCourse physio = manager.startCourse("TC001", john, "Physiotherapy - knee");

        manager.changeStatus(physio, TreatmentStatus.COMPLETED);

        assertEquals(1, notifier.calls.size());   // only the "course started" notification
    }

    @Test
    @DisplayName("UT39: OCL 9 - changing a closed course is blocked and nothing is notified")
    void closedCourseChangeBlocked() {
        TreatmentCourse physio = manager.startCourse("TC001", john, "Physiotherapy - knee");
        manager.changeStatus(physio, TreatmentStatus.CANCELLED);

        assertThrows(IllegalStateException.class,
                () -> manager.changeStatus(physio, TreatmentStatus.ACTIVE));
        assertEquals(1, notifier.calls.size());
    }

    @Test
    @DisplayName("UT40: The course list cannot be changed from outside the manager")
    void courseListIsReadOnly() {
        TreatmentCourse physio = manager.startCourse("TC001", john, "Physiotherapy - knee");

        assertThrows(UnsupportedOperationException.class,
                () -> manager.getAllCourses().add(physio));
    }

    // ---------- Integration: manager + real controller ----------

    @Test
    @DisplayName("UT41: Integration - starting a course delivers a notification end to end")
    void startCourseEndToEnd() {
        FakeChannel email = FakeChannel.alwaysSucceeds();
        PatientRepository repo = new PatientRepository();
        repo.addPatient(john);
        NotificationController controller = new NotificationController(repo, email, FakeChannel.alwaysSucceeds());
        TreatmentCourseManager realManager = new TreatmentCourseManager(controller);

        realManager.startCourse("TC001", john, "Physiotherapy - knee");

        assertEquals(1, email.getAttempts());
        assertEquals(1, john.getMedicalHistory().size());
        assertTrue(john.getMedicalHistory().get(0).contains("TC001"));
    }
}
