package com.example.studentmanagementsystem.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.studentmanagementsystem.activities.LoginActivity;
import com.example.studentmanagementsystem.databinding.FragmentSettingsBinding;
import com.example.studentmanagementsystem.models.Teacher;
import com.example.studentmanagementsystem.repository.TeacherRepository;
import com.example.studentmanagementsystem.utils.Constants;

public class SettingsFragment extends Fragment {

    private FragmentSettingsBinding binding;
    private TeacherRepository teacherRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentSettingsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        teacherRepository = new TeacherRepository();

        loadProfile();

        binding.btnLogout.setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        binding.btnEditProfile.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Edit Profile Coming Soon", Toast.LENGTH_SHORT).show();
        });
        
        binding.btnNotifications.setOnClickListener(v -> {
             Toast.makeText(getContext(), "Notification Settings", Toast.LENGTH_SHORT).show();
        });

        binding.btnReports.setOnClickListener(v -> {
             Toast.makeText(getContext(), "Reports feature", Toast.LENGTH_SHORT).show();
        });
    }

    private void loadProfile() {
        teacherRepository.getTeacherProfile(Constants.DEFAULT_TEACHER_ID, task -> {
            if (task.isSuccessful() && task.getResult() != null && task.getResult().exists()) {
                Teacher teacher = task.getResult().getValue(Teacher.class);
                if (teacher != null && binding != null) {
                    binding.tvTeacherName.setText(teacher.getName());
                    binding.tvTeacherEmail.setText(teacher.getEmail());
                }
            } else {
                if (binding != null) {
                    binding.tvTeacherName.setText("Admin Teacher");
                    binding.tvTeacherEmail.setText("admin@system.com");
                }
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}