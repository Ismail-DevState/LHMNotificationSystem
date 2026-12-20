package com.lhm.delivery;

/**
 * Implementor in the Bridge pattern: a common contract for every delivery mechanism.
 * Notifications depend only on this interface, so channels can be swapped
 * or added (e.g. Push) without changing the notification classes.
 */
public interface IDeliveryChannel {

    /**
     * Makes ONE attempt to transmit a message to a contact.
     *
     * @param message the text to send, must not be blank
     * @param contact the destination (email address or phone number), must not be blank
     * @return true if the external gateway confirmed delivery, false if it failed
     */
    boolean dispatch(String message, String contact);
}