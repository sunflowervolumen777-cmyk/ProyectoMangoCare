package com.bale.mangocare.ui.fragments;

import android.content.Intent;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Toast;
import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bale.mangocare.ui.pets.AddPetActivity;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;
import com.bale.mangocare.ui.adapters.PetAdapter; // Asegúrate de importar tu adaptador
import com.bale.mangocare.ui.pets.AddPetActivity;
import com.google.firebase.firestore.Source;
import java.util.ArrayList;
import java.util.List;

public class PetsFragment extends Fragment {

    private RecyclerView recyclerView;
    private PetAdapter adapter;
    private List<PetModel> petList;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        View view = inflater.inflate(R.layout.fragment_pets, container, false);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        recyclerView = view.findViewById(R.id.recyclerViewPets);
        recyclerView.setLayoutManager(new LinearLayoutManager(getContext()));
        petList = new ArrayList<>();
        adapter = new PetAdapter(petList);
        recyclerView.setAdapter(adapter);

        // Botón flotante para agregar
        view.findViewById(R.id.fabAddPet).setOnClickListener(v -> {
            Intent intent = new Intent(getActivity(), AddPetActivity.class);
            startActivity(intent);
        });

        return view;
    }

    // Usamos onResume para que la lista se actualice cada vez que volvemos de agregar una mascota
    @Override
    public void onResume() {
        super.onResume();
        loadPets();
    }

    private void loadPets() {
        if (auth.getCurrentUser() == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId).collection("mascotas")
                .get(Source.SERVER)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        petList.clear(); // Limpiamos la lista antes de volver a cargar
                        for (QueryDocumentSnapshot document : task.getResult()) {
                            PetModel pet = document.toObject(PetModel.class);
                            petList.add(pet);
                        }
                        adapter.notifyDataSetChanged(); // Avisamos al adaptador que los datos cambiaron

                        if (petList.isEmpty()) {
                            Toast.makeText(getContext(), "Aún no tienes mascotas registradas", Toast.LENGTH_SHORT).show();
                        }
                    } else {
                        Toast.makeText(getContext(), "Error al cargar mascotas", Toast.LENGTH_SHORT).show();
                    }
                });
    }
}