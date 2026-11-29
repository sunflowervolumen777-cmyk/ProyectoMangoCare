package com.bale.mangocare.ui.viewmodel;

import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;
import com.bale.mangocare.data.model.UserModel;
import com.bale.mangocare.data.repository.AuthRepository;

public class AuthViewModel extends ViewModel {
    private final AuthRepository repository;

    // Estados observables
    public MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    public MutableLiveData<String> errorMessage = new MutableLiveData<>(null);
    public MutableLiveData<Boolean> isSuccess = new MutableLiveData<>(false);

    public AuthViewModel() {
        repository = new AuthRepository();
    }

    public void login(String email, String pass) {
        if (email.isEmpty() || pass.isEmpty()) {
            errorMessage.setValue("Por favor llena todos los campos");
            return;
        }

        isLoading.setValue(true);
        repository.login(email, pass, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                isSuccess.setValue(true);
            }

            @Override
            public void onFailure(String error) {
                isLoading.setValue(false);
                errorMessage.setValue(error);
            }
        });
    }

    public void register(String nombre, String email, String telefono, String pass) {
        if (nombre.isEmpty() || email.isEmpty() || pass.isEmpty()) {
            errorMessage.setValue("Nombre, correo y contraseña son obligatorios");
            return;
        }

        isLoading.setValue(true);
        UserModel newUser = new UserModel(nombre, email, telefono);

        repository.register(newUser, pass, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess() {
                isLoading.setValue(false);
                isSuccess.setValue(true);
            }

            @Override
            public void onFailure(String error) {
                isLoading.setValue(false);
                errorMessage.setValue(error);
            }
            // Método para limpiar los estados cuando se cierra sesión
            public void resetState() {
                isSuccess.setValue(false);
                errorMessage.setValue(null);
            }
        });
    }
}