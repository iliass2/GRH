package org.example.model;

import org.bson.types.ObjectId;

public class Appointment {
    private ObjectId id;
    private String patientId;   // identifier patient Pxxxx
    private String doctorId;    // identifier doctor Dxxxx
    private String date;        // YYYY-MM-DD
    private String time;        // HH:mm
    private String status;      // Programmé | Annulé | Terminé

    public Appointment() {}

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getPatientId() { return patientId; }
    public void setPatientId(String patientId) { this.patientId = patientId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTime() { return time; }
    public void setTime(String time) { this.time = time; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}
