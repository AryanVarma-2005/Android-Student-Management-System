package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.databinding.ItemStudentBinding;
import com.example.studentmanagementsystem.models.Attendance;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.utils.AttendanceCalculator;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class StudentsAdapter extends RecyclerView.Adapter<StudentsAdapter.StudentViewHolder> {

    private List<Student> students = new ArrayList<>();
    private OnStudentClickListener listener;
    private OnStudentDeleteListener deleteListener;

    public interface OnStudentClickListener {
        void onStudentClick(Student student);
    }

    public interface OnStudentDeleteListener {
        void onStudentDelete(Student student);
    }

    public void setOnStudentClickListener(OnStudentClickListener listener) {
        this.listener = listener;
    }

    public void setOnStudentDeleteListener(OnStudentDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setStudents(List<Student> students) {
        this.students = students;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public StudentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudentBinding binding = ItemStudentBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new StudentViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull StudentViewHolder holder, int position) {
        Student student = students.get(position);
        holder.bind(student);
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    class StudentViewHolder extends RecyclerView.ViewHolder {
        private final ItemStudentBinding binding;

        public StudentViewHolder(ItemStudentBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Student student) {
            binding.tvStudentName.setText(student.getName());
            binding.tvRollNumber.setText(String.format("Roll No: %s", student.getRollNumber()));
            binding.chipStatus.setText(student.getStatus());
            
            // Calculate and display attendance percentage
            FirebaseDatabase.getInstance().getReference(Constants.COLLECTION_ATTENDANCE)
                    .orderByChild("studentId")
                    .equalTo(student.getStudentId())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            List<Attendance> attendanceList = new ArrayList<>();
                            for (DataSnapshot data : snapshot.getChildren()) {
                                Attendance a = data.getValue(Attendance.class);
                                if (a != null) attendanceList.add(a);
                            }
                            double percentage = AttendanceCalculator.calculatePercentage(attendanceList);
                            binding.tvAttendancePercent.setText(String.format(Locale.getDefault(), "%.0f%%", percentage));
                            binding.cpvAttendance.setProgress((int) percentage);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });

            // Calculate and display overall marks percentage
            FirebaseDatabase.getInstance().getReference(Constants.COLLECTION_GRADES)
                    .orderByChild("studentId")
                    .equalTo(student.getStudentId())
                    .addListenerForSingleValueEvent(new ValueEventListener() {
                        @Override
                        public void onDataChange(@NonNull DataSnapshot snapshot) {
                            double totalPercentage = 0;
                            int count = 0;
                            for (DataSnapshot data : snapshot.getChildren()) {
                                Grade grade = data.getValue(Grade.class);
                                if (grade != null) {
                                    totalPercentage += grade.getPercentage();
                                    count++;
                                }
                            }
                            double overallPercent = count > 0 ? totalPercentage / count : 0;
                            binding.tvOverallPercent.setText(String.format(Locale.getDefault(), "%.0f%%", overallPercent));
                            binding.cpvOverall.setProgress((int) overallPercent);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onStudentClick(student);
                }
            });

            binding.btnDelete.setOnClickListener(v -> {
                showDeleteConfirmation(student);
            });

            itemView.setOnLongClickListener(v -> {
                showDeleteConfirmation(student);
                return true;
            });
        }

        private void showDeleteConfirmation(Student student) {
            new AlertDialog.Builder(itemView.getContext())
                    .setTitle("Delete Student")
                    .setMessage("Are you sure you want to delete " + student.getName() + "? All their records will be removed.")
                    .setPositiveButton("Delete", (dialog, which) -> {
                        if (deleteListener != null) {
                            deleteListener.onStudentDelete(student);
                        }
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        }
    }
}