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

import androidx.appcompat.app.AlertDialog;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.DocumentSnapshot;
import com.google.firebase.firestore.WriteBatch;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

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
    private String petIdString;

    private Uri newImageUri;

    private final String CLOUD_NAME = "vk7mv8tn";
    private final String API_KEY = "491717381912541";
    private final String UPLOAD_PRESET = "mangocare";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pet_profile);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        pet = (PetModel) getIntent().getSerializableExtra("pet_data");

        if (pet != null) {
            petIdString = pet.getId();

            ImageView btnBack = findViewById(R.id.btnBack);
            ImageView btnEditPet = findViewById(R.id.btnEditPet);
            ImageView btnDeletePet = findViewById(R.id.btnDeletePet);
            btnDeletePet.setOnClickListener(v -> confirmarEliminar());
            TextView btnAddHealthRecord = findViewById(R.id.btnAddHealthRecord);
            MaterialButton btnEmergency = findViewById(R.id.btnEmergency);

            MaterialButton btnShare = findViewById(R.id.btnSharePet);
            btnShare.setOnClickListener(v -> {
                Intent shareIntent = new Intent(Intent.ACTION_SEND);
                shareIntent.setType("text/plain");
                String shareMessage = "¡Conoce a mi mascota " + pet.getNombre() + " en MangoCare!";
                shareIntent.putExtra(Intent.EXTRA_TEXT, shareMessage);
                startActivity(Intent.createChooser(shareIntent, "Compartir perfil de mascota"));
            });

            MaterialButton btnWeb = findViewById(R.id.btnWebInfo);
            btnWeb.setOnClickListener(v -> {
                Intent webIntent = new Intent(Intent.ACTION_VIEW, Uri.parse("https://www.mascotasenbuenasmanos.cl/cuida-a-tu-mascota/"));
                startActivity(webIntent);
            });

            imgPetProfile = findViewById(R.id.imgPetProfile);
            layoutHealthRecords = findViewById(R.id.layoutHealthRecords);

            btnEditPet.setOnClickListener(v -> {
                Intent intent = new Intent(PetProfileActivity.this, EditPetActivity.class);
                intent.putExtra("pet_data", pet);
                startActivity(intent);
            });

            mostrarFotoMascota(pet.getPhotoUrl());

            btnBack.setOnClickListener(v -> finish());

            btnAddHealthRecord.setOnClickListener(v -> {
                Intent intent = new Intent(PetProfileActivity.this, AddHealthActivity.class);
                intent.putExtra("pet_id", pet.getId());
                startActivity(intent);
            });

            if (btnEmergency != null) {
                btnEmergency.setOnClickListener(v -> {
                    Intent intent = new Intent(PetProfileActivity.this, EmergencyActivity.class);
                    intent.putExtra("pet_data", pet);
                    startActivity(intent);
                });
            }

            imgPetProfile.setOnClickListener(v -> {
                Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
                startActivityForResult(intent, 200);
            });
        }
    }

    private void confirmarEliminar() {
        new AlertDialog.Builder(this)
                .setTitle("Eliminar mascota")
                .setMessage("¿Seguro que quieres eliminar a " + pet.getNombre()
                        + "? Se borrarán también su historial médico y sus recordatorios. "
                        + "Esta acción no se puede deshacer.")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Eliminar", (d, w) -> eliminarMascota())
                .show();
    }

    private void eliminarMascota() {
        String userId = auth.getCurrentUser().getUid();
        DocumentReference userRef = db.collection("usuarios").document(userId);
        DocumentReference petRef = userRef.collection("mascotas").document(pet.getId());

        petRef.collection("salud").get().addOnSuccessListener(saludSnap ->
                        userRef.collection("recordatorios").whereEqualTo("petId", pet.getId()).get()
                                .addOnSuccessListener(recSnap -> {
                                    WriteBatch batch = db.batch();
                                    for (DocumentSnapshot d : saludSnap.getDocuments()) batch.delete(d.getReference());
                                    for (DocumentSnapshot d : recSnap.getDocuments()) batch.delete(d.getReference());
                                    batch.delete(petRef);

                                    batch.commit()
                                            .addOnSuccessListener(v -> {
                                                Toast.makeText(this, "Mascota eliminada", Toast.LENGTH_SHORT).show();
                                                finish();
                                            })
                                            .addOnFailureListener(e ->
                                                    Toast.makeText(this, "Error al eliminar: " + e.getMessage(), Toast.LENGTH_LONG).show());
                                })
                                .addOnFailureListener(e ->
                                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show()))
                .addOnFailureListener(e ->
                        Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    private void mostrarFotoMascota(String photoUrl) {
        if (imgPetProfile == null) return;
        if (photoUrl != null && !photoUrl.isEmpty()) {
            imgPetProfile.clearColorFilter();
            imgPetProfile.setImageTintList(null);
            imgPetProfile.setPadding(0, 0, 0, 0);
            Glide.with(this)
                    .load(photoUrl)
                    .centerCrop()
                    .into(imgPetProfile);
        } else {
            int pad = (int) (32 * getResources().getDisplayMetrics().density);
            imgPetProfile.setPadding(pad, pad, pad, pad);
            imgPetProfile.setImageResource(R.drawable.ic_paw_placeholder);
            imgPetProfile.setColorFilter(ContextCompat.getColor(this, R.color.vibrant_pink));
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadHealthSummary();
        refreshPetData();
    }

    private void refreshPetData() {
        if (auth.getCurrentUser() == null || petIdString == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId).collection("mascotas").document(petIdString).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        pet = documentSnapshot.toObject(PetModel.class);
                        if (pet == null) return;
                        if (pet.getId() == null) pet.setId(documentSnapshot.getId());

                        TextView tvName = findViewById(R.id.tvProfileName);
                        TextView tvSpecies = findViewById(R.id.tvProfileSpecies);
                        TextView tvAge = findViewById(R.id.tvProfileAge);
                        TextView tvWeight = findViewById(R.id.tvProfileWeight);

                        String simbolo = "";
                        if ("Hembra".equals(pet.getGender())) simbolo = " ♀";
                        else if ("Macho".equals(pet.getGender())) simbolo = " ♂";

                        tvName.setText(pet.getNombre() + simbolo);
                        tvSpecies.setText(pet.getEspecie());
                        tvAge.setText(pet.getEdad() == null || pet.getEdad().isEmpty() ? "N/A" : pet.getEdad());
                        tvWeight.setText(pet.getPeso() == null || pet.getPeso().isEmpty() ? "N/A" : pet.getPeso() + " kg");

                        mostrarFotoMascota(pet.getPhotoUrl());
                    }
                });
    }

    private void loadHealthSummary() {
        if (auth.getCurrentUser() == null || pet == null) return;
        String userId = auth.getCurrentUser().getUid();

        db.collection("usuarios").document(userId)
                .collection("mascotas").document(pet.getId())
                .collection("salud")
                .get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    if (layoutHealthRecords == null) return;
                    layoutHealthRecords.removeAllViews();

                    if (queryDocumentSnapshots.isEmpty()) {
                        TextView tvEmpty = new TextView(this);
                        tvEmpty.setText("No hay registros médicos aún.");
                        tvEmpty.setTextColor(getResources().getColor(R.color.text_dark, getTheme()));
                        layoutHealthRecords.addView(tvEmpty);
                    } else {
                        for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                            String docId = doc.getId();
                            String type = doc.getString("type");
                            String title = doc.getString("title");
                            String desc = doc.getString("description");
                            String date = doc.getString("date");
                            String time = doc.getString("time");

                            View row = getLayoutInflater().inflate(R.layout.item_health, null);

                            TextView tvTitle = row.findViewById(R.id.tvItemHealthTitle);
                            TextView tvDesc = row.findViewById(R.id.tvItemHealthDesc);
                            TextView tvStatus = row.findViewById(R.id.tvItemHealthStatus);
                            ImageView imgIcon = row.findViewById(R.id.imgItemHealthIcon);

                            tvTitle.setText(title);
                            tvDesc.setText(desc == null || desc.isEmpty() ? "Sin detalles" : desc);

                            if (date != null && time != null) {
                                tvStatus.setText(date + " " + time);
                            } else if (date != null) {
                                tvStatus.setText(date);
                            } else {
                                tvStatus.setText(type);
                            }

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

                            row.setOnLongClickListener(v -> {
                                new androidx.appcompat.app.AlertDialog.Builder(PetProfileActivity.this)
                                        .setTitle("Eliminar registro")
                                        .setMessage("¿Estás seguro de que quieres borrar este registro médico?")
                                        .setPositiveButton("Sí, borrar", (dialog, which) -> {
                                            db.collection("usuarios").document(userId)
                                                    .collection("mascotas").document(pet.getId())
                                                    .collection("salud").document(docId)
                                                    .delete()
                                                    .addOnSuccessListener(aVoid -> {
                                                        Toast.makeText(PetProfileActivity.this, "Registro eliminado", Toast.LENGTH_SHORT).show();
                                                        loadHealthSummary();
                                                    });
                                        })
                                        .setNegativeButton("Cancelar", null)
                                        .show();
                                return true;
                            });

                            layoutHealthRecords.addView(row);
                        }
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 200 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            newImageUri = data.getData();
            imgPetProfile.clearColorFilter();
            imgPetProfile.setPadding(0, 0, 0, 0);
            Glide.with(this).load(newImageUri).centerCrop().into(imgPetProfile);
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
        } catch (IllegalStateException e) {
        }

        MediaManager.get().upload(newImageUri)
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
                    public void onReschedule(String requestId, ErrorInfo error) {
                    }
                }).dispatch();
    }
}