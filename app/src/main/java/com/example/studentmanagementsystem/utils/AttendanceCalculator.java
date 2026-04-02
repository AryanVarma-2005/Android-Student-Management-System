package com.example.studentmanagementsystem.utils;

import com.example.studentmanagementsystem.models.Attendance;
import java.util.List;

public class AttendanceCalculator {
    public static double calculatePercentage(List<Attendance> attendanceList) {
        if (attendanceList == null || attendanceList.isEmpty()) return 0.0;
        
        int presentCount = 0;
        for (Attendance a : attendanceList) {
            if (Constants.ATTENDANCE_PRESENT.equals(a.getStatus()) || Constants.ATTENDANCE_LATE.equals(a.getStatus())) {
                presentCount++;
            }
        }
        
        return (double) presentCount / attendanceList.size() * 100.0;
    }
}