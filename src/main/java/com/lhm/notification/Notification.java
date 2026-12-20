package com.lhm.notification;

import com.lhm.delivery.IDeliveryChannel;
import com.lhm.patientmanagement.Person;

/**
 * Abstract base class for every notification in the LHM system. Holds the
 * notification ID.
 */
public abstract class Notification {

    private final String notificationId;
    private final Person recipient;
    private IDeliveryChannel channel;

    /**
     * @param notificationId unique id, must not be blank
     * @param recipient the person to notify, must not be null
     * @param channel delivery channel to use, must not be null
     * @throws IllegalArgumentException if any argument is invalid
     */
    protected Notification(String notificationId, Person recipient, IDeliveryChannel channel) {
        if (notificationId == null || notificationId.isBlank()) {
            throw new IllegalArgumentException("Notification Id must not be blank");
        }
        if (recipient == null) {
            throw new IllegalArgumentException("Recipient must not be null");
        }
        if (channel == null) {
            throw new IllegalArgumentException("Delivery channel must not be null");
        }

        this.notificationId = notificationId;
        this.recipient = recipient;
        this.channel = channel;
    }

    /**
     * @return the unique notification id
     */
    public String getNotificationId() {
        return notificationId;
    }

    public Person getRecipient() {
        return recipient;
    }

    public IDeliveryChannel getChannel() {
        return channel;
    }

    /**
     * Switches delivery channel at runtime
     *
     * @param channel the new channel, must not be null
     * @throws IllegalArgumentException if channel is null
     */
    public void setChannel(IDeliveryChannel channel) {
        if (channel == null) {
            throw new IllegalArgumentException("Delivery channel must not be null");
        }
        this.channel = channel;
    }

    /**
     * Each notification type builds its own message text.
     *
     * @return the message to send
     */
    public abstract String getContent();

    /**
     * @return true if delivered, false if the channel failed
     */
    public boolean send() {
        return channel.dispatch(getContent(), recipient.getContactInfo());
    }
}
