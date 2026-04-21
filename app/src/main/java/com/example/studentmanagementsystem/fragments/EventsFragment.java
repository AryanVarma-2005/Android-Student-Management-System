package com.example.studentmanagementsystem.fragments;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentmanagementsystem.adapters.EventsAdapter;
import com.example.studentmanagementsystem.databinding.FragmentEventsBinding;
import com.example.studentmanagementsystem.databinding.LayoutAddEventBinding;
import com.example.studentmanagementsystem.models.Event;
import com.example.studentmanagementsystem.presenters.EventsPresenter;
import com.example.studentmanagementsystem.repository.EventRepository;
import com.example.studentmanagementsystem.views.EventsView;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.android.material.tabs.TabLayout;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class EventsFragment extends Fragment implements EventsView {

    private FragmentEventsBinding binding;
    private EventsPresenter presenter;
    private EventsAdapter adapter;
    private EventRepository repository;
    private final Calendar eventCalendar = Calendar.getInstance();
    private List<Event> allEvents = new ArrayList<>();

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentEventsBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        presenter = new EventsPresenter(this);
        repository = new EventRepository();
        setupRecyclerView();
        setupTabs();

        binding.fabAddEvent.setOnClickListener(v -> showAddEventDialog());
        
        presenter.loadEvents();
    }

    private void setupRecyclerView() {
        adapter = new EventsAdapter();
        binding.rvEvents.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvEvents.setAdapter(adapter);

        adapter.setOnEventDeleteListener(event -> {
            repository.deleteEvent(event.getEventId(), task -> {
                if (task.isSuccessful()) {
                    Toast.makeText(getContext(), "Event deleted", Toast.LENGTH_SHORT).show();
                    presenter.loadEvents();
                } else {
                    Toast.makeText(getContext(), "Failed to delete event", Toast.LENGTH_SHORT).show();
                }
            });
        });
    }

    private void setupTabs() {
        binding.tabLayout.addOnTabSelectedListener(new TabLayout.OnTabSelectedListener() {
            @Override
            public void onTabSelected(TabLayout.Tab tab) {
                filterEvents(tab.getPosition());
            }

            @Override
            public void onTabUnselected(TabLayout.Tab tab) {}

            @Override
            public void onTabReselected(TabLayout.Tab tab) {}
        });
    }

    private void filterEvents(int position) {
        if (allEvents == null || allEvents.isEmpty()) {
            showEmptyState();
            return;
        }

        List<Event> filteredList = new ArrayList<>();
        long currentTime = System.currentTimeMillis();

        for (Event event : allEvents) {
            if (event.getDate() != null) {
                if (position == 0) { // Upcoming
                    if (event.getDate().getTime() >= currentTime - 86400000) { // Current day or future
                        filteredList.add(event);
                    }
                } else { // Past
                    if (event.getDate().getTime() < currentTime - 86400000) {
                        filteredList.add(event);
                    }
                }
            }
        }

        // Sort by date: Upcoming (Ascending), Past (Descending)
        Collections.sort(filteredList, (e1, e2) -> {
            if (e1.getDate() == null || e2.getDate() == null) return 0;
            if (position == 0) return e1.getDate().compareTo(e2.getDate());
            else return e2.getDate().compareTo(e1.getDate());
        });

        if (filteredList.isEmpty()) {
            showEmptyState();
        } else {
            hideEmptyState();
            adapter.setEvents(filteredList);
        }
    }

    private void showAddEventDialog() {
        BottomSheetDialog dialog = new BottomSheetDialog(requireContext());
        LayoutAddEventBinding dialogBinding = LayoutAddEventBinding.inflate(getLayoutInflater());
        dialog.setContentView(dialogBinding.getRoot());

        dialogBinding.etDate.setOnClickListener(v -> {
            new DatePickerDialog(requireContext(), (view, year, month, dayOfMonth) -> {
                eventCalendar.set(Calendar.YEAR, year);
                eventCalendar.set(Calendar.MONTH, month);
                eventCalendar.set(Calendar.DAY_OF_MONTH, dayOfMonth);
                SimpleDateFormat sdf = new SimpleDateFormat("dd MMM yyyy", Locale.getDefault());
                dialogBinding.etDate.setText(sdf.format(eventCalendar.getTime()));
            }, eventCalendar.get(Calendar.YEAR), eventCalendar.get(Calendar.MONTH), eventCalendar.get(Calendar.DAY_OF_MONTH)).show();
        });

        dialogBinding.etTime.setOnClickListener(v -> {
            new TimePickerDialog(requireContext(), (view, hourOfDay, minute) -> {
                eventCalendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
                eventCalendar.set(Calendar.MINUTE, minute);
                dialogBinding.etTime.setText(String.format(Locale.getDefault(), "%02d:%02d", hourOfDay, minute));
            }, eventCalendar.get(Calendar.HOUR_OF_DAY), eventCalendar.get(Calendar.MINUTE), true).show();
        });

        dialogBinding.btnAdd.setOnClickListener(v -> {
            String title = dialogBinding.etTitle.getText().toString().trim();
            
            if (title.isEmpty()) {
                Toast.makeText(getContext(), "Title is required", Toast.LENGTH_SHORT).show();
                return;
            }

            Event event = new Event();
            event.setTitle(title);
            event.setDate(eventCalendar.getTime());
            event.setTime(dialogBinding.etTime.getText().toString());
            
            presenter.addEvent(event);
            dialog.dismiss();
        });

        dialog.show();
    }

    @Override
    public void showLoading() { }

    @Override
    public void hideLoading() { }

    @Override
    public void onEventsLoaded(List<Event> events) {
        this.allEvents = events;
        filterEvents(binding.tabLayout.getSelectedTabPosition());
    }

    @Override
    public void onEventsError(String message) {
        Toast.makeText(getContext(), message, Toast.LENGTH_SHORT).show();
    }

    @Override
    public void showEmptyState() {
        if (binding != null) {
            binding.emptyState.setVisibility(View.VISIBLE);
            binding.rvEvents.setVisibility(View.GONE);
        }
    }

    @Override
    public void hideEmptyState() {
        if (binding != null) {
            binding.emptyState.setVisibility(View.GONE);
            binding.rvEvents.setVisibility(View.VISIBLE);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
