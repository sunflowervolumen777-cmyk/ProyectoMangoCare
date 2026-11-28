package com.bale.mangocare.ui.pets;

import android.content.Intent;
import android.net.Uri;
import android.os.Bundle;
import android.widget.ImageView;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;

public class EmergencyActivity extends AppCompatActivity {

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_emergency);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        PetModel pet = (PetModel) getIntent().getSerializableExtra("pet_data");

        if (pet != null) {
            ShapeableImageView imgPhoto = findViewById(R.id.imgEmergencyPhoto);
            TextView tvName = findViewById(R.id.tvEmergencyName);
            TextView tvAge = findViewById(R.id.tvEmergencyAge);
            TextView tvWeight = findViewById(R.id.tvEmergencyWeight);
            TextView tvAllergies = findViewById(R.id.tvEmergencyAllergies);
            TextView tvMeds = findViewById(R.id.tvEmergencyMeds);

            ImageView btnBack = findViewById(R.id.btnBackEmergency);
            MaterialButton btnCallVet = findViewById(R.id.btnCallVet);
            MaterialButton btnImportantInfo = findViewById(R.id.btnImportantInfo);

            // Cargar datos básicos
            tvName.setText(pet.getNombre());
            tvAge.setText("Edad: " + (pet.getEdad().isEmpty() ? "N/A" : pet.getEdad()));
            tvWeight.setText("Peso: " + (pet.getPeso().isEmpty() ? "N/A" : pet.getPeso()) + " kg");

            if (pet.getPhotoUrl() != null && !pet.getPhotoUrl().isEmpty()) {
                Glide.with(this).load(pet.getPhotoUrl()).into(imgPhoto);
            }

            btnBack.setOnClickListener(v -> finish());

            // Buscar Alergias y Medicamentos
            buscarInformacionMedica(pet.getId(), tvAllergies, tvMeds);

            // Botón de llamar al veterinario (Usaremos un número de prueba)
            btnCallVet.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_DIAL);
                intent.setData(Uri.parse("tel:+56912345678")); // Número de veterinario de prueba
                startActivity(intent);
            });

            // Botón de Información Importante
            btnImportantInfo.setOnClickListener(v -> {
                // Aquí podrías abrir un Dialog o ir a otra pantalla con los detalles del dueño
                Toast.makeText(this, "Teléfono del dueño: " + (auth.getCurrentUser() != null ? auth.getCurrentUser().getEmail() : ""), Toast.LENGTH_LONG).show();
            });

            // Abrir Google Maps con las clínicas (puedes poner la que prefieras)
            findViewById(R.id.cardClinic1).setOnClickListener(v -> abrirMapa());
            findViewById(R.id.cardClinic2).setOnClickListener(v -> abrirMapa());
        }
    }

    private void buscarInformacionMedica(String petId, TextView tvAllergies, TextView tvMeds) {
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId)
                .collection("mascotas").document(petId)
                .collection("salud")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    StringBuilder alergias = new StringBuilder();
                    StringBuilder medicamentos = new StringBuilder();

                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        String type = doc.getString("type");
                        String title = doc.getString("title");

                        if ("Alergia".equals(type)) {
                            alergias.append(title).append(", ");
                        } else if ("Medicamento".equals(type)) {
                            medicamentos.append(title).append(", ");
                        }
                    }

                    tvAllergies.setText("Alergias: " + (alergias.length() > 0 ? alergias.toString().replaceAll(", $", "") : "Ninguna conocida"));
                    tvMeds.setText("Medicamentos: " + (medicamentos.length() > 0 ? medicamentos.toString().replaceAll(", $", "") : "Ninguno actual"));
                });
    }

    private void abrirMapa() {
        Uri gmmIntentUri = Uri.parse("geo:0,0?q=veterinaria");
        Intent mapIntent = new Intent(Intent.ACTION_VIEW, gmmIntentUri);
        mapIntent.setPackage("com.google.android.apps.maps");
        if (mapIntent.resolveActivity(getPackageManager()) != null) {
            startActivity(mapIntent);
        } else {
            Toast.makeText(this, "Google Maps no está instalado", Toast.LENGTH_SHORT).show();
        }
    }
}