package com.lhm;

import com.lhm.delivery.EmailSender;
import com.lhm.delivery.SMSSender;
import com.lhm.notification.NotificationController;
import com.lhm.patientmanagement.DeliveryPreference;
import com.lhm.patientmanagement.Patient;
import com.lhm.patientmanagement.PatientRepository;
import com.lhm.patientmanagement.Practitioner;
import com.lhm.treatment.TreatmentCourse;
import com.lhm.treatment.TreatmentCourseManager;
import com.lhm.treatment.TreatmentStatus;
import java.time.LocalDateTime;

/**
 * Loads seed data, runs each scenario from the use case description (main
 * success flow, A1, A2, pre-condition checks) and prints a summary report.
 */
public class Main {

    public static void main(String[] args) {

        // ================= Delivery gateways =================
        EmailSender email = new EmailSender();
        SMSSender sms = new SMSSender();

        // ================= Seed data =================
        Practitioner drKhan = new Practitioner("D001", "Dr Sara Khan", "+447700900123", DeliveryPreference.SMS, "Cardiology");
        Practitioner drPatel = new Practitioner("D002", "Dr Raj Patel", "raj.patel@lhm.co.uk", DeliveryPreference.EMAIL, "Physiotherapy");

        Patient john = new Patient("P001", "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL);
        Patient amy = new Patient("P002", "Amy Lee", "", DeliveryPreference.SMS);                          // missing contact -> A1
        Patient omar = new Patient("P003", "Omar Ali", "+447700900456", DeliveryPreference.SMS);
        Patient tom = new Patient("P004", "Tom Brown", "tom.brown@example.com", DeliveryPreference.EMAIL); // no course -> pre-condition

        john.setAssignedPractitioner(drPatel);
        amy.setAssignedPractitioner(drKhan);
        omar.setAssignedPractitioner(drKhan);
        tom.setAssignedPractitioner(drPatel);

        PatientRepository repo = new PatientRepository();
        repo.addPatient(john);
        repo.addPatient(amy);
        repo.addPatient(omar);
        repo.addPatient(tom);

        // ================= Components wired through interfaces =================
        NotificationController controller = new NotificationController(repo, email, sms);
        TreatmentCourseManager manager = new TreatmentCourseManager(controller);

        // ================= Scenarios =================
        printHeader("Scenario 1: Main success flow - course starts, EMAIL patient");
        TreatmentCourse johnPhysio = manager.startCourse("TC001", john, "Physiotherapy - knee");

        printHeader("Scenario 2: Main success flow - course starts, SMS patient");
        TreatmentCourse omarCardio = manager.startCourse("TC002", omar, "Cardiology check-up");

        printHeader("Scenario 3: A1 - missing contact details");
        TreatmentCourse amyDental = manager.startCourse("TC003", amy, "Dental check-up");

        printHeader("Scenario 4: A2 - SMS gateway outage, 3 retries");
        sms.setOnline(false);
        System.out.println("Result: " + controller.triggerAppointmentReminder(omar, LocalDateTime.now().plusDays(3)));
        sms.setOnline(true);

        printHeader("Scenario 5: Status change while another course is still active");
        manager.startCourse("TC004", john, "Vaccination - flu");
        manager.changeStatus(johnPhysio, TreatmentStatus.SUSPENDED);   // john still has TC004 active -> notified

        printHeader("Scenario 6: Last active course completed (known limitation)");
        manager.changeStatus(omarCardio, TreatmentStatus.COMPLETED);

        printHeader("Scenario 7: Pre-condition - patient with no active course");
        try {
            controller.triggerNotification("P004", "Test");
        } catch (IllegalStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }

        printHeader("Scenario 8: Unknown patient id");
        try {
            controller.triggerNotification("P999", "Test");
        } catch (IllegalArgumentException e) {
            System.out.println("Blocked: " + e.getMessage());
        }
        
        printHeader("Scenario 9: OCL 9 - closed course cannot change status");
        try {
            manager.changeStatus(omarCardio, TreatmentStatus.ACTIVE);
        } catch (IllegalStateException e) {
            System.out.println("Blocked: " + e.getMessage());
        }

        printHeader("Scenario 10: OCL invariants - invalid objects are rejected");
        try {
            new Patient("P005", "", "test@example.com", DeliveryPreference.EMAIL);
        } catch (IllegalArgumentException e) {
            System.out.println("Blocked (OCL 1): " + e.getMessage());
        }
        try {
            controller.triggerAppointmentReminder(john, LocalDateTime.now().minusDays(1));
        } catch (IllegalArgumentException e) {
            System.out.println("Blocked (OCL 4): " + e.getMessage());
        }

        // ================= Summary report =================
        printHeader("Summary report");
        System.out.println("All treatment courses: " + manager.getAllCourses());
        System.out.println("Notifications delivered: " + controller.getSentNotifications().size());
        System.out.println("Failure log:");
        for (String entry : controller.getFailureLog()) {
            System.out.println("  " + entry);
        }
        System.out.println("Follow-ups for " + drKhan.getName() + ": " + drKhan.getFollowUpTasks());
        System.out.println("Follow-ups for " + drPatel.getName() + ": " + drPatel.getFollowUpTasks());
        System.out.println("Medical history of " + john.getName() + ":");
        for (String entry : john.getMedicalHistory()) {
            System.out.println("  " + entry);
        }
    }

    /**
     * Prints a section heading so each scenario is easy to find in the console
     * output.
     *
     * @param title the heading text
     */
    private static void printHeader(String title) {
        System.out.println();
        System.out.println("========== " + title + " ==========");
    }
}
