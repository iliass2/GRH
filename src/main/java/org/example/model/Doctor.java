package org.example.model;

import org.bson.types.ObjectId;
import java.util.List;


public class Doctor {
    private ObjectId id;
    private String name;
    private String specialty;
    private String phone;
    private String email;
    private List<String> workSlots; // ex: ["MON-09:00-12:00", ...]


    public Doctor() {}


    // getters and setters
    public ObjectId getId() { return id; }
    public void setId(ObjectId id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }
    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }
    public List<String> getWorkSlots() { return workSlots; }
    public void setWorkSlots(List<String> workSlots) { this.workSlots = workSlots; }
}