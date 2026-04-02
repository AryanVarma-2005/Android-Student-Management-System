package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.databinding.ItemCourseBinding;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.models.Grade;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.List;

public class CoursesAdapter extends RecyclerView.Adapter<CoursesAdapter.CourseViewHolder> {

    private List<Course> courses = new ArrayList<>();
    private OnCourseClickListener listener;
    private OnCourseDeleteListener deleteListener;

    public interface OnCourseClickListener {
        void onCourseClick(Course course);
    }

    public interface OnCourseDeleteListener {
        void onCourseDelete(Course course);
    }

    public void setOnCourseClickListener(OnCourseClickListener listener) {
        this.listener = listener;
    }

    public void setOnCourseDeleteListener(OnCourseDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setCourses(List<Course> courses) {
        this.courses = courses;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CourseViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemCourseBinding binding = ItemCourseBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new CourseViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull CourseViewHolder holder, int position) {
        holder.bind(courses.get(position));
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    class CourseViewHolder extends RecyclerView.ViewHolder {
        private final ItemCourseBinding binding;

        public CourseViewHolder(ItemCourseBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Course course) {
            binding.tvCourseName.setText(course.getName());
            binding.tvCourseCode.setText(course.getCode());

            // Fetch average performance for this course
            FirebaseDatabase.getInstance().getReference(Constants.COLLECTION_GRADES)
                    .orderByChild("courseId")
                    .equalTo(course.getCourseId())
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
                            int avg = count > 0 ? (int) (totalPercentage / count) : 0;
                            binding.courseProgress.setProgress(avg);
                        }

                        @Override
                        public void onCancelled(@NonNull DatabaseError error) {}
                    });

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onCourseClick(course);
                }
            });

            binding.btnDeleteCourse.setOnClickListener(v -> {
                new AlertDialog.Builder(itemView.getContext())
                        .setTitle("Delete Course")
                        .setMessage("Are you sure you want to delete " + course.getName() + "?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            if (deleteListener != null) {
                                deleteListener.onCourseDelete(course);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }
    }
}