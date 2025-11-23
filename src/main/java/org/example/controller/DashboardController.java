package org.example.controller;

import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.HBox;
import java.io.IOException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.geometry.Pos;
import org.example.dao.AppointmentDAO;
import org.example.dao.PatientDAO;
import org.example.dao.DoctorDAO;
import org.example.model.Appointment;
import org.example.model.Patient;
import org.example.model.Doctor;
import org.example.controller.MainController;        
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.stream.Collectors;
import javafx.stage.Stage;
import javafx.stage.Modality;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.fxml.FXMLLoader;

public class DashboardController {

    // Labels statistiques
    @FXML private Label lblDate;
    @FXML private Label lblTime;
    @FXML private Label lblTotalPatients;
    @FXML private Label lblTotalDoctors;
    @FXML private Label lblTodayAppointments;
    @FXML private Label lblUpcomingAppointments;

    // Formulaire réservation - Composants principaux
    @FXML private ComboBox<String> cmbPatient;
    @FXML private ComboBox<String> cmbSpecialty;
    @FXML private ComboBox<String> cmbDoctor;
    @FXML private DatePicker datePickerRdv;
    @FXML private ComboBox<String> cmbTime;
    
    // Composants de disponibilité et filtres
    @FXML private VBox vboxDoctorSelection;
    @FXML private VBox vboxDoctorInfo;
    @FXML private VBox vboxSummary;
    @FXML private HBox hboxNoDoctors;
    @FXML private HBox hboxActiveFilters;
    
    // Labels d'information
    @FXML private Label lblAvailableDoctorsCount;
    @FXML private Label lblDoctorName;
    @FXML private Label lblDoctorSpecialty;
    @FXML private Label lblDoctorPhone;
    @FXML private Label lblProgressMessage;
    @FXML private Label lblActiveSpecialty;
    @FXML private Label lblNoDoctorsMessage;
    
    // Labels du résumé
    @FXML private Label lblSummaryPatient;
    @FXML private Label lblSummarySpecialty;
    @FXML private Label lblSummaryDate;
    @FXML private Label lblSummaryTime;
    @FXML private Label lblSummaryDoctor;
    
    // Boutons
    @FXML private Button btnBookAppointment;
    @FXML private Button btnClearSpecialty;

    // Recherche patient
    @FXML private TextField txtSearchPatient;

    // Tableau patients
    @FXML private TableView<Patient> tablePatients;
    @FXML private TableColumn<Patient, String> colPatientId;
    @FXML private TableColumn<Patient, String> colPatientName;
    @FXML private TableColumn<Patient, String> colPatientPhone;
    @FXML private TableColumn<Patient, String> colPatientEmail;

    // Tableau rendez-vous
    @FXML private TableView<Appointment> tableAppointments;
    @FXML private TableColumn<Appointment, String> colApptPatient;
    @FXML private TableColumn<Appointment, String> colApptDoctor;
    @FXML private TableColumn<Appointment, String> colApptDate;
    @FXML private TableColumn<Appointment, String> colApptTime;
    @FXML private TableColumn<Appointment, String> colApptStatus;
    @FXML private TableColumn<Appointment, Void> colApptActions;

    // Recherche médecin
    @FXML private TextField txtSearchDoctor;

    // Tableau médecins
    @FXML private TableView<Doctor> tableDoctors;
    @FXML private TableColumn<Doctor, String> colDoctorId;
    @FXML private TableColumn<Doctor, String> colDoctorName;
    @FXML private TableColumn<Doctor, String> colDoctorSpeciality;
    @FXML private TableColumn<Doctor, String> colDoctorPhone;

    // DAO
    private final PatientDAO patientDAO = new PatientDAO();
    private final DoctorDAO doctorDAO = new DoctorDAO();
    private final AppointmentDAO appointmentDAO = new AppointmentDAO();

    // Listes observables
    private final ObservableList<Patient> patientList = FXCollections.observableArrayList();
    private final ObservableList<Appointment> appointmentList = FXCollections.observableArrayList();
    private final ObservableList<Doctor> doctorList = FXCollections.observableArrayList();
    
    // Variables pour le système de disponibilité
    private LocalDate selectedDate;
    private String selectedTime;
    private String selectedSpecialty = null;
    private List<Doctor> allDoctors;
    private List<Doctor> availableDoctors;

    @FXML
    public void initialize() {
        setupDateTime();
        setupPatientTable();
        setupDoctorTable();
        setupAppointmentTable();
        loadComboBoxes();
        loadStatistics();
        loadPatients();
        loadDoctors();
        loadTodayAppointments();
        setupBookingForm();
    }
    
    // ==================== SYSTÈME DE RÉSERVATION AVEC FILTRE SPÉCIALITÉ ====================
    
    private void setupBookingForm() {
        // Charger tous les médecins pour la disponibilité
        allDoctors = doctorDAO.findAll();
        
        // Configuration du ComboBox patient
        if (cmbPatient != null) {
            cmbPatient.setOnAction(e -> onPatientSelected());
        }
        
        // Configuration du ComboBox spécialité
        if (cmbSpecialty != null) {
            cmbSpecialty.setOnAction(e -> onSpecialtySelected());
            cmbSpecialty.setDisable(true);
            loadSpecialties();
        }
        
        // Configuration du DatePicker
        if (datePickerRdv != null) {
            datePickerRdv.setOnAction(e -> onDateSelected());
            datePickerRdv.setDisable(true);
        }
        
        // Configuration du ComboBox heure
        if (cmbTime != null) {
            cmbTime.setOnAction(e -> onTimeSelected());
            cmbTime.setDisable(true);
        }
        
        // Configuration du ComboBox médecin
        if (cmbDoctor != null) {
            cmbDoctor.setOnAction(e -> onDoctorSelected());
        }
        
        // Désactiver le bouton de réservation au départ
        if (btnBookAppointment != null) {
            btnBookAppointment.setDisable(true);
        }
        
        // Cacher les sections au départ
        if (vboxDoctorSelection != null) {
            vboxDoctorSelection.setVisible(false);
            vboxDoctorSelection.setManaged(false);
        }
        
        if (vboxDoctorInfo != null) {
            vboxDoctorInfo.setVisible(false);
            vboxDoctorInfo.setManaged(false);
        }
        
        if (vboxSummary != null) {
            vboxSummary.setVisible(false);
            vboxSummary.setManaged(false);
        }
        
        if (hboxNoDoctors != null) {
            hboxNoDoctors.setVisible(false);
            hboxNoDoctors.setManaged(false);
        }
        
        if (hboxActiveFilters != null) {
            hboxActiveFilters.setVisible(false);
            hboxActiveFilters.setManaged(false);
        }
    }
    
    private void loadSpecialties() {
        if (cmbSpecialty == null) return;
        
        cmbSpecialty.getItems().clear();
        cmbSpecialty.getItems().add("Toutes les spécialités");
        
        // Récupérer toutes les spécialités uniques des médecins
        List<String> specialties = allDoctors.stream()
            .map(Doctor::getSpeciality)
            .distinct()
            .sorted()
            .collect(Collectors.toList());
        
        cmbSpecialty.getItems().addAll(specialties);
        cmbSpecialty.setValue("Toutes les spécialités");
    }
    
    @FXML
    private void onPatientSelected() {
        if (cmbPatient.getValue() != null) {
            // Activer la sélection de spécialité
            if (cmbSpecialty != null) {
                cmbSpecialty.setDisable(false);
            }
            if (lblProgressMessage != null) {
                lblProgressMessage.setText("Choisissez une spécialité médicale (optionnel) puis la date");
            }
            resetFromSpecialty();
        }
    }
    
    @FXML
    private void onSpecialtySelected() {
        String specialty = cmbSpecialty.getValue();
        
        if (specialty != null && !specialty.equals("Toutes les spécialités")) {
            selectedSpecialty = specialty;
            
            // Afficher le filtre actif
            if (hboxActiveFilters != null) {
                hboxActiveFilters.setVisible(true);
                hboxActiveFilters.setManaged(true);
            }
            if (lblActiveSpecialty != null) {
                lblActiveSpecialty.setText(specialty);
                lblActiveSpecialty.setVisible(true);
                lblActiveSpecialty.setManaged(true);
            }
            if (btnClearSpecialty != null) {
                btnClearSpecialty.setVisible(true);
                btnClearSpecialty.setManaged(true);
            }
        } else {
            selectedSpecialty = null;
            if (hboxActiveFilters != null) {
                hboxActiveFilters.setVisible(false);
                hboxActiveFilters.setManaged(false);
            }
        }
        
        // Activer la date
        if (datePickerRdv != null) {
            datePickerRdv.setDisable(false);
        }
        if (lblProgressMessage != null) {
            if (selectedSpecialty != null) {
                lblProgressMessage.setText("Spécialité sélectionnée : " + selectedSpecialty + ". Choisissez la date.");
            } else {
                lblProgressMessage.setText("Sélectionnez la date du rendez-vous");
            }
        }
        
        resetFromDate();
    }
    
    @FXML
    private void onClearSpecialtyFilter() {
        selectedSpecialty = null;
        if (cmbSpecialty != null) {
            cmbSpecialty.setValue("Toutes les spécialités");
        }
        if (hboxActiveFilters != null) {
            hboxActiveFilters.setVisible(false);
            hboxActiveFilters.setManaged(false);
        }
        
        // Si date et heure sont déjà sélectionnées, recharger les médecins
        if (selectedDate != null && selectedTime != null) {
            loadAvailableDoctors();
        }
    }
    
    @FXML
    private void onDateSelected() {
        selectedDate = datePickerRdv.getValue();
        if (selectedDate != null) {
            if (cmbTime != null) {
                cmbTime.setDisable(false);
            }
            if (lblProgressMessage != null) {
                lblProgressMessage.setText("Choisissez l'heure du rendez-vous");
            }
            resetTime();
        }
    }
    
    @FXML
    private void onTimeSelected() {
        selectedTime = cmbTime.getValue();
        if (selectedTime != null && selectedDate != null) {
            loadAvailableDoctors();
        }
    }
    
    private void loadAvailableDoctors() {
        // Récupérer les médecins disponibles avec filtre par spécialité
        availableDoctors = getAvailableDoctors(selectedDate, selectedTime, selectedSpecialty);
        
        // Afficher la section des médecins disponibles
        if (vboxDoctorSelection != null) {
            vboxDoctorSelection.setVisible(true);
            vboxDoctorSelection.setManaged(true);
        }
        
        if (availableDoctors.isEmpty()) {
            // Aucun médecin disponible
            if (hboxNoDoctors != null) {
                hboxNoDoctors.setVisible(true);
                hboxNoDoctors.setManaged(true);
            }
            if (lblNoDoctorsMessage != null) {
                String message = "Veuillez choisir une autre date ou heure";
                if (selectedSpecialty != null) {
                    message = "Aucun " + selectedSpecialty + " disponible. Essayez une autre date, heure ou spécialité.";
                }
                lblNoDoctorsMessage.setText(message);
            }
            if (cmbDoctor != null) {
                cmbDoctor.setDisable(true);
                cmbDoctor.getItems().clear();
            }
            if (lblAvailableDoctorsCount != null) {
                lblAvailableDoctorsCount.setText("(0 médecins)");
            }
            if (lblProgressMessage != null) {
                lblProgressMessage.setText("Aucun médecin disponible à cet horaire");
            }
        } else {
            // Médecins disponibles
            if (hboxNoDoctors != null) {
                hboxNoDoctors.setVisible(false);
                hboxNoDoctors.setManaged(false);
            }
            if (cmbDoctor != null) {
                cmbDoctor.setDisable(false);
                cmbDoctor.getItems().clear();
                
                for (Doctor d : availableDoctors) {
                    cmbDoctor.getItems().add(
                        d.getIdentifier() + " - " + d.getName() + " (" + d.getSpeciality() + ")"
                    );
                }
            }
            
            if (lblAvailableDoctorsCount != null) {
                String countText = "(" + availableDoctors.size() + " médecin(s)";
                if (selectedSpecialty != null) {
                    countText += " - " + selectedSpecialty;
                }
                countText += ")";
                lblAvailableDoctorsCount.setText(countText);
            }
            if (lblProgressMessage != null) {
                lblProgressMessage.setText("Sélectionnez un médecin parmi ceux disponibles");
            }
        }
    }
    
    private List<Doctor> getAvailableDoctors(LocalDate date, String time, String specialty) {
        String dateStr = date.toString();
        
        return allDoctors.stream()
            .filter(doctor -> {
                // Filtre par spécialité si sélectionnée
                if (specialty != null && !specialty.isEmpty()) {
                    if (!doctor.getSpeciality().equalsIgnoreCase(specialty)) {
                        return false;
                    }
                }
                // Filtre par disponibilité
                return appointmentDAO.isSlotAvailable(doctor.getIdentifier(), dateStr, time);
            })
            .collect(Collectors.toList());
    }
    
    @FXML
    private void onDoctorSelected() {
        if (cmbDoctor.getValue() != null) {
            // Extraire l'identifiant du médecin
            String doctorId = cmbDoctor.getValue().split(" - ")[0];
            Doctor selectedDoctor = availableDoctors.stream()
                .filter(d -> d.getIdentifier().equals(doctorId))
                .findFirst()
                .orElse(null);
            
            if (selectedDoctor != null) {
                // Afficher les informations du médecin
                if (vboxDoctorInfo != null) {
                    vboxDoctorInfo.setVisible(true);
                    vboxDoctorInfo.setManaged(true);
                }
                if (lblDoctorName != null) {
                    lblDoctorName.setText(selectedDoctor.getName());
                }
                if (lblDoctorSpecialty != null) {
                    lblDoctorSpecialty.setText(selectedDoctor.getSpeciality());
                }
                if (lblDoctorPhone != null) {
                    lblDoctorPhone.setText("📞 " + selectedDoctor.getPhone());
                }
                
                // Afficher le résumé
                updateSummary();
                
                // Activer le bouton de réservation
                if (btnBookAppointment != null) {
                    btnBookAppointment.setDisable(false);
                }
                if (lblProgressMessage != null) {
                    lblProgressMessage.setText("Vérifiez le résumé et confirmez la réservation");
                }
            }
        }
    }
    
    private void updateSummary() {
        if (vboxSummary != null) {
            vboxSummary.setVisible(true);
            vboxSummary.setManaged(true);
        }
        
        String patientInfo = cmbPatient.getValue() != null ? cmbPatient.getValue() : "-";
        String doctorInfo = cmbDoctor.getValue() != null ? cmbDoctor.getValue() : "-";
        String specialtyInfo = selectedSpecialty != null ? selectedSpecialty : "Toutes spécialités";
        
        if (lblSummaryPatient != null) {
            lblSummaryPatient.setText(patientInfo);
        }
        if (lblSummarySpecialty != null) {
            lblSummarySpecialty.setText(specialtyInfo);
        }
        if (lblSummaryDate != null && selectedDate != null) {
            lblSummaryDate.setText(selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")));
        }
        if (lblSummaryTime != null && selectedTime != null) {
            lblSummaryTime.setText(selectedTime);
        }
        if (lblSummaryDoctor != null) {
            lblSummaryDoctor.setText(doctorInfo);
        }
    }
    
    @FXML
    private void onResetForm() {
        if (cmbPatient != null) cmbPatient.setValue(null);
        if (cmbSpecialty != null) {
            cmbSpecialty.setValue("Toutes les spécialités");
            cmbSpecialty.setDisable(true);
        }
        if (datePickerRdv != null) {
            datePickerRdv.setValue(null);
            datePickerRdv.setDisable(true);
        }
        if (cmbTime != null) {
            cmbTime.setValue(null);
            cmbTime.setDisable(true);
        }
        if (cmbDoctor != null) {
            cmbDoctor.setValue(null);
            cmbDoctor.getItems().clear();
        }
        
        if (vboxDoctorSelection != null) {
            vboxDoctorSelection.setVisible(false);
            vboxDoctorSelection.setManaged(false);
        }
        if (vboxDoctorInfo != null) {
            vboxDoctorInfo.setVisible(false);
            vboxDoctorInfo.setManaged(false);
        }
        if (vboxSummary != null) {
            vboxSummary.setVisible(false);
            vboxSummary.setManaged(false);
        }
        if (hboxNoDoctors != null) {
            hboxNoDoctors.setVisible(false);
            hboxNoDoctors.setManaged(false);
        }
        if (hboxActiveFilters != null) {
            hboxActiveFilters.setVisible(false);
            hboxActiveFilters.setManaged(false);
        }
        
        if (btnBookAppointment != null) {
            btnBookAppointment.setDisable(true);
        }
        if (lblProgressMessage != null) {
            lblProgressMessage.setText("Veuillez sélectionner un patient pour commencer");
        }
        
        selectedDate = null;
        selectedTime = null;
        selectedSpecialty = null;
    }
    
    private void resetFromSpecialty() {
        if (cmbSpecialty != null) {
            cmbSpecialty.setValue("Toutes les spécialités");
        }
        selectedSpecialty = null;
        if (hboxActiveFilters != null) {
            hboxActiveFilters.setVisible(false);
            hboxActiveFilters.setManaged(false);
        }
        resetFromDate();
    }
    
    private void resetFromDate() {
        if (datePickerRdv != null) datePickerRdv.setValue(null);
        if (cmbTime != null) {
            cmbTime.setValue(null);
            cmbTime.setDisable(true);
        }
        resetDoctorSelection();
    }
    
    private void resetTime() {
        if (cmbTime != null) cmbTime.setValue(null);
        resetDoctorSelection();
    }
    
    private void resetDateAndTime() {
        resetFromSpecialty();
    }
    
    private void resetDoctorSelection() {
        if (cmbDoctor != null) {
            cmbDoctor.setValue(null);
            cmbDoctor.getItems().clear();
        }
        if (vboxDoctorSelection != null) {
            vboxDoctorSelection.setVisible(false);
            vboxDoctorSelection.setManaged(false);
        }
        if (vboxDoctorInfo != null) {
            vboxDoctorInfo.setVisible(false);
            vboxDoctorInfo.setManaged(false);
        }
        if (vboxSummary != null) {
            vboxSummary.setVisible(false);
            vboxSummary.setManaged(false);
        }
        if (btnBookAppointment != null) {
            btnBookAppointment.setDisable(true);
        }
    }
    
    // ==================== FIN SYSTÈME DE RÉSERVATION ====================

    private void setupDateTime() {
        LocalDateTime now = LocalDateTime.now();
        DateTimeFormatter dateFormatter = DateTimeFormatter.ofPattern("EEEE dd MMMM yyyy");
        DateTimeFormatter timeFormatter = DateTimeFormatter.ofPattern("HH:mm");
        
        lblDate.setText(now.format(dateFormatter));
        lblTime.setText(now.format(timeFormatter));

        // Mettre à jour l'heure chaque minute
        javafx.animation.Timeline timeline = new javafx.animation.Timeline(
            new javafx.animation.KeyFrame(
                javafx.util.Duration.seconds(60),
                event -> lblTime.setText(LocalDateTime.now().format(timeFormatter))
            )
        );
        timeline.setCycleCount(javafx.animation.Timeline.INDEFINITE);
        timeline.play();
    }
    
    private void setupDoctorTable() {
        colDoctorId.setCellValueFactory(new PropertyValueFactory<>("identifier"));
        colDoctorName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colDoctorSpeciality.setCellValueFactory(new PropertyValueFactory<>("speciality"));
        colDoctorPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        
        tableDoctors.setItems(doctorList);
        
        // Double-clic pour voir détails
        tableDoctors.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Doctor selected = tableDoctors.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showDoctorDetails(selected);
                }
            }
        });
    }

    private void loadDoctors() {
        doctorList.setAll(doctorDAO.findAll());
        allDoctors = doctorDAO.findAll();
    }

    @FXML
    private void onSearchDoctor() {
        String query = txtSearchDoctor.getText();
        if (query == null || query.isBlank()) {
            loadDoctors();
            return;
        }

        // Recherche par identifiant
        Doctor d = doctorDAO.findByIdentifier(query);
        if (d != null) {
            doctorList.setAll(d);
            return;
        }

        // Recherche par nom
        List<Doctor> found = doctorDAO.findByNameOrSpeciality(query);
        doctorList.setAll(found);
    }

    @FXML
    private void onAddDoctor() {
        try {
            DoctorController temp = new DoctorController();
            Doctor d = temp.showDoctorDialog(null);
            if (d != null) {
                DoctorDAO dao = new DoctorDAO();
                if (d.getIdentifier() == null || d.getIdentifier().isBlank()) {
                    d.setIdentifier("D" + System.currentTimeMillis());
                }
                dao.insert(d);
                onRefresh();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le formulaire: " + e.getMessage(), 
                    Alert.AlertType.ERROR);
        }
    }

    private void showDoctorDetails(Doctor doctor) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails du Médecin");
        alert.setHeaderText("Informations complètes");
        alert.setContentText(
            "Identifiant: " + doctor.getIdentifier() + "\n" +
            "Nom: " + doctor.getName() + "\n" +
            "Spécialité: " + doctor.getSpeciality() + "\n" +
            "Téléphone: " + doctor.getPhone() + "\n" +
            "Email: " + doctor.getEmail()
        );
        alert.showAndWait();
    }
    
    private void setupPatientTable() {
        colPatientId.setCellValueFactory(new PropertyValueFactory<>("identifier"));
        colPatientName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPatientPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPatientEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        
        tablePatients.setItems(patientList);
        
        // Double-clic pour voir détails
        tablePatients.setOnMouseClicked(event -> {
            if (event.getClickCount() == 2) {
                Patient selected = tablePatients.getSelectionModel().getSelectedItem();
                if (selected != null) {
                    showPatientDetails(selected);
                }
            }
        });
    }

    private void setupAppointmentTable() {
        colApptPatient.setCellValueFactory(new PropertyValueFactory<>("patientId"));
        colApptDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorId"));
        colApptDate.setCellValueFactory(new PropertyValueFactory<>("date"));
        colApptTime.setCellValueFactory(new PropertyValueFactory<>("time"));
        colApptStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        
        // Colonne avec boutons d'action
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

    private void loadComboBoxes() {
        // Charger les patients
        List<Patient> patients = patientDAO.findAll();
        if (cmbPatient != null) {
            cmbPatient.getItems().clear();
            for (Patient p : patients) {
                cmbPatient.getItems().add(p.getIdentifier() + " - " + p.getName());
            }
        }

        // Charger les heures
        if (cmbTime != null) {
            cmbTime.getItems().clear();
            cmbTime.getItems().addAll(
                "08:00", "08:30", "09:00", "09:30", "10:00", "10:30", 
                "11:00", "11:30", "12:00", "14:00", "14:30", "15:00", 
                "15:30", "16:00", "16:30", "17:00", "17:30", "18:00"
            );
        }
    }

    private void loadStatistics() {
        int totalPatients = patientDAO.findAll().size();
        int totalDoctors = doctorDAO.findAll().size();
        
        String today = LocalDate.now().toString();
        long todayAppts = appointmentDAO.findAll().stream()
            .filter(a -> a.getDate().equals(today))
            .filter(a -> !a.getStatus().equals("Annulé"))
            .count();
        
        long upcomingAppts = appointmentDAO.findAll().stream()
            .filter(a -> LocalDate.parse(a.getDate()).isAfter(LocalDate.now()))
            .filter(a -> a.getStatus().equals("Programmé"))
            .count();

        lblTotalPatients.setText(String.valueOf(totalPatients));
        lblTotalDoctors.setText(String.valueOf(totalDoctors));
        lblTodayAppointments.setText(String.valueOf(todayAppts));
        lblUpcomingAppointments.setText(String.valueOf(upcomingAppts));
    }

    private void loadPatients() {
        patientList.setAll(patientDAO.findAll());
    }

    private void loadTodayAppointments() {
        String today = LocalDate.now().toString();
        List<Appointment> todayAppts = appointmentDAO.findAll().stream()
            .filter(a -> a.getDate().equals(today))
            .filter(a -> !a.getStatus().equals("Annulé"))
            .collect(Collectors.toList());
        appointmentList.setAll(todayAppts);
    }

    @FXML
    private void onSearchPatient() {
        String query = txtSearchPatient.getText();
        if (query == null || query.isBlank()) {
            loadPatients();
            return;
        }

        // Recherche par identifiant
        Patient p = patientDAO.findByIdentifier(query);
        if (p != null) {
            patientList.setAll(p);
            return;
        }

        // Recherche par nom
        List<Patient> found = patientDAO.findByNameContains(query);
        patientList.setAll(found);
    }

    @FXML
    private void onBookAppointment() {
        // Validation
        if (cmbPatient.getValue() == null || cmbDoctor.getValue() == null || 
            datePickerRdv.getValue() == null || cmbTime.getValue() == null) {
            showAlert("Erreur", "Veuillez remplir tous les champs", Alert.AlertType.WARNING);
            return;
        }

        // Extraire les IDs
        String patientId = cmbPatient.getValue().split(" - ")[0];
        String doctorId = cmbDoctor.getValue().split(" - ")[0];
        String date = datePickerRdv.getValue().toString();
        String time = cmbTime.getValue();

        // Double vérification de disponibilité
        if (!appointmentDAO.isSlotAvailable(doctorId, date, time)) {
            showAlert("Créneau Occupé", 
                     "Ce créneau n'est plus disponible. Veuillez réessayer.", 
                     Alert.AlertType.WARNING);
            onResetForm();
            return;
        }

        // Créer le rendez-vous
        Appointment apt = new Appointment();
        apt.setPatientId(patientId);
        apt.setDoctorId(doctorId);
        apt.setDate(date);
        apt.setTime(time);
        apt.setStatus("Programmé");

        appointmentDAO.insert(apt);

        String specialtyText = selectedSpecialty != null ? " - " + selectedSpecialty : "";
        showAlert("Succès", 
                 "Rendez-vous créé avec succès!\n\n" +
                 "Patient: " + cmbPatient.getValue() + "\n" +
                 "Médecin: " + cmbDoctor.getValue() + specialtyText + "\n" +
                 "Date: " + selectedDate.format(DateTimeFormatter.ofPattern("dd/MM/yyyy")) + "\n" +
                 "Heure: " + time,
                 Alert.AlertType.INFORMATION);

        // Réinitialiser le formulaire
        onResetForm();

        // Rafraîchir
        onRefresh();
    }

    @FXML
    private void onFilterAll() {
        appointmentList.setAll(appointmentDAO.findAll().stream()
            .filter(a -> !a.getStatus().equals("Annulé"))
            .collect(Collectors.toList()));
    }

    @FXML
    private void onFilterToday() {
        loadTodayAppointments();
    }

    @FXML
    private void onFilterWeek() {
        LocalDate today = LocalDate.now();
        LocalDate endOfWeek = today.plusDays(7);
        
        List<Appointment> weekAppts = appointmentDAO.findAll().stream()
            .filter(a -> {
                LocalDate apptDate = LocalDate.parse(a.getDate());
                return !apptDate.isBefore(today) && !apptDate.isAfter(endOfWeek);
            })
            .filter(a -> !a.getStatus().equals("Annulé"))
            .collect(Collectors.toList());
        
        appointmentList.setAll(weekAppts);
    }

    @FXML
    public void onRefresh() {
        loadStatistics();
        loadPatients();
        loadDoctors();
        loadTodayAppointments();
        loadComboBoxes();
    }

    @FXML
    private void onViewPatients() {
        System.out.println("Navigation vers Patients");
    }

    @FXML
    private void onViewDoctors() {
        System.out.println("Navigation vers Médecins");
    }

    @FXML
    private void onViewAllAppointments() {
        System.out.println("Navigation vers Rendez-vous");
    }

    @FXML
    private void onAddPatient() {
        try {
            PatientController temp = new PatientController();
            Patient d = temp.showPatientDialog(null);
            if (d != null) {
                PatientDAO dao = new PatientDAO();
                if (d.getIdentifier() == null || d.getIdentifier().isBlank()) {
                    d.setIdentifier("P" + System.currentTimeMillis());
                }
                dao.insert(d);
                onRefresh();
            }
        } catch (Exception e) {
            e.printStackTrace();
            showAlert("Erreur", "Impossible d'ouvrir le formulaire: " + e.getMessage(), 
                    Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void onViewAppointmentDetails() {
        Appointment selected = tableAppointments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection", "Veuillez sélectionner un rendez-vous", Alert.AlertType.WARNING);
            return;
        }
        showAppointmentDetails(selected);
    }

    @FXML
    private void onEditAppointment() {
        Appointment selected = tableAppointments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection", "Veuillez sélectionner un rendez-vous", Alert.AlertType.WARNING);
            return;
        }
        showAlert("Fonction", "Modifier le rendez-vous: " + selected.getPatientId(), Alert.AlertType.INFORMATION);
    }

    @FXML
    private void onCancelAppointment() {
        Appointment selected = tableAppointments.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showAlert("Sélection", "Veuillez sélectionner un rendez-vous", Alert.AlertType.WARNING);
            return;
        }
        cancelAppointment(selected);
    }

    private void showPatientDetails(Patient patient) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails du Patient");
        alert.setHeaderText("Informations complètes");
        alert.setContentText(
            "Identifiant: " + patient.getIdentifier() + "\n" +
            "Nom: " + patient.getName() + "\n" +
            "Date de naissance: " + patient.getBirthDate() + "\n" +
            "Sexe: " + patient.getSex() + "\n" +
            "Téléphone: " + patient.getPhone() + "\n" +
            "Email: " + patient.getEmail() + "\n" +
            "Adresse: " + patient.getAddress()
        );
        alert.showAndWait();
    }

    private void showAppointmentDetails(Appointment apt) {
        Patient patient = patientDAO.findByIdentifier(apt.getPatientId());
        Doctor doctor = doctorDAO.findByIdentifier(apt.getDoctorId());

        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle("Détails du Rendez-vous");
        alert.setHeaderText("📅 Informations complètes");
        alert.setContentText(
            "=== PATIENT ===\n" +
            "ID: " + apt.getPatientId() + "\n" +
            "Nom: " + (patient != null ? patient.getName() : "N/A") + "\n" +
            "\n=== MÉDECIN ===\n" +
            "ID: " + apt.getDoctorId() + "\n" +
            "Nom: " + (doctor != null ? doctor.getName() : "N/A") + "\n" +
            "Spécialité: " + (doctor != null ? doctor.getSpeciality() : "N/A") + "\n" +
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
                onRefresh();
                showAlert("Succès", "Rendez-vous annulé avec succès", Alert.AlertType.INFORMATION);
            }
        });
    }

    private void showAlert(String title, String content, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(content);
        alert.showAndWait();
    }

    public MainController mainController;
    
    public void setMainController(MainController mainController) {
        this.mainController = mainController;
    }  
    @FXML
    private void onLogout() {
         loadPane("/fxml/Login.fxml");
    } 
    
    @FXML
    public void showPatients() {
        loadPane("/fxml/patients.fxml");
    }
    
    @FXML
    public void showDoctors() {
        loadPane("/fxml/doctors.fxml");
    }
    
    @FXML
    public void showAppointments() {
        loadPane("/fxml/appointments.fxml");
    }
    private Doctor currentUser;
    
    public void setCurrentUser(Doctor user) {
        this.currentUser = user;
        System.out.println("👤 Utilisateur connecté : " + user.getName());
        // Vous pouvez afficher le nom dans l'interface si vous voulez
    }
    
    private StackPane contentPane;

    private void loadPane(String resource) {
        try {
            // Charger le FXML
            Parent root = FXMLLoader.load(getClass().getResource(resource));
            // Créer un nouveau Stage (fenêtre)
            Stage stage = new Stage();
            stage.setScene(new Scene(root));
            stage.setTitle("Nouvelle Fenêtre");
            stage.show();
            
            // Si vous voulez fermer la fenêtre actuelle (dashboard) :
            // ((Stage) contentPane.getScene().getWindow()).close();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}