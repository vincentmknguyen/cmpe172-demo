package com.tutoring.scheduling;

import com.tutoring.scheduling.service.AppointmentService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;

import static org.junit.jupiter.api.Assertions.assertEquals;

/**
 * Spawns two threads that try to book the same slot at the same time.
 * Asserts that exactly one booking succeeds and the other fails. The
 * CountDownLatch makes both threads start in lockstep so the race is real.
 */
@SpringBootTest
public class ConcurrencyTest {

    private static final Logger log = LoggerFactory.getLogger(ConcurrencyTest.class);

    @Autowired
    private AppointmentService appointmentService;

    @Test
    void onlyOneBookingSucceedsForSameSlot() throws Exception {
        Long contestedSlotId = 1L;
        Long studentId = 3L;

        CountDownLatch startLatch = new CountDownLatch(1);
        AtomicInteger successes = new AtomicInteger(0);
        AtomicInteger failures = new AtomicInteger(0);
        AtomicReference<Long> winningAppointmentId = new AtomicReference<>();

        ExecutorService executor = Executors.newFixedThreadPool(2);

        Future<?> thread1 = executor.submit(() -> {
            try {
                startLatch.await();
                Long id = appointmentService.bookAppointment(contestedSlotId, studentId, "Thread 1");
                successes.incrementAndGet();
                winningAppointmentId.set(id);
                log.info("Thread 1 SUCCEEDED — appointment ID: {}", id);
            } catch (Exception e) {
                failures.incrementAndGet();
                log.info("Thread 1 FAILED — {}", e.getMessage());
            }
        });

        Future<?> thread2 = executor.submit(() -> {
            try {
                startLatch.await();
                Long id = appointmentService.bookAppointment(contestedSlotId, studentId, "Thread 2");
                successes.incrementAndGet();
                winningAppointmentId.set(id);
                log.info("Thread 2 SUCCEEDED — appointment ID: {}", id);
            } catch (Exception e) {
                failures.incrementAndGet();
                log.info("Thread 2 FAILED — {}", e.getMessage());
            }
        });

        startLatch.countDown();
        thread1.get();
        thread2.get();
        executor.shutdown();

        log.info("Results: {} successes, {} failures", successes.get(), failures.get());
        assertEquals(1, successes.get(), "Exactly one booking should succeed");
        assertEquals(1, failures.get(), "Exactly one booking should fail");
    }
}
