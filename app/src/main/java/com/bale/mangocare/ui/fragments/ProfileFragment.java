package com.bale.mangocare.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;

import com.bale.mangocare.data.local.DatabaseHelper;
import com.bale.mangocare.data.model.PetModel;
import com.bale.mangocare.data.model.WalkModel;
import com.bale.mangocare.ui.main.EditProfileActivity;
import com.bale.mangocare.ui.pets.EmergencyActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.bottomnavigation.BottomNavigationView;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.UserModel;
import com.bale.mangocare.ui.auth.LoginActivity;
import com.bale.mangocare.ui.main.MainActivity;
import com.google.firebase.firestore.Source;

import java.util.List;

public class ProfileFragment extends Fragment {

    private TextView tvName, tvEmail;
    private MaterialButton btnLogout;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_profile, container, false);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        tvName = view.findViewById(R.id.tvUserName);
        tvEmail = view.findViewById(R.id.tvUserEmail);
        btnLogout = view.findViewById(R.id.btnLogout);

        cargarDatosUsuario();

        // 1. Ir a la pestaña de Mis mascotas
        view.findViewById(R.id.layoutMyPets).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNavigation);
                bottomNav.setSelectedItemId(R.id.nav_pets);
            }
        });

        // 2. Abrir Editar perfil
        view.findViewById(R.id.layoutEditProfile).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        // 3. Acceso rápido a Modo Emergencia 24/7 (abre EmergencyActivity con la mascota principal)
        view.findViewById(R.id.layoutNotifications).setOnClickListener(v -> abrirModoEmergencia());

        // 4. Consulta asíncrona en segundo plano (Thread) a SQLite local
        view.findViewById(R.id.layoutPrivacy).setOnClickListener(v -> verificarRespaldoLocal());

        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(getContext(), "Sesión cerrada", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    private void abrirModoEmergencia() {
        if (auth.getCurrentUser() == null || getContext() == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId).collection("mascotas").limit(1).get()
                .addOnSuccessListener(snapshots -> {
                    Intent intent = new Intent(getActivity(), EmergencyActivity.class);
                    if (!snapshots.isEmpty()) {
                        PetModel pet = snapshots.getDocuments().get(0).toObject(PetModel.class);
                        if (pet != null && pet.getId() == null) {
                            pet.setId(snapshots.getDocuments().get(0).getId());
                        }
                        intent.putExtra("pet_data", pet);
                    }
                    startActivity(intent);
                })
                .addOnFailureListener(e -> {
                    // Incluso sin internet permite abrir la pantalla de emergencia
                    startActivity(new Intent(getActivity(), EmergencyActivity.class));
                });
    }

    private void verificarRespaldoLocal() {
        if (getContext() == null) return;

        // Hilo en segundo plano para consultar SQLite sin bloquear la interfaz
        new Thread(() -> {
            DatabaseHelper dbHelper = new DatabaseHelper(requireContext());
            List<WalkModel> paseosLocales = dbHelper.obtenerTodosLosPaseos();
            int total = paseosLocales != null ? paseosLocales.size() : 0;

            if (getActivity() != null) {
                getActivity().runOnUiThread(() -> {
                    new AlertDialog.Builder(requireContext())
                            .setTitle("Base de datos local (SQLite)")
                            .setMessage("Registros almacenados en el dispositivo: " + total + " paseo(s).\n\nEstos datos permanecen disponibles incluso sin conexión a Internet.")
                            .setPositiveButton("Entendido", null)
                            .show();
                });
            }
        }).start();
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarDatosUsuario();
    }

    private void cargarDatosUsuario() {
        if (auth.getCurrentUser() == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId).get(Source.SERVER)
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists() && getView() != null) {
                        UserModel user = documentSnapshot.toObject(UserModel.class);
                        if (user != null) {
                            tvName.setText(user.getNombre());
                            tvEmail.setText(user.getEmail());

                            ShapeableImageView imgAvatar = getView().findViewById(R.id.imgUserAvatar);
                            if (user.getFotoPerfilUrl() != null && !user.getFotoPerfilUrl().isEmpty()) {
                                Glide.with(this).load(user.getFotoPerfilUrl()).centerCrop().into(imgAvatar);
                            } else {
                                int pad = (int) (24 * getResources().getDisplayMetrics().density);
                                imgAvatar.setPadding(pad, pad, pad, pad);
                                imgAvatar.setImageTintList(android.content.res.ColorStateList.valueOf(
                                        androidx.core.content.ContextCompat.getColor(requireContext(), R.color.vibrant_pink)));
                            }
                        }
                    }
                });
    }
}