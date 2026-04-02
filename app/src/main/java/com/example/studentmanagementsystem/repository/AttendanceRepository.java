package com.example.studentmanagementsystem.repository;

import com.example.studentmanagementsystem.models.Attendance;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceRepository {
    private final DatabaseReference mDatabase;
    private final String teacherId;

    public AttendanceRepository() {
        mDatabase = FirebaseDatabase.getInstance().getReference();
        // Use hardcoded ID instead of Firebase Auth
        teacherId = Constants.DEFAULT_TEACHER_ID;
    }

    public void saveAttendanceBatch(List<Attendance> attendanceList, OnCompleteListener<Void> listener) {
        Map<String, Object> updates = new HashMap<>();
        for (Attendance attendance : attendanceList) {
            attendance.setTeacherId(teacherId);
            String key = mDatabase.child(Constants.COLLECTION_ATTENDANCE).push().getKey();
            if (key != null) {
                updates.put("/" + Constants.COLLECTION_ATTENDANCE + "/" + key, attendance);
            }
        }
        mDatabase.updateChildren(updates).addOnCompleteListener(listener);
    }

    public void getAttendanceByCourseAndDate(String courseId, Date date, OnCompleteListener<com.google.firebase.database.DataSnapshot> listener) {
        mDatabase.child(Constants.COLLECTION_ATTENDANCE)
                .orderByChild("courseId")
                .equalTo(courseId)
                .get()
                .addOnCompleteListener(listener);
    }
}