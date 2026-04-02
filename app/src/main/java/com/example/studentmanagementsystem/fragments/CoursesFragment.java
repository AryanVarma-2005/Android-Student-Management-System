package com.example.studentmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;

import com.example.studentmanagementsystem.adapters.CoursesAdapter;
import com.example.studentmanagementsystem.databinding.FragmentCoursesBinding;
import com.example.studentmanagementsystem.databinding.LayoutAddCourseBinding;
import com.example.studentmanagementsystem.models.Course;
import com.example.studentmanagementsystem.presenters.CoursePresenter;
import com.example.studentmanagementsystem.repository.CourseRepository;
import com.example.studentmanagementsystem.views.CoursesView;
import com.google.android.material.bottomsheet.BottomSheetDialog;

import java.util.List;

public class CoursesFragment extends Fragment implements CoursesView {

    private FragmentCoursesBinding binding;
    private CoursePresenter presenter;
    private CoursesAdapter adapter;
    private CourseRepository repository;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentCoursesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        presenter = new CoursePresenter(this);
        repository = new CourseRepository();
        setupRecyclerView();

        binding.fabAddCourse.setOnClickListener(v -> showAddCourseDialog());

        presenter.loadCourses();
    }

    private void setupRecyclerView() {
        adapter = new CoursesAdapter();
        binding.rvCourses.setLayoutManager(new GridLayoutManager(getContext(), 2));
        binding.rvCourses.setAdapter(adapter);

        adapter.setOnCourseClickListener(course -> {
            Toast.makeText(getContext(), "Clicked: " + course.getName(), Toast.LENGTH_SHORT).show();
        });

        adapter.setOnCourseDeleteListener(course -> {
            repository.deleteCourse(course.getCourseId(), task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(getContext(), "Course deleted", Toast.LENGTH_SHORT).show();
                    presenter.loadCourses();
                } else {
                    Toast.makeText(getContext(), "Failed to delete course", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void showAddCourseDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        LayoutAddCourseBinding dialogBinding = LayoutAddCourseBinding.inflate(getLayoutInflater());
        dialog.setContentView(dialogBinding.getRoot());

        dialogBinding.btnAdd.setOnClickListener(v -> {
            String name = dialogBinding.etName.getText().toString().trim();
            String code = dialogBinding.etCode.getText().toString().trim();

            if (name.isEmpty() || code.isEmpty()) {
                Toast.makeText(getContext(), "Name and ID are required", Toast.LENGTH_SHORT).show();
                return;
            }

            Course course = new Course();
            course.setName(name);
            course.setCode(code);
            course.setArchived(false);

            presenter.addCourse(course);
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void showLoading() { }

    @Override
    public void hideLoading() { }

    @Override
    public void onCoursesLoaded(List<Course> courses) {
        adapter.setCourses(courses);
    }

    @Override
    public void onCoursesError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showEmptyState() {
        if (binding != null) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.rvCourses.setVisibility(View.GONE);
        }
    }

    @Override
    public void hideEmptyState() {
        if (binding != null) {
            binding.emptyState.setVisibility(View.GONE);
            binding.rvCourses.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}