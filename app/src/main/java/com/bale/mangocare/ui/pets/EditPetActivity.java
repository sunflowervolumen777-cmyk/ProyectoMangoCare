package com.bale.mangocare.ui.pets;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;
import java.util.HashMap;
import java.util.Map;

public class EditPetActivity extends AppCompatActivity {

    private TextInputEditText etName, etAge, etWeight;
    private AutoCompleteTextView dropdownGender;
    private MaterialButton btnUpdate;
    private PetModel pet;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_pet);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        pet = (PetModel) getIntent().getSerializableExtra("pet_data");

        etName = findViewById(R.id.etEditPetName);
        etAge = findViewById(R.id.etEditPetAge);
        etWeight = findViewById(R.id.etEditPetWeight);
        dropdownGender = findViewById(R.id.dropdownEditGender);
        btnUpdate = findViewById(R.id.btnUpdatePet);

        String[] genders = {"Macho", "Hembra"};
        dropdownGender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, genders));

        if (pet != null) {
            etName.setText(pet.getNombre());
            etAge.setText(pet.getEdad());
            etWeight.setText(pet.getPeso());
            dropdownGender.setText(pet.getGender() != null ? pet.getGender() : "Macho", false);
        }

        btnUpdate.setOnClickListener(v -> updatePet());
    }

    private void updatePet() {
        String name = etName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();
        String gender = dropdownGender.getText().toString().trim();

        if (name.isEmpty() || gender.isEmpty()) {
            Toast.makeText(this, "El nombre y género son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        btnUpdate.setEnabled(false);
        btnUpdate.setText("Guardando...");

        String userId = auth.getCurrentUser().getUid();

        Map<String, Object> updates = new HashMap<>();
        updates.put("nombre", name);
        updates.put("edad", age);
        updates.put("peso", weight);
        updates.put("gender", gender);

        db.collection("usuarios").document(userId)
                .collection("mascotas").document(pet.getId())
                .update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Datos actualizados", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnUpdate.setEnabled(true);
                    btnUpdate.setText("Actualizar Datos");
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}