package org.example.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.db.MongoDBClient;
import org.example.model.Doctor;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.eq;
import static com.mongodb.client.model.Filters.and;

public class DoctorDAO {

    private final MongoCollection<Document> col;

    public DoctorDAO() {
        MongoDatabase db = MongoDBClient.getInstance().getDatabase();
        col = db.getCollection("doctors");
    }

    public void insert(Doctor d) {
        Document doc = new Document()
                .append("identifier", d.getIdentifier())
                .append("name", d.getName())
                .append("speciality", d.getSpeciality())
                .append("phone", d.getPhone())
                .append("email", d.getEmail())
                .append("workDays", d.getWorkDays())
                .append("workHours", d.getWorkHours());
        col.insertOne(doc);
        d.setId(doc.getObjectId("_id"));
    }

    // ========== MÉTHODES D'AUTHENTIFICATION ==========
    
    /**
     * Authentifie un utilisateur (Admin ou Médecin)
     * @param identifier L'identifiant (ex: D1234)
     * @return Le Doctor si authentifié, null sinon
     */
    public Doctor authenticate(String identifier) {
        Document d = col.find(and(
                eq("identifier", identifier)
        )).first();
        
        if (d == null) return null;
        return docToDoctor(d);
    }
    
    /**
     * Vérifie si un identifiant existe déjà
     */
    public boolean identifierExists(String identifier) {
        return col.find(eq("identifier", identifier)).first() != null;
    }

    // ========== MÉTHODES EXISTANTES ==========

    public List<Doctor> findAll() {
        List<Doctor> list = new ArrayList<>();
        for (Document d : col.find()) {
            list.add(docToDoctor(d));
        }
        return list;
    }

    public Doctor findByIdentifier(String id) {
        Document d = col.find(eq("identifier", id)).first();
        if (d == null) return null;
        return docToDoctor(d);
    }

    public List<Doctor> findByNameOrSpeciality(String q) {
        List<Doctor> res = new ArrayList<>();
        if (q == null) q = "";
        String lower = q.toLowerCase();

        for (Document d : col.find()) {
            String name = d.getString("name");
            String spec = d.getString("speciality");
            if ((name != null && name.toLowerCase().contains(lower)) ||
                    (spec != null && spec.toLowerCase().contains(lower))) {
                res.add(docToDoctor(d));
            }
        }
        return res;
    }

    public void update(Doctor d) {
        Document update = new Document("$set", new Document()
                .append("name", d.getName())
                .append("speciality", d.getSpeciality())
                .append("phone", d.getPhone())
                .append("email", d.getEmail())
                .append("workDays", d.getWorkDays())
                .append("workHours", d.getWorkHours())
        );
        col.updateOne(eq("identifier", d.getIdentifier()), update);
    }

    public void delete(String identifier) {
        col.deleteOne(eq("identifier", identifier));
    }

    private Doctor docToDoctor(Document d) {
        Doctor x = new Doctor();
        x.setId(d.getObjectId("_id"));
        x.setIdentifier(d.getString("identifier"));
        x.setName(d.getString("name"));
        x.setSpeciality(d.getString("speciality"));
        x.setPhone(d.getString("phone"));
        x.setEmail(d.getString("email"));
        x.setWorkDays(d.getString("workDays"));
        x.setWorkHours(d.getString("workHours"));
        return x;
    }
}