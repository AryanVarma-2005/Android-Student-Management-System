package com.example.studentmanagementsystem.adapters;

import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.databinding.ItemGradeBinding;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.models.Student;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GradesAdapter extends RecyclerView.Adapter<GradesAdapter.GradeViewHolder> {

    private List<Student> students = new ArrayList<>();
    private List<Grade> grades = new ArrayList<>();
    private Map<String, String> studentNames = new HashMap<>();
    private final Map<String, Double> marksMap = new HashMap<>();
    private boolean isDisplayMode = false;

    public void setStudents(List<Student> students) {
        this.students = students;
        this.grades = null;
        this.isDisplayMode = false;
        this.marksMap.clear();
        notifyDataSetChanged();
    }

    public void setStudentsWithMarks(List<Student> students, Map<String, Double> existingMarks) {
        this.students = students;
        this.grades = null;
        this.isDisplayMode = false;
        this.marksMap.clear();
        this.marksMap.putAll(existingMarks);
        notifyDataSetChanged();
    }

    public void setData(List<Grade> grades, Map<String, String> studentNames) {
        this.grades = grades;
        this.studentNames = studentNames;
        this.students = null;
        this.isDisplayMode = true;
        notifyDataSetChanged();
    }

    public Map<String, Double> getMarksMap() {
        return marksMap;
    }

    @NonNull
    @Override
    public GradeViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemGradeBinding binding = ItemGradeBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new GradeViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull GradeViewHolder holder, int position) {
        if (isDisplayMode) {
            if (grades != null && position < grades.size()) {
                holder.bindGrade(grades.get(position));
            }
        } else {
            if (students != null && position < students.size()) {
                holder.bindStudent(students.get(position));
            }
        }
    }

    @Override
    public int getItemCount() {
        if (isDisplayMode) {
            return grades != null ? grades.size() : 0;
        } else {
            return students != null ? students.size() : 0;
        }
    }

    class GradeViewHolder extends RecyclerView.ViewHolder {
        private final ItemGradeBinding binding;
        private TextWatcher currentTextWatcher;

        public GradeViewHolder(ItemGradeBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bindStudent(Student student) {
            binding.tvStudentName.setText(student.getName());
            
            // Remove previous listener to avoid multiple listeners
            if (currentTextWatcher != null) {
                binding.etMarks.removeTextChangedListener(currentTextWatcher);
            }
            
            String marksText = marksMap.containsKey(student.getStudentId()) ? 
                String.valueOf(marksMap.get(student.getStudentId())) : "";
            
            // Avoid triggering text watcher when setting initial text
            binding.etMarks.setText(marksText);
            binding.etMarks.setEnabled(true);

            currentTextWatcher = new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    try {
                        if (s.length() > 0) {
                            marksMap.put(student.getStudentId(), Double.parseDouble(s.toString()));
                        } else {
                            marksMap.remove(student.getStudentId());
                        }
                    } catch (NumberFormatException e) {
                        marksMap.remove(student.getStudentId());
                    }
                }

                @Override
                public void afterTextChanged(Editable s) {}
            };
            binding.etMarks.addTextChangedListener(currentTextWatcher);
        }

        public void bindGrade(Grade grade) {
            // Remove listener in display mode
            if (currentTextWatcher != null) {
                binding.etMarks.removeTextChangedListener(currentTextWatcher);
                currentTextWatcher = null;
            }

            String studentName = studentNames.get(grade.getStudentId());
            if (studentName != null) {
                binding.tvStudentName.setText(studentName + " - " + grade.getExamType());
            } else {
                binding.tvStudentName.setText(grade.getExamType());
            }

            binding.etMarks.setText(String.valueOf(grade.getMarksObtained()));
            binding.etMarks.setEnabled(false);
        }
    }
}