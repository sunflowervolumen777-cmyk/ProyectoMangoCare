package com.bale.mangocare.data.model;

import java.io.Serializable;

public class ReminderModel implements Serializable {
    private String id;
    private String petId;
    private String petName; // Guardamos el nombre para mostrarlo fácil
    private String title;
    private String date; // Ej: "2026-11-26"
    private String time; // Ej: "08:00"
    private String type; // Alimentación, Medicamento, Paseo, etc.
    private boolean completed;

    public ReminderModel() {}

    public ReminderModel(String petId, String petName, String title, String date, String time, String type) {
        this.petId = petId;
        this.petName = petName;
        this.title = title;
        this.date = date;
        this.time = time;
        this.type = type;
        this.completed = false;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
}