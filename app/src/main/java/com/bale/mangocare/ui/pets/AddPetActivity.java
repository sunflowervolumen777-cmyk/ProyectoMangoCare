package com.bale.mangocare.ui.pets;

import android.media.MediaPlayer;
import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.RatingBar;
import android.widget.Toast;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;
import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class AddPetActivity extends AppCompatActivity {

    private TextInputEditText etName, etBreed, etAge, etWeight, etOtherSpecies;
    private TextInputLayout tilOtherSpecies;
    private AutoCompleteTextView dropdownSpecies;
    private RadioGroup radioGroupGender;
    private RatingBar ratingEnergy;
    private MaterialButton btnSave;
    private ProgressBar progressBar;
    private ShapeableImageView imgSelectPhoto;
    private Uri imageUri;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private final String CLOUD_NAME = "vk7mv8tn";
    private final String API_KEY = "491717381912541";
    private final String UPLOAD_PRESET = "mangocare";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        etName = findViewById(R.id.etPetName);
        etBreed = findViewById(R.id.etPetBreed);
        etAge = findViewById(R.id.etPetAge);
        etWeight = findViewById(R.id.etPetWeight);
        tilOtherSpecies = findViewById(R.id.tilOtherSpecies);
        etOtherSpecies = findViewById(R.id.etOtherSpecies);
        dropdownSpecies = findViewById(R.id.dropdownSpecies);
        radioGroupGender = findViewById(R.id.radioGroupGender);
        ratingEnergy = findViewById(R.id.ratingEnergy);
        btnSave = findViewById(R.id.btnSavePet);
        progressBar = findViewById(R.id.progressBarPet);
        imgSelectPhoto = findViewById(R.id.imgSelectPhoto);

        // Configurar el desplegable de especies
        String[] species = {"Perro", "Gato", "Ave", "Roedor", "Otro"};
        dropdownSpecies.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, species));

        // Mostrar u ocultar el campo extra cuando selecciona "Otro"
        dropdownSpecies.setOnItemClickListener((parent, view, position, id) -> {
            String selected = species[position];
            if ("Otro".equalsIgnoreCase(selected)) {
                tilOtherSpecies.setVisibility(View.VISIBLE);
                etOtherSpecies.requestFocus();
            } else {
                tilOtherSpecies.setVisibility(View.GONE);
                etOtherSpecies.setText("");
            }
        });

        // Abrir galería
        imgSelectPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 100);
        });

        btnSave.setOnClickListener(v -> savePet());
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            imgSelectPhoto.clearColorFilter();
            imgSelectPhoto.setImageTintList(null);
            imgSelectPhoto.setPadding(0, 0, 0, 0);
            Glide.with(this).load(imageUri).centerCrop().into(imgSelectPhoto);
        }
    }

    private void savePet() {
        String name = etName.getText().toString().trim();
        String species = dropdownSpecies.getText().toString().trim();
        String breed = etBreed.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();

        if ("Otro".equalsIgnoreCase(species)) {
            String customSpecies = etOtherSpecies.getText().toString().trim();
            if (customSpecies.isEmpty()) {
                Toast.makeText(this, "Por favor escribe qué especie es tu mascota", Toast.LENGTH_SHORT).show();
                etOtherSpecies.requestFocus();
                return;
            }
            species = customSpecies;
        }

        String gender = "Macho";
        if (radioGroupGender.getCheckedRadioButtonId() == R.id.radioHembra) {
            gender = "Hembra";
        }

        if (name.isEmpty() || species.isEmpty()) {
            Toast.makeText(this, "El nombre y la especie son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        if (auth.getCurrentUser() == null) {
            Toast.makeText(this, "Error: No hay sesión activa", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        String userId = auth.getCurrentUser().getUid();
        final String finalGender = gender;
        final String finalSpecies = species;

        if (imageUri == null) {
            savePetToFirestore(userId, name, finalSpecies, breed, age, weight, finalGender, null);
        } else {
            try {
                Map<String, String> config = new HashMap<>();
                config.put("cloud_name", CLOUD_NAME);
                config.put("api_key", API_KEY);
                MediaManager.init(this, config);
            } catch (IllegalStateException e) {
            }

            MediaManager.get().upload(imageUri)
                    .unsigned(UPLOAD_PRESET)
                    .callback(new UploadCallback() {
                        @Override
                        public void onStart(String requestId) {
                        }

                        @Override
                        public void onProgress(String requestId, long bytes, long totalBytes) {
                        }

                        @Override
                        public void onSuccess(String requestId, Map resultData) {
                            String imageUrl = (String) resultData.get("secure_url");
                            savePetToFirestore(userId, name, finalSpecies, breed, age, weight, finalGender, imageUrl);
                        }

                        @Override
                        public void onError(String requestId, ErrorInfo error) {
                            Toast.makeText(AddPetActivity.this, "Error al subir foto: " + error.getDescription(), Toast.LENGTH_LONG).show();
                            progressBar.setVisibility(View.GONE);
                            btnSave.setEnabled(true);
                        }

                        @Override
                        public void onReschedule(String requestId, ErrorInfo error) {
                        }
                    }).dispatch();
        }
    }

    private void savePetToFirestore(String userId, String name, String species, String breed, String age, String weight, String gender, String photoUrl) {
        PetModel newPet = new PetModel(name, species, breed, age, weight, "", gender);
        newPet.setPhotoUrl(photoUrl);

        int energyLevel = (int) ratingEnergy.getRating();
        newPet.setEnergyLevel(energyLevel);

        db.collection("usuarios").document(userId)
                .collection("mascotas")
                .add(newPet)
                .addOnSuccessListener(documentReference -> {
                    documentReference.update("id", documentReference.getId());
                    Toast.makeText(this, "¡Mascota guardada con éxito!", Toast.LENGTH_SHORT).show();
                    reproducirSonidoYSalir();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private void reproducirSonidoYSalir() {
        MediaPlayer mp = MediaPlayer.create(this, R.raw.cat);
        if (mp == null) {
            finish();
            return;
        }
        mp.setOnCompletionListener(player -> {
            player.release();
            finish();
        });
        mp.setOnErrorListener((player, what, extra) -> {
            player.release();
            finish();
            return true;
        });
        mp.start();
    }
}