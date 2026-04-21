package com.example.studentmanagementsystem.fragments;

import android.graphics.Color;
import android.net.Uri;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;
import androidx.fragment.app.Fragment;

import com.example.studentmanagementsystem.R;
import com.example.studentmanagementsystem.databinding.FragmentReportsBinding;
import com.example.studentmanagementsystem.models.Attendance;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.AttendanceCalculator;
import com.example.studentmanagementsystem.utils.Constants;
import com.example.studentmanagementsystem.utils.PDFExporter;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ReportsFragment extends Fragment {

    private FragmentReportsBinding binding;
    private DatabaseReference mDatabase;

    private final List<Student> students = new ArrayList<>();
    private final Map<String, List<Grade>> studentGrades = new HashMap<>();
    private final Map<String, String> courseNames = new HashMap<>();
    private final Map<String, Double> studentAttendance = new HashMap<>();
    
    private int countPresent = 0, countAbsent = 0, countLate = 0;
    private final Map<String, Double> courseAverages = new HashMap<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentReportsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mDatabase = FirebaseDatabase.getInstance().getReference();

        setupCharts();
        loadAllData();

        binding.btnExportPDF.setText("Generate PDF Report");
        binding.btnExportPDF.setOnClickListener(v -> exportToPDF());
    }

    private void setupCharts() {
        binding.pieChart.setUsePercentValues(true);
        binding.pieChart.getDescription().setEnabled(false);
        binding.pieChart.setDrawHoleEnabled(true);
        binding.pieChart.setHoleColor(Color.WHITE);
        binding.pieChart.setCenterText("Attendance");
        binding.pieChart.animateY(1400, Easing.EaseInOutQuad);

        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.setDrawGridBackground(false);
        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        YAxis leftAxis = binding.barChart.getAxisLeft();
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(100f);
        binding.barChart.getAxisRight().setEnabled(false);
    }

    private void loadAllData() {
        mDatabase.child(Constants.COLLECTION_COURSES).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                for (DataSnapshot snap : task.getResult().getChildren()) {
                    Course c = snap.getValue(Course.class);
                    if (c != null) courseNames.put(c.getCourseId(), c.getName());
                }
            }
        });

        mDatabase.child(Constants.COLLECTION_STUDENTS).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                students.clear();
                for (DataSnapshot snap : task.getResult().getChildren()) {
                    Student s = snap.getValue(Student.class);
                    if (s != null) students.add(s);
                }
                loadGradesAndAttendance();
            }
        });
    }

    private void loadGradesAndAttendance() {
        mDatabase.child(Constants.COLLECTION_GRADES).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                studentGrades.clear();
                Map<String, List<Double>> coursePerfMap = new HashMap<>();
                
                for (DataSnapshot snap : task.getResult().getChildren()) {
                    Grade g = snap.getValue(Grade.class);
                    if (g != null) {
                        if (!studentGrades.containsKey(g.getStudentId())) {
                            studentGrades.put(g.getStudentId(), new ArrayList<>());
                        }
                        studentGrades.get(g.getStudentId()).add(g);
                        
                        if (!coursePerfMap.containsKey(g.getCourseId())) {
                            coursePerfMap.put(g.getCourseId(), new ArrayList<>());
                        }
                        coursePerfMap.get(g.getCourseId()).add(g.getPercentage());
                    }
                }
                
                courseAverages.clear();
                for (Map.Entry<String, List<Double>> entry : coursePerfMap.entrySet()) {
                    double sum = 0;
                    for (Double d : entry.getValue()) sum += d;
                    courseAverages.put(entry.getKey(), sum / entry.getValue().size());
                }
                updateBarChart();
            }
        });

        mDatabase.child(Constants.COLLECTION_ATTENDANCE).get().addOnCompleteListener(task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                countPresent = 0; countAbsent = 0; countLate = 0;
                Map<String, List<Attendance>> attendanceMap = new HashMap<>();
                
                for (DataSnapshot snap : task.getResult().getChildren()) {
                    Attendance a = snap.getValue(Attendance.class);
                    if (a != null) {
                        if (Constants.ATTENDANCE_PRESENT.equals(a.getStatus())) countPresent++;
                        else if (Constants.ATTENDANCE_ABSENT.equals(a.getStatus())) countAbsent++;
                        else if (Constants.ATTENDANCE_LATE.equals(a.getStatus())) countLate++;
                        
                        if (!attendanceMap.containsKey(a.getStudentId())) {
                            attendanceMap.put(a.getStudentId(), new ArrayList<>());
                        }
                        attendanceMap.get(a.getStudentId()).add(a);
                    }
                }
                
                studentAttendance.clear();
                for (String sId : attendanceMap.keySet()) {
                    studentAttendance.put(sId, AttendanceCalculator.calculatePercentage(attendanceMap.get(sId)));
                }
                
                updatePieChart(countPresent, countAbsent, countLate);
            }
        });
    }

    private void updatePieChart(int present, int absent, int late) {
        if (binding == null || !isAdded()) return;
        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();
        if (present > 0) { entries.add(new PieEntry(present, "Present")); colors.add(ContextCompat.getColor(requireContext(), R.color.success)); }
        if (absent > 0) { entries.add(new PieEntry(absent, "Absent")); colors.add(ContextCompat.getColor(requireContext(), R.color.error)); }
        if (late > 0) { entries.add(new PieEntry(late, "Late")); colors.add(ContextCompat.getColor(requireContext(), R.color.warning)); }
        
        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        binding.pieChart.setData(new PieData(dataSet));
        binding.pieChart.invalidate();
    }

    private void updateBarChart() {
        if (binding == null || !isAdded()) return;
        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int i = 0;
        for (Map.Entry<String, Double> entry : courseAverages.entrySet()) {
            entries.add(new BarEntry(i++, entry.getValue().floatValue()));
            labels.add(courseNames.getOrDefault(entry.getKey(), "Unknown"));
        }
        BarDataSet dataSet = new BarDataSet(entries, "Avg Performance");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.primary));
        binding.barChart.setData(new BarData(dataSet));
        binding.barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        binding.barChart.invalidate();
    }

    private void exportToPDF() {
        if (students.isEmpty()) {
            Toast.makeText(getContext(), "No student data to export", Toast.LENGTH_SHORT).show();
            return;
        }

        Toast.makeText(getContext(), "Generating Detailed PDF Report...", Toast.LENGTH_SHORT).show();
        Uri uri = PDFExporter.exportDetailedReport(
                requireContext(),
                students,
                studentGrades,
                studentAttendance
        );

        if (uri != null) {
            Toast.makeText(getContext(), "PDF saved to Downloads", Toast.LENGTH_LONG).show();
            PDFExporter.openFile(requireContext(), uri, "application/pdf");
        } else {
            Toast.makeText(getContext(), "Failed to generate PDF", Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
