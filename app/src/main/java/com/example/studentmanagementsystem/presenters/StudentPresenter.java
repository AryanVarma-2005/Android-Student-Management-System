package com.example.studentmanagementsystem.presenters;

import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.repository.StudentRepository;
import com.example.studentmanagementsystem.views.StudentsView;
import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;
import java.util.List;

public class StudentPresenter {
    private final StudentsView mView;
    private final StudentRepository mRepository;

    public StudentPresenter(StudentsView view) {
        this.mView = view;
        this.mRepository = new StudentRepository();
    }

    public void loadStudents() {
        mView.showLoading();
        mRepository.getAllStudents(task -> {
            mView.hideLoading();
            if (task.isSuccessful() && task.getResult() != null) {
                List<Student> students = new ArrayList<>();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Student student = snapshot.getValue(Student.class);
                    if (student != null) {
                        students.add(student);
                    }
                }
                if (students.isEmpty()) {
                    mView.showEmptyState();
                } else {
                    mView.hideEmptyState();
                    mView.onStudentsLoaded(students);
                }
            } else {
                String error = task.getException() != null ? task.getException().getMessage() : "Failed to load students";
                mView.onStudentsError(error);
            }
        });
    }

    public void addStudent(Student student) {
        mView.showLoading();
        mRepository.addStudent(student, task -> {
            mView.hideLoading();
            if (task.isSuccessful()) {
                loadStudents(); // Refresh list
            } else {
                mView.onStudentsError("Failed to add student");
            }
        });
    }

    public void deleteStudent(String studentId) {
        mRepository.deleteStudent(studentId, task -> {
            if (task.isSuccessful()) {
                mView.onStudentDeleted();
                loadStudents();
            } else {
                mView.onStudentsError("Failed to delete student");
            }
        });
    }
}