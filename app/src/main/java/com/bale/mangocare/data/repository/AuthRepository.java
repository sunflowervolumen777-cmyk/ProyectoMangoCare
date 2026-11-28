package com.bale.mangocare.data.repository;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bale.mangocare.data.model.UserModel;

public class AuthRepository {
    private final FirebaseAuth mAuth;
    private final FirebaseFirestore db;

    // Interfaz para comunicar el resultado de la operación
    public interface AuthCallback {
        void onSuccess();
        void onFailure(String error);
    }

    public AuthRepository() {
        mAuth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public void login(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess();
                    } else {
                        callback.onFailure(task.getException() != null ? task.getException().getMessage() : "Error al iniciar sesión");
                    }
                });
    }

    public void register(UserModel user, String password, AuthCallback callback) {
        mAuth.createUserWithEmailAndPassword(user.getEmail(), password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful() && mAuth.getCurrentUser() != null) {
                        String uid = mAuth.getCurrentUser().getUid();
                        user.setUid(uid);

                        // Guardar en Firestore
                        db.collection("usuarios").document(uid).set(user)
                                .addOnSuccessListener(aVoid -> callback.onSuccess())
                                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
                    } else {
                        callback.onFailure(task.getException() != null ? task.getException().getMessage() : "Error al registrar");
                    }
                });
    }

    public boolean isUserLoggedIn() {
        return mAuth.getCurrentUser() != null;
    }

    public void logout() {
        mAuth.signOut();
    }
}