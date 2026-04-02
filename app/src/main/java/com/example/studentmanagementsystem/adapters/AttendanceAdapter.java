package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.databinding.ItemAttendanceBinding;
import com.example.studentmanagementsystem.models.Attendance;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.Constants;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AttendanceAdapter extends RecyclerView.Adapter<AttendanceAdapter.AttendanceViewHolder> {

    private List<Student> students = new ArrayList<>();
    private final Map<String, String> attendanceMap = new HashMap<>();

    public void setStudents(List<Student> students) {
        this.students = students;
        attendanceMap.clear();
        for (Student s : students) {
            attendanceMap.put(s.getStudentId(), Constants.ATTENDANCE_PRESENT); // Default
        }
        notifyDataSetChanged();
    }

    public Map<String, String> getAttendanceResults() {
        return attendanceMap;
    }

    @NonNull
    @Override
    public AttendanceViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemAttendanceBinding binding = ItemAttendanceBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new AttendanceViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AttendanceViewHolder holder, int position) {
        holder.bind(students.get(position));
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    class AttendanceViewHolder extends RecyclerView.ViewHolder {
        private final ItemAttendanceBinding binding;

        public AttendanceViewHolder(ItemAttendanceBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Student student) {
            binding.tvStudentName.setText(student.getName());
            binding.tvRollNumber.setText("Roll No: " + student.getRollNumber());

            // Reset listeners to avoid triggering on manual setChecked
            binding.rgStatus.setOnCheckedChangeListener(null);

            String status = attendanceMap.get(student.getStudentId());
            if (Constants.ATTENDANCE_PRESENT.equals(status)) {
                binding.rbPresent.setChecked(true);
            } else if (Constants.ATTENDANCE_ABSENT.equals(status)) {
                binding.rbAbsent.setChecked(true);
            } else if (Constants.ATTENDANCE_LATE.equals(status)) {
                binding.rbLate.setChecked(true);
            }

            binding.rgStatus.setOnCheckedChangeListener((group, checkedId) -> {
                String newStatus = Constants.ATTENDANCE_PRESENT;
                if (checkedId == binding.rbAbsent.getId()) {
                    newStatus = Constants.ATTENDANCE_ABSENT;
                } else if (checkedId == binding.rbLate.getId()) {
                    newStatus = Constants.ATTENDANCE_LATE;
                }
                attendanceMap.put(student.getStudentId(), newStatus);
            });
        }
    }
}