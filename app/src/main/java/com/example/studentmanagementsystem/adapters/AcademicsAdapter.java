package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.databinding.ItemStudentAcademicBinding;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AcademicsAdapter extends RecyclerView.Adapter<AcademicsAdapter.AcademicViewHolder> {

    private List<Student> students = new ArrayList<>();
    private Map<String, Grade> studentGrades = new HashMap<>();

    public void setData(List<Student> students, Map<String, Grade> grades) {
        this.students = students;
        this.studentGrades = grades;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public AcademicViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemStudentAcademicBinding binding = ItemStudentAcademicBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new AcademicViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull AcademicViewHolder holder, int position) {
        Student student = students.get(position);
        Grade grade = studentGrades.get(student.getStudentId());
        holder.bind(student, grade);
    }

    @Override
    public int getItemCount() {
        return students.size();
    }

    class AcademicViewHolder extends RecyclerView.ViewHolder {
        private final ItemStudentAcademicBinding binding;

        public AcademicViewHolder(ItemStudentAcademicBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Student student, Grade grade) {
            binding.tvStudentName.setText(student.getName());
            binding.tvRollNumber.setText("Roll No: " + student.getRollNumber());

            if (grade != null) {
                binding.tvMarks.setText(String.format("%.1f / %.1f", grade.getMarksObtained(), grade.getTotalMarks()));
                binding.tvGrade.setText(grade.getGradeLetter());
                binding.progressBar.setProgress((int) grade.getPercentage());
                
                // Color coding based on performance
                if (grade.getPercentage() >= 80) binding.tvGrade.setTextColor(0xFF4CAF50); // Green
                else if (grade.getPercentage() >= 50) binding.tvGrade.setTextColor(0xFF2196F3); // Blue
                else binding.tvGrade.setTextColor(0xFFF44336); // Red
            } else {
                binding.tvMarks.setText("N/A");
                binding.tvGrade.setText("-");
                binding.progressBar.setProgress(0);
                binding.tvGrade.setTextColor(0xFF757575);
            }
        }
    }
}