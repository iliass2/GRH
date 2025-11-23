package org.example.dao;

import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.db.MongoDBClient;
import org.example.model.Appointment;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

public class AppointmentDAO {

    private final MongoCollection<Document> col;

    public AppointmentDAO() {
        MongoDatabase db = MongoDBClient.getInstance().getDatabase();
        col = db.getCollection("appointments");
    }

    public void insert(Appointment a) {
        Document d = new Document()
                .append("patientId", a.getPatientId())
                .append("doctorId", a.getDoctorId())
                .append("date", a.getDate())
                .append("time", a.getTime())
                .append("status", a.getStatus());
        col.insertOne(d);
        a.setId(d.getObjectId("_id"));
    }

    public List<Appointment> findAll() {
        List<Appointment> list = new ArrayList<>();
        for (Document d : col.find()) {
            list.add(docToAppointment(d));
        }
        return list;
    }

    public boolean isSlotAvailable(String doctorId, String date, String time) {
    // 1. Vérifier si un RDV existe déjà
    Document d = col.find(and(
            eq("doctorId", doctorId),
            eq("date", date),
            eq("time", time),
            eq("status", "Programmé")
    )).first();

    if (d != null) {
        return false; // Créneau déjà pris
    }

    // 2. Vérifier si le médecin est indisponible (nouveau !)
    DoctorUnavailabilityDAO unavailDAO = new DoctorUnavailabilityDAO();
    boolean isDoctorAvailable = unavailDAO.isDoctorAvailable(doctorId, date, time);

    return isDoctorAvailable; // Disponible seulement si pas d'indisponibilité
}

    public void update(Appointment a) {
        Document update = new Document("$set", new Document()
                .append("patientId", a.getPatientId())
                .append("doctorId", a.getDoctorId())
                .append("date", a.getDate())
                .append("time", a.getTime())
                .append("status", a.getStatus())
        );
        col.updateOne(eq("_id", a.getId()), update);
    }

    public void delete(String id) {
        col.deleteOne(eq("_id", id));
    }

    public List<Appointment> findFutureByDoctor(String doctorId) {
        List<Appointment> res = new ArrayList<>();
        LocalDate now = LocalDate.now();

        for (Document d : col.find(eq("doctorId", doctorId))) {
            Appointment ap = docToAppointment(d);
            if (LocalDate.parse(ap.getDate()).isAfter(now) || ap.getDate().equals(now.toString())) {
                res.add(ap);
            }
        }
        return res;
    }

    public void autoMarkFinished() {
        LocalDate today = LocalDate.now();
        LocalTime now = LocalTime.now();

        for (Document d : col.find()) {
            Appointment ap = docToAppointment(d);

            LocalDate dAp = LocalDate.parse(ap.getDate());
            LocalTime tAp = LocalTime.parse(ap.getTime());

            if (dAp.isBefore(today) || (dAp.equals(today) && tAp.isBefore(now))) {
                d.put("status", "Terminé");
                col.replaceOne(eq("_id", d.getObjectId("_id")), d);
            }
        }
    }

    private Appointment docToAppointment(Document d) {
        Appointment a = new Appointment();
        a.setId(d.getObjectId("_id"));
        a.setPatientId(d.getString("patientId"));
        a.setDoctorId(d.getString("doctorId"));
        a.setDate(d.getString("date"));
        a.setTime(d.getString("time"));
        a.setStatus(d.getString("status"));
        return a;
    }
    public List<Appointment> findByDate(String date) {
        List<Appointment> list = new ArrayList<>();
        for (Document d : col.find(eq("date", date))) {
            list.add(docToAppointment(d));
        }
        return list;
    }
    public List<Appointment> findByDoctorAndDate(String doctorId, String date) {
        List<Appointment> list = new ArrayList<>();
        for (Document d : col.find(and(
                eq("doctorId", doctorId),
                eq("date", date)
        ))) {
            list.add(docToAppointment(d));
        }
        return list;
    }
    public List<String> getTakenSlots(String doctorId, String date) {
        List<String> times = new ArrayList<>();

        for (Document d : col.find(and(
                eq("doctorId", doctorId),
                eq("date", date)
        ))) {
            times.add(d.getString("time"));
        }

        return times;
    }

}
