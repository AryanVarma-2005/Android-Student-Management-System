package com.example.studentmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.navigation.Navigation;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.adapters.EventsAdapter;
import com.example.studentmanagementsystem.databinding.FragmentDashboardBinding;
import com.example.studentmanagementsystem.models.Attendance;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.Event;
import com.example.studentmanagementsystem.models.Teacher;
import com.example.studentmanagementsystem.repository.CourseRepository;
import com.example.studentmanagementsystem.repository.EventRepository;
import com.example.studentmanagementsystem.repository.StudentRepository;
import com.example.studentmanagementsystem.repository.TeacherRepository;
import com.example.studentmanagementsystem.utils.AttendanceCalculator;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class DashboardFragment extends Fragment {

    private FragmentDashboardBinding binding;
    private TeacherRepository teacherRepository;
    private StudentRepository studentRepository;
    private CourseRepository courseRepository;
    private EventRepository eventRepository;
    private DatabaseReference mDatabase;
    
    private EventsAdapter eventsAdapter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentDashboardBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        teacherRepository = new TeacherRepository();
        studentRepository = new StudentRepository();
        courseRepository = new CourseRepository();
        eventRepository = new EventRepository();
        mDatabase = FirebaseDatabase.getInstance().getReference();

        setupHeader();
        setupRecyclerViews();
        setupQuickActions();
        fetchStats();
        loadData();
        checkAttendanceAlerts();
    }

    private void setupHeader() {
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMMM", Locale.getDefault());
        binding.tvDate.setText(sdf.format(new Date()));

        teacherRepository.getTeacherProfile(Constants.DEFAULT_TEACHER_ID, task -> {
            if (task.isSuccessful() && task.getResult().exists() && binding != null) {
                Teacher teacher = task.getResult().getValue(Teacher.class);
                if (teacher != null) {
                    binding.tvGreeting.setText("Welcome back,");
                    binding.tvTeacherName.setText(teacher.getName());
                }
            } else if (binding != null) {
                binding.tvGreeting.setText("Welcome back,");
                binding.tvTeacherName.setText("Aryan");
            }
        });
    }

    private void setupRecyclerViews() {
        eventsAdapter = new EventsAdapter();
        binding.rvEvents.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvEvents.setAdapter(eventsAdapter);
    }

    private void setupQuickActions() {
        // Set up click listener for the settings/profile icon
        binding.ivUserProfile.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.navigation_settings));

        binding.btnMarkAttendance.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.navigation_attendance));
        binding.btnAddStudentAction.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.navigation_students));
        binding.btnAddCourseAction.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.navigation_courses));
        binding.btnMarkMarksAction.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.navigation_grades));
        binding.btnAddEventAction.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.navigation_events));
        binding.btnViewReportsAction.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.navigation_reports));
        
        // Fix: Added View All Events listener
        binding.btnViewAllEvents.setOnClickListener(v -> Navigation.findNavController(v).navigate(R.id.navigation_events));
    }

    private void fetchStats() {
        studentRepository.getAllStudents(task -> {
            if (task.isSuccessful() && binding != null) {
                binding.tvStudentCount.setText(String.valueOf(task.getResult().getChildrenCount()));
            }
        });

        mDatabase.child(Constants.COLLECTION_COURSES)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && binding != null) {
                        int count = 0;
                        for (DataSnapshot snapshot : task.getResult().getChildren()) {
                            Course course = snapshot.getValue(Course.class);
                            if (course != null && !course.isArchived()) {
                                count++;
                            }
                        }
                        binding.tvCourseCount.setText(String.valueOf(count));
                    }
                });

        mDatabase.child(Constants.COLLECTION_EVENTS)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && binding != null) {
                        long count = 0;
                        long currentTime = System.currentTimeMillis();
                        for (DataSnapshot snapshot : task.getResult().getChildren()) {
                            Event event = snapshot.getValue(Event.class);
                            if (event != null && event.getDate() != null && event.getDate().getTime() >= currentTime) {
                                count++;
                            }
                        }
                        binding.tvEventCount.setText(String.valueOf(count));
                    }
                });
    }

    private void loadData() {
        mDatabase.child(Constants.COLLECTION_EVENTS)
                .orderByChild("date")
                .startAt(System.currentTimeMillis())
                .limitToFirst(5)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && binding != null) {
                        List<Event> events = new ArrayList<>();
                        for (DataSnapshot snapshot : task.getResult().getChildren()) {
                            Event event = snapshot.getValue(Event.class);
                            if (event != null) {
                                events.add(event);
                            }
                        }
                        eventsAdapter.setEvents(events);
                    }
                });
    }

    private void checkAttendanceAlerts() {
        mDatabase.child(Constants.COLLECTION_ATTENDANCE)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        Map<String, List<Attendance>> studentAttendance = new HashMap<>();
                        for (DataSnapshot snapshot : task.getResult().getChildren()) {
                            Attendance a = snapshot.getValue(Attendance.class);
                            if (a != null) {
                                if (!studentAttendance.containsKey(a.getStudentId())) {
                                    studentAttendance.put(a.getStudentId(), new ArrayList<>());
                                }
                                studentAttendance.get(a.getStudentId()).add(a);
                            }
                        }

                        int lowAttendanceCount = 0;
                        for (String studentId : studentAttendance.keySet()) {
                            double percent = AttendanceCalculator.calculatePercentage(studentAttendance.get(studentId));
                            if (percent < 75.0 && percent > 0) {
                                lowAttendanceCount++;
                            }
                        }

                        if (lowAttendanceCount > 0 && binding != null) {
                            binding.cvAlert.setVisibility(View.VISIBLE);
                            binding.tvAlertMessage.setText(getString(R.string.low_attendance_warning, lowAttendanceCount));
                        } else if (binding != null) {
                            binding.cvAlert.setVisibility(View.GONE);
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
