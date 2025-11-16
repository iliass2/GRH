package org.example.dao;

import org.example.db.MongoDBClient;
import org.example.model.Doctor;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;


import java.util.ArrayList;
import java.util.List;


import static com.mongodb.client.model.Filters.eq;


public class DoctorDAO {
    private final MongoCollection<Document> col;


    public DoctorDAO() {
        MongoDatabase db = MongoDBClient.getInstance().getDatabase();
        col = db.getCollection("doctors");
    }


    public void insert(Doctor d) {
        Document doc = new Document()
                .append("name", d.getName())
                .append("specialty", d.getSpecialty())
                .append("phone", d.getPhone())
                .append("email", d.getEmail())
                .append("workSlots", d.getWorkSlots());
        col.insertOne(doc);
        d.setId(doc.getObjectId("_id"));
    }


    public List<Doctor> findAll() {
        List<Doctor> res = new ArrayList<>();
        for (Document d : col.find()) {
            Doctor doc = new Doctor();
            doc.setId(d.getObjectId("_id"));
            doc.setName(d.getString("name"));
            doc.setSpecialty(d.getString("specialty"));
            doc.setPhone(d.getString("phone"));
            doc.setEmail(d.getString("email"));
            doc.setWorkSlots((List<String>) d.get("workSlots"));
            res.add(doc);
        }
        return res;
    }


    public Doctor findById(String id) {
        Document d = col.find(eq("_id", new ObjectId(id))).first();
        if (d == null) return null;
        Doctor doc = new Doctor();
        doc.setId(d.getObjectId("_id"));
        doc.setName(d.getString("name"));
        doc.setSpecialty(d.getString("specialty"));
        doc.setPhone(d.getString("phone"));
        doc.setEmail(d.getString("email"));
        doc.setWorkSlots((List<String>) d.get("workSlots"));
        return doc;
    }
}