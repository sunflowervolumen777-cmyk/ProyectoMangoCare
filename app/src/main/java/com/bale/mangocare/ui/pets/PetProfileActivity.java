package com.bale.mangocare.ui.pets;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.view.View;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.bumptech.glide.Glide;
import com.cloudinary.android.MediaManager;
import com.cloudinary.android.callback.ErrorInfo;
import com.cloudinary.android.callback.UploadCallback;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.imageview.ShapeableImageView;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class PetProfileActivity extends AppCompatActivity {

    private PetModel pet;
    private LinearLayout layoutHealthRecords;
    private FirebaseFirestore db;
    private FirebaseAuth auth;
    private ShapeableImageView imgPetProfile;

    private Uri newImageUri;

    // ⚠️ RELLENA ESTOS DATOS CON LOS TUYOS DE CLOUDINARY
    private final String CLOUD_NAME = "vk7mv8tn";
    private final String API_KEY = "TU_API_KEY_AQUI";
    private final String UPLOAD_PRESET = "TU_UPLOAD_PRESET_AQUI";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_profile);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        pet = (PetModel) getIntent().getSerializableExtra("pet_data");

        if (pet != null) {
            TextView tvName = findViewById(R.id.tvProfileName);
            TextView tvSpecies = findViewById(R.id.tvProfileSpecies);
            TextView tvAge = findViewById(R.id.tvProfileAge);
            TextView tvWeight = findViewById(R.id.tvProfileWeight);

            ImageView btnBack = findViewById(R.id.btnBack);
            MaterialButton btnAddHealthRecord = findViewById(R.id.btnAddHealthRecord);
            MaterialButton btnEmergency = findViewById(R.id.btnEmergency);

            imgPetProfile = findViewById(R.id.imgPetProfile);
            layoutHealthRecords = findViewById(R.id.layoutHealthRecords);

            // Llenar datos de la mascota (Sin raza ni descripción)
            tvName.setText(pet.getNombre() + " ♀"); // Agregamos el símbolo de género como en tu diseño
            tvSpecies.setText(pet.getEspecie());
            tvAge.setText(pet.getEdad().isEmpty() ? "N/A" : pet.getEdad());
            tvWeight.setText(pet.getPeso().isEmpty() ? "N/A" : pet.getPeso() + " kg");

            // Mostrar foto de perfil si ya tiene una
            if (pet.getPhotoUrl() != null && !pet.getPhotoUrl().isEmpty()) {
                Glide.with(this).load(pet.getPhotoUrl()).into(imgPetProfile);
            }

            // --- EVENTOS DE CLIC ---
            btnBack.setOnClickListener(v -> finish());

            btnAddHealthRecord.setOnClickListener(v -> {
                Intent intent = new Intent(PetProfileActivity.this, AddHealthActivity.class);
                intent.putExtra("pet_id", pet.getId());
                startActivity(intent);
            });

            // Evento para abrir el Modo Emergencia
            btnEmergency.setOnClickListener(v -> {
                Intent intent = new Intent(PetProfileActivity.this, EmergencyActivity.class);
                intent.putExtra("pet_data", pet);
                startActivity(intent);
            });

            // Al tocar la foto de perfil, abrimos la galería
            imgPetProfile.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, 200);
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHealthSummary();
    }

    private void loadHealthSummary() {
        if (auth.getCurrentUser() == null || pet == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId)
                .collection("mascotas").document(pet.getId())
                .collection("salud")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    layoutHealthRecords.removeAllViews();

                    if (queryDocumentSnapshots.isEmpty()) {
                        TextView tvEmpty = new TextView(this);
                        tvEmpty.setText("No hay registros médicos aún.");
                        tvEmpty.setTextColor(getResources().getColor(R.color.text_dark, getTheme()));
                        layoutHealthRecords.addView(tvEmpty);
                    } else {
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            String type = doc.getString("type");
                            String title = doc.getString("title");
                            String desc = doc.getString("description");

                            // Usamos el layout de item_health
                            View row = getLayoutInflater().inflate(R.layout.item_health, null);

                            TextView tvTitle = row.findViewById(R.id.tvItemHealthTitle);
                            TextView tvDesc = row.findViewById(R.id.tvItemHealthDesc);
                            TextView tvStatus = row.findViewById(R.id.tvItemHealthStatus);
                            ImageView imgIcon = row.findViewById(R.id.imgItemHealthIcon);

                            tvTitle.setText(title);
                            tvDesc.setText(desc == null || desc.isEmpty() ? "Sin detalles" : desc);
                            tvStatus.setText(type);

                            if (type != null) {
                                switch (type) {
                                    case "Vacuna":
                                        imgIcon.setImageResource(android.R.drawable.ic_menu_agenda);
                                        break;
                                    case "Medicamento":
                                        imgIcon.setImageResource(android.R.drawable.ic_menu_edit);
                                        break;
                                    case "Alergia":
                                        imgIcon.setImageResource(android.R.drawable.ic_dialog_alert);
                                        break;
                                    default:
                                        imgIcon.setImageResource(android.R.drawable.ic_menu_info_details);
                                        break;
                                }
                            }
                            layoutHealthRecords.addView(row);
                        }
                    }
                });
    }

    // --- LÓGICA PARA CAMBIAR LA FOTO ---
    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            newImageUri = data.getData();
            Glide.with(this).load(newImageUri).into(imgPetProfile);
            uploadNewPhoto();
        }
    }

    private void uploadNewPhoto() {
        if (newImageUri == null) return;

        try {
            Map<String, String> config = new HashMap<>();
            config.put("cloud_name", CLOUD_NAME);
            config.put("api_key", API_KEY);
            MediaManager.init(this, config);
        } catch (IllegalStateException e) { }

        File file = new File(getRealPathFromURI(newImageUri));

        MediaManager.get().upload(file.getAbsolutePath())
                .unsigned(UPLOAD_PRESET)
                .callback(new UploadCallback() {
                    @Override
                    public void onStart(String requestId) {}
                    @Override
                    public void onProgress(String requestId, long bytes, long totalBytes) {}
                    @Override
                    public void onSuccess(String requestId, Map resultData) {
                        String imageUrl = (String) resultData.get("secure_url");
                        String userId = auth.getCurrentUser().getUid();
                        db.collection("usuarios").document(userId)
                                .collection("mascotas").document(pet.getId())
                                .update("photoUrl", imageUrl)
                                .addOnSuccessListener(aVoid -> {
                                    Toast.makeText(PetProfileActivity.this, "Foto actualizada", Toast.LENGTH_SHORT).show();
                                    pet.setPhotoUrl(imageUrl);
                                });
                    }
                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        Toast.makeText(PetProfileActivity.this, "Error: " + error.getDescription(), Toast.LENGTH_LONG).show();
                    }
                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
                }).dispatch();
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