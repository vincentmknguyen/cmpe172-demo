package com.tutoring.scheduling.controller;

import com.tutoring.scheduling.model.AvailabilitySlotView;
import com.tutoring.scheduling.notification.NotificationClient;
import com.tutoring.scheduling.notification.NotificationRequest;
import com.tutoring.scheduling.service.AppointmentService;
import com.tutoring.scheduling.service.BookingMetrics;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@Controller
public class AppointmentController {

    private static final Logger log = LoggerFactory.getLogger(AppointmentController.class);
    private static final int MAX_RETRIES = 3;

    private final AppointmentService appointmentService;
    private final NotificationClient notificationClient;
    private final BookingMetrics bookingMetrics;

    public AppointmentController(AppointmentService appointmentService,
                                 NotificationClient notificationClient,
                                 BookingMetrics bookingMetrics) {
        this.appointmentService = appointmentService;
        this.notificationClient = notificationClient;
        this.bookingMetrics = bookingMetrics;
    }

    @GetMapping("/appointments")
    public String viewSlots(Model model) {
        List<AvailabilitySlotView> slots = appointmentService.getAvailableSlots();
        model.addAttribute("slots", slots);
        return "appointments";
    }

    /**
     * Retries the booking up to 3 times with exponential backoff if the slot
     * is contested. The notification call is made after the booking commits,
     * so a remote service failure won't roll back the appointment.
     */
    @PostMapping("/appointments/book")
    public String bookAppointment(@RequestParam Long slotId,
                                  @RequestParam String tutorName,
                                  @RequestParam String startTime,
                                  Model model) {
        Long studentId = 3L;
        String studentName = "Demo Student";
        String studentEmail = "demo@student.edu";

        for (int attempt = 1; attempt <= MAX_RETRIES; attempt++) {
            try {
                Long appointmentId = appointmentService.bookAppointment(slotId, studentId, "");

                bookingMetrics.recordSuccess();

                NotificationRequest request = new NotificationRequest(
                        appointmentId, studentEmail, studentName, tutorName, startTime,
                        "Tutoring Appointment Confirmation",
                        String.format("Hi %s,%n%nYour tutoring appointment with %s is confirmed for %s.%n%n" +
                                "Confirmation #: %d%n%n— TutorSchedule",
                                studentName, tutorName, startTime, appointmentId)
                );

                boolean sent = notificationClient.sendBookingConfirmation(request);
                if (!sent) {
                    log.warn("Booking {} confirmed but notification not delivered", appointmentId);
                    bookingMetrics.recordNotificationFailure();
                }

                model.addAttribute("appointmentId", appointmentId);
                model.addAttribute("slotTime", startTime);
                model.addAttribute("tutorName", tutorName);
                model.addAttribute("studentEmail", studentEmail);
                return "confirmation";

            } catch (IllegalStateException e) {
                log.warn("Booking attempt {} failed for slot {}, retrying...", attempt, slotId);
                if (attempt < MAX_RETRIES) {
                    try {
                        Thread.sleep(50L * attempt);
                    } catch (InterruptedException ie) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }
        }

        log.error("Booking failed after {} retries for slot {}", MAX_RETRIES, slotId);
        bookingMetrics.recordFailure();
        model.addAttribute("error", "That slot was just booked by someone else. Please choose another.");
        List<AvailabilitySlotView> slots = appointmentService.getAvailableSlots();
        model.addAttribute("slots", slots);
        return "appointments";
    }

    @PostMapping("/appointments/cancel")
    public String cancelAppointment(@RequestParam Long appointmentId, Model model) {
        try {
            appointmentService.cancelAppointment(appointmentId);
            model.addAttribute("message", "Appointment #" + appointmentId + " has been cancelled.");
        } catch (IllegalArgumentException e) {
            model.addAttribute("error", e.getMessage());
        }
        List<AvailabilitySlotView> slots = appointmentService.getAvailableSlots();
        model.addAttribute("slots", slots);
        return "appointments";
    }
}
