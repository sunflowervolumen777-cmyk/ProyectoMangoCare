package com.bale.mangocare.data.model;

import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class ReminderModel implements Serializable {
    private String id;
    private String petId;
    private String petName;
    private String title;
    private String date;
    private String time;
    private String type;
    private String repeatRule;
    private boolean completed;
    private List<String> completedDates;

    public ReminderModel() {
        this.completedDates = new ArrayList<>();
    }

    public ReminderModel(String petId, String petName, String title, String date, String time, String type, String repeatRule) {
        this.petId = petId;
        this.petName = petName;
        this.title = title;
        this.date = date;
        this.time = time;
        this.type = type;
        this.repeatRule = (repeatRule != null && !repeatRule.isEmpty()) ? repeatRule : "No repetir";
        this.completed = false;
        this.completedDates = new ArrayList<>();
    }

    public boolean isRepeating() {
        return repeatRule != null && !repeatRule.isEmpty() && !"No repetir".equalsIgnoreCase(repeatRule);
    }

    public boolean isCompletedOnDate(String targetDate) {
        if (isRepeating()) {
            return completedDates != null && completedDates.contains(targetDate);
        }
        return completed;
    }

    public boolean appliesOnDate(Calendar targetCal) {
        if (date == null || date.isEmpty()) return false;

        String targetStr = targetCal.get(Calendar.DAY_OF_MONTH) + "/"
                + (targetCal.get(Calendar.MONTH) + 1) + "/"
                + targetCal.get(Calendar.YEAR);

        if (date.trim().equals(targetStr)) return true;
        if (!isRepeating()) return false;

        try {
            SimpleDateFormat sdf = new SimpleDateFormat("d/M/yyyy", Locale.getDefault());
            Date startDate = sdf.parse(date.trim());
            Date checkDate = sdf.parse(targetStr);
            if (startDate == null || checkDate == null || checkDate.before(startDate)) {
                return false;
            }

            Calendar startCal = Calendar.getInstance();
            startCal.setTime(startDate);

            if ("Todos los días".equalsIgnoreCase(repeatRule)) {
                return true;
            } else if ("Cada semana".equalsIgnoreCase(repeatRule)) {
                return startCal.get(Calendar.DAY_OF_WEEK) == targetCal.get(Calendar.DAY_OF_WEEK);
            } else if ("Cada mes".equalsIgnoreCase(repeatRule)) {
                return startCal.get(Calendar.DAY_OF_MONTH) == targetCal.get(Calendar.DAY_OF_MONTH);
            }
        } catch (Exception ignored) {}
        return false;
    }

    // getters y setters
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
    public String getRepeatRule() { return repeatRule; }
    public void setRepeatRule(String repeatRule) { this.repeatRule = repeatRule; }
    public boolean isCompleted() { return completed; }
    public void setCompleted(boolean completed) { this.completed = completed; }
    public List<String> getCompletedDates() { return completedDates; }
    public void setCompletedDates(List<String> completedDates) { this.completedDates = completedDates; }
}