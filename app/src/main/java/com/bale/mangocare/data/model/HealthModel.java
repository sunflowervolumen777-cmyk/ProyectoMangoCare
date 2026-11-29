package com.bale.mangocare.data.model;

public class HealthModel {
    private String id;
    private String type;
    private String title;
    private String description;
    private String date;
    private String time;

    public HealthModel() {}

    public HealthModel(String type, String title, String description, String date, String time) {
        this.type = type;
        this.title = title;
        this.description = description;
        this.date = date;
        this.time = time;
    }

    // getters y setters
    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }
    private String getTime() { return time; }
    public void setTime(String time) { this.time = time; }
}