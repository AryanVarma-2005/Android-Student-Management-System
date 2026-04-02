package com.example.studentmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.viewpager2.adapter.FragmentStateAdapter;

import com.example.studentmanagementsystem.databinding.FragmentStudentDetailBinding;
import com.example.studentmanagementsystem.models.Student;
import com.example.studentmanagementsystem.presenters.StudentPresenter;
import com.example.studentmanagementsystem.views.StudentsView;
import com.google.android.material.tabs.TabLayoutMediator;

import java.util.List;

public class StudentDetailFragment extends Fragment implements StudentsView {

    private FragmentStudentDetailBinding binding;
    private Student student;
    private StudentPresenter presenter;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentDetailBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        presenter = new StudentPresenter(this);

        if (getArguments() != null) {
            student = (Student) getArguments().getSerializable("student");
            if (student != null) {
                displayStudentInfo();
            }
        }

        binding.btnDelete.setOnClickListener(v -> {
            if (student != null) {
                showDeleteConfirmation();
            }
        });

        setupViewPager();
    }

    private void displayStudentInfo() {
        binding.tvName.setText(student.getName());
        binding.tvRoll.setText(String.format("Roll No: %s", student.getRollNumber()));
    }

    private void showDeleteConfirmation() {
        new AlertDialog.Builder(requireContext())
                .setTitle("Delete Student")
                .setMessage("Are you sure you want to delete " + student.getName() + "? All their records will be removed.")
                .setPositiveButton("Delete", (dialog, which) -> {
                    presenter.deleteStudent(student.getStudentId());
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void setupViewPager() {
        binding.viewPager.setAdapter(new FragmentStateAdapter(this) {
            @NonNull
            @Override
            public Fragment createFragment(int position) {
                switch (position) {
                    case 0: return new StudentOverviewFragment();
                    case 1: return new StudentGradesFragment();
                    case 2: return new StudentNotesFragment();
                    default: return new StudentOverviewFragment();
                }
            }

            @Override
            public int getItemCount() {
                return 3;
            }
        });

        new TabLayoutMediator(binding.tabLayout, binding.viewPager, (tab, position) -> {
            switch (position) {
                case 0: tab.setText("Overview"); break;
                case 1: tab.setText("Grades"); break;
                case 2: tab.setText("Notes"); break;
            }
        }).attach();
    }

    @Override
    public void showLoading() { }

    @Override
    public void hideLoading() { }

    @Override
    public void onStudentsLoaded(List<Student> students) { }

    @Override
    public void onStudentsError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void onStudentDeleted() {
        Toast.makeText(getContext(), "Student deleted", Toast.LENGTH_SHORT).show();
        if (getActivity() != null) {
            getActivity().onBackPressed();
        }
    }

    @Override
    public void showEmptyState() { }

    @Override
    public void hideEmptyState() { }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}