package com.tutoring.scheduling.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;
import java.util.UUID;

/**
 * Mock external Notification Service.
 *
 * This controller deliberately lives behind a /mock-external/* path to make
 * the distribution boundary explicit — in a real deployment, this would be
 * a separately deployed service (e.g., SendGrid, AWS SES, Twilio) reachable
 * over the public network, NOT part of the TutorSchedule application.
 *
 * For M5, both run inside the same Spring Boot process to keep the demo
 * self-contained. The HTTP call still crosses a real network socket, so the
 * boundary semantics (latency, failure modes, serialization) are preserved.
 */
@RestController
@RequestMapping("/mock-external/notifications")
public class MockExternalNotificationController {

    private static final Logger log = LoggerFactory.getLogger(MockExternalNotificationController.class);

    /**
     * Accepts a coarse-grained NotificationRequest and "sends" the email.
     * Returns 202 Accepted with a fake provider message ID, mirroring how a
     * real email provider (SendGrid, SES) responds.
     */
    @PostMapping
    public ResponseEntity<Map<String, Object>> receiveNotification(
            @RequestBody NotificationRequest request) {

        // Simulate doing the work that a real email provider would do.
        log.info("[MOCK EMAIL PROVIDER] To: {} | Subject: {} | AppointmentId: {}",
                request.getRecipientEmail(), request.getSubject(), request.getAppointmentId());
        log.info("[MOCK EMAIL PROVIDER] Body: {}", request.getBody());

        String providerMessageId = "msg_" + UUID.randomUUID();

        Map<String, Object> response = Map.of(
                "status", "accepted",
                "providerMessageId", providerMessageId,
                "appointmentId", request.getAppointmentId()
        );

        // 202 Accepted — the provider has accepted the message for delivery
        // but actual delivery is asynchronous. Same contract as SendGrid/SES.
        return ResponseEntity.accepted().body(response);
    }
}
