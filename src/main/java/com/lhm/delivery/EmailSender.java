package com.lhm.delivery;

public class EmailSender implements IDeliveryChannel {

    private boolean online = true;

    /**
     * @param online true = gateway available, false = outage
     */
    public void setOnline(boolean online) {
        this.online = online;
    }

    /**
     * @return true if the email gateway is currently available
     */
    public boolean isOnline() {
        return online;
    }

    @Override
    public boolean dispatch(String message, String contact) {

        if (message == null || message.isBlank()) {
            throw new IllegalArgumentException("Message must not be blank");
        }
        if (contact == null || contact.isBlank()) {
            throw new IllegalArgumentException("Contact must not be blank");
        }

        if (!online) {
            System.out.println("[EMAIL] FAILED - gateway unavailable for " + contact);
            return false;
        }

        System.out.println("[EMAIL] Sent to " + contact + ": " + message);
        return true;
    }
}
