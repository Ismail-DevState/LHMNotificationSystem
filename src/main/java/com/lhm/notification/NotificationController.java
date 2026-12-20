package com.lhm.notification;

import com.lhm.delivery.IDeliveryChannel;
import com.lhm.patientmanagement.DeliveryPreference;
import com.lhm.patientmanagement.Patient;
import com.lhm.patientmanagement.Practitioner;
import com.lhm.patientmanagement.IPatientData;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Control class for the Treatment Notification. Checks pre-conditions, selects
 * the recipient's preferred channel, retries failed deliveries up to
 * MAX_ATTEMPTS times, records successes in the patient's medical history, and
 * logs failures for manual follow-up by a practitioner.
 */
public class NotificationController implements INotification {

    /**
     * Maximum delivery attempts per notification 3 (1 try + 2 retries).
     */
    public static final int MAX_ATTEMPTS = 3;
    private final IPatientData patientData;

    private final Map<DeliveryPreference, IDeliveryChannel> channels = new EnumMap<>(DeliveryPreference.class);
    private final List<Notification> sentNotifications = new ArrayList<>();
    private final List<String> failureLog = new ArrayList<>();
    private int nextId = 1;

    /**
     * @param patientData lookup service for patient records, must not be null
     * @param emailChannel channel used for EMAIL preference, must not be null
     * @param smsChannel channel used for SMS preference, must not be null
     * @throws IllegalArgumentException if anything is null
     */
    public NotificationController(IPatientData patientData, IDeliveryChannel emailChannel, IDeliveryChannel smsChannel) {

        if (patientData == null) {
            throw new IllegalArgumentException("Patient data must not be null");
        }
        if (emailChannel == null || smsChannel == null) {
            throw new IllegalArgumentException("Delivery channel must not be null");
        }

        this.patientData = patientData;
        channels.put(DeliveryPreference.EMAIL, emailChannel);
        channels.put(DeliveryPreference.SMS, smsChannel);
    }

    @Override
    public boolean triggerNotification(String patientId, String details) {
        Patient patient = patientData.findPatientById(patientId);
        if (patient == null) {
            throw new IllegalArgumentException("Unknown patient id: " + patientId);
        }
        return triggerTreatmentUpdate(patient, details);
    }

    /**
     * Sends a treatment update to a patient.
     *
     * @param patient the recipient, must have an active treatment course
     * @param details what changed in the treatment
     * @return true if delivered, false if contact was invalid or all attempts
     * failed
     * @throws IllegalStateException if the patient has no active treatment
     * course
     */
    public boolean triggerTreatmentUpdate(Patient patient, String details) {
        IDeliveryChannel channel = prepare(patient);
        if (channel == null) {
            return false;   // contact missing -> already logged
        }
        Notification n = new TreatmentUpdate(generateId(), patient, channel, details);
        return retryDelivery(n, patient);
    }

    /**
     * Sends an appointment reminder to a patient.
     *
     * @param patient the recipient, must have an active treatment course
     * @param date the appointment date and time
     * @return true if delivered, false otherwise
     * @throws IllegalStateException if the patient has no active treatment
     * course
     */
    public boolean triggerAppointmentReminder(Patient patient, LocalDateTime date) {
        IDeliveryChannel channel = prepare(patient);
        if (channel == null) {
            return false;   // contact missing -> already logged
        }
        Notification n = new AppointmentReminder(generateId(), patient, channel, date);
        return retryDelivery(n, patient);
    }

    /**
     * Checks pre-conditions and picks the delivery channel.
     *
     * @return the channel matching the patient's preference, or null if contact
     * is invalid
     */
    private IDeliveryChannel prepare(Patient patient) {
        if (patient == null) {
            throw new IllegalArgumentException("Patient must not be null");
        }
        if (!patient.hasActiveTreatmentCourse()) {
            throw new IllegalStateException("Patient " + patient.getId() + " has no active treatment course");
        }
        if (!patient.hasValidContactInfo()) {
            logFailure(patient, "Missing or invalid contact details");
            return null;
        }
        return channels.get(patient.getPreferredChannel());
    }

    /**
     * Tries to send up to MAX_ATTEMPTS times.
     *
     * @return true on the first successful attempt, false if every attempt
     * failed
     */
    private boolean retryDelivery(Notification n, Patient patient) {
        for (int attempt = 1; attempt <= MAX_ATTEMPTS; attempt++) {
            System.out.println("  Attempt " + attempt + " for " + n.getNotificationId());

            if (n.send()) {
                patient.addMedicalHistoryEntry("Notification " + n.getNotificationId() + " delivered: " + n.getContent());
                sentNotifications.add(n);
                return true;
            }
        }
        logFailure(patient, "Delivery failed after " + MAX_ATTEMPTS + " attempts");
        return false;
    }

    /**
     * Records a failure and flags it for the patient's assigned practitioner
     *
     * @param patient the patient who could not be notified
     * @param reason why it failed
     */
    public void logFailure(Patient patient, String reason) {
        String entry = LocalDateTime.now().withNano(0) + " | " + patient.getId() + " | " + reason;
        failureLog.add(entry);
        System.out.println("  FAILURE LOGGED: " + entry);

        Practitioner practitioner = patient.getAssignedPractitioner();
        if (practitioner != null) {
            practitioner.addFollowUpTask("Contact " + patient.getName() + " manually: " + reason);
        }

    }

    /**
     * @return next id like N001, N002 ... (%03d = number padded to 3 digits)
     */
    private String generateId() {
        return String.format("N%03d", nextId++);
    }

    /**
     * @return read-only list of logged delivery failures
     */
    public List<String> getFailureLog() {
        return Collections.unmodifiableList(failureLog);
    }

    /**
     * @return read-only list of sent notifications
     */
    public List<Notification> getSentNotifications() {
        return Collections.unmodifiableList(sentNotifications);
    }

}
