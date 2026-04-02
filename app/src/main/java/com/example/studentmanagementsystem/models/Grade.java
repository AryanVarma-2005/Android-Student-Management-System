package com.example.studentmanagementsystem.models;

import java.util.Date;

public class Grade {
    private String gradeId;
    private String studentId;
    private String courseId;
    private String examType; // Unit Test, Midterm, Final, Assignment
    private double marksObtained;
    private double totalMarks;
    private double percentage;
    private String gradeLetter;
    private Date date;
    private String teacherId;

    public Grade() {}

    // Getters and Setters
    public String getGradeId() { return gradeId; }
    public void setGradeId(String gradeId) { this.gradeId = gradeId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getCourseId() { return courseId; }
    public void setCourseId(String courseId) { this.courseId = courseId; }
    public String getExamType() { return examType; }
    public void setExamType(String examType) { this.examType = examType; }
    public double getMarksObtained() { return marksObtained; }
    public void setMarksObtained(double marksObtained) { this.marksObtained = marksObtained; }
    public double getTotalMarks() { return totalMarks; }
    public void setTotalMarks(double totalMarks) { this.totalMarks = totalMarks; }
    public double getPercentage() { return percentage; }
    public void setPercentage(double percentage) { this.percentage = percentage; }
    public String getGradeLetter() { return gradeLetter; }
    public void setGradeLetter(String gradeLetter) { this.gradeLetter = gradeLetter; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public String getTeacherId() { return teacherId; }
    public void setTeacherId(String teacherId) { this.teacherId = teacherId; }
}