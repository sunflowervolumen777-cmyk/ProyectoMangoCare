package com.bale.mangocare.data.model;

import java.io.Serializable;

public class ReminderModel implements Serializable {
    private String id;
    private String petId;
    private String petName;
    private String title;
    private String date;
    private String time;
    private String type;
    private boolean completed;

    // Constructor vacío REQUERIDO por Firebase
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