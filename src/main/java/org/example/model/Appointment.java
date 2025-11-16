package org.example.model;

import org.bson.types.ObjectId;
import java.time.LocalDateTime;


public class Appointment {
    private ObjectId id;
    private String patientIdentifier; // link by identifier
    private String doctorId; // doctor ObjectId as string
    private LocalDateTime start;
    private LocalDateTime end;
    private String status; // SCHEDULED, COMPLETED, CANCELLED


    public Appointment() {}


    // getters and setters
    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }
    public String getPatientIdentifier() { return patientIdentifier; }
    public void setPatientIdentifier(String patientIdentifier) { this.patientIdentifier = patientIdentifier; }
    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }
    public LocalDateTime getStart() { return start; }
    public void setStart(LocalDateTime start) { this.start = start; }
    public LocalDateTime getEnd() { return end; }
    public void setEnd(LocalDateTime end) { this.end = end; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}