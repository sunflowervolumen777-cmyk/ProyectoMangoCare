package com.bale.mangocare.data.model;

public class HealthModel {
    private String id;
    private String tipo; // "Vacuna", "Medicamento", "Alergia", "Consulta"
    private String titulo; // Ej: "Rabia", "Amoxicilina", "Ninguna conocida"
    private String descripcion; // Ej: "Última dosis: 05/2025" o "1 pastilla cada 12h"

    public HealthModel() {}

    public HealthModel(String type, String title, String description) {
        this.tipo = type;
        this.titulo = title;
        this.descripcion = description;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getType() { return tipo; }
    public void setType(String tipo) { this.tipo = tipo; }
    public String getTitle() { return titulo; }
    public void setTitle(String titulo) { this.titulo = titulo; }
    public String getDescription() { return descripcion; }
    public void setDescription(String description) { this.descripcion = description; }
}