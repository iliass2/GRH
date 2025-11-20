package org.example.controller;

import javafx.fxml.FXML;
import javafx.scene.control.DatePicker;
import javafx.scene.control.TextArea;
import org.example.dao.AppointmentDAO;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class ReportsController {

    @FXML
    private TextArea output;

    private AppointmentDAO appointmentDAO = new AppointmentDAO();
    @FXML
    private DatePicker datePicker;

    // 1 ─ Lister rendez-vous d’un jour donné
    @FXML
    private void listAppointmentsByDate() {

        if (datePicker.getValue() == null) {
            output.setText("Veuillez choisir une date !");
            return;
        }

        String date = datePicker.getValue().toString();

        var list = appointmentDAO.findByDate(date);

        output.setText("Rendez-vous du " + date + ":\n\n");
        list.forEach(a -> output.appendText(
                "- Heure: " + a.getTime() +
                        " | Patient: " + a.getPatientId() +
                        " | Docteur: " + a.getDoctorId() + "\n"
        ));
    }


    // 2 ─ Nombre RDV par médecin
    @FXML
    private void countByDoctor() {
        var list = appointmentDAO.findAll();

        Map<String, Long> counts = list.stream()
                .collect(Collectors.groupingBy(a -> a.getDoctorId(), Collectors.counting()));

        output.setText("Nombre de rendez-vous par médecin:\n\n");
        counts.forEach((doc, count) ->
                output.appendText("Médecin " + doc + " : " + count + "\n")
        );
    }

    // 3 ─ Patients avec visites fréquentes
    @FXML
    private void findFrequentPatients() {
        var list = appointmentDAO.findAll();

        Map<String, Long> counts = list.stream()
                .collect(Collectors.groupingBy(a -> a.getPatientId(), Collectors.counting()));

        output.setText("Patients avec plusieurs visites:\n\n");
        counts.entrySet().stream()
                .filter(e -> e.getValue() >= 3)
                .forEach(e ->
                        output.appendText("Patient " + e.getKey() + " : " + e.getValue() + " visites\n")
                );
    }

    // 4 ─ Créneaux disponibles
    @FXML
    private void showAvailableSlots() {

        if (datePicker.getValue() == null) {
            output.setText("Veuillez choisir une date !");
            return;
        }

        String date = datePicker.getValue().toString();
        String doctorId = "D001";  // plus tard => ComboBox médecin

        var taken = appointmentDAO.findByDoctorAndDate(doctorId, date)
                .stream()
                .map(a -> a.getTime())
                .toList();

        List<String> slots = List.of("09:00","10:00","11:00","12:00","14:00","15:00");

        output.setText("Créneaux disponibles pour " + date + ":\n\n");

        slots.stream()
                .filter(t -> !taken.contains(t))
                .forEach(t -> output.appendText(t + "\n"));
    }

}
