package com.bale.mangocare.ui.pets;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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
import com.bale.mangocare.data.model.HealthModel;
import java.util.Calendar;

public class AddHealthActivity extends AppCompatActivity {

    private AutoCompleteTextView dropdownType;
    private TextInputEditText etTitle, etDesc;
    private MaterialButton btnSave, btnDate, btnTime;
    private String petId;
    private String selectedDate = "";
    private String selectedTime = ""; // <-- Nueva variable
    private FirebaseFirestore db;
    private FirebaseAuth auth;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_health);

        petId = getIntent().getStringExtra("pet_id");
        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        dropdownType = findViewById(R.id.dropdownHealthType);
        etTitle = findViewById(R.id.etHealthTitle);
        etDesc = findViewById(R.id.etHealthDesc);
        btnSave = findViewById(R.id.btnSaveHealth);
        btnDate = findViewById(R.id.btnHealthDate);
        btnTime = findViewById(R.id.btnHealthTime); // <-- Vincular botón hora

        String[] types = {"Vacuna", "Medicamento", "Alergia", "Consulta"};
        dropdownType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, types));

        Calendar calendar = Calendar.getInstance();

        // Selector de Fecha
        btnDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                btnDate.setText(selectedDate);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        // Selector de Hora
        btnTime.setOnClickListener(v -> {
            TimePickerDialog timePicker = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                btnTime.setText(selectedTime);
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            timePicker.show();
        });

        btnSave.setOnClickListener(v -> saveRecord());
    }

    private void saveRecord() {
        String type = dropdownType.getText().toString().trim();
        String title = etTitle.getText().toString().trim();
        String desc = etDesc.getText().toString().trim();

        if (type.isEmpty() || title.isEmpty() || selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(this, "El tipo, nombre, fecha y hora son obligatorios", Toast.LENGTH_SHORT).show();
            return;
        }

        if (auth.getCurrentUser() == null || petId == null) return;

        btnSave.setEnabled(false);
        btnSave.setText("Guardando...");

        String userId = auth.getCurrentUser().getUid();

        // Agregamos la hora al modelo
        HealthModel record = new HealthModel(type, title, desc, selectedDate, selectedTime);

        db.collection("usuarios").document(userId)
                .collection("mascotas").document(petId)
                .collection("salud")
                .add(record)
                .addOnSuccessListener(documentReference -> {
                    documentReference.update("id", documentReference.getId());
                    Toast.makeText(this, "Registro guardado", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    btnSave.setEnabled(true);
                    btnSave.setText("Guardar Registro");
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_LONG).show();
                });
    }
}