package com.example.studentmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentmanagementsystem.adapters.AcademicsAdapter;
import com.example.studentmanagementsystem.databinding.FragmentAcademicsBinding;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.repository.CourseRepository;
import com.example.studentmanagementsystem.repository.GradeRepository;
import com.example.studentmanagementsystem.repository.StudentRepository;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AcademicsFragment extends Fragment {

    private FragmentAcademicsBinding binding;
    private AcademicsAdapter adapter;
    private CourseRepository courseRepository;
    private GradeRepository gradeRepository;
    private StudentRepository studentRepository;

    private List<Course> availableCourses = new ArrayList<>();
    private List<Student> allStudents = new ArrayList<>();
    private String selectedCourseId = null;
    private String selectedTerm = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAcademicsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        courseRepository = new CourseRepository();
        gradeRepository = new GradeRepository();
        studentRepository = new StudentRepository();

        setupUI();
        loadInitialData();
    }

    private void setupUI() {
        adapter = new AcademicsAdapter();
        binding.rvStudentMarks.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvStudentMarks.setAdapter(adapter);

        // Setup Term Selector
        String[] terms = {Constants.EXAM_MIDTERM, Constants.EXAM_FINAL, Constants.EXAM_UNIT_TEST, Constants.EXAM_ASSIGNMENT};
        ArrayAdapter<String> termAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, terms);
        binding.actvTerm.setAdapter(termAdapter);

        binding.actvTerm.setOnItemClickListener((parent, view, position, id) -> {
            selectedTerm = terms[position];
            fetchMarks();
        });
    }

    private void loadInitialData() {
        // Load Students
        studentRepository.getAllStudents(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                allStudents.clear();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Student s = snapshot.getValue(Student.class);
                    if (s != null) allStudents.add(s);
                }
            }
        });

        // Load Courses
        courseRepository.getActiveCourses(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                availableCourses.clear();
                List<String> names = new ArrayList<>();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Course c = snapshot.getValue(Course.class);
                    if (c != null) {
                        availableCourses.add(c);
                        names.add(c.getName());
                    }
                }
                ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, names);
                binding.actvCourse.setAdapter(courseAdapter);
                
                binding.actvCourse.setOnItemClickListener((parent, view, position, id) -> {
                    selectedCourseId = availableCourses.get(position).getCourseId();
                    fetchMarks();
                });
            }
        });
    }

    private void fetchMarks() {
        if (selectedCourseId == null || selectedTerm == null) return;

        gradeRepository.getGradesByCourseAndExam(selectedCourseId, selectedTerm, task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                Map<String, Grade> gradeMap = new HashMap<>();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Grade g = snapshot.getValue(Grade.class);
                    if (g != null) {
                        gradeMap.put(g.getStudentId(), g);
                    }
                }
                
                if (gradeMap.isEmpty()) {
                    binding.emptyState.setVisibility(View.VISIBLE);
                    binding.rvStudentMarks.setVisibility(View.GONE);
                } else {
                    binding.emptyState.setVisibility(View.GONE);
                    binding.rvStudentMarks.setVisibility(View.VISIBLE);
                    
                    // Filter students who actually have grades for this course/term
                    List<Student> filteredStudents = new ArrayList<>();
                    for (Student s : allStudents) {
                        if (gradeMap.containsKey(s.getStudentId())) {
                            filteredStudents.add(s);
                        }
                    }
                    adapter.setData(filteredStudents, gradeMap);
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