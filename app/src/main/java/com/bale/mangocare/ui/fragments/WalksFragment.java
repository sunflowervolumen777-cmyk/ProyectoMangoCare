package com.bale.mangocare.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.text.InputType;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AlertDialog;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bale.mangocare.R;
import com.bale.mangocare.data.local.DatabaseHelper;
import com.bale.mangocare.data.model.PetModel;
import com.bale.mangocare.data.model.WalkModel;
import com.bale.mangocare.ui.adapters.WalkAdapter;
import com.bale.mangocare.ui.main.WalkActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.FirebaseFirestore;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class WalksFragment extends Fragment implements WalkAdapter.OnWalkClickListener {

    private RecyclerView recyclerView;
    private WalkAdapter adapter;
    private List<WalkModel> walkList;
    private DatabaseHelper dbHelper;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View v = inflater.inflate(R.layout.fragment_walks, container, false);

        dbHelper = new DatabaseHelper(requireContext());
        walkList = new ArrayList<>();
        adapter = new WalkAdapter(walkList, this);

        recyclerView = v.findViewById(R.id.recyclerViewWalks);
        recyclerView.setLayoutManager(new LinearLayoutManager(requireContext()));
        recyclerView.setAdapter(adapter);

        v.findViewById(R.id.btnStartWalk).setOnClickListener(x -> elegirMascota());
        return v;
    }

    @Override
    public void onResume() {
        super.onResume();
        cargarPaseosLocales();
    }

    private void cargarPaseosLocales() {
        walkList.clear();
        walkList.addAll(dbHelper.obtenerTodosLosPaseos());
        adapter.notifyDataSetChanged();
    }

    private void elegirMascota() {
        FirebaseUser u = FirebaseAuth.getInstance().getCurrentUser();
        if (u == null) {
            iniciarPaseoDirecto("", "Mi mascota");
            return;
        }
        FirebaseFirestore.getInstance().collection("usuarios").document(u.getUid())
                .collection("mascotas").get()
                .addOnSuccessListener(snap -> {
                    if (!isAdded()) return;
                    List<PetModel> pets = new ArrayList<>();
                    for (DocumentSnapshot d : snap.getDocuments()) {
                        PetModel p = d.toObject(PetModel.class);
                        if (p != null) { p.setId(d.getId()); pets.add(p); }
                    }
                    if (pets.isEmpty()) {
                        Toast.makeText(requireContext(), "Primero agrega una mascota", Toast.LENGTH_SHORT).show();
                        return;
                    }
                    String[] nombres = new String[pets.size()];
                    for (int i = 0; i < pets.size(); i++) nombres[i] = pets.get(i).getNombre();

                    new AlertDialog.Builder(requireContext())
                            .setTitle("¿Quién sale a pasear?")
                            .setItems(nombres, (dlg, i) -> iniciarPaseoDirecto(pets.get(i).getId(), pets.get(i).getNombre()))
                            .show();
                })
                .addOnFailureListener(e -> {
                    if (!isAdded()) return;
                    // Permite iniciar paseo sin conexión para demostrar SQLite offline
                    Toast.makeText(requireContext(), "Modo sin conexión: iniciando paseo local", Toast.LENGTH_SHORT).show();
                    iniciarPaseoDirecto("offline", "Mascota (Local)");
                });
    }

    private void iniciarPaseoDirecto(String petId, String petName) {
        startActivity(new Intent(requireContext(), WalkActivity.class)
                .putExtra("petId", petId)
                .putExtra("petName", petName));
    }

    // --- UPDATE (Editar distancia con validación) ---
    @Override
    public void onWalkClick(WalkModel walk) {
        AlertDialog.Builder builder = new AlertDialog.Builder(requireContext());
        builder.setTitle("Editar Distancia (km)");

        final EditText input = new EditText(requireContext());
        input.setInputType(InputType.TYPE_CLASS_NUMBER | InputType.TYPE_NUMBER_FLAG_DECIMAL);
        input.setText(String.format(Locale.US, "%.2f", walk.getDistanceMeters() / 1000.0));

        LinearLayout container = new LinearLayout(requireContext());
        container.setPadding(48, 16, 48, 0);
        input.setLayoutParams(new LinearLayout.LayoutParams(
                LinearLayout.LayoutParams.MATCH_PARENT,
                LinearLayout.LayoutParams.WRAP_CONTENT));
        container.addView(input);
        builder.setView(container);

        builder.setPositiveButton("Actualizar", (dialog, which) -> {
            String raw = input.getText().toString().trim().replace(",", ".");
            if (raw.isEmpty()) {
                Toast.makeText(requireContext(), "Ingresa una distancia válida", Toast.LENGTH_SHORT).show();
                return;
            }
            try {
                double nuevaDistanciaKm = Double.parseDouble(raw);
                if (nuevaDistanciaKm < 0) {
                    Toast.makeText(requireContext(), "La distancia no puede ser negativa", Toast.LENGTH_SHORT).show();
                    return;
                }
                dbHelper.actualizarPaseo(Integer.parseInt(walk.getId()), nuevaDistanciaKm * 1000.0);
                Toast.makeText(requireContext(), "Paseo actualizado", Toast.LENGTH_SHORT).show();
                cargarPaseosLocales();
            } catch (NumberFormatException e) {
                Toast.makeText(requireContext(), "Formato numérico inválido", Toast.LENGTH_SHORT).show();
            }
        });
        builder.setNegativeButton("Cancelar", (dialog, which) -> dialog.cancel());
        builder.show();
    }

    // --- DELETE (Eliminar paseo con confirmación) ---
    @Override
    public void onWalkLongClick(WalkModel walk) {
        new AlertDialog.Builder(requireContext())
                .setTitle("Eliminar Paseo")
                .setMessage("¿Estás seguro de que quieres borrar este paseo del historial local?")
                .setPositiveButton("Sí, borrar", (dialog, which) -> {
                    dbHelper.eliminarPaseo(Integer.parseInt(walk.getId()));
                    Toast.makeText(requireContext(), "Paseo eliminado", Toast.LENGTH_SHORT).show();
                    cargarPaseosLocales();
                })
                .setNegativeButton("Cancelar", null)
                .show();
    }
}