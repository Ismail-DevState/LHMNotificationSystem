package com.lhm.notification;

import com.lhm.delivery.FakeChannel;
import com.lhm.patientmanagement.DeliveryPreference;
import com.lhm.patientmanagement.Patient;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Unit tests for the Notification hierarchy: the notification invariants
 * (OCL 4, OCL 7), polymorphic content and the Bridge to the delivery channel.
 */
class NotificationTest {

    private Patient john;
    private FakeChannel channel;

    @BeforeEach
    void setUp() {
        john = new Patient("P001", "John Smith", "john.smith@example.com", DeliveryPreference.EMAIL);
        channel = FakeChannel.alwaysSucceeds();
    }

    // ---------- OCL 7: one id, one recipient, one channel ----------

    @Test
    @DisplayName("UT28: OCL 7 - notification needs an id, a recipient and a channel")
    void notificationMultiplicities() {
        assertThrows(IllegalArgumentException.class,
                () -> new TreatmentUpdate(" ", john, channel, "Course started"));
        assertThrows(IllegalArgumentException.class,
                () -> new TreatmentUpdate("N001", null, channel, "Course started"));
        assertThrows(IllegalArgumentException.class,
                () -> new TreatmentUpdate("N001", john, null, "Course started"));
    }

    @Test
    @DisplayName("UT29: OCL 7 OneChannel - the channel cannot be replaced with null")
    void setChannelRejectsNull() {
        TreatmentUpdate update = new TreatmentUpdate("N001", john, channel, "Course started");

        assertThrows(IllegalArgumentException.class, () -> update.setChannel(null));
        assertSame(channel, update.getChannel());
    }

    // ---------- OCL 4: valid notification content ----------

    @Test
    @DisplayName("UT30: OCL 4 HasDetails - a treatment update needs details")
    void treatmentUpdateNeedsDetails() {
        assertThrows(IllegalArgumentException.class,
                () -> new TreatmentUpdate("N001", john, channel, ""));
        assertThrows(IllegalArgumentException.class,
                () -> new TreatmentUpdate("N001", john, channel, null));
    }

    @Test
    @DisplayName("UT31: OCL 4 FutureAppointment - a reminder cannot be in the past or null")
    void reminderNeedsFutureDate() {
        assertThrows(IllegalArgumentException.class,
                () -> new AppointmentReminder("N001", john, channel, LocalDateTime.now().minusDays(1)));
        assertThrows(IllegalArgumentException.class,
                () -> new AppointmentReminder("N001", john, channel, null));
    }

    // ---------- Polymorphism and Bridge ----------

    @Test
    @DisplayName("UT32: Polymorphism - each notification type builds its own content")
    void contentIsPolymorphic() {
        Notification update = new TreatmentUpdate("N001", john, channel, "Course started");
        Notification reminder = new AppointmentReminder("N002", john, channel, LocalDateTime.now().plusDays(3));

        assertEquals("LHM Treatment Update for John Smith: Course started", update.getContent());
        assertTrue(reminder.getContent().startsWith("LHM Reminder for John Smith: appointment on"));
    }

    @Test
    @DisplayName("UT33: Bridge - send() passes the content and contact to the channel")
    void sendUsesBridgedChannel() {
        Notification update = new TreatmentUpdate("N001", john, channel, "Course started");

        assertTrue(update.send());
        assertEquals(1, channel.getAttempts());
        assertEquals("john.smith@example.com: LHM Treatment Update for John Smith: Course started",
                channel.getDeliveredMessages().get(0));
    }

    @Test
    @DisplayName("UT34: Bridge - the channel can be switched at runtime")
    void channelCanBeSwitched() {
        FakeChannel deadChannel = FakeChannel.alwaysFails();
        Notification update = new TreatmentUpdate("N001", john, deadChannel, "Course started");

        assertFalse(update.send());

        update.setChannel(channel);

        assertTrue(update.send());
        assertEquals(1, channel.getAttempts());
    }
}