package com.lhm.delivery;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Test double for IDeliveryChannel. It fails a chosen number of times before
 * it succeeds, and it records every attempt and every delivered message, so a
 * test can check exactly what the system tried to send.
 */
public class FakeChannel implements IDeliveryChannel {

    private int failuresLeft;
    private int attempts = 0;
    private final List<String> deliveredMessages = new ArrayList<>();

    /**
     * @param failuresBeforeSuccess how many attempts fail before one succeeds
     */
    public FakeChannel(int failuresBeforeSuccess) {
        this.failuresLeft = failuresBeforeSuccess;
    }

    /**
     * @return a channel that delivers on the first attempt
     */
    public static FakeChannel alwaysSucceeds() {
        return new FakeChannel(0);
    }

    /**
     * @return a channel that never delivers (simulates a gateway outage)
     */
    public static FakeChannel alwaysFails() {
        return new FakeChannel(Integer.MAX_VALUE);
    }

    @Override
    public boolean dispatch(String message, String contact) {
        attempts++;
        if (failuresLeft > 0) {
            failuresLeft--;
            return false;
        }
        deliveredMessages.add(contact + ": " + message);
        return true;
    }

    /**
     * @return how many times dispatch() was called
     */
    public int getAttempts() {
        return attempts;
    }

    /**
     * @return read-only list of delivered messages ("contact: message")
     */
    public List<String> getDeliveredMessages() {
        return Collections.unmodifiableList(deliveredMessages);
    }
}
