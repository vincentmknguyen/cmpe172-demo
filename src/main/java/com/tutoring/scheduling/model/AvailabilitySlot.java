package com.tutoring.scheduling.model;

public class AvailabilitySlot {
    private Long id;
    private Long tutorId;
    private String startTime;
    private String endTime;
    private String status;
    private int minNoticeHrs;

    public AvailabilitySlot() {}

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getTutorId() { return tutorId; }
    public void setTutorId(Long tutorId) { this.tutorId = tutorId; }
    public String getStartTime() { return startTime; }
    public void setStartTime(String startTime) { this.startTime = startTime; }
    public String getEndTime() { return endTime; }
    public void setEndTime(String endTime) { this.endTime = endTime; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public int getMinNoticeHrs() { return minNoticeHrs; }
    public void setMinNoticeHrs(int minNoticeHrs) { this.minNoticeHrs = minNoticeHrs; }
}
