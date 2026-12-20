package com.lhm.notification;

import com.lhm.delivery.FakeChannel;
import com.lhm.patientmanagement.DeliveryPreference;
import com.lhm.patientmanagement.Patient;
import com.lhm.patientmanagement.PatientRepository;
import com.lhm.patientmanagement.Practitioner;
import com.lhm.treatment.TreatmentCourse;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit and integration tests for NotificationController: the main success
 * flow, alternative flows A1 and A2, the retry logic and the OCL pre- and
 * post-conditions of the Send Treatment Notification use case.
 */
class NotificationControllerTest {

    private FakeChannel email;
    private FakeChannel sms;
    private PatientRepository repo;
    private Practitioner drKhan;
    private Patient john;   // EMAIL, active course
    private Patient omar;   // SMS, active course
    private Patient amy;    // blank contact, active course (A1)
    private Patient tom;    // EMAIL, no course (pre-condition)

    // Arrange: fresh seed data before every test, so tests do not affect each other
    @BeforeEach
    void setUp() {
        email = FakeChannel.alwaysSucceeds();
        sms = FakeChannel.alwaysSucceeds();

        drKhan = new Practitioner("D001", "Dr Sara Khan", "+447700900123", DeliveryPreference.SMS, "Cardiology");

        john = new Patient("P001", "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL);
        omar = new Patient("P003", "Omar Ali", "+447700900456", DeliveryPreference.SMS);
        amy = new Patient("P002", "Amy Lee", "", DeliveryPreference.SMS);
        tom = new Patient("P004", "Tom Brown", "tom.brown@example.com", DeliveryPreference.EMAIL);

        john.setAssignedPractitioner(drKhan);
        omar.setAssignedPractitioner(drKhan);
        amy.setAssignedPractitioner(drKhan);

        new TreatmentCourse("TC001", john, "Physiotherapy - knee");
        new TreatmentCourse("TC002", omar, "Cardiology check-up");
        new TreatmentCourse("TC003", amy, "Dental check-up");

        repo = new PatientRepository();
        repo.addPatient(john);
        repo.addPatient(omar);
        repo.addPatient(amy);
        repo.addPatient(tom);
    }

    private NotificationController controllerWith(FakeChannel emailChannel, FakeChannel smsChannel) {
        return new NotificationController(repo, emailChannel, smsChannel);
    }

    // ---------- Main success flow ----------

    @Test
    @DisplayName("UT01: EMAIL patient is notified through the email channel")
    void emailPatientNotifiedByEmail() {
        NotificationController controller = controllerWith(email, sms);

        boolean result = controller.triggerNotification("P001", "Course started");

        assertTrue(result);
        assertEquals(1, email.getAttempts());
        assertEquals(0, sms.getAttempts());
        assertTrue(email.getDeliveredMessages().get(0).startsWith("john.smith@example.com"));
    }

    @Test
    @DisplayName("UT02: SMS patient is notified through the SMS channel")
    void smsPatientNotifiedBySms() {
        NotificationController controller = controllerWith(email, sms);

        boolean result = controller.triggerNotification("P003", "Course started");

        assertTrue(result);
        assertEquals(1, sms.getAttempts());
        assertEquals(0, email.getAttempts());
    }

    @Test
    @DisplayName("UT03: OCL 11 RecordedOnce - delivery adds exactly one history entry")
    void successRecordsHistoryOnce() {
        NotificationController controller = controllerWith(email, sms);
        int historyBefore = john.getMedicalHistory().size();

        controller.triggerNotification("P001", "Course started");

        assertEquals(historyBefore + 1, john.getMedicalHistory().size());
        assertEquals(1, controller.getSentNotifications().size());
        assertTrue(controller.getFailureLog().isEmpty());
    }

    @Test
    @DisplayName("UT04: Appointment reminder is delivered through the preferred channel")
    void appointmentReminderDelivered() {
        NotificationController controller = controllerWith(email, sms);

        boolean result = controller.triggerAppointmentReminder(john, LocalDateTime.now().plusDays(3));

        assertTrue(result);
        assertTrue(email.getDeliveredMessages().get(0).contains("LHM Reminder"));
    }

    // ---------- A1: missing contact details ----------

    @Test
    @DisplayName("UT05: A1 - blank contact is not sent, failure logged, follow-up created")
    void missingContactLogsFailure() {
        NotificationController controller = controllerWith(email, sms);

        boolean result = controller.triggerNotification("P002", "Course started");

        assertFalse(result);
        assertEquals(0, sms.getAttempts());
        assertEquals(1, controller.getFailureLog().size());
        assertEquals(1, drKhan.getFollowUpTasks().size());
        assertTrue(amy.getMedicalHistory().isEmpty());
    }

    @Test
    @DisplayName("UT06: OCL 2 - contact in the wrong format for the channel is rejected")
    void invalidContactFormatRejected() {
        john.setContactInfo("not-an-email");
        NotificationController controller = controllerWith(email, sms);

        boolean result = controller.triggerNotification("P001", "Course started");

        assertFalse(result);
        assertEquals(0, email.getAttempts());
        assertEquals(1, controller.getFailureLog().size());
    }

    // ---------- A2: gateway outage and retry ----------

    @Test
    @DisplayName("UT07: Retry - delivery succeeds on the second attempt")
    void retrySucceedsOnSecondAttempt() {
        FakeChannel flakyEmail = new FakeChannel(1);   // fails once, then works
        NotificationController controller = controllerWith(flakyEmail, sms);

        boolean result = controller.triggerNotification("P001", "Course started");

        assertTrue(result);
        assertEquals(2, flakyEmail.getAttempts());
        assertTrue(controller.getFailureLog().isEmpty());
        assertEquals(1, john.getMedicalHistory().size());
    }

    @Test
    @DisplayName("UT08: A2 / OCL 3 - gateway down, stops after exactly 3 attempts")
    void failsAfterThreeAttempts() {
        FakeChannel deadSms = FakeChannel.alwaysFails();
        NotificationController controller = controllerWith(email, deadSms);

        boolean result = controller.triggerNotification("P003", "Course started");

        assertFalse(result);
        assertEquals(NotificationController.MAX_ATTEMPTS, deadSms.getAttempts());
        assertEquals(3, deadSms.getAttempts());
    }

    @Test
    @DisplayName("UT09: OCL 11 FailureHandled - failure logged, follow-up added, history unchanged")
    void failureHandledPostCondition() {
        NotificationController controller = controllerWith(email, FakeChannel.alwaysFails());
        int followUpsBefore = drKhan.getFollowUpTasks().size();

        controller.triggerNotification("P003", "Course started");

        assertEquals(1, controller.getFailureLog().size());
        assertEquals(followUpsBefore + 1, drKhan.getFollowUpTasks().size());
        assertTrue(omar.getMedicalHistory().isEmpty());
        assertTrue(controller.getSentNotifications().isEmpty());
    }

    // ---------- Pre-conditions (OCL 8) ----------

    @Test
    @DisplayName("UT10: OCL 8 PatientExists - unknown patient id is rejected")
    void unknownPatientRejected() {
        NotificationController controller = controllerWith(email, sms);

        IllegalArgumentException e = assertThrows(IllegalArgumentException.class,
                () -> controller.triggerNotification("P999", "Course started"));

        assertTrue(e.getMessage().contains("P999"));
    }

    @Test
    @DisplayName("UT11: OCL 8 HasActiveCourse - patient without an active course is rejected")
    void noActiveCourseRejected() {
        NotificationController controller = controllerWith(email, sms);

        assertThrows(IllegalStateException.class,
                () -> controller.triggerNotification("P004", "Course started"));
        assertEquals(0, email.getAttempts());
    }

    // ---------- Constructor guards ----------

    @Test
    @DisplayName("UT12: Controller cannot be created without a delivery channel")
    void constructorRejectsNullChannel() {
        assertThrows(IllegalArgumentException.class,
                () -> new NotificationController(repo, null, sms));
    }
}