package com.bale.mangocare.ui.main;

import android.content.Intent;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.MediaStore;
import android.widget.ImageView;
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
import com.bale.mangocare.data.model.UserModel;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

public class EditProfileActivity extends AppCompatActivity {

    private TextInputEditText etName, etPhone;
    private MaterialButton btnSave;
    private ShapeableImageView imgEditAvatar;

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    private String currentPhotoUrl = "";
    private Uri newImageUri = null;
    private final String CLOUD_NAME = "vk7mv8tn";
    private final String API_KEY = "491717381912541";
    private final String UPLOAD_PRESET = "mangocare";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_profile);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        etName = findViewById(R.id.etEditName);
        etPhone = findViewById(R.id.etEditPhone);
        btnSave = findViewById(R.id.btnSaveProfile);
        imgEditAvatar = findViewById(R.id.imgEditAvatar);
        ImageView btnBack = findViewById(R.id.btnBackEdit);

        btnBack.setOnClickListener(v -> finish());

        // Abrir galería al tocar la foto
        imgEditAvatar.setOnClickListener(v -> {
            Intent intent = new Intent(Intent.ACTION_PICK, MediaStore.Images.Media.EXTERNAL_CONTENT_URI);
            startActivityForResult(intent, 300);
        });

        cargarDatosActuales();

        btnSave.setOnClickListener(v -> guardarCambios());
    }

    private void cargarDatosActuales() {
        String userId = auth.getCurrentUser().getUid();
        db.collection("usuarios").document(userId).get()
                .addOnSuccessListener(documentSnapshot -> {
                    if (documentSnapshot.exists()) {
                        UserModel user = documentSnapshot.toObject(UserModel.class);
                        if (user != null) {
                            etName.setText(user.getNombre());
                            etPhone.setText(user.getTelefono());

                            if (user.getFotoPerfilUrl() != null && !user.getFotoPerfilUrl().isEmpty()) {
                                currentPhotoUrl = user.getFotoPerfilUrl();
                                Glide.with(this).load(currentPhotoUrl).into(imgEditAvatar);
                            }
                        }
                    }
                });
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (requestCode == 300 && resultCode == RESULT_OK && data != null && data.getData() != null) {
            newImageUri = data.getData();
            Glide.with(this).load(newImageUri).into(imgEditAvatar);
        }
    }

    private void guardarCambios() {
        String nuevoNombre = etName.getText().toString().trim();
        String nuevoTelefono = etPhone.getText().toString().trim();

        if (nuevoNombre.isEmpty()) {
            Toast.makeText(this, "El nombre no puede estar vacío", Toast.LENGTH_SHORT).show();
            return;
        }

        btnSave.setEnabled(false);
        btnSave.setText("Guardando...");

        if (newImageUri != null) {
            subirFotoYGuardar(nuevoNombre, nuevoTelefono);
        } else {
            actualizarFirestore(nuevoNombre, nuevoTelefono, currentPhotoUrl);
        }
    }

    private void subirFotoYGuardar(String nombre, String telefono) {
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
                        actualizarFirestore(nombre, telefono, imageUrl);
                    }
                    @Override
                    public void onError(String requestId, ErrorInfo error) {
                        btnSave.setEnabled(true);
                        btnSave.setText("Guardar Cambios");
                        Toast.makeText(EditProfileActivity.this, "Error al subir foto: " + error.getDescription(), Toast.LENGTH_LONG).show();
                    }
                    @Override
                    public void onReschedule(String requestId, ErrorInfo error) {}
                }).dispatch();
    }

    private void actualizarFirestore(String nombre, String telefono, String fotoUrl) {
        String userId = auth.getCurrentUser().getUid();

        Map<String, Object> updates = new HashMap<>();
        updates.put("nombre", nombre);
        updates.put("telefono", telefono);
        updates.put("fotoPerfilUrl", fotoUrl);

        db.collection("usuarios").document(userId).update(updates)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Perfil actualizado", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    btnSave.setText("Guardar Cambios");
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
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