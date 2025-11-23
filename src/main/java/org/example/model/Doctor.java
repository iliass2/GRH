package org.example.model;

import org.bson.types.ObjectId;

public class Doctor {
    private ObjectId id;
    private String identifier; // Dxxxx
    private String name;
    private String speciality;
    private String phone;
    private String email;
    private String workDays;  // ex: "Lundi - Vendredi"
    private String workHours; // ex: "09:00 - 17:00"

    public Doctor() {}

    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }

    public String getIdentifier() { return identifier; }
    public void setIdentifier(String identifier) { this.identifier = identifier; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getSpeciality() { return speciality; }
    public void setSpeciality(String speciality) { this.speciality = speciality; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getWorkDays() { return workDays; }
    public void setWorkDays(String workDays) { this.workDays = workDays; }

    public String getWorkHours() { return workHours; }
    public void setWorkHours(String workHours) { this.workHours = workHours; }
    
    
    // Méthode utilitaire pour vérifier le rôle
    public boolean isAdmin() {
        return "Admin".equalsIgnoreCase(this.speciality);
    }
}
