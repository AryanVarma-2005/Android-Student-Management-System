package com.example.studentmanagementsystem.views;

import com.example.studentmanagementsystem.models.Student;
import java.util.List;

public interface StudentsView {
    void showLoading();
    void hideLoading();
    void onStudentsLoaded(List<Student> students);
    void onStudentsError(String message);
    void onStudentDeleted();
    void showEmptyState();
    void hideEmptyState();
}