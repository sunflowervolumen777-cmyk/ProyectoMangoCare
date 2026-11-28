package com.bale.mangocare.ui.pets;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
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
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.bale.mangocare.R;
import com.bale.mangocare.data.model.PetModel;
import com.bale.mangocare.data.model.ReminderModel;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class AddReminderActivity extends AppCompatActivity {

    private AutoCompleteTextView dropdownPet, dropdownType;
    private TextInputEditText etTitle;
    private MaterialButton btnDate, btnTime, btnSave;
    private ProgressBar progressBar;

    private String selectedDate = "";
    private String selectedTime = "";
    private String selectedPetId = "";

    private FirebaseFirestore db;
    private FirebaseAuth auth;

    // Lista para mapear el nombre de la mascota con su ID
    private List<PetModel> petList = new ArrayList<>();

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_reminder);

        db = FirebaseFirestore.getInstance();
        auth = FirebaseAuth.getInstance();

        dropdownPet = findViewById(R.id.dropdownSelectPet);
        dropdownType = findViewById(R.id.dropdownReminderType);
        etTitle = findViewById(R.id.etReminderTitle);
        btnDate = findViewById(R.id.btnSelectDate);
        btnTime = findViewById(R.id.btnSelectTime);
        btnSave = findViewById(R.id.btnSaveReminder);
        progressBar = findViewById(R.id.progressBarReminder);

        // Configurar tipos
        String[] types = {"Alimentación", "Medicamento", "Paseo", "Consulta", "Otro"};
        dropdownType.setAdapter(new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, types));

        cargarMascotas();
        configurarBotonesFechaHora();

        btnSave.setOnClickListener(v -> guardarRecordatorio());
    }

    private void cargarMascotas() {
        String userId = auth.getCurrentUser().getUid();
        db.collection("usuarios").document(userId).collection("mascotas").get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    List<String> petNames = new ArrayList<>();
                    petList.clear();
                    for (QueryDocumentSnapshot doc : queryDocumentSnapshots) {
                        PetModel pet = doc.toObject(PetModel.class);
                        petList.add(pet);
                        petNames.add(pet.getNombre());
                    }

                    ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_dropdown_item_1line, petNames);
                    dropdownPet.setAdapter(adapter);

                    // Capturar qué mascota seleccionó
                    dropdownPet.setOnItemClickListener((parent, view, position, id) -> {
                        selectedPetId = petList.get(position).getId();
                    });
                });
    }

    private void configurarBotonesFechaHora() {
        Calendar calendar = Calendar.getInstance();

        btnDate.setOnClickListener(v -> {
            DatePickerDialog datePicker = new DatePickerDialog(this, (view, year, month, dayOfMonth) -> {
                selectedDate = dayOfMonth + "/" + (month + 1) + "/" + year;
                btnDate.setText(selectedDate);
            }, calendar.get(Calendar.YEAR), calendar.get(Calendar.MONTH), calendar.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        btnTime.setOnClickListener(v -> {
            TimePickerDialog timePicker = new TimePickerDialog(this, (view, hourOfDay, minute) -> {
                // Formato de 24 horas
                selectedTime = String.format("%02d:%02d", hourOfDay, minute);
                btnTime.setText(selectedTime);
            }, calendar.get(Calendar.HOUR_OF_DAY), calendar.get(Calendar.MINUTE), true);
            timePicker.show();
        });
    }

    private void guardarRecordatorio() {
        String type = dropdownType.getText().toString();
        String title = etTitle.getText().toString().trim();
        String petName = dropdownPet.getText().toString();

        if (selectedPetId.isEmpty() || title.isEmpty() || type.isEmpty() || selectedDate.isEmpty() || selectedTime.isEmpty()) {
            Toast.makeText(this, "Por favor llena todos los campos", Toast.LENGTH_SHORT).show();
            return;
        }

        progressBar.setVisibility(View.VISIBLE);
        btnSave.setEnabled(false);

        String userId = auth.getCurrentUser().getUid();
        ReminderModel reminder = new ReminderModel(selectedPetId, petName, title, selectedDate, selectedTime, type);

        db.collection("usuarios").document(userId)
                .collection("recordatorios")
                .add(reminder)
                .addOnSuccessListener(documentReference -> {
                    documentReference.update("id", documentReference.getId());
                    Toast.makeText(this, "Recordatorio guardado", Toast.LENGTH_SHORT).show();
                    finish();
                })
                .addOnFailureListener(e -> {
                    progressBar.setVisibility(View.GONE);
                    btnSave.setEnabled(true);
                    Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show();
                });
    }
}