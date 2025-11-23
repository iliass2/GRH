package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;

import javafx.scene.layout.GridPane;
import org.example.dao.AppointmentDAO;
import org.example.dao.PatientDAO;
import org.example.dao.DoctorDAO;

import org.example.model.Appointment;
import org.example.model.Patient;
import org.example.model.Doctor;

import java.util.List;
import java.util.Optional;

public class AppointmentController {

    @FXML private TextField searchField;
    @FXML private TableView<Appointment> table;
    @FXML private TableColumn<Appointment, String> colPatient;
    @FXML private TableColumn<Appointment, String> colDoctor;
    @FXML private TableColumn<Appointment, String> colDate;
    @FXML private TableColumn<Appointment, String> colTime;
    @FXML private TableColumn<Appointment, String> colStatus;

    private final AppointmentDAO dao = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();

    private final ObservableList<Appointment> list = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colPatient.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("patientId"));
        colDoctor.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("doctorId"));
        colDate.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("date"));
        colTime.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("time"));
        colStatus.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("status"));

        table.setItems(list);
        refresh();
    }

    private void refresh() {
        dao.autoMarkFinished();
        list.setAll(dao.findAll());
    }

    @FXML
    public void onSearch() {
        String q = searchField.getText();
        if (q == null || q.isBlank()) {
            refresh();
            return;
        }

        List<Appointment> res = dao.findAll().stream()
                .filter(a -> a.getDoctorId().contains(q)
                        || a.getDate().contains(q))
                .toList();

        list.setAll(res);
    }

    @FXML
    public void onNew() {
        Appointment a = openDialog(null);
        if (a != null) {
            if (!dao.isSlotAvailable(a.getDoctorId(), a.getDate(), a.getTime())) {
                alert("Créneau non disponible !");
                return;
            }

            a.setStatus("Programmé");
            dao.insert(a);
            refresh();
        }
    }

    @FXML
    public void onEdit() {
        Appointment a = table.getSelectionModel().getSelectedItem();
        if (a == null) {
            alert("Sélectionnez un rendez-vous.");
            return;
        }

        Appointment updated = openDialog(a);
        if (updated != null) {
            dao.update(updated);
            refresh();
        }
    }

    @FXML
    public void onCancel() {
        Appointment a = table.getSelectionModel().getSelectedItem();
        if (a == null) {
            alert("Sélectionnez un rendez-vous.");
            return;
        }
        a.setStatus("Annulé");
        dao.update(a);
        refresh();
    }

    private Appointment openDialog(Appointment base) {
        Dialog<Appointment> dialog = new Dialog<>();
        dialog.setTitle(base == null ? "Nouveau rendez-vous" : "Modifier rendez-vous");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        ComboBox<String> patientBox = new ComboBox<>();
        ComboBox<String> doctorBox = new ComboBox<>();
        TextField dateF = new TextField();
        TextField timeF = new TextField();
        ComboBox<String> statusBox = new ComboBox<>();

        patientDAO.findAll().forEach(p -> patientBox.getItems().add(p.getIdentifier()));
        doctorDAO.findAll().forEach(d -> doctorBox.getItems().add(d.getIdentifier()));

        statusBox.getItems().addAll("Programmé", "Annulé", "Terminé");

        dateF.setPromptText("YYYY-MM-DD");
        timeF.setPromptText("HH:mm");

        if (base != null) {
            patientBox.setValue(base.getPatientId());
            doctorBox.setValue(base.getDoctorId());
            dateF.setText(base.getDate());
            timeF.setText(base.getTime());
            statusBox.setValue(base.getStatus());
        }

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);

        grid.add(new Label("Patient"), 0, 0); grid.add(patientBox, 1, 0);
        grid.add(new Label("Médecin"), 0, 1); grid.add(doctorBox, 1, 1);
        grid.add(new Label("Date"), 0, 2); grid.add(dateF, 1, 2);
        grid.add(new Label("Heure"), 0, 3); grid.add(timeF, 1, 3);
        grid.add(new Label("Statut"), 0, 4); grid.add(statusBox, 1, 4);

        dialog.getDialogPane().setContent(grid);
        // ======== VALIDATION DES CHAMPS ========
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);

        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {

            StringBuilder errors = new StringBuilder();

            // Reset styles
            patientBox.setStyle("");
            doctorBox.setStyle("");
            dateF.setStyle("");
            timeF.setStyle("");
            statusBox.setStyle("");

            // Patient requis
            if (patientBox.getValue() == null || patientBox.getValue().isBlank()) {
                errors.append("Veuillez choisir un patient.\n");
                patientBox.setStyle("-fx-border-color: red;");
            }

            // Médecin requis
            if (doctorBox.getValue() == null || doctorBox.getValue().isBlank()) {
                errors.append("Veuillez choisir un médecin.\n");
                doctorBox.setStyle("-fx-border-color: red;");
            }

            // Date format YYYY-MM-DD
            if (!dateF.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
                errors.append("Format de date invalide (YYYY-MM-DD).\n");
                dateF.setStyle("-fx-border-color: red;");
            }

            // Heure format HH:mm
            if (!timeF.getText().matches("([01]\\d|2[0-3]):[0-5]\\d")) {
                errors.append("Format d'heure invalide (HH:mm).\n");
                timeF.setStyle("-fx-border-color: red;");
            }

            // Statut requis
            if (statusBox.getValue() == null || statusBox.getValue().isBlank()) {
                errors.append("Veuillez choisir un statut.\n");
                statusBox.setStyle("-fx-border-color: red;");
            }

            // Vérifier la disponibilité du créneau si nouveau RDV
            if (errors.isEmpty() && (base == null ||
                    !base.getDate().equals(dateF.getText()) ||
                    !base.getTime().equals(timeF.getText()))) {

                boolean available = dao.isSlotAvailable(
                        doctorBox.getValue(),
                        dateF.getText(),
                        timeF.getText()
                );

                if (!available) {
                    errors.append("Ce créneau n'est pas disponible pour ce médecin.\n");
                    dateF.setStyle("-fx-border-color: red;");
                    timeF.setStyle("-fx-border-color: red;");
                }
            }

            // Si erreurs → empêcher fermeture
            if (errors.length() > 0) {
                ev.consume();
                Alert a = new Alert(Alert.AlertType.ERROR);
                a.setTitle("Champs invalides");
                a.setHeaderText("Veuillez corriger les erreurs suivantes :");
                a.setContentText(errors.toString());
                a.showAndWait();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Appointment a = base == null ? new Appointment() : base;
                a.setPatientId(patientBox.getValue());
                a.setDoctorId(doctorBox.getValue());
                a.setDate(dateF.getText());
                a.setTime(timeF.getText());
                a.setStatus(statusBox.getValue());
                return a;
            }
            return null;
        });

        Optional<Appointment> res = dialog.showAndWait();
        return res.orElse(null);
    }

    private void alert(String s) {
        Alert a = new Alert(Alert.AlertType.WARNING);
        a.setHeaderText(null);
        a.setContentText(s);
        a.showAndWait();
    }
}
