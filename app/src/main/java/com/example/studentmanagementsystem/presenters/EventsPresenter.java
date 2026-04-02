package com.example.studentmanagementsystem.presenters;

import com.example.studentmanagementsystem.models.Event;
import com.example.studentmanagementsystem.repository.EventRepository;
import com.example.studentmanagementsystem.views.EventsView;
import com.google.firebase.database.DataSnapshot;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class EventsPresenter {
    private final EventsView mView;
    private final EventRepository mRepository;

    public EventsPresenter(EventsView view) {
        this.mView = view;
        this.mRepository = new EventRepository();
    }

    public void loadEvents() {
        mView.showLoading();
        mRepository.getAllEvents(task -> {
            mView.hideLoading();
            if (task.isSuccessful() && task.getResult() != null) {
                List<Event> events = new ArrayList<>();
                for (DataSnapshot snapshot : task.getResult().getChildren()) {
                    Event event = snapshot.getValue(Event.class);
                    if (event != null) {
                        events.add(event);
                    }
                }
                if (events.isEmpty()) {
                    mView.showEmptyState();
                } else {
                    mView.hideEmptyState();
                    mView.onEventsLoaded(events);
                }
            } else {
                mView.onEventsError("Failed to load events");
            }
        });
    }

    public void addEvent(Event event) {
        mView.showLoading();
        mRepository.addEvent(event, task -> {
            mView.hideLoading();
            if (task.isSuccessful()) {
                loadEvents();
            } else {
                mView.onEventsError("Failed to add event");
            }
        });
    }
}