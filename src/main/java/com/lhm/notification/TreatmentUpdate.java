package com.lhm.notification;

import com.lhm.delivery.IDeliveryChannel;
import com.lhm.patientmanagement.Person;

/**
 * Refined Abstraction: notifies a recipient about a change or progress in a
 * treatment.
 */
public class TreatmentUpdate extends Notification {

    private final String updateDetails;

    /**
     * @param notificationId unique id
     * @param recipient who to notify
     * @param channel delivery channel
     * @param updateDetails what changed, must not be blank
     * @throws IllegalArgumentException if updateDetails is blank
     */
    public TreatmentUpdate(String notificationId, Person recipient, IDeliveryChannel channel, String updateDetails) {

        if (updateDetails == null || updateDetails.isBlank()) {
            throw new IllegalArgumentException("Update details must not be blank");
        }

        super(notificationId, recipient, channel);

        this.updateDetails = updateDetails;
    }

    /**
     * @return the update details
     */
    public String getUpdateDetails() {
        return updateDetails;
    }

    @Override
    public String getContent() {
        return "LHM Treatment Update for " + getRecipient().getName() + ": " + getUpdateDetails();
    }
}
