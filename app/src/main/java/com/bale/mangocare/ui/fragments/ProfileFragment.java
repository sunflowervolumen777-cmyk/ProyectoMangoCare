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
import androidx.fragment.app.Fragment;

import com.bale.mangocare.ui.main.EditProfileActivity;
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

        // 1. Evento para ir a la pestaña de Mis Mascotas
        view.findViewById(R.id.layoutMyPets).setOnClickListener(v -> {
            if (getActivity() instanceof MainActivity) {
                BottomNavigationView bottomNav = getActivity().findViewById(R.id.bottomNavigation);
                bottomNav.setSelectedItemId(R.id.nav_pets);
            }
        });

        // 2. Evento para abrir Editar Perfil
        view.findViewById(R.id.layoutEditProfile).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), EditProfileActivity.class);
            startActivity(intent);
        });

        // 3. Eventos de relleno para Notificaciones y Privacidad
        view.findViewById(R.id.layoutNotifications).setOnClickListener(v ->
                Toast.makeText(getContext(), "Ajustes de notificaciones", Toast.LENGTH_SHORT).show()
        );

        view.findViewById(R.id.layoutPrivacy).setOnClickListener(v ->
                Toast.makeText(getContext(), "Políticas de privacidad", Toast.LENGTH_SHORT).show()
        );

        // 4. Cerrar Sesión
        btnLogout.setOnClickListener(v -> {
            auth.signOut();
            Toast.makeText(getContext(), "Sesión cerrada", Toast.LENGTH_SHORT).show();
            Intent intent = new Intent(getActivity(), LoginActivity.class);
            // Estos flags son vitales: limpian todo el historial de pantallas
            intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        });

        return view;
    }

    // Recargamos los datos cada vez que volvemos de "Editar Perfil"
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
                    if (documentSnapshot.exists()) {
                        UserModel user = documentSnapshot.toObject(UserModel.class);
                        if (user != null) {
                            tvName.setText(user.getNombre());
                            tvEmail.setText(user.getEmail());

                            // Cargar la foto de perfil
                            ShapeableImageView imgAvatar = getView().findViewById(R.id.imgUserAvatar);
                            if (user.getFotoPerfilUrl() != null && !user.getFotoPerfilUrl().isEmpty()) {
                                Glide.with(this).load(user.getFotoPerfilUrl()).into(imgAvatar);
                                imgAvatar.setPadding(0, 0, 0, 0); // Quitamos el padding si hay foto real
                                imgAvatar.clearColorFilter();
                            }
                        }
                    }
                });
    }
}