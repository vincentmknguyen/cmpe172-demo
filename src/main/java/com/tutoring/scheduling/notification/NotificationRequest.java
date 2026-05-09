package com.tutoring.scheduling.notification;

/**
 * Coarse-grained request payload sent across the distribution boundary.
 *
 * Designed as a single self-contained object so the client makes ONE remote
 * call per booking event rather than chatty per-field setters. This is the
 * coarse-grained service interface principle from the textbook.
 */
public class NotificationRequest {

    private Long appointmentId;
    private String recipientEmail;
    private String recipientName;
    private String tutorName;
    private String slotTime;
    private String subject;
    private String body;

    public NotificationRequest() {
        // Required by Jackson for HTTP deserialization on the mock service side
    }

    public NotificationRequest(Long appointmentId, String recipientEmail,
                               String recipientName, String tutorName, String slotTime,
                               String subject, String body) {
        this.appointmentId = appointmentId;
        this.recipientEmail = recipientEmail;
        this.recipientName = recipientName;
        this.tutorName = tutorName;
        this.slotTime = slotTime;
        this.subject = subject;
        this.body = body;
    }

    public Long getAppointmentId() { return appointmentId; }
    public void setAppointmentId(Long appointmentId) { this.appointmentId = appointmentId; }

    public String getRecipientEmail() { return recipientEmail; }
    public void setRecipientEmail(String recipientEmail) { this.recipientEmail = recipientEmail; }

    public String getRecipientName() { return recipientName; }
    public void setRecipientName(String recipientName) { this.recipientName = recipientName; }

    public String getTutorName() { return tutorName; }
    public void setTutorName(String tutorName) { this.tutorName = tutorName; }

    public String getSlotTime() { return slotTime; }
    public void setSlotTime(String slotTime) { this.slotTime = slotTime; }

    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }

    public String getBody() { return body; }
    public void setBody(String body) { this.body = body; }
}
