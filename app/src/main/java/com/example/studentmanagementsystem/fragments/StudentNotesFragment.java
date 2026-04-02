package com.example.studentmanagementsystem.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.example.studentmanagementsystem.adapters.NotesAdapter;
import com.example.studentmanagementsystem.databinding.FragmentStudentNotesBinding;
import com.example.studentmanagementsystem.models.Note;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class StudentNotesFragment extends Fragment {

    private FragmentStudentNotesBinding binding;
    private NotesAdapter adapter;
    private DatabaseReference mDatabase;
    private String studentId;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = FragmentStudentNotesBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        mDatabase = FirebaseDatabase.getInstance().getReference();

        // In real app, get from parent fragment or arguments
        // studentId = getArguments().getString("studentId");

        setupRecyclerView();
        loadNotes();

        binding.fabAddNote.setOnClickListener(v -> showAddNoteDialog());
    }

    private void setupRecyclerView() {
        adapter = new NotesAdapter();
        binding.rvNotes.setLayoutManager(new LinearLayoutManager(getContext()));
        binding.rvNotes.setAdapter(adapter);
    }

    private void loadNotes() {
        if (studentId == null) return;

        mDatabase.child(Constants.COLLECTION_NOTES)
                .orderByChild("studentId")
                .equalTo(studentId)
                .addValueEventListener(new ValueEventListener() {
                    @Override
                    public void onDataChange(@NonNull DataSnapshot snapshot) {
                        List<Note> notes = new ArrayList<>();
                        for (DataSnapshot data : snapshot.getChildren()) {
                            Note note = data.getValue(Note.class);
                            if (note != null) {
                                notes.add(note);
                            }
                        }
                        
                        // Sort by date (Realtime DB order is limited)
                        notes.sort((n1, n2) -> n2.getCreatedAt().compareTo(n1.getCreatedAt()));

                        if (notes.isEmpty()) {
                            binding.emptyState.setVisibility(View.VISIBLE);
                            binding.rvNotes.setVisibility(View.GONE);
                        } else {
                            binding.emptyState.setVisibility(View.GONE);
                            binding.rvNotes.setVisibility(View.VISIBLE);
                            adapter.setNotes(notes);
                        }
                    }

                    @Override
                    public void onCancelled(@NonNull DatabaseError error) {
                    }
                });
    }

    private void showAddNoteDialog() {
        EditText editText = new EditText(requireContext());
        editText.setHint("Enter note content...");
        
        new AlertDialog.Builder(requireContext())
                .setTitle("Add Note")
                .setView(editText)
                .setPositiveButton("Save", (dialog, which) -> {
                    String content = editText.getText().toString().trim();
                    if (!content.isEmpty()) {
                        saveNote(content);
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    private void saveNote(String content) {
        Note note = new Note();
        note.setStudentId(studentId);
        note.setContent(content);
        note.setCreatedAt(new Date());
        note.setTeacherId(FirebaseAuth.getInstance().getUid());
        note.setPinned(false);

        String noteId = mDatabase.child(Constants.COLLECTION_NOTES).push().getKey();
        if (noteId != null) {
            note.setNoteId(noteId);
            mDatabase.child(Constants.COLLECTION_NOTES).child(noteId)
                    .setValue(note)
                    .addOnSuccessListener(aVoid -> {
                        Toast.makeText(getContext(), "Note added", Toast.LENGTH_SHORT).show();
                    });
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}