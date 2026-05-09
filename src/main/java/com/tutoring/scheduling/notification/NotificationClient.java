package com.tutoring.scheduling.notification;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import java.util.Map;

/**
 * Client wrapper for the mock external Notification Service.
 *
 * This is the distribution boundary — every call across this class is a
 * remote service call. The interface is intentionally coarse-grained:
 * one method, one network round trip per booking event.
 */
@Component
public class NotificationClient {

    private static final Logger log = LoggerFactory.getLogger(NotificationClient.class);

    private final RestTemplate restTemplate = new RestTemplate();

    // Configurable URL — points to the mock service in development, to a real
    // provider (e.g., SendGrid) in production. Defaults to local mock.
    @Value("${notification.service.url:http://localhost:8080/mock-external/notifications}")
    private String notificationServiceUrl;

    /**
     * Send a booking confirmation email through the external notification service.
     * Coarse-grained: the entire booking confirmation is sent in one call.
     *
     * Returns true if the remote service accepted the request, false otherwise.
     * Failures are logged but do not throw — the booking has already been
     * committed at this point and a notification failure must not roll it back.
     */
    public boolean sendBookingConfirmation(NotificationRequest request) {
        log.info("Calling external notification service for appointment {} -> {}",
                request.getAppointmentId(), request.getRecipientEmail());

        try {
            ResponseEntity<Map> response = restTemplate.postForEntity(
                    notificationServiceUrl,
                    request,
                    Map.class
            );

            boolean ok = response.getStatusCode().is2xxSuccessful();
            if (ok) {
                log.info("Notification accepted by external service for appointment {}",
                        request.getAppointmentId());
            } else {
                log.warn("Notification rejected by external service. Status={}",
                        response.getStatusCode());
            }
            return ok;

        } catch (RestClientException e) {
            // Distribution boundary failure mode: the remote service is down or
            // unreachable. Log and return false — caller decides retry policy.
            log.error("External notification service call failed for appointment {}: {}",
                    request.getAppointmentId(), e.getMessage());
            return false;
        }
    }
}
