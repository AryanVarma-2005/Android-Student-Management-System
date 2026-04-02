package com.example.studentmanagementsystem.repository;

import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.Query;
import com.google.firebase.database.DataSnapshot;

public class StudentRepository {
    private final DatabaseReference mDatabase;
    private final String teacherId;

    public StudentRepository() {
        mDatabase = FirebaseDatabase.getInstance().getReference();
        // Use hardcoded ID instead of Firebase Auth
        teacherId = Constants.DEFAULT_TEACHER_ID;
    }

    public void addStudent(Student student, OnCompleteListener<Void> listener) {
        student.setTeacherId(teacherId);
        String studentId = mDatabase.child(Constants.COLLECTION_STUDENTS).push().getKey();
        student.setStudentId(studentId);
        
        if (studentId != null) {
            mDatabase.child(Constants.COLLECTION_STUDENTS).child(studentId)
                    .setValue(student)
                    .addOnCompleteListener(listener);
        }
    }

    public void getAllStudents(OnCompleteListener<DataSnapshot> listener) {
        mDatabase.child(Constants.COLLECTION_STUDENTS)
                .orderByChild("teacherId")
                .equalTo(teacherId)
                .get()
                .addOnCompleteListener(listener);
    }

    public Query getStudentsQuery() {
        return mDatabase.child(Constants.COLLECTION_STUDENTS)
                .orderByChild("teacherId")
                .equalTo(teacherId);
    }

    public void updateStudent(Student student, OnCompleteListener<Void> listener) {
        mDatabase.child(Constants.COLLECTION_STUDENTS)
                .child(student.getStudentId())
                .setValue(student)
                .addOnCompleteListener(listener);
    }

    public void deleteStudent(String studentId, OnCompleteListener<Void> listener) {
        mDatabase.child(Constants.COLLECTION_STUDENTS)
                .child(studentId)
                .removeValue()
                .addOnCompleteListener(listener);
    }
}