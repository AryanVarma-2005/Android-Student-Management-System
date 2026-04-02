package com.example.studentmanagementsystem.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;

import com.example.studentmanagementsystem.databinding.ItemEventBinding;
import com.example.studentmanagementsystem.models.Event;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class EventsAdapter extends RecyclerView.Adapter<EventsAdapter.EventViewHolder> {

    private List<Event> events = new ArrayList<>();
    private final SimpleDateFormat dateFormat = new SimpleDateFormat("dd MMM, hh:mm a", Locale.getDefault());
    private OnEventDeleteListener deleteListener;

    public interface OnEventDeleteListener {
        void onEventDelete(Event event);
    }

    public void setOnEventDeleteListener(OnEventDeleteListener deleteListener) {
        this.deleteListener = deleteListener;
    }

    public void setEvents(List<Event> events) {
        this.events = events;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public EventViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEventBinding binding = ItemEventBinding.inflate(LayoutInflater.from(parent.getContext()), parent, false);
        return new EventViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull EventViewHolder holder, int position) {
        holder.bind(events.get(position));
    }

    @Override
    public int getItemCount() {
        return events.size();
    }

    class EventViewHolder extends RecyclerView.ViewHolder {
        private final ItemEventBinding binding;

        public EventViewHolder(ItemEventBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        public void bind(Event event) {
            binding.tvEventTitle.setText(event.getTitle());
            binding.chipEventType.setText(event.getType());
            
            if (event.getDate() != null) {
                binding.tvEventDateTime.setText(dateFormat.format(event.getDate()));
            }
            binding.tvVenue.setText(event.getVenue());

            binding.btnDeleteEvent.setOnClickListener(v -> {
                new AlertDialog.Builder(itemView.getContext())
                        .setTitle("Delete Event")
                        .setMessage("Are you sure you want to delete " + event.getTitle() + "?")
                        .setPositiveButton("Delete", (dialog, which) -> {
                            if (deleteListener != null) {
                                deleteListener.onEventDelete(event);
                            }
                        })
                        .setNegativeButton("Cancel", null)
                        .show();
            });
        }
    }
}