package org.example.dao;

import org.example.db.MongoDBClient;
import org.example.model.Appointment;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.bson.types.ObjectId;


import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;


import static com.mongodb.client.model.Filters.eq;


public class AppointmentDAO {
    private final MongoCollection<Document> col;
    private final DateTimeFormatter fmt = DateTimeFormatter.ISO_LOCAL_DATE_TIME;


    public AppointmentDAO() {
        MongoDatabase db = MongoDBClient.getInstance().getDatabase();
        col = db.getCollection("appointments");
    }


    public void insert(Appointment a) {
        Document d = new Document()
                .append("patientIdentifier", a.getPatientIdentifier())
                .append("doctorId", a.getDoctorId())
                .append("start", a.getStart().format(fmt))
                .append("end", a.getEnd().format(fmt))
                .append("status", a.getStatus());
        col.insertOne(d);
        a.setId(d.getObjectId("_id"));
    }


    public List<Appointment> findByDoctorAndDate(String doctorId, String datePrefix) {
        List<Appointment> res = new ArrayList<>();
        for (Document d : col.find(eq("doctorId", doctorId))) {
            String start = d.getString("start");
            if (start.startsWith(datePrefix)) {
                Appointment a = new Appointment();
                a.setId(d.getObjectId("_id"));
                a.setPatientIdentifier(d.getString("patientIdentifier"));
                a.setDoctorId(d.getString("doctorId"));
                a.setStart(LocalDateTime.parse(d.getString("start"), fmt));
                a.setEnd(LocalDateTime.parse(d.getString("end"), fmt));
                a.setStatus(d.getString("status"));
                res.add(a);
            }
        }
        return res;
    }


    public boolean isSlotAvailable(String doctorId, LocalDateTime start, LocalDateTime end) {
        for (Document d : col.find(eq("doctorId", doctorId))) {
            LocalDateTime s = LocalDateTime.parse(d.getString("start"), fmt);
            LocalDateTime e = LocalDateTime.parse(d.getString("end"), fmt);
// check overlap
            if (start.isBefore(e) && end.isAfter(s) && !"CANCELLED".equals(d.getString("status"))) {
                return false;
            }
        }
        return true;
    }


    public void updateStatus(ObjectId id, String status) {
        col.updateOne(eq("_id", id), new Document("$set", new Document("status", status)));
    }
}