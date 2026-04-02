package com.example.studentmanagementsystem.utils;

public class Constants {
    // Fixed ID for single-user system
    public static final String DEFAULT_TEACHER_ID = "admin_teacher_id";

    // Collections
    public static final String COLLECTION_TEACHERS = "teachers";
    public static final String COLLECTION_STUDENTS = "students";
    public static final String COLLECTION_COURSES = "courses";
    public static final String COLLECTION_ATTENDANCE = "attendance";
    public static final String COLLECTION_EVENTS = "events";
    public static final String COLLECTION_GRADES = "grades";
    public static final String COLLECTION_NOTES = "notes";
    public static final String COLLECTION_NOTIFICATIONS = "notifications";

    // Student Status
    public static final String STATUS_ACTIVE = "ACTIVE";
    public static final String STATUS_INACTIVE = "INACTIVE";
    public static final String STATUS_ON_LEAVE = "ON_LEAVE";

    // Attendance Status
    public static final String ATTENDANCE_PRESENT = "PRESENT";
    public static final String ATTENDANCE_ABSENT = "ABSENT";
    public static final String ATTENDANCE_LATE = "LATE";

    // Event Types
    public static final String EVENT_EXAM = "Exam";
    public static final String EVENT_HOLIDAY = "Holiday";
    public static final String EVENT_ASSIGNMENT = "Assignment Due";
    public static final String EVENT_MEETING = "Meeting";
    public static final String EVENT_TRIP = "Trip";
    public static final String EVENT_OTHER = "Other";

    // Grade Exam Types
    public static final String EXAM_UNIT_TEST = "Unit Test";
    public static final String EXAM_MIDTERM = "Midterm";
    public static final String EXAM_FINAL = "Final";
    public static final String EXAM_ASSIGNMENT = "Assignment";
}