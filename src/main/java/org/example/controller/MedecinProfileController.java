package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.stage.Stage;
import org.example.dao.AppointmentDAO;
import org.example.dao.DoctorUnavailabilityDAO;
import org.example.model.DoctorUnavailability;
import org.example.dao.PatientDAO;
import org.example.dao.DoctorDAO;
import org.example.model.Appointment;
import org.example.model.Patient;
import org.example.model.Doctor;


import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;


public class MedecinProfileController {
    // Indisponibilités
@FXML private DatePicker datePickerUnavail;
@FXML private ComboBox<String> cmbUnavailType;
@FXML private ComboBox<String> cmbTimeStart;
@FXML private ComboBox<String> cmbTimeEnd;
@FXML private TextField txtUnavailReason;
@FXML private Label lblTimeStart;
@FXML private Label lblTimeEnd;

@FXML private TableView<DoctorUnavailability> tableUnavailability;
@FXML private TableColumn<DoctorUnavailability, String> colUnavailDate;
@FXML private TableColumn<DoctorUnavailability, String> colUnavailType;
@FXML private TableColumn<DoctorUnavailability, String> colUnavailTime;
@FXML private TableColumn<DoctorUnavailability, String> colUnavailReason;
@FXML private TableColumn<DoctorUnavailability, Void> colUnavailActions;

private final DoctorUnavailabilityDAO unavailabilityDAO = new DoctorUnavailabilityDAO();
private final ObservableList<DoctorUnavailability> unavailabilityList = FXCollections.observableArrayList();

    // Informations du médecin connecté
    @FXML private Label lblDoctorName;
    @FXML private Label lblDoctorId;
    @FXML private Label lblDoctorSpeciality;
    @FXML private Label lblDoctorPhone;
    @FXML private Label lblDoctorEmail;
    
    // Horaires de travail
    @FXML private TextField txtWorkDays;
    @FXML private TextField txtWorkHours;
    @FXML private Button btnUpdateSchedule;
    
    // Statistiques
    @FXML private Label lblTodayAppointments;
    @FXML private Label lblUpcomingAppointments;
    @FXML private Label lblTotalPatients;
    
    // Tableau des rendez-vous
    @FXML private TableView<Appointment> tableAppointments;
    @FXML private TableColumn<Appointment, String> colApptDate;
    @FXML private TableColumn<Appointment, String> colApptTime;
    @FXML private TableColumn<Appointment, String> colApptPatient;
    @FXML private TableColumn<Appointment, String> colApptStatus;
    @FXML private TableColumn<Appointment, Void> colApptActions;
    
    // Tableau des patients
    @FXML private TableView<Patient> tablePatients;
    @FXML private TableColumn<Patient, String> colPatientId;
    @FXML private TableColumn<Patient, String> colPatientName;
    @FXML private TableColumn<Patient, String> colPatientPhone;
    @FXML private TableColumn<Patient, String> colPatientEmail;
    
    // Filtres
    @FXML private ComboBox<String> cmbFilterAppointments;
    @FXML private TextField txtSearchPatient;
    
    // DAO
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();
    private final PatientDAO patientDAO = new PatientDAO();
    
    // Listes observables
    private final ObservableList<Appointment> appointmentList = FXCollections.observableArrayList();
    private final ObservableList<Patient> patientList = FXCollections.observableArrayList();
    
    // Médecin connecté
    private Doctor currentDoctor;

    @FXML
    public void initialize() {
        setupAppointmentTable();
        setupPatientTable();
        setupFilters();
        setupUnavailabilityTab(); // NOUVEAU
    }

    // ==================== INITIALISATION ====================
    
   
    // Modifier setCurrentDoctor pour charger les indisponibilités
    public void setCurrentDoctor(Doctor doctor) {
        this.currentDoctor = doctor;
        loadDoctorInfo();
        loadStatistics();
        loadAppointments();
        loadPatients();
        loadUnavailabilities(); // NOUVEAU
    }
    
    private void loadDoctorInfo() {
        lblDoctorName.setText(currentDoctor.getName());
        lblDoctorId.setText("ID: " + currentDoctor.getIdentifier());
        lblDoctorSpeciality.setText(currentDoctor.getSpeciality());
        lblDoctorPhone.setText("📞 " + currentDoctor.getPhone());
        lblDoctorEmail.setText("📧 " + currentDoctor.getEmail());
        
        // Charger les horaires actuels
        txtWorkDays.setText(currentDoctor.getWorkDays() != null ? currentDoctor.getWorkDays() : "");
        txtWorkHours.setText(currentDoctor.getWorkHours() != null ? currentDoctor.getWorkHours() : "");
    }
    
    // ==================== GESTION DES HORAIRES ====================
    
    @FXML
    private void onUpdateSchedule() {
        String workDays = txtWorkDays.getText();
        String workHours = txtWorkHours.getText();
        
        // Validation simple
        if (workDays == null || workDays.isBlank()) {
            showAlert("Erreur", "Veuillez saisir les jours de travail", Alert.AlertType.WARNING);
            return;
        }
        if (workHours == null || workHours.isBlank()) {
            showAlert("Erreur", "Veuillez saisir les heures de travail", Alert.AlertType.WARNING);
            return;
        }
        
        // Mettre à jour
        currentDoctor.setWorkDays(workDays);
        currentDoctor.setWorkHours(workHours);
        
        try {
            doctorDAO.update(currentDoctor);
            showAlert("Succès", "Horaires mis à jour avec succès !", Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            showAlert("Erreur", "Impossible de mettre à jour les horaires: " + e.getMessage(), 
                     Alert.AlertType.ERROR);
        }
    }
    
    // ==================== STATISTIQUES ====================
    
    private void loadStatistics() {
        String today = LocalDate.now().toString();
        
        // Rendez-vous du jour
        long todayAppts = appointmentDAO.findAll().stream()
            .filter(a -> a.getDoctorId().equals(currentDoctor.getIdentifier()))
            .filter(a -> a.getDate().equals(today))
            .filter(a -> !a.getStatus().equals("Annulé"))
            .count();
        
        // Rendez-vous à venir
        long upcomingAppts = appointmentDAO.findAll().stream()
            .filter(a -> a.getDoctorId().equals(currentDoctor.getIdentifier()))
            .filter(a -> LocalDate.parse(a.getDate()).isAfter(LocalDate.now()))
            .filter(a -> a.getStatus().equals("Programmé"))
            .count();
        
        // Nombre de patients uniques
        long totalPatients = appointmentDAO.findAll().stream()
            .filter(a -> a.getDoctorId().equals(currentDoctor.getIdentifier()))
            .map(Appointment::getPatientId)
            .distinct()
            .count();
        
        lblTodayAppointments.setText(String.valueOf(todayAppts));
        lblUpcomingAppointments.setText(String.valueOf(upcomingAppts));
        lblTotalPatients.setText(String.valueOf(totalPatients));
    }
    
    // ==================== TABLEAU DES RENDEZ-VOUS ====================
    
    private void setupAppointmentTable() {
        colApptDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colApptTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colApptPatient.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colApptStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Colonne actions
        colApptActions.setCellFactory(param -> new TableCell<>() {
            private final Button btnView = new Button("👁️");
            private final Button btnCancel = new Button("❌");
            private final HBox pane = new HBox(5, btnView, btnCancel);

            {
                btnView.setStyle("-fx-background-color: #3498db; -fx-text-fill: white; -fx-cursor: hand;");
                btnCancel.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
                pane.setAlignment(Pos.CENTER);

                btnView.setOnAction(event -> {
                    Appointment apt = getTableView().getItems().get(getIndex());
                    showAppointmentDetails(apt);
                });

                btnCancel.setOnAction(event -> {
                    Appointment apt = getTableView().getItems().get(getIndex());
                    cancelAppointment(apt);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : pane);
            }
        });
        
        tableAppointments.setItems(appointmentList);
    }
    
    private void loadAppointments() {
        // Charger tous les rendez-vous du médecin
        List<Appointment> appointments = appointmentDAO.findAll().stream()
            .filter(a -> a.getDoctorId().equals(currentDoctor.getIdentifier()))
            .filter(a -> !a.getStatus().equals("Annulé"))
            .sorted((a1, a2) -> {
                // Trier par date puis par heure
                int dateCompare = a1.getDate().compareTo(a2.getDate());
                if (dateCompare != 0) return dateCompare;
                return a1.getTime().compareTo(a2.getTime());
            })
            .collect(Collectors.toList());
        
        appointmentList.setAll(appointments);
    }
    
    private void showAppointmentDetails(Appointment apt) {
        Patient patient = patientDAO.findByIdentifier(apt.getPatientId());
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails du Rendez-vous");
        alert.setHeaderText("📅 Rendez-vous");
        alert.setContentText(
            "=== PATIENT ===\n" +
            "ID: " + apt.getPatientId() + "\n" +
            "Nom: " + (patient != null ? patient.getName() : "N/A") + "\n" +
            "Téléphone: " + (patient != null ? patient.getPhone() : "N/A") + "\n" +
            "\n=== RENDEZ-VOUS ===\n" +
            "Date: " + apt.getDate() + "\n" +
            "Heure: " + apt.getTime() + "\n" +
            "Statut: " + apt.getStatus()
        );
        alert.showAndWait();
    }
    
    private void cancelAppointment(Appointment apt) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Annuler le rendez-vous");
        confirm.setContentText("Êtes-vous sûr de vouloir annuler ce rendez-vous ?");

        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                apt.setStatus("Annulé");
                appointmentDAO.update(apt);
                loadAppointments();
                loadStatistics();
                showAlert("Succès", "Rendez-vous annulé avec succès", Alert.AlertType.INFORMATION);
            }
        });
    }
    
    // ==================== TABLEAU DES PATIENTS ====================
    
    private void setupPatientTable() {
        colPatientId.setCellValueFactory(new PropertyValueFactory<>("identifier"));
        colPatientName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPatientPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPatientEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        
        tablePatients.setItems(patientList);
        
        // Double-clic pour voir les détails
        tablePatients.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Patient selected = tablePatients.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showPatientDetails(selected);
                }
            }
        });
    }
    
    private void loadPatients() {
        // Récupérer les IDs uniques des patients qui ont eu des RDV avec ce médecin
        List<String> patientIds = appointmentDAO.findAll().stream()
            .filter(a -> a.getDoctorId().equals(currentDoctor.getIdentifier()))
            .map(Appointment::getPatientId)
            .distinct()
            .collect(Collectors.toList());
        
        // Charger les détails des patients
        List<Patient> patients = patientIds.stream()
            .map(patientDAO::findByIdentifier)
            .filter(p -> p != null)
            .collect(Collectors.toList());
        
        patientList.setAll(patients);
    }
    
    private void showPatientDetails(Patient patient) {
        // Compter les rendez-vous avec ce patient
        long appointmentCount = appointmentDAO.findAll().stream()
            .filter(a -> a.getDoctorId().equals(currentDoctor.getIdentifier()))
            .filter(a -> a.getPatientId().equals(patient.getIdentifier()))
            .count();
        
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails du Patient");
        alert.setHeaderText("👤 Informations complètes");
        alert.setContentText(
            "Identifiant: " + patient.getIdentifier() + "\n" +
            "Nom: " + patient.getName() + "\n" +
            "Date de naissance: " + patient.getBirthDate() + "\n" +
            "Sexe: " + patient.getSex() + "\n" +
            "Téléphone: " + patient.getPhone() + "\n" +
            "Email: " + patient.getEmail() + "\n" +
            "Adresse: " + patient.getAddress() + "\n" +
            "\n📊 Rendez-vous: " + appointmentCount
        );
        alert.showAndWait();
    }
    
    // ==================== FILTRES ====================
    
    private void setupFilters() {
        // Filtres pour les rendez-vous
        if (cmbFilterAppointments != null) {
            cmbFilterAppointments.getItems().addAll(
                "Tous", 
                "Aujourd'hui", 
                "Cette semaine", 
                "À venir"
            );
            cmbFilterAppointments.setValue("Tous");
            cmbFilterAppointments.setOnAction(e -> onFilterAppointments());
        }
    }
    
    @FXML
    private void onFilterAppointments() {
        String filter = cmbFilterAppointments.getValue();
        LocalDate today = LocalDate.now();
        
        List<Appointment> filtered = appointmentDAO.findAll().stream()
            .filter(a -> a.getDoctorId().equals(currentDoctor.getIdentifier()))
            .filter(a -> {
                LocalDate apptDate = LocalDate.parse(a.getDate());
                switch (filter) {
                    case "Aujourd'hui":
                        return apptDate.equals(today) && !a.getStatus().equals("Annulé");
                    case "Cette semaine":
                        LocalDate endOfWeek = today.plusDays(7);
                        return !apptDate.isBefore(today) && !apptDate.isAfter(endOfWeek) 
                               && !a.getStatus().equals("Annulé");
                    case "À venir":
                        return apptDate.isAfter(today) && a.getStatus().equals("Programmé");
                    default:
                        return !a.getStatus().equals("Annulé");
                }
            })
            .sorted((a1, a2) -> {
                int dateCompare = a1.getDate().compareTo(a2.getDate());
                if (dateCompare != 0) return dateCompare;
                return a1.getTime().compareTo(a2.getTime());
            })
            .collect(Collectors.toList());
        
        appointmentList.setAll(filtered);
    }
    
    @FXML
    private void onSearchPatient() {
        String query = txtSearchPatient.getText();
        if (query == null || query.isBlank()) {
            loadPatients();
            return;
        }
        
        String lowerQuery = query.toLowerCase();
        List<Patient> filtered = patientList.stream()
            .filter(p -> p.getName().toLowerCase().contains(lowerQuery) ||
                        p.getIdentifier().toLowerCase().contains(lowerQuery))
            .collect(Collectors.toList());
        
        patientList.setAll(filtered);
    }
    
    // ==================== NAVIGATION ====================
    
    @FXML
    private void onRefresh() {
        loadStatistics();
        loadAppointments();
        loadPatients();
    }
    
    @FXML
    private void onLogout() {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Déconnexion");
        confirm.setHeaderText("Êtes-vous sûr de vouloir vous déconnecter ?");
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
                    Parent root = loader.load();
                    
                    Stage stage = (Stage) lblDoctorName.getScene().getWindow();
                    stage.setScene(new Scene(root, 500, 650));
                    stage.setTitle("GRH - Connexion");
                    
                } catch (Exception e) {
                    e.printStackTrace();
                    showAlert("Erreur", "Impossible de se déconnecter", Alert.AlertType.ERROR);
                }
            }
        });
    }
    
    // ==================== UTILITAIRES ====================
    
    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }
    



    @FXML
   

    private void setupUnavailabilityTab() {
        // Types d'indisponibilité
        if (cmbUnavailType != null) {
            cmbUnavailType.getItems().addAll("Toute la journée", "Créneau horaire");
            cmbUnavailType.setValue("Toute la journée");
            cmbUnavailType.setOnAction(e -> onUnavailTypeChanged());
        }
        
        // Heures
        if (cmbTimeStart != null && cmbTimeEnd != null) {
            List<String> hours = List.of(
                "08:00", "08:30", "09:00", "09:30", "10:00", "10:30",
                "11:00", "11:30", "12:00", "14:00", "14:30", "15:00",
                "15:30", "16:00", "16:30", "17:00", "17:30", "18:00"
            );
            cmbTimeStart.getItems().addAll(hours);
            cmbTimeEnd.getItems().addAll(hours);
            
            // Désactiver par défaut
            cmbTimeStart.setDisable(true);
            cmbTimeEnd.setDisable(true);
            if (lblTimeStart != null) lblTimeStart.setDisable(true);
            if (lblTimeEnd != null) lblTimeEnd.setDisable(true);
        }
        
        // Table
        if (tableUnavailability != null) {
            colUnavailDate.setCellValueFactory(new PropertyValueFactory<>("date"));
            colUnavailType.setCellValueFactory(cellData -> {
                String type = cellData.getValue().isFullDay() ? "Toute la journée" : "Créneau horaire";
                return new javafx.beans.property.SimpleStringProperty(type);
            });
            colUnavailTime.setCellValueFactory(cellData -> {
                DoctorUnavailability u = cellData.getValue();
                String time = u.isFullDay() ? "-" : u.getTimeStart() + " à " + u.getTimeEnd();
                return new javafx.beans.property.SimpleStringProperty(time);
            });
            colUnavailReason.setCellValueFactory(new PropertyValueFactory<>("reason"));
            
            // Bouton supprimer
            colUnavailActions.setCellFactory(param -> new TableCell<>() {
                private final Button btnDelete = new Button("🗑️");
                
                {
                    btnDelete.setStyle("-fx-background-color: #e74c3c; -fx-text-fill: white; -fx-cursor: hand;");
                    btnDelete.setOnAction(event -> {
                        DoctorUnavailability unavail = getTableView().getItems().get(getIndex());
                        onDeleteUnavailability(unavail);
                    });
                }
                
                @Override
                protected void updateItem(Void item, boolean empty) {
                    super.updateItem(item, empty);
                    setGraphic(empty ? null : btnDelete);
                }
            });
            
            tableUnavailability.setItems(unavailabilityList);
        }
    }

    @FXML
    private void onUnavailTypeChanged() {
        boolean isPartial = "Créneau horaire".equals(cmbUnavailType.getValue());
        
        if (cmbTimeStart != null) cmbTimeStart.setDisable(!isPartial);
        if (cmbTimeEnd != null) cmbTimeEnd.setDisable(!isPartial);
        if (lblTimeStart != null) lblTimeStart.setDisable(!isPartial);
        if (lblTimeEnd != null) lblTimeEnd.setDisable(!isPartial);
    }

    @FXML
    private void onAddUnavailability() {
        // Validation
        if (datePickerUnavail.getValue() == null) {
            showAlert("Erreur", "Veuillez sélectionner une date", Alert.AlertType.WARNING);
            return;
        }
        
        String type = cmbUnavailType.getValue();
        String reason = txtUnavailReason.getText();
        
        if (reason == null || reason.isBlank()) {
            showAlert("Erreur", "Veuillez saisir une raison", Alert.AlertType.WARNING);
            return;
        }
        
        // Créer l'indisponibilité
        DoctorUnavailability unavail = new DoctorUnavailability();
        unavail.setDoctorId(currentDoctor.getIdentifier());
        unavail.setDate(datePickerUnavail.getValue().toString());
        unavail.setReason(reason);
        
        if ("Toute la journée".equals(type)) {
            unavail.setType("full_day");
        } else {
            // Créneau horaire
            if (cmbTimeStart.getValue() == null || cmbTimeEnd.getValue() == null) {
                showAlert("Erreur", "Veuillez sélectionner les horaires", Alert.AlertType.WARNING);
                return;
            }
            unavail.setType("partial");
            unavail.setTimeStart(cmbTimeStart.getValue());
            unavail.setTimeEnd(cmbTimeEnd.getValue());
        }
        
        // Sauvegarder
        try {
            unavailabilityDAO.insert(unavail);
            showAlert("Succès", "Indisponibilité ajoutée avec succès", Alert.AlertType.INFORMATION);
            
            // Réinitialiser le formulaire
            datePickerUnavail.setValue(null);
            txtUnavailReason.clear();
            cmbTimeStart.setValue(null);
            cmbTimeEnd.setValue(null);
            
            // Recharger la liste
            loadUnavailabilities();
            
        } catch (Exception e) {
            showAlert("Erreur", "Impossible d'ajouter l'indisponibilité: " + e.getMessage(), 
                    Alert.AlertType.ERROR);
        }
    }

    private void onDeleteUnavailability(DoctorUnavailability unavail) {
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmation");
        confirm.setHeaderText("Supprimer cette indisponibilité ?");
        confirm.setContentText(unavail.toString());
        
        confirm.showAndWait().ifPresent(response -> {
            if (response == ButtonType.OK) {
                unavailabilityDAO.delete(unavail.getId());
                loadUnavailabilities();
                showAlert("Succès", "Indisponibilité supprimée", Alert.AlertType.INFORMATION);
            }
        });
    }

    private void loadUnavailabilities() {
        List<DoctorUnavailability> list = unavailabilityDAO.findByDoctor(currentDoctor.getIdentifier());
        
        // Trier par date
        list.sort((u1, u2) -> u1.getDate().compareTo(u2.getDate()));
        
        unavailabilityList.setAll(list);
    }

}