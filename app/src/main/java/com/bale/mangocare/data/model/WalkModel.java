package com.bale.mangocare.data.model;

public class WalkModel {
    private String id;
    private String petId;
    private String petName;
    private String date;
    private long durationSeconds; // Duración en segundos
    private double distanceMeters; // Distancia en metros

    public WalkModel() {}

    public WalkModel(String petId, String petName, String date, long durationSeconds, double distanceMeters) {
        this.petId = petId;
        this.petName = petName;
        this.date = date;
        this.durationSeconds = durationSeconds;
        this.distanceMeters = distanceMeters;
    }

    // Getters y Setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getPetId() { return petId; }
    public void setPetId(String petId) { this.petId = petId; }
    public String getPetName() { return petName; }
    public void setPetName(String petName) { this.petName = petName; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    public long getDurationSeconds() { return durationSeconds; }
    public void setDurationSeconds(long durationSeconds) { this.durationSeconds = durationSeconds; }
    public double getDistanceMeters() { return distanceMeters; }
    public void setDistanceMeters(double distanceMeters) { this.distanceMeters = distanceMeters; }
}