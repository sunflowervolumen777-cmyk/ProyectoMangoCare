package com.bale.mangocare.ui.pets;

import android.os.Bundle;
import android.widget.RadioGroup;
import android.widget.RatingBar;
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
    private RadioGroup radioGroupGender;
    private RatingBar ratingEnergy;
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
        radioGroupGender = findViewById(R.id.radioGroupEditGender);
        ratingEnergy = findViewById(R.id.ratingEditEnergy);
        btnUpdate = findViewById(R.id.btnUpdatePet);

        if (pet != null) {
            etName.setText(pet.getNombre());
            etAge.setText(pet.getEdad());
            etWeight.setText(pet.getPeso());

            if ("Hembra".equals(pet.getGender())) {
                radioGroupGender.check(R.id.radioEditHembra);
            } else {
                radioGroupGender.check(R.id.radioEditMacho);
            }

            ratingEnergy.setRating(pet.getEnergyLevel());
        }

        btnUpdate.setOnClickListener(v -> updatePet());
    }

    private void updatePet() {
        String name = etName.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();

        String gender = "Macho";
        if (radioGroupGender.getCheckedRadioButtonId() == R.id.radioEditHembra) {
            gender = "Hembra";
        }

        int energy = (int) ratingEnergy.getRating();

        if (name.isEmpty()) {
            Toast.makeText(this, "El nombre es obligatorio", Toast.LENGTH_SHORT).show();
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
        updates.put("energyLevel", energy);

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