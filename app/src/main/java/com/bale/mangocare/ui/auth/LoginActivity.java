package com.bale.mangocare.ui.auth;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.bale.mangocare.ui.main.MainActivity;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.bale.mangocare.R;
import com.bale.mangocare.ui.viewmodel.AuthViewModel;

public class LoginActivity extends AppCompatActivity {

    private AuthViewModel viewModel;
    private TextInputEditText etEmail, etPassword;
    private MaterialButton btnLogin;
    private TextView tvError, tvGoToRegister;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        viewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        etEmail = findViewById(R.id.etEmail);
        etPassword = findViewById(R.id.etPassword);
        btnLogin = findViewById(R.id.btnLogin);
        tvError = findViewById(R.id.tvError);
        tvGoToRegister = findViewById(R.id.tvGoToRegister);

        viewModel.isLoading.observe(this, isLoading -> {
            if (isLoading) {
                btnLogin.setEnabled(false);
                btnLogin.setText("Iniciando...");
            } else {
                btnLogin.setEnabled(true);
                btnLogin.setText("Iniciar sesión");
            }
        });

        // slide up + fade in
        View tilEmail = findViewById(R.id.tilEmail);
        View tilPassword = findViewById(R.id.tilPassword);
        View btnLogin = findViewById(R.id.btnLogin);
        View btnRegister = findViewById(R.id.tvGoToRegister);

        View[] viewsToAnimate = {tilEmail, tilPassword, btnLogin, btnRegister};
        for (View v : viewsToAnimate) {
            v.setAlpha(0f);
            v.setTranslationY(100f);
        }

        tilEmail.animate().alpha(1f).translationY(0f).setDuration(800).setStartDelay(200).start();
        tilPassword.animate().alpha(1f).translationY(0f).setDuration(800).setStartDelay(400).start();
        btnLogin.animate().alpha(1f).translationY(0f).setDuration(800).setStartDelay(600).start();
        btnRegister.animate().alpha(1f).translationY(0f).setDuration(800).setStartDelay(800).start();

        viewModel.errorMessage.observe(this, error -> {
            if (error != null) {
                tvError.setText(error);
            }
        });

        viewModel.isSuccess.observe(this, isSuccess -> {
            if (isSuccess) {
                Intent intent = new Intent(LoginActivity.this, MainActivity.class);
                intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }
        });

        btnLogin.setOnClickListener(v -> {
            tvError.setText("");
            String email = etEmail.getText().toString().trim();
            String pass = etPassword.getText().toString().trim();
            viewModel.login(email, pass);
        });

        tvGoToRegister.setOnClickListener(v -> {
            Intent intent = new Intent(LoginActivity.this, RegisterActivity.class);
            startActivity(intent);
        });
    }
}