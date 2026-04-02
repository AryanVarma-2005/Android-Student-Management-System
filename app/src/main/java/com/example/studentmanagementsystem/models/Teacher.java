package com.example.studentmanagementsystem.models;

import java.util.Date;

public class Teacher {
    private String teacherId;
    private String name;
    private String email;
    private String subject;
    private String schoolName;
    private String profilePhotoUrl;
    private Date createdAt;

    public Teacher() {}

    public Teacher(String teacherId, String name, String email, String subject, String schoolName, String profilePhotoUrl, Date createdAt) {
        this.teacherId = teacherId;
        this.name = name;
        this.email = email;
        this.subject = subject;
        this.schoolName = schoolName;
        this.profilePhotoUrl = profilePhotoUrl;
        this.createdAt = createdAt;
    }

    // Getters and Setters
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public String getSubject() { return subject; }
    public void setSubject(String subject) { this.subject = subject; }
    public String getSchoolName() { return schoolName; }
    public void setSchoolName(String schoolName) { this.schoolName = schoolName; }
    public String getProfilePhotoUrl() { return profilePhotoUrl; }
    public void setProfilePhotoUrl(String profilePhotoUrl) { this.profilePhotoUrl = profilePhotoUrl; }
    public Date getCreatedAt() { return createdAt; }
    public void setCreatedAt(Date createdAt) { this.createdAt = createdAt; }
}