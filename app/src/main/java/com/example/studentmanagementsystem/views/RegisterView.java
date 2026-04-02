package com.example.studentmanagementsystem.views;

public interface RegisterView {
    void showLoading();
    void hideLoading();
    void onRegisterSuccess();
    void onRegisterFailure(String message);
    void showFullNameError(String error);
    void showEmailError(String error);
    void showPasswordError(String error);
    void showSchoolError(String error);
    void showSubjectError(String error);
}