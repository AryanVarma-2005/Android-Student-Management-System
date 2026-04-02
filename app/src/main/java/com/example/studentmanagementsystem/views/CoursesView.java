package com.example.studentmanagementsystem.views;

import com.example.studentmanagementsystem.models.Course;
import java.util.List;

public interface CoursesView {
    void showLoading();
    void hideLoading();
    void onCoursesLoaded(List<Course> courses);
    void onCoursesError(String message);
    void showEmptyState();
    void hideEmptyState();
}