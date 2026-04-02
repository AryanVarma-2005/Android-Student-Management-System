package com.example.studentmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentmanagementsystem.adapters.GradesAdapter;
import com.example.studentmanagementsystem.databinding.FragmentStudentGradesBinding;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.repository.GradeRepository;
import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StudentGradesFragment extends Fragment {

    private FragmentStudentGradesBinding binding;
    private String studentId;
    private String studentName;
    private GradeRepository gradeRepository;
    private GradesAdapter adapter;

    public static StudentGradesFragment newInstance(String studentId, String studentName) {
        StudentGradesFragment fragment = new StudentGradesFragment();
        Bundle args = new Bundle();
        args.putString("studentId", studentId);
        args.putString("studentName", studentName);
        fragment.setArguments(args);
        return fragment;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentGradesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        
        if (getArguments() != null) {
            studentId = getArguments().getString("studentId");
            studentName = getArguments().getString("studentName");
        }

        gradeRepository = new GradeRepository();
        setupRecyclerView();
        loadGrades();
    }

    private void setupRecyclerView() {
        adapter = new GradesAdapter();
        binding.rvGrades.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvGrades.setAdapter(adapter);
    }

    private void loadGrades() {
        if (studentId == null) return;

        gradeRepository.getGradesByStudent(studentId, task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                List<Grade> grades = new ArrayList<>();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Grade grade = snapshot.getValue(Grade.class);
                    if (grade != null) {
                        grades.add(grade);
                    }
                }
                if (grades.isEmpty()) {
                    binding.emptyState.setVisibility(View.VISIBLE);
                    binding.rvGrades.setVisibility(View.GONE);
                } else {
                    binding.emptyState.setVisibility(View.GONE);
                    binding.rvGrades.setVisibility(View.VISIBLE);
                    Map<String, String> nameMap = new HashMap<>();
                    nameMap.put(studentId, studentName);
                    adapter.setData(grades, nameMap);
                    
                    calculateGPA(grades);
                }
            }
        });
    }

    private void calculateGPA(List<Grade> grades) {
        double totalPercent = 0;
        for (Grade g : grades) {
            totalPercent += g.getPercentage();
        }
        double avg = totalPercent / grades.size();
        binding.tvGPA.setText(String.format("Average Performance: %.2f%%", avg));
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}