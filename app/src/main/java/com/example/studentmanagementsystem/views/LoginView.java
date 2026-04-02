package com.example.studentmanagementsystem.views;

public interface LoginView {
    void showLoading();
    void hideLoading();
    void onLoginSuccess();
    void onLoginFailure(String message);
    void showEmailError(String error);
    void showPasswordError(String error);
}