package com.tutoring.scheduling.model;

public class Tutor {
    private Long id;
    private Long userId;
    private String subject;

    public Tutor() {}

    public Tutor(Long id, Long userId, String subject) {
        this.id = id;
        this.userId = userId;
        this.subject = subject;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
}
