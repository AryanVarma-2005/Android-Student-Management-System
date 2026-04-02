package com.example.studentmanagementsystem.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.studentmanagementsystem.MainActivity;
import com.example.studentmanagementsystem.databinding.ActivityRegisterBinding;
import com.example.studentmanagementsystem.presenters.RegisterPresenter;
import com.example.studentmanagementsystem.views.RegisterView;

public class RegisterActivity extends AppCompatActivity implements RegisterView {

    private ActivityRegisterBinding binding;
    private RegisterPresenter presenter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        presenter = new RegisterPresenter(this);

        binding.btnRegister.setOnClickListener(v -> {
            String name = binding.etFullName.getText().toString().trim();
            String school = binding.etSchoolName.getText().toString().trim();
            String subject = binding.etSubject.getText().toString().trim();
            String email = binding.etEmail.getText().toString().trim();
            String password = binding.etPassword.getText().toString().trim();
            
            presenter.register(name, school, subject, email, password);
        });

        binding.tvLogin.setOnClickListener(v -> finish());
    }

    @Override
    public void showLoading() {
        binding.btnRegister.setEnabled(false);
    }

    @Override
    public void hideLoading() {
        binding.btnRegister.setEnabled(true);
    }

    @Override
    public void onRegisterSuccess() {
        Toast.makeText(this, "Registration Successful", Toast.LENGTH_SHORT).show();
        startActivity(new Intent(this, MainActivity.class));
        finishAffinity();
    }

    @Override
    public void onRegisterFailure(String message) {
        Toast.makeText(this, message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showFullNameError(String error) {
        binding.tilFullName.setError(error);
    }

    @Override
    public void showEmailError(String error) {
        binding.tilEmail.setError(error);
    }

    @Override
    public void showPasswordError(String error) {
        binding.tilPassword.setError(error);
    }

    @Override
    public void showSchoolError(String error) {
        binding.tilSchoolName.setError(error);
    }

    @Override
    public void showSubjectError(String error) {
        binding.tilSubject.setError(error);
    }
}