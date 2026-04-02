package com.example.studentmanagementsystem.repository;

import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class GradeRepository {
    private final DatabaseReference mDatabase;
    private final String teacherId;

    public GradeRepository() {
        mDatabase = FirebaseDatabase.getInstance().getReference();
        // Use hardcoded ID instead of Firebase Auth
        teacherId = Constants.DEFAULT_TEACHER_ID;
    }

    public void addGrade(Grade grade, OnCompleteListener<Void> listener) {
        grade.setTeacherId(teacherId);
        
        String gradeId = grade.getGradeId();
        if (gradeId == null || gradeId.isEmpty()) {
            gradeId = mDatabase.child(Constants.COLLECTION_GRADES).push().getKey();
            grade.setGradeId(gradeId);
        }
        
        if (gradeId != null) {
            mDatabase.child(Constants.COLLECTION_GRADES).child(gradeId)
                    .setValue(grade)
                    .addOnCompleteListener(listener);
        }
    }

    public void getGradesByStudent(String studentId, OnCompleteListener<DataSnapshot> listener) {
        mDatabase.child(Constants.COLLECTION_GRADES)
                .orderByChild("studentId")
                .equalTo(studentId)
                .get()
                .addOnCompleteListener(listener);
    }

    public void getGradesByCourse(String courseId, OnCompleteListener<DataSnapshot> listener) {
        mDatabase.child(Constants.COLLECTION_GRADES)
                .orderByChild("courseId")
                .equalTo(courseId)
                .get()
                .addOnCompleteListener(listener);
    }

    public void getGradesByCourseAndExam(String courseId, String examType, OnCompleteListener<DataSnapshot> listener) {
        mDatabase.child(Constants.COLLECTION_GRADES)
                .orderByChild("courseId")
                .equalTo(courseId)
                .get()
                .addOnCompleteListener(listener);
    }
}