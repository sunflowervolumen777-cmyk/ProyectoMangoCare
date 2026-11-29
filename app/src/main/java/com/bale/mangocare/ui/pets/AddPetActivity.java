package com.bale.mangocare.ui.pets;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.AutoCompleteTextView;
import android.widget.ProgressBar;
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
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class AddPetActivity extends AppCompatActivity {

    private TextInputEditText etName, etBreed, etAge, etWeight;
    private AutoCompleteTextView dropdownSpecies;
    private MaterialButton btnSave;
    private ProgressBar progressBar;
    private ShapeableImageView imgSelectPhoto;
    private Uri imageUri;
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private AutoCompleteTextView dropdownGender;
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_pet);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        // Vincular vistas
        etName = findViewById(R.id.etPetName);
        etBreed = findViewById(R.id.etPetBreed);
        etAge = findViewById(R.id.etPetAge);
        etWeight = findViewById(R.id.etPetWeight);
        dropdownSpecies = findViewById(R.id.dropdownSpecies);
        btnSave = findViewById(R.id.btnSavePet);
        progressBar = findViewById(R.id.progressBarPet);
        imgSelectPhoto = findViewById(R.id.imgSelectPhoto); // Asegúrate de tener esta imagen en tu XML

        // Configurar el desplegable de especies
        String[] species = {"Perro", "Gato", "Ave", "Roedor", "Otro"};
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, species);
        dropdownSpecies.setAdapter(adapter);

        dropdownGender = findViewById(R.id.dropdownGender);
        String[] genders = {"Macho", "Hembra"};
        dropdownGender.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, genders));

        // Abrir galería al tocar la foto
        imgSelectPhoto.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 100);
        });

        btnSave.setOnClickListener(v -> savePet());
    }

    // Capturar la foto elegida de la galería
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 100 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            imageUri = data.getData();
            Glide.with(this).load(imageUri).into(imgSelectPhoto);
        }
    }

    private void savePet() {
        String name = etName.getText().toString().trim();
        String species = dropdownSpecies.getText().toString().trim();
        String breed = etBreed.getText().toString().trim();
        String age = etAge.getText().toString().trim();
        String weight = etWeight.getText().toString().trim();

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

        if (imageUri == null) {
            // Si no hay foto, guardamos directo
            savePetToFirestore(userId, name, species, breed, age, weight, null);
        } else {
            // Subir a Cloudinary
            // 1. Configurar Cloudinary (REEMPLAZA ESTOS DATOS CON LOS TUYOS)
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", "vk7mv8tn"); // El que vimos en tu captura
            config.put("api_key", "491717381912541");
            config.put("api_secret", "6QofK0BkjCPw_55mmH-ajex1sps");
            MediaManager.init(this, config);

            // 2. Obtener la ruta real del archivo
            File file = new File(getRealPathFromURI(imageUri));

            // 3. Subir
            MediaManager.get().upload(file.getAbsolutePath())
                    .unsigned("TU_UPLOAD_PRESET") // REEMPLAZA POR EL NOMBRE DE TU PRESET
                    .callback(new UploadCallback() {
                        @Override
                        public void onStart(String requestId) {}

                        @Override
                        public void onProgress(String requestId, long bytes, long totalBytes) {}

                        @Override
                        public void onSuccess(String requestId, Map resultData) {
                            // Obtenemos la URL de la foto
                            String imageUrl = (String) resultData.get("secure_url");
                            savePetToFirestore(userId, name, species, breed, age, weight, imageUrl);
                        }

                        @Override
                        public void onError(String requestId, ErrorInfo error) {
                            Toast.makeText(AddPetActivity.this, "Error al subir foto: " + error.getDescription(), Toast.LENGTH_LONG).show();
                            progressBar.setVisibility(View.GONE);
                            btnSave.setEnabled(true);
                        }

                        @Override
                        public void onReschedule(String requestId, ErrorInfo error) {}
                    }).dispatch();
        }
    }

    private void savePetToFirestore(String userId, String name, String species, String breed, String age, String weight, String photoUrl) {
        // Agregamos el género al constructor
        String gender = dropdownGender.getText().toString().trim();
        PetModel newPet = new PetModel(name, species, breed, age, weight, "", gender);

        newPet.setPhotoUrl(photoUrl); // Guardamos la URL de la foto

        db.collection("usuarios").document(userId)
                .collection("mascotas")
                .add(newPet)
                .addOnSuccessListener(documentReference -> {
                    documentReference.update("id", documentReference.getId());
                    Toast.makeText(this, "¡Mascota guardada con éxito!", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Error al guardar: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }

    private String getRealPathFromURI(Uri contentUri) {
        String[] proj = {MediaStore.Images.Media.DATA};
        Cursor cursor = getContentResolver().query(contentUri, proj, null, null, null);
        if (cursor == null) return null;
        int column_index = cursor.getColumnIndexOrThrow(MediaStore.Images.Media.DATA);
        cursor.moveToFirst();
        String path = cursor.getString(column_index);
        cursor.close();
        return path;
    }
}