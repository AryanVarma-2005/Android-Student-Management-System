package com.example.studentmanagementsystem.models;

import java.io.Serializable;
import java.util.Map;

public class Course implements Serializable {
    private String courseId;
    private String name;
    private String code;
    private String teacherId;
    private Map<String, String> schedule; // e.g., {"Monday": "09:00 AM", ...}
    private String roomNumber;
    private int totalClasses;
    private String description;
    private boolean isArchived;

    public Course() {}

    // Getters and Setters
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public Map<String, String> getSchedule() { return schedule; }
    public void setSchedule(Map<String, String> schedule) { this.schedule = schedule; }
    public String getRoomNumber() { return roomNumber; }
    public void setRoomNumber(String roomNumber) { this.roomNumber = roomNumber; }
    public int getTotalClasses() { return totalClasses; }
    public void setTotalClasses(int totalClasses) { this.totalClasses = totalClasses; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public boolean isArchived() { return isArchived; }
    public void setArchived(boolean archived) { isArchived = archived; }
}