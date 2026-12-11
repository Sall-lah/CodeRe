package com.binus.legacystore;

/**
 * Base class for outbound recipient notifications supporting scheduled delivery.
 */
public class BaseNotifier {

    protected boolean scheduledDelivery = false;
    protected long deliveryDelayMs = 0;

    /** Sends a direct notification message to a recipient. */
    public void notifyRecipient(String recipient, String content) {
        System.out.println("Notification to " + recipient + ": " + content);
    }

    /** Dispatches a notification message through the named channel. */
    public boolean sendThroughChannel(String channel, String message) {
        System.out.println("Sending via " + channel + ": " + message);
        return true;
    }

    /** Schedules future notification delivery after the given delay in milliseconds. */
    public void scheduleDelivery(long delayMs) {
        this.scheduledDelivery = true;
        this.deliveryDelayMs = delayMs;
    }

    /** Returns whether delivery has been deferred via {@link #scheduleDelivery(long)}. */
    public boolean isScheduled() {
        return scheduledDelivery;
    }
}
