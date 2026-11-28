package com.bale.mangocare.ui.pets;

import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.HealthModel;

public class AddHealthActivity extends AppCompatActivity {

    private AutoCompleteTextView dropdownType;
    private TextInputEditText etTitle, etDesc;
    private MaterialButton btnSave;
    private ProgressBar progressBar;
    private String petId;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_health);

        // Recibimos el ID de la mascota desde el perfil
        petId = getIntent().getStringExtra("pet_id");

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        dropdownType = findViewById(R.id.dropdownHealthType);
        etTitle = findViewById(R.id.etHealthTitle);
        etDesc = findViewById(R.id.etHealthDesc);
        btnSave = findViewById(R.id.btnSaveHealth);
        progressBar = findViewById(R.id.progressBarHealth);

        // Configurar las opciones de salud
        String[] types = {"Vacuna", "Medicamento", "Alergia", "Consulta"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, types);
        dropdownType.setAdapter(adapter);

        btnSave.setOnClickListener(v -> saveRecord());
    }

    private void saveRecord() {
        String type = dropdownType.getText().toString().trim();
        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();

        if (type.isEmpty() || title.isEmpty()) {
            Toast.makeText(this, "El tipo y el nombre son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        if (auth.getCurrentUser() == null || petId == null) return;

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        String userId = auth.getCurrentUser().getUid();
        HealthModel record = new HealthModel(type, title, desc);

        // Guardamos en: usuarios -> uid -> mascotas -> petId -> salud
        db.collection("usuarios").document(userId)
                .collection("mascotas").document(petId)
                .collection("salud")
                .add(record)
                .addOnSuccessListener(documentReference -> {
                    documentReference.update("id", documentReference.getId());
                    Toast.makeText(this, "Registro guardado", Toast.LENGTH_SHORT).show();
                    finish(); // Vuelve al perfil automáticamente
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}