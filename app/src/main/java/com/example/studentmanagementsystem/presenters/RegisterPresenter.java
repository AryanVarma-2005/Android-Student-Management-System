package com.example.studentmanagementsystem.presenters;

import android.text.TextUtils;
import android.util.Patterns;

import com.example.studentmanagementsystem.models.Teacher;
import com.example.studentmanagementsystem.repository.TeacherRepository;
import com.example.studentmanagementsystem.views.RegisterView;

import java.util.Date;

public class RegisterPresenter {
    private final RegisterView mView;
    private final TeacherRepository mRepository;

    public RegisterPresenter(RegisterView view) {
        this.mView = view;
        this.mRepository = new TeacherRepository();
    }

    public void register(String name, String school, String subject, String email, String password) {
        if (!validate(name, school, subject, email, password)) {
            return;
        }

        mView.showLoading();
        mRepository.register(email, password, task -> {
            if (task.isSuccessful() && task.getResult().getUser() != null) {
                String uid = task.getResult().getUser().getUid();
                Teacher teacher = new Teacher(uid, name, email, subject, school, "", new Date());
                
                mRepository.saveTeacherProfile(teacher, profileTask -> {
                    mView.hideLoading();
                    if (profileTask.isSuccessful()) {
                        mView.onRegisterSuccess();
                    } else {
                        mView.onRegisterFailure("Failed to save profile: " + profileTask.getException().getMessage());
                    }
                });
            } else {
                mView.hideLoading();
                String error = task.getException() != null ? task.getException().getMessage() : "Registration failed";
                mView.onRegisterFailure(error);
            }
        });
    }

    private boolean validate(String name, String school, String subject, String email, String password) {
        boolean isValid = true;

        if (TextUtils.isEmpty(name)) {
            mView.showFullNameError("Name is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(school)) {
            mView.showSchoolError("School name is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(subject)) {
            mView.showSubjectError("Subject is required");
            isValid = false;
        }
        if (TextUtils.isEmpty(email)) {
            mView.showEmailError("Email is required");
            isValid = false;
        } else if (!Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            mView.showEmailError("Invalid email format");
            isValid = false;
        }
        if (TextUtils.isEmpty(password)) {
            mView.showPasswordError("Password is required");
            isValid = false;
        } else if (password.length() < 6) {
            mView.showPasswordError("Password must be at least 6 characters");
            isValid = false;
        }

        return isValid;
    }
}