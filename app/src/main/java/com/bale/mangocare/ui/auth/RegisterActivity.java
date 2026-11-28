package com.bale.mangocare.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView; // <-- Importación necesaria
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.bale.mangocare.R;
import com.bale.mangocare.ui.viewmodel.AuthViewModel;

public class RegisterActivity extends AppCompatActivity {

    private AuthViewModel viewModel;
    private TextInputEditText etName, etEmail, etPhone, etPassword;
    private MaterialButton btnRegister;
    private TextView btnGoToLogin;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Vincular vistas
        etName = findViewById(R.id.etName);
        etEmail = findViewById(R.id.etRegEmail);
        etPhone = findViewById(R.id.etPhone);
        etPassword = findViewById(R.id.etRegPassword);
        btnRegister = findViewById(R.id.btnRegister);
        btnGoToLogin = findViewById(R.id.tvGoToLogin); // <-- Ya no dará error

        // Observadores
        viewModel.isLoading.observe(this, isLoading -> {
            if (isLoading) {
                btnRegister.setEnabled(false);
                btnRegister.setText("Registrando...");
            } else {
                btnRegister.setEnabled(true);
                btnRegister.setText("Registrarse");
            }
        });

        viewModel.errorMessage.observe(this, error -> {
            if (error != null) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        viewModel.isSuccess.observe(this, isSuccess -> {
            if (isSuccess) {
                Toast.makeText(this, "¡Registro exitoso!", Toast.LENGTH_SHORT).show();
                Intent intent = new Intent(RegisterActivity.this, LoginActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
                startActivity(intent);
                finish();
            }
        });

        // Eventos de clic
        btnRegister.setOnClickListener(v -> {
            String nombre = etName.getText().toString().trim();
            String email = etEmail.getText().toString().trim();
            String telefono = etPhone.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();

            viewModel.register(nombre, email, telefono, pass);
        });

        // Al tocar el texto, cierra esta pantalla y vuelve al Login
        btnGoToLogin.setOnClickListener(v -> {
            finish();
        });
    }
}