package com.bale.mangocare.data.model;

public class UserModel {
    private String uid;
    private String nombre;
    private String email;
    private String telefono;
    private String fotoPerfilUrl; // Campo para la foto

    // Constructor vacío REQUERIDO por Firebase Firestore
    public UserModel() {
    }

    // Constructor para el registro (ESTE ES EL QUE FALTABA)
    public UserModel(String nombre, String email, String telefono) {
        this.nombre = nombre;
        this.email = email;
        this.telefono = telefono;
    }

    // Getters y Setters
    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getNombre() { return nombre; }
    public void setNombre(String nombre) { this.nombre = nombre; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getTelefono() { return telefono; }
    public void setTelefono(String telefono) { this.telefono = telefono; }

    public String getFotoPerfilUrl() { return fotoPerfilUrl; }
    public void setFotoPerfilUrl(String fotoPerfilUrl) { this.fotoPerfilUrl = fotoPerfilUrl; }
}