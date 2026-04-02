package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.databinding.ItemScheduleBinding;
import com.example.studentmanagementsystem.models.Course;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ScheduleViewHolder> {

    private List<Course> courses = new ArrayList<>();
    private String dayOfWeek;

    public void setSchedule(List<Course> courses, String dayOfWeek) {
        this.courses = courses;
        this.dayOfWeek = dayOfWeek;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public ScheduleViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemScheduleBinding binding = ItemScheduleBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new ScheduleViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull ScheduleViewHolder holder, int position) {
        holder.bind(courses.get(position));
    }

    @Override
    public int getItemCount() {
        return courses.size();
    }

    class ScheduleViewHolder extends RecyclerView.ViewHolder {
        private final ItemScheduleBinding binding;

        public ScheduleViewHolder(ItemScheduleBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Course course) {
            binding.tvCourseName.setText(course.getName());
            binding.tvRoom.setText("Room: " + course.getRoomNumber());
            
            if (course.getSchedule() != null && course.getSchedule().containsKey(dayOfWeek)) {
                binding.tvTime.setText(course.getSchedule().get(dayOfWeek));
            } else {
                binding.tvTime.setText("TBD");
            }
        }
    }
}