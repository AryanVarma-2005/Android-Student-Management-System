package com.example.studentmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentmanagementsystem.adapters.StudentsAdapter;
import com.example.studentmanagementsystem.databinding.FragmentStudentsBinding;
import com.example.studentmanagementsystem.databinding.LayoutAddStudentBinding;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.presenters.StudentPresenter;
import com.example.studentmanagementsystem.utils.Constants;
import com.example.studentmanagementsystem.views.StudentsView;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

public class StudentsFragment extends Fragment implements StudentsView {

    private FragmentStudentsBinding binding;
    private StudentPresenter presenter;
    private StudentsAdapter adapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        presenter = new StudentPresenter(this);
        setupRecyclerView();

        binding.fabAddStudent.setOnClickListener(v -> showAddStudentDialog());
        
        presenter.loadStudents();
    }

    private void setupRecyclerView() {
        adapter = new StudentsAdapter();
        binding.rvStudents.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvStudents.setAdapter(adapter);
        
        adapter.setOnStudentClickListener(student -> {
            Toast.makeText(getContext(), "Clicked: " + student.getName(), Toast.LENGTH_SHORT).show();
        });

        adapter.setOnStudentDeleteListener(student -> {
            presenter.deleteStudent(student.getStudentId());
        });
    }

    private void showAddStudentDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        LayoutAddStudentBinding dialogBinding = LayoutAddStudentBinding.inflate(getLayoutInflater());
        dialog.setContentView(dialogBinding.getRoot());

        dialogBinding.btnAdd.setOnClickListener(v -> {
            String name = dialogBinding.etName.getText().toString().trim();
            String roll = dialogBinding.etRoll.getText().toString().trim();
            String email = dialogBinding.etEmail.getText().toString().trim();

            if (name.isEmpty() || roll.isEmpty()) {
                Toast.makeText(getContext(), "Name and Roll Number are required", Toast.LENGTH_SHORT).show();
                return;
            }

            Student student = new Student();
            student.setName(name);
            student.setRollNumber(roll);
            student.setEmail(email);
            student.setStatus(Constants.STATUS_ACTIVE);

            presenter.addStudent(student);
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void showLoading() { }

    @Override
    public void hideLoading() { }

    @Override
    public void onStudentsLoaded(List<Student> students) {
        adapter.setStudents(students);
    }

    @Override
    public void onStudentsError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onStudentDeleted() {
        Toast.makeText(getContext(), "Student deleted", Toast.LENGTH_SHORT).show();
        presenter.loadStudents(); // Refresh the list
    }

    @Override
    public void showEmptyState() {
        if (binding != null) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.rvStudents.setVisibility(View.GONE);
        }
    }

    @Override
    public void hideEmptyState() {
        if (binding != null) {
            binding.emptyState.setVisibility(View.GONE);
            binding.rvStudents.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}