package com.example.studentmanagementsystem.repository;

import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class CourseRepository {
    private final DatabaseReference mDatabase;
    private final String teacherId;

    public CourseRepository() {
        mDatabase = FirebaseDatabase.getInstance().getReference();
        // Use hardcoded ID instead of Firebase Auth
        teacherId = Constants.DEFAULT_TEACHER_ID;
    }

    public void addCourse(Course course, OnCompleteListener<Void> listener) {
        course.setTeacherId(teacherId);
        String courseId = mDatabase.child(Constants.COLLECTION_COURSES).push().getKey();
        course.setCourseId(courseId);
        
        if (courseId != null) {
            mDatabase.child(Constants.COLLECTION_COURSES).child(courseId)
                    .setValue(course)
                    .addOnCompleteListener(listener);
        }
    }

    public void getActiveCourses(OnCompleteListener<DataSnapshot> listener) {
        mDatabase.child(Constants.COLLECTION_COURSES)
                .orderByChild("teacherId")
                .equalTo(teacherId)
                .get()
                .addOnCompleteListener(listener);
    }

    public void updateCourse(Course course, OnCompleteListener<Void> listener) {
        mDatabase.child(Constants.COLLECTION_COURSES)
                .child(course.getCourseId())
                .setValue(course)
                .addOnCompleteListener(listener);
    }

    public void archiveCourse(String courseId, OnCompleteListener<Void> listener) {
        mDatabase.child(Constants.COLLECTION_COURSES)
                .child(courseId)
                .child("isArchived")
                .setValue(true)
                .addOnCompleteListener(listener);
    }

    public void deleteCourse(String courseId, OnCompleteListener<Void> listener) {
        mDatabase.child(Constants.COLLECTION_COURSES)
                .child(courseId)
                .removeValue()
                .addOnCompleteListener(listener);
    }
}