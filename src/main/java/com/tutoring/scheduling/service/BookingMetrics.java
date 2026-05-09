package com.tutoring.scheduling.service;

import org.springframework.stereotype.Component;

import java.util.concurrent.atomic.AtomicLong;

/**
 * In-memory counters for booking outcomes. Exposed via GET /metrics.
 * Resets on application restart.
 */
@Component
public class BookingMetrics {

    private final AtomicLong successfulBookings = new AtomicLong(0);
    private final AtomicLong failedBookings = new AtomicLong(0);
    private final AtomicLong notificationFailures = new AtomicLong(0);

    public void recordSuccess() { successfulBookings.incrementAndGet(); }
    public void recordFailure() { failedBookings.incrementAndGet(); }
    public void recordNotificationFailure() { notificationFailures.incrementAndGet(); }

    public long getSuccessful() { return successfulBookings.get(); }
    public long getFailed() { return failedBookings.get(); }
    public long getNotificationFailures() { return notificationFailures.get(); }
}
