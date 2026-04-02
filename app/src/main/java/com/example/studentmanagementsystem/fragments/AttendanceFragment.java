package com.example.studentmanagementsystem.fragments;

import android.app.DatePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ArrayAdapter;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentmanagementsystem.adapters.AttendanceAdapter;
import com.example.studentmanagementsystem.databinding.FragmentAttendanceBinding;
import com.example.studentmanagementsystem.models.Attendance;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.repository.AttendanceRepository;
import com.example.studentmanagementsystem.repository.CourseRepository;
import com.example.studentmanagementsystem.repository.StudentRepository;
import com.google.firebase.database.DataSnapshot;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class AttendanceFragment extends Fragment {

    private FragmentAttendanceBinding binding;
    private AttendanceAdapter adapter;
    private List<Course> availableCourses = new ArrayList<>();
    private List<Student> studentsInCourse = new ArrayList<>();
    private Calendar selectedCalendar = Calendar.getInstance();
    private String selectedCourseId = null;

    private AttendanceRepository attendanceRepository;
    private StudentRepository studentRepository;
    private CourseRepository courseRepository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentAttendanceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        attendanceRepository = new AttendanceRepository();
        studentRepository = new StudentRepository();
        courseRepository = new CourseRepository();

        setupUI();
        loadCourses();
    }

    private void setupUI() {
        adapter = new AttendanceAdapter();
        binding.rvAttendanceList.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvAttendanceList.setAdapter(adapter);

        updateDateLabel();
        binding.tvSelectedDate.setOnClickListener(v -> showDatePicker());

        binding.btnSaveAttendance.setOnClickListener(v -> saveAttendance());
    }

    private void loadCourses() {
        courseRepository.getActiveCourses(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                availableCourses.clear();
                List<String> courseNames = new ArrayList<>();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Course course = snapshot.getValue(Course.class);
                    if (course != null && !course.isArchived()) {
                        availableCourses.add(course);
                        courseNames.add(course.getName());
                    }
                }
                
                ArrayAdapter<String> courseAdapter = new ArrayAdapter<>(requireContext(), android.R.layout.simple_dropdown_item_1line, courseNames);
                binding.actvCourse.setAdapter(courseAdapter);
                
                binding.actvCourse.setOnItemClickListener((parent, view, position, id) -> {
                    selectedCourseId = availableCourses.get(position).getCourseId();
                    loadStudentsForCourse(selectedCourseId);
                });
            }
        });
    }

    private void loadStudentsForCourse(String courseId) {
        studentRepository.getAllStudents(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                studentsInCourse.clear();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Student s = snapshot.getValue(Student.class);
                    // SHOW ALL STUDENTS since you removed courseId requirement from Student model entry
                    if (s != null) {
                        studentsInCourse.add(s);
                    }
                }
                
                if (studentsInCourse.isEmpty()) {
                    binding.emptyState.setVisibility(View.VISIBLE);
                    binding.rvAttendanceList.setVisibility(View.GONE);
                } else {
                    binding.emptyState.setVisibility(View.GONE);
                    binding.rvAttendanceList.setVisibility(View.VISIBLE);
                    adapter.setStudents(studentsInCourse);
                }
            }
        });
    }

    private void showDatePicker() {
        new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
            selectedCalendar.set(Calendar.YEAR, year);
            selectedCalendar.set(Calendar.MONTH, month);
            selectedCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
            updateDateLabel();
        }, selectedCalendar.get(Calendar.YEAR), selectedCalendar.get(Calendar.MONTH), selectedCalendar.get(Calendar.DAY_OF_MONTH)).show();
    }

    private void updateDateLabel() {
        SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
        binding.tvSelectedDate.setText("Date: " + sdf.format(selectedCalendar.getTime()));
    }

    private void saveAttendance() {
        if (selectedCourseId == null || studentsInCourse.isEmpty()) {
            Toast.makeText(getContext(), "Please select a course and students", Toast.LENGTH_SHORT).show();
            return;
        }

        Map<String, String> results = adapter.getAttendanceResults();
        List<Attendance> attendanceList = new ArrayList<>();
        Date date = selectedCalendar.getTime();

        for (Student s : studentsInCourse) {
            Attendance a = new Attendance();
            a.setStudentId(s.getStudentId());
            a.setCourseId(selectedCourseId);
            a.setDate(date);
            a.setStatus(results.getOrDefault(s.getStudentId(), "ABSENT"));
            a.setTimestamp(System.currentTimeMillis());
            a.setTeacherId(com.example.studentmanagementsystem.utils.Constants.DEFAULT_TEACHER_ID);
            attendanceList.add(a);
        }

        attendanceRepository.saveAttendanceBatch(attendanceList, task -> {
            if (task.isSuccessful()) {
                Toast.makeText(getContext(), "Attendance saved successfully", Toast.LENGTH_SHORT).show();
            } else {
                Toast.makeText(getContext(), "Failed to save attendance", Toast.LENGTH_SHORT).show();
            }
        });
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}