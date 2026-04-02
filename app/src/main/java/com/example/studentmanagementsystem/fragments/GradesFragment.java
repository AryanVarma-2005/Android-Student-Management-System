package com.example.studentmanagementsystem.fragments;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentmanagementsystem.adapters.GradesAdapter;
import com.example.studentmanagementsystem.databinding.FragmentGradesBinding;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.repository.CourseRepository;
import com.example.studentmanagementsystem.repository.GradeRepository;
import com.example.studentmanagementsystem.repository.StudentRepository;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradesFragment extends Fragment {

    private FragmentGradesBinding binding;
    private GradesAdapter adapter;
    private GradeRepository gradeRepository;
    private CourseRepository courseRepository;
    private StudentRepository studentRepository;

    private final List<Course> availableCourses = new ArrayList<>();
    private final List<Student> availableStudents = new ArrayList<>();
    private final Map<String, Grade> existingGrades = new HashMap<>();
    private String selectedCourseId = null;
    private String selectedExamType = null;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentGradesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        gradeRepository = new GradeRepository();
        courseRepository = new CourseRepository();
        studentRepository = new StudentRepository();

        setupUI();
        loadInitialData();
    }

    private void setupUI() {
        adapter = new GradesAdapter();
        binding.rvGrades.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvGrades.setAdapter(adapter);

        // Setup Exam Terms
        String[] examTypes = {Constants.EXAM_UNIT_TEST, Constants.EXAM_MIDTERM, Constants.EXAM_FINAL, Constants.EXAM_ASSIGNMENT};
        ArrayAdapter<String> examAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, examTypes);
        binding.actvExamType.setAdapter(examAdapter);

        binding.actvExamType.setOnItemClickListener((parent, view, position, id) -> {
            selectedExamType = examTypes[position];
            loadGradesAndRefresh();
        });

        binding.etTotalMarks.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                // If total marks change, we might want to update percentages if we were showing them
            }
        });

        binding.btnSaveGrades.setOnClickListener(v -> saveAllGrades());
    }

    private void loadInitialData() {
        courseRepository.getActiveCourses(task -> {
            if (task.isSuccessful() && task.getResult() != null && isAdded()) {
                availableCourses.clear();
                List<String> courseNames = new ArrayList<>();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Course course = snapshot.getValue(Course.class);
                    if (course != null) {
                        availableCourses.add(course);
                        courseNames.add(course.getName());
                    }
                }
                ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, courseNames);
                binding.actvCourse.setAdapter(courseAdapter);
                
                binding.actvCourse.setOnItemClickListener((parent, view, position, id) -> {
                    selectedCourseId = availableCourses.get(position).getCourseId();
                    loadGradesAndRefresh();
                });
            }
        });

        studentRepository.getAllStudents(task -> {
            if (task.isSuccessful() && task.getResult() != null && isAdded()) {
                availableStudents.clear();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Student student = snapshot.getValue(Student.class);
                    if (student != null) availableStudents.add(student);
                }
                loadGradesAndRefresh();
            }
        });
    }

    private void loadGradesAndRefresh() {
        if (selectedCourseId == null || selectedExamType == null || availableStudents.isEmpty()) {
            adapter.setStudents(availableStudents);
            return;
        }

        gradeRepository.getGradesByCourseAndExam(selectedCourseId, selectedExamType, task -> {
            if (task.isSuccessful() && task.getResult() != null && isAdded()) {
                existingGrades.clear();
                double totalMarks = 0;
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Grade grade = snapshot.getValue(Grade.class);
                    if (grade != null && selectedExamType.equals(grade.getExamType())) {
                        existingGrades.put(grade.getStudentId(), grade);
                        totalMarks = grade.getTotalMarks();
                    }
                }

                if (totalMarks > 0) {
                    binding.etTotalMarks.setText(String.valueOf((int)totalMarks));
                }

                // Update adapter with students and their existing marks
                Map<String, Double> marksMap = new HashMap<>();
                for (Map.Entry<String, Grade> entry : existingGrades.entrySet()) {
                    marksMap.put(entry.getKey(), entry.getValue().getMarksObtained());
                }
                
                binding.emptyState.setVisibility(View.GONE);
                binding.rvGrades.setVisibility(View.VISIBLE);
                adapter.setStudentsWithMarks(availableStudents, marksMap);
            }
        });
    }

    private void saveAllGrades() {
        String examType = binding.actvExamType.getText().toString();
        if (binding.etTotalMarks.getText() == null) return;
        String totalMarksStr = binding.etTotalMarks.getText().toString();

        if (selectedCourseId == null || examType.isEmpty() || totalMarksStr.isEmpty()) {
            Toast.makeText(getContext(), "Please select Course, Term, and Total Marks", Toast.LENGTH_SHORT).show();
            return;
        }

        double totalMarks;
        try {
            totalMarks = Double.parseDouble(totalMarksStr);
            if (totalMarks <= 0) {
                Toast.makeText(getContext(), "Total marks must be greater than zero", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(getContext(), "Invalid total marks", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, Double> marksMap = adapter.getMarksMap();
        
        if (marksMap.isEmpty()) {
            Toast.makeText(getContext(), "No marks entered", Toast.LENGTH_SHORT).show();
            return;
        }

        // Validate that no student has marks > total marks
        for (Map.Entry<String, Double> entry : marksMap.entrySet()) {
            if (entry.getValue() > totalMarks) {
                Toast.makeText(getContext(), "Obtained marks cannot be greater than total marks", Toast.LENGTH_SHORT).show();
                return;
            }
        }

        int count = 0;
        for (Map.Entry<String, Double> entry : marksMap.entrySet()) {
            String studentId = entry.getKey();
            double obtained = entry.getValue();
            double percentage = (obtained / totalMarks) * 100;

            Grade grade = existingGrades.get(studentId);
            if (grade == null) {
                grade = new Grade();
                grade.setStudentId(studentId);
                grade.setCourseId(selectedCourseId);
                grade.setExamType(examType);
            }
            
            grade.setTeacherId(Constants.DEFAULT_TEACHER_ID);
            grade.setMarksObtained(obtained);
            grade.setTotalMarks(totalMarks);
            grade.setPercentage(percentage);
            grade.setGradeLetter(calculateGradeLetter(percentage));
            grade.setDate(new Date());

            gradeRepository.addGrade(grade, null);
            count++;
        }

        Toast.makeText(getContext(), "Successfully updated " + count + " records", Toast.LENGTH_SHORT).show();
        loadGradesAndRefresh(); // Refresh to ensure we have the correct grade IDs
    }

    private String calculateGradeLetter(double percentage) {
        if (percentage >= 90) return "A+";
        if (percentage >= 80) return "A";
        if (percentage >= 70) return "B";
        if (percentage >= 60) return "C";
        if (percentage >= 50) return "D";
        return "F";
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}