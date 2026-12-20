package com.lhm.notification;

import com.lhm.delivery.IDeliveryChannel;
import com.lhm.patientmanagement.Person;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Refined Abstraction: reminds a recipient about an upcoming appointment.
 */
public class AppointmentReminder extends Notification {

    private final LocalDateTime appointmentDate;

    /**
     * @param notificationId unique id
     * @param recipient who to notify
     * @param channel delivery channel
     * @param appointmentDate appointment date, must not be blank or in the past
     * @throws IllegalArgumentException if appointmentDate is blank
     */
    public AppointmentReminder(String notificationId, Person recipient, IDeliveryChannel channel, LocalDateTime appointmentDate) {
        if (appointmentDate == null || appointmentDate.isBefore(LocalDateTime.now())) {
            throw new IllegalArgumentException("Date must not be null or in the past");
        }
        super(notificationId, recipient, channel);
        this.appointmentDate = appointmentDate;
    }

    /**
     * @return the appointment date and time
     */
    public LocalDateTime getAppointmentDate() {
        return appointmentDate;
    }

    @Override
    public String getContent() {

        return "LHM Reminder for " + getRecipient().getName() + ": appointment on "
                + appointmentDate.format(DateTimeFormatter.ofPattern("dd MMM yyyy HH:mm"));
    }
}
