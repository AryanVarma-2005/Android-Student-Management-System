package com.example.studentmanagementsystem.models;

import java.util.Date;

public class Event {
    private String eventId;
    private String title;
    private String description;
    private Date date;
    private String time;
    private String venue;
    private String type; // Exam, Holiday, Assignment Due, Meeting, Trip, Other
    private String courseId;
    private String teacherId;
    private boolean isNotified;

    public Event() {}

    // Getters and Setters
    public String getEventId() { return eventId; }
    public void setEventId(String eventId) { this.eventId = eventId; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getVenue() { return venue; }
    public void setVenue(String venue) { this.venue = venue; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public boolean isNotified() { return isNotified; }
    public void setNotified(boolean notified) { isNotified = notified; }
}