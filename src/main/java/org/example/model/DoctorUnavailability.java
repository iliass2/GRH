package org.example.model;

import org.bson.types.ObjectId;

public class DoctorUnavailability {
    private ObjectId id;
    private String doctorId;      // Ex: D0001
    private String date;          // Ex: 2024-11-25
    private String timeStart;     // Ex: 09:00 (null = toute la journée)
    private String timeEnd;       // Ex: 12:00 (null = toute la journée)
    private String reason;        // Ex: "Congé maladie", "Réunion", etc.
    private String type;          // "full_day" ou "partial"

    public DoctorUnavailability() {}

    // Getters et Setters
    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTimeStart() { return timeStart; }
    public void setTimeStart(String timeStart) { this.timeStart = timeStart; }

    public String getTimeEnd() { return timeEnd; }
    public void setTimeEnd(String timeEnd) { this.timeEnd = timeEnd; }

    public String getReason() { return reason; }
    public void setReason(String reason) { this.reason = reason; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    // Méthode utilitaire
    public boolean isFullDay() {
        return "full_day".equals(type) || (timeStart == null && timeEnd == null);
    }

    @Override
    public String toString() {
        if (isFullDay()) {
            return date + " - Toute la journée : " + reason;
        } else {
            return date + " de " + timeStart + " à " + timeEnd + " : " + reason;
        }
    }
}