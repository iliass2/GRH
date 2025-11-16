package org.example.dao;

import org.example.db.MongoDBClient;
import org.example.model.Patient;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;


import java.util.ArrayList;
import java.util.List;


import static com.mongodb.client.model.Filters.eq;


public class PatientDAO {
    private final MongoCollection<Document> col;


    public PatientDAO() {
        MongoDatabase db = MongoDBClient.getInstance().getDatabase();
        col = db.getCollection("patients");
    }


    public void insert(Patient p) {
        Document d = new Document()
                .append("identifier", p.getIdentifier())
                .append("name", p.getName())
                .append("birthDate", p.getBirthDate())
                .append("sex", p.getSex())
                .append("phone", p.getPhone())
                .append("email", p.getEmail())
                .append("address", p.getAddress());
        col.insertOne(d);
        p.setId(d.getObjectId("_id"));
    }


    public Patient findByIdentifier(String identifier) {
        Document d = col.find(eq("identifier", identifier)).first();
        if (d == null) return null;
        Patient p = new Patient();
        p.setId(d.getObjectId("_id"));
        p.setIdentifier(d.getString("identifier"));
        p.setName(d.getString("name"));
        p.setBirthDate(d.getString("birthDate"));
        p.setSex(d.getString("sex"));
        p.setPhone(d.getString("phone"));
        p.setEmail(d.getString("email"));
        p.setAddress(d.getString("address"));
        return p;
    }


    public List<Patient> findAll() {
        List<Patient> res = new ArrayList<>();
        for (Document d : col.find()) {
            Patient p = new Patient();
            p.setId(d.getObjectId("_id"));
            p.setIdentifier(d.getString("identifier"));
            p.setName(d.getString("name"));
            p.setBirthDate(d.getString("birthDate"));
            p.setSex(d.getString("sex"));
            p.setPhone(d.getString("phone"));
            p.setEmail(d.getString("email"));
            p.setAddress(d.getString("address"));
            res.add(p);
        }
        return res;
    }
    public List<Patient> findByNameContains(String q) {
        List<Patient> res = new ArrayList<>();
        String lower = q == null ? "" : q.toLowerCase();
        for (Document d : col.find()) {
            String name = d.getString("name");
            if (name != null && name.toLowerCase().contains(lower)) res.add(docToPatient(d));
        }
        return res;
    }
    public void deleteByIdentifier(String identifier) {
        col.deleteOne(eq("identifier", identifier));
    }
    public void update(Patient p) {
        Document update = new Document("$set", new Document()
                .append("name", p.getName())
                .append("birthDate", p.getBirthDate())
                .append("sex", p.getSex())
                .append("phone", p.getPhone())
                .append("email", p.getEmail())
                .append("address", p.getAddress())
        );
        col.updateOne(eq("identifier", p.getIdentifier()), update);
    }
    private Patient docToPatient(Document d) {
        Patient p = new Patient();
        p.setId(d.getObjectId("_id"));
        p.setIdentifier(d.getString("identifier"));
        p.setName(d.getString("name"));
        p.setBirthDate(d.getString("birthDate"));
        p.setSex(d.getString("sex"));
        p.setPhone(d.getString("phone"));
        p.setEmail(d.getString("email"));
        p.setAddress(d.getString("address"));
        return p;
    }

}
