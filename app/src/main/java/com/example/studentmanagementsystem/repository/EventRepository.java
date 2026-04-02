package com.example.studentmanagementsystem.repository;

import com.example.studentmanagementsystem.models.Event;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

public class EventRepository {
    private final DatabaseReference mDatabase;
    private final String teacherId;

    public EventRepository() {
        mDatabase = FirebaseDatabase.getInstance().getReference();
        // Use hardcoded ID instead of Firebase Auth
        teacherId = Constants.DEFAULT_TEACHER_ID;
    }

    public void addEvent(Event event, OnCompleteListener<Void> listener) {
        event.setTeacherId(teacherId);
        String eventId = mDatabase.child(Constants.COLLECTION_EVENTS).push().getKey();
        event.setEventId(eventId);
        
        if (eventId != null) {
            mDatabase.child(Constants.COLLECTION_EVENTS).child(eventId)
                    .setValue(event)
                    .addOnCompleteListener(listener);
        }
    }

    public void getAllEvents(OnCompleteListener<DataSnapshot> listener) {
        mDatabase.child(Constants.COLLECTION_EVENTS)
                .orderByChild("teacherId")
                .equalTo(teacherId)
                .get()
                .addOnCompleteListener(listener);
    }

    public void deleteEvent(String eventId, OnCompleteListener<Void> listener) {
        mDatabase.child(Constants.COLLECTION_EVENTS)
                .child(eventId)
                .removeValue()
                .addOnCompleteListener(listener);
    }
}