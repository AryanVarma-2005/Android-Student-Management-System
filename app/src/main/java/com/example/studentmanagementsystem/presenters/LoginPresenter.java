package com.example.studentmanagementsystem.presenters;

import android.text.TextUtils;
import android.util.Patterns;

import com.example.studentmanagementsystem.views.LoginView;

public class LoginPresenter {
    private final LoginView mView;
    
    // Hardcoded credentials for simplicity
    private static final String HARDCODED_EMAIL = "admin@system.com";
    private static final String HARDCODED_PASSWORD = "password123";

    public LoginPresenter(LoginView view) {
        this.mView = view;
    }

    public void login(String email, String password) {
        if (!validate(email, password)) {
            return;
        }

        mView.showLoading();
        
        // Simulating a short delay for the "loading" effect
        new android.os.Handler().postDelayed(() -> {
            mView.hideLoading();
            if (email.equals(HARDCODED_EMAIL) && password.equals(HARDCODED_PASSWORD)) {
                mView.onLoginSuccess();
            } else {
                mView.onLoginFailure("Invalid email or password. Hint: admin@system.com / password123");
            }
        }, 500);
    }

    private boolean validate(String email, String password) {
        boolean isValid = true;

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
        }

        return isValid;
    }
}