package com.example.studentmanagementsystem.presenters;

import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.repository.CourseRepository;
import com.example.studentmanagementsystem.views.CoursesView;
import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;
import java.util.List;

public class CoursePresenter {
    private final CoursesView mView;
    private final CourseRepository mRepository;

    public CoursePresenter(CoursesView view) {
        this.mView = view;
        this.mRepository = new CourseRepository();
    }

    public void loadCourses() {
        mView.showLoading();
        mRepository.getActiveCourses(task -> {
            mView.hideLoading();
            if (task.isSuccessful() && task.getResult() != null) {
                List<Course> courses = new ArrayList<>();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Course course = snapshot.getValue(Course.class);
                    if (course != null && !course.isArchived()) {
                        courses.add(course);
                    }
                }

                if (courses.isEmpty()) {
                    mView.showEmptyState();
                } else {
                    mView.hideEmptyState();
                    mView.onCoursesLoaded(courses);
                }
            } else {
                String error = task.getException() != null ? task.getException().getMessage() : "Failed to load courses";
                mView.onCoursesError(error);
            }
        });
    }

    public void addCourse(Course course) {
        mView.showLoading();
        mRepository.addCourse(course, task -> {
            mView.hideLoading();
            if (task.isSuccessful()) {
                loadCourses();
            } else {
                mView.onCoursesError("Failed to add course");
            }
        });
    }
}