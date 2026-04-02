package com.example.studentmanagementsystem.repository;

import androidx.annotation.NonNull;

import com.example.studentmanagementsystem.models.Teacher;
import com.example.studentmanagementsystem.utils.Constants;
import com.google.android.gms.tasks.OnCompleteListener;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

public class TeacherRepository {
    private final FirebaseAuth mAuth;
    private final DatabaseReference mDatabase;

    public TeacherRepository() {
        mAuth = FirebaseAuth.getInstance();
        mDatabase = FirebaseDatabase.getInstance().getReference();
    }

    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    public void login(String email, String password, OnCompleteListener<com.google.firebase.auth.AuthResult> listener) {
        mAuth.signInWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public void register(String email, String password, OnCompleteListener<com.google.firebase.auth.AuthResult> listener) {
        mAuth.createUserWithEmailAndPassword(email, password).addOnCompleteListener(listener);
    }

    public void logout() {
        mAuth.signOut();
    }

    public void saveTeacherProfile(Teacher teacher, OnCompleteListener<Void> listener) {
        mDatabase.child(Constants.COLLECTION_TEACHERS)
                .child(teacher.getTeacherId())
                .setValue(teacher)
                .addOnCompleteListener(listener);
    }

    public void getTeacherProfile(String teacherId, OnCompleteListener<DataSnapshot> listener) {
        // Realtime Database Task for a single get()
        mDatabase.child(Constants.COLLECTION_TEACHERS)
                .child(teacherId)
                .get()
                .addOnCompleteListener(listener);
    }
}