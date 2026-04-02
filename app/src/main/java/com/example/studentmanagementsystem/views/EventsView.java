package com.example.studentmanagementsystem.views;

import com.example.studentmanagementsystem.models.Event;
import java.util.List;

public interface EventsView {
    void showLoading();
    void hideLoading();
    void onEventsLoaded(List<Event> events);
    void onEventsError(String message);
    void showEmptyState();
    void hideEmptyState();
}