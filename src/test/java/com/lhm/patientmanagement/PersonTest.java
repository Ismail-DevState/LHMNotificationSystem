package com.lhm.patientmanagement;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for Person and its subclasses: the identity invariant (OCL 1),
 * the contact validation (OCL 2) and the encapsulation of patient and
 * practitioner data.
 */
class PersonTest {

    // ---------- OCL 1: ValidIdentity ----------

    @Test
    @DisplayName("UT22: OCL 1 - a person cannot be created with a blank or null id")
    void blankIdRejected() {
        assertThrows(IllegalArgumentException.class,
                () -> new Patient("", "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL));
        assertThrows(IllegalArgumentException.class,
                () -> new Patient(null, "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL));
    }

    @Test
    @DisplayName("UT23: OCL 1 - the rule is inherited by Patient and Practitioner (blank name)")
    void blankNameRejectedForBothSubclasses() {
        assertThrows(IllegalArgumentException.class,
                () -> new Patient("P005", "  ", "test@example.com", DeliveryPreference.EMAIL));
        assertThrows(IllegalArgumentException.class,
                () -> new Practitioner("D003", null, "+447700900999", DeliveryPreference.SMS, "Dentistry"));
    }

    // ---------- OCL 2: hasValidContactInfo ----------

    @Test
    @DisplayName("UT24: OCL 2 - valid email and phone numbers are accepted")
    void validContactsAccepted() {
        Patient emailPatient = new Patient("P001", "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL);
        Patient smsPatient = new Patient("P003", "Omar Ali", "+447700900456", DeliveryPreference.SMS);

        assertTrue(emailPatient.hasValidContactInfo());
        assertTrue(smsPatient.hasValidContactInfo());
    }

    @Test
    @DisplayName("UT25: OCL 2 - missing or wrongly formatted contacts are rejected")
    void invalidContactsRejected() {
        assertFalse(new Patient("P101", "A", "", DeliveryPreference.SMS).hasValidContactInfo());
        assertFalse(new Patient("P102", "B", null, DeliveryPreference.EMAIL).hasValidContactInfo());
        assertFalse(new Patient("P103", "C", "john.example.com", DeliveryPreference.EMAIL).hasValidContactInfo());
        assertFalse(new Patient("P104", "D", "12345", DeliveryPreference.SMS).hasValidContactInfo());
        // right format, wrong channel: an email address cannot receive an SMS
        assertFalse(new Patient("P105", "E", "e@example.com", DeliveryPreference.SMS).hasValidContactInfo());
        assertFalse(new Patient("P106", "F", "f@example.com", null).hasValidContactInfo());
    }

    // ---------- Encapsulation of patient and practitioner data ----------

    @Test
    @DisplayName("UT26: Medical history rejects blank entries and cannot be changed from outside")
    void medicalHistoryProtected() {
        Patient john = new Patient("P001", "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL);

        assertThrows(IllegalArgumentException.class, () -> john.addMedicalHistoryEntry(" "));
        assertThrows(UnsupportedOperationException.class, () -> john.getMedicalHistory().add("hacked"));
        assertTrue(john.getMedicalHistory().isEmpty());
    }

    @Test
    @DisplayName("UT27: Practitioner needs a specialty and follow-up tasks cannot be blank")
    void practitionerRules() {
        assertThrows(IllegalArgumentException.class,
                () -> new Practitioner("D003", "Dr Lee", "+447700900999", DeliveryPreference.SMS, ""));

        Practitioner drKhan = new Practitioner("D001", "Dr Sara Khan", "+447700900123", DeliveryPreference.SMS, "Cardiology");
        assertThrows(IllegalArgumentException.class, () -> drKhan.addFollowUpTask(""));
        assertTrue(drKhan.getFollowUpTasks().isEmpty());
    }
}
