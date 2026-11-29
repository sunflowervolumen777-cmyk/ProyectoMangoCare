package com.bale.mangocare.ui.fragments;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.firestore.Source;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.UserModel;

public class MainFragment extends Fragment {

    private TextView tvGreeting, tvPendingCareCount, tvPendingMedsCount, tvWalksCount;
    private FirebaseAuth auth;
    private FirebaseFirestore db;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_main, container, false);

        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();

        // Vinculamos las vistas con los IDs del XML
        tvGreeting = view.findViewById(R.id.tvGreeting);
        tvPendingCareCount = view.findViewById(R.id.tvPendingCareCount);
        tvPendingMedsCount = view.findViewById(R.id.tvPendingMedsCount);
        tvWalksCount = view.findViewById(R.id.tvWalksCount);

        return view;
    }

    @Override
    public void onResume() {
        super.onResume();
        // Se ejecuta cada vez que el usuario vuelve a esta pantalla
        cargarNombreUsuario();
        cargarEstadisticas();
    }

    private void cargarNombreUsuario() {
        if (auth.getCurrentUser() == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId).get(Source.SERVER)
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        UserModel user = documentSnapshot.toObject(UserModel.class);
                        if (user != null && user.getNombre() != null) {
                            // Extraemos solo el primer nombre (ej. "Valentina Andrea" -> "Valentina")
                            String[] partesNombre = user.getNombre().split(" ");
                            String primerNombre = partesNombre[0];

                            tvGreeting.setText("Hola, " + primerNombre + " ♡");
                        }
                    }
                });
    }

    private void cargarEstadisticas() {
        if (auth.getCurrentUser() == null) return;
        String userId = auth.getCurrentUser().getUid();

        // 1. Cargar Recordatorios (Cuidados y Medicamentos)
        db.collection("usuarios").document(userId).collection("recordatorios").get(Source.SERVER)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int pendientesTotales = 0;
                    int medicamentosPendientes = 0;

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        Boolean isCompleted = doc.getBoolean("completed");
                        if (isCompleted == null || !isCompleted) {
                            pendientesTotales++;

                            String type = doc.getString("type");
                            if ("Medicamento".equals(type)) {
                                medicamentosPendientes++;
                            }
                        }
                    }

                    tvPendingCareCount.setText(pendientesTotales + " cuidados pendientes");
                    tvPendingMedsCount.setText(medicamentosPendientes + " pendiente(s)");
                });

        // 2. Cargar Paseos
        db.collection("usuarios").document(userId).collection("paseos").get(Source.SERVER)
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    int totalPaseos = queryDocumentSnapshots.size();
                    tvWalksCount.setText(totalPaseos + " registrados");
                });
    }
}