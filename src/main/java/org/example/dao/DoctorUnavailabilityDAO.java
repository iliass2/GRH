package org.example.dao;
import org.bson.types.ObjectId;
import com.mongodb.client.MongoCollection;
import com.mongodb.client.MongoDatabase;
import org.bson.Document;
import org.example.db.MongoDBClient;
import org.example.model.DoctorUnavailability;

import java.util.ArrayList;
import java.util.List;

import static com.mongodb.client.model.Filters.*;

public class DoctorUnavailabilityDAO {

    private final MongoCollection<Document> col;

    public DoctorUnavailabilityDAO() {
        MongoDatabase db = MongoDBClient.getInstance().getDatabase();
        col = db.getCollection("doctor_unavailability");
    }

    // Insérer une indisponibilité
    public void insert(DoctorUnavailability unavail) {
        Document d = new Document()
                .append("doctorId", unavail.getDoctorId())
                .append("date", unavail.getDate())
                .append("timeStart", unavail.getTimeStart())
                .append("timeEnd", unavail.getTimeEnd())
                .append("reason", unavail.getReason())
                .append("type", unavail.getType());
        col.insertOne(d);
        unavail.setId(d.getObjectId("_id"));
    }

    // Récupérer toutes les indisponibilités d'un médecin
    public List<DoctorUnavailability> findByDoctor(String doctorId) {
        List<DoctorUnavailability> list = new ArrayList<>();
        for (Document d : col.find(eq("doctorId", doctorId))) {
            list.add(docToUnavailability(d));
        }
        return list;
    }

    // Récupérer les indisponibilités d'un médecin pour une date donnée
    public List<DoctorUnavailability> findByDoctorAndDate(String doctorId, String date) {
        List<DoctorUnavailability> list = new ArrayList<>();
        for (Document d : col.find(and(
                eq("doctorId", doctorId),
                eq("date", date)
        ))) {
            list.add(docToUnavailability(d));
        }
        return list;
    }

    // Vérifier si un médecin est disponible à un créneau donné
    public boolean isDoctorAvailable(String doctorId, String date, String time) {
        // Récupérer les indisponibilités du médecin ce jour-là
        List<DoctorUnavailability> unavailabilities = findByDoctorAndDate(doctorId, date);

        for (DoctorUnavailability unavail : unavailabilities) {
            // Si indisponible toute la journée
            if (unavail.isFullDay()) {
                return false;
            }

            // Si indisponibilité partielle, vérifier si le créneau est concerné
            if (unavail.getTimeStart() != null && unavail.getTimeEnd() != null) {
                if (isTimeBetween(time, unavail.getTimeStart(), unavail.getTimeEnd())) {
                    return false;
                }
            }
        }

        return true; // Disponible
    }

    //Supprimer une indisponibilité
    public void delete(ObjectId id) {
        col.deleteOne(eq("_id", id));
    }

    // Supprimer toutes les indisponibilités passées d'un médecin
    public void deleteOldUnavailabilities(String doctorId, String beforeDate) {
        col.deleteMany(and(
                eq("doctorId", doctorId),
                lt("date", beforeDate)
        ));
    }

    // Conversion Document → DoctorUnavailability
    private DoctorUnavailability docToUnavailability(Document d) {
        DoctorUnavailability unavail = new DoctorUnavailability();
        unavail.setId(d.getObjectId("_id"));
        unavail.setDoctorId(d.getString("doctorId"));
        unavail.setDate(d.getString("date"));
        unavail.setTimeStart(d.getString("timeStart"));
        unavail.setTimeEnd(d.getString("timeEnd"));
        unavail.setReason(d.getString("reason"));
        unavail.setType(d.getString("type"));
        return unavail;
    }

    // Utilitaire : vérifier si une heure est dans un intervalle
    private boolean isTimeBetween(String time, String start, String end) {
        return time.compareTo(start) >= 0 && time.compareTo(end) <= 0;
    }
}