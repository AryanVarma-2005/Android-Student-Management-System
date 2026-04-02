package com.example.studentmanagementsystem.fragments;

import android.graphics.Color;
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
import com.example.studentmanagementsystem.utils.Constants;
import com.github.mikephil.charting.animation.Easing;
import com.github.mikephil.charting.components.Legend;
import com.github.mikephil.charting.components.XAxis;
import com.github.mikephil.charting.components.YAxis;
import com.github.mikephil.charting.data.BarData;
import com.github.mikephil.charting.data.BarDataSet;
import com.github.mikephil.charting.data.BarEntry;
import com.github.mikephil.charting.data.PieData;
import com.github.mikephil.charting.data.PieDataSet;
import com.github.mikephil.charting.data.PieEntry;
import com.github.mikephil.charting.formatter.IndexAxisValueFormatter;
import com.github.mikephil.charting.formatter.PercentFormatter;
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
        loadAttendanceData();
        loadPerformanceData();

        binding.btnExportPDF.setOnClickListener(v -> {
            Toast.makeText(getContext(), "Exporting PDF...", Toast.LENGTH_SHORT).show();
        });
    }

    private void setupCharts() {
        // --- Pie Chart Setup (Attendance) ---
        binding.pieChart.setUsePercentValues(true);
        binding.pieChart.getDescription().setEnabled(false);
        binding.pieChart.setExtraOffsets(5, 10, 5, 5);
        binding.pieChart.setDragDecelerationFrictionCoef(0.95f);
        binding.pieChart.setDrawHoleEnabled(true);
        binding.pieChart.setHoleColor(Color.WHITE);
        binding.pieChart.setTransparentCircleRadius(61f);
        binding.pieChart.setHoleRadius(58f);
        binding.pieChart.setDrawCenterText(true);
        binding.pieChart.setRotationAngle(0);
        binding.pieChart.setRotationEnabled(true);
        binding.pieChart.setHighlightPerTapEnabled(true);
        binding.pieChart.setCenterText("Attendance");
        binding.pieChart.setCenterTextSize(18f);
        binding.pieChart.animateY(1400, Easing.EaseInOutQuad);

        Legend l = binding.pieChart.getLegend();
        l.setVerticalAlignment(Legend.LegendVerticalAlignment.TOP);
        l.setHorizontalAlignment(Legend.LegendHorizontalAlignment.RIGHT);
        l.setOrientation(Legend.LegendOrientation.VERTICAL);
        l.setDrawInside(false);
        l.setEnabled(true);

        // --- Bar Chart Setup (Performance) ---
        binding.barChart.setDrawBarShadow(false);
        binding.barChart.setDrawValueAboveBar(true);
        binding.barChart.getDescription().setEnabled(false);
        binding.barChart.setMaxVisibleValueCount(60);
        binding.barChart.setPinchZoom(false);
        binding.barChart.setDrawGridBackground(false);

        XAxis xAxis = binding.barChart.getXAxis();
        xAxis.setPosition(XAxis.XAxisPosition.BOTTOM);
        xAxis.setDrawGridLines(false);
        xAxis.setGranularity(1f);
        xAxis.setLabelCount(7);
        xAxis.setLabelRotationAngle(-30);
        xAxis.setTextSize(10f);

        YAxis leftAxis = binding.barChart.getAxisLeft();
        leftAxis.setLabelCount(8, false);
        leftAxis.setPosition(YAxis.YAxisLabelPosition.OUTSIDE_CHART);
        leftAxis.setSpaceTop(15f);
        leftAxis.setAxisMinimum(0f);
        leftAxis.setAxisMaximum(100f);
        leftAxis.setDrawGridLines(true);
        leftAxis.setGridColor(Color.LTGRAY);

        binding.barChart.getAxisRight().setEnabled(false);
        binding.barChart.getLegend().setEnabled(false);
        binding.barChart.animateY(1500);
    }

    private void loadAttendanceData() {
        mDatabase.child(Constants.COLLECTION_ATTENDANCE)
                .get()
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && task.getResult() != null) {
                        int present = 0, absent = 0, late = 0;
                        for (DataSnapshot snapshot : task.getResult().getChildren()) {
                            Attendance attendance = snapshot.getValue(Attendance.class);
                            if (attendance != null) {
                                String status = attendance.getStatus();
                                if (Constants.ATTENDANCE_PRESENT.equals(status)) present++;
                                else if (Constants.ATTENDANCE_ABSENT.equals(status)) absent++;
                                else if (Constants.ATTENDANCE_LATE.equals(status)) late++;
                            }
                        }
                        updatePieChart(present, absent, late);
                    }
                });
    }

    private void loadPerformanceData() {
        mDatabase.child(Constants.COLLECTION_COURSES)
                .get()
                .addOnCompleteListener(courseTask -> {
                    if (courseTask.isSuccessful() && courseTask.getResult() != null) {
                        Map<String, String> courseNamesMap = new HashMap<>();
                        for (DataSnapshot snapshot : courseTask.getResult().getChildren()) {
                            Course c = snapshot.getValue(Course.class);
                            if (c != null) {
                                courseNamesMap.put(c.getCourseId(), c.getName());
                            }
                        }

                        mDatabase.child(Constants.COLLECTION_GRADES)
                                .get()
                                .addOnCompleteListener(gradeTask -> {
                                    if (gradeTask.isSuccessful() && gradeTask.getResult() != null) {
                                        Map<String, List<Double>> coursePerformance = new HashMap<>();
                                        
                                        for (DataSnapshot snapshot : gradeTask.getResult().getChildren()) {
                                            Grade grade = snapshot.getValue(Grade.class);
                                            if (grade != null) {
                                                String courseId = grade.getCourseId();
                                                if (courseId != null) {
                                                    if (!coursePerformance.containsKey(courseId)) {
                                                        coursePerformance.put(courseId, new ArrayList<>());
                                                    }
                                                    coursePerformance.get(courseId).add(grade.getPercentage());
                                                }
                                            }
                                        }
                                        updateBarChart(coursePerformance, courseNamesMap);
                                    }
                                });
                    }
                });
    }

    private void updatePieChart(int present, int absent, int late) {
        if (binding == null) return;

        List<PieEntry> entries = new ArrayList<>();
        List<Integer> colors = new ArrayList<>();

        if (present > 0) {
            entries.add(new PieEntry(present, "Present"));
            colors.add(ContextCompat.getColor(requireContext(), R.color.success));
        }
        if (absent > 0) {
            entries.add(new PieEntry(absent, "Absent"));
            colors.add(ContextCompat.getColor(requireContext(), R.color.error));
        }
        if (late > 0) {
            entries.add(new PieEntry(late, "Late"));
            colors.add(ContextCompat.getColor(requireContext(), R.color.warning));
        }

        if (entries.isEmpty()) {
            binding.pieChart.clear();
            binding.pieChart.setNoDataText("No attendance data available");
            return;
        }

        PieDataSet dataSet = new PieDataSet(entries, "");
        dataSet.setColors(colors);
        dataSet.setSliceSpace(3f);
        dataSet.setSelectionShift(5f);

        PieData data = new PieData(dataSet);
        data.setValueFormatter(new PercentFormatter(binding.pieChart));
        data.setValueTextSize(11f);
        data.setValueTextColor(Color.WHITE);

        binding.pieChart.setData(data);
        binding.pieChart.invalidate();
    }

    private void updateBarChart(Map<String, List<Double>> coursePerformance, Map<String, String> courseNamesMap) {
        if (binding == null) return;

        List<BarEntry> entries = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        int index = 0;

        for (Map.Entry<String, List<Double>> entry : coursePerformance.entrySet()) {
            String courseId = entry.getKey();
            List<Double> percentages = entry.getValue();
            
            double sum = 0;
            for (Double p : percentages) sum += p;
            float average = (float) (sum / percentages.size());

            entries.add(new BarEntry(index, average));
            String courseName = courseNamesMap.get(courseId);
            labels.add(courseName != null ? courseName : "Unknown");
            index++;
        }

        if (entries.isEmpty()) {
            binding.barChart.clear();
            binding.barChart.setNoDataText("No performance data available");
            return;
        }

        BarDataSet dataSet = new BarDataSet(entries, "Average Performance %");
        dataSet.setColor(ContextCompat.getColor(requireContext(), R.color.primary));
        dataSet.setDrawValues(true);
        dataSet.setValueTextSize(10f);
        dataSet.setHighLightColor(Color.rgb(255, 204, 11));

        BarData data = new BarData(dataSet);
        data.setBarWidth(0.6f);

        binding.barChart.setData(data);
        binding.barChart.getXAxis().setValueFormatter(new IndexAxisValueFormatter(labels));
        binding.barChart.invalidate();
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}