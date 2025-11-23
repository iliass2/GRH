package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.dao.PatientDAO;
import org.example.model.Patient;

import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
public class PatientController {
    @FXML private TextField searchField;
    @FXML private TableView<Patient> table;
    @FXML private TableColumn<Patient, String> colIdentifier;
    @FXML private TableColumn<Patient, String> colName;
    @FXML private TableColumn<Patient, String> colPhone;
    @FXML private TableColumn<Patient, String> colEmail;

    private final PatientDAO dao = new PatientDAO();
    private final ObservableList<Patient> list = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colIdentifier.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("identifier"));
        colName.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("email"));

        table.setItems(list);
        refresh();
    }

    private void refresh() {
        list.setAll(dao.findAll());
    }

    @FXML
    public void onSearch() {
        String q = searchField.getText();
        if (q == null || q.isBlank()) {
            refresh();
            return;
        }
        // try identifier exact match
        Patient p = dao.findByIdentifier(q);
        if (p != null) {
            list.setAll(p);
            return;
        }
        // else name contains
        List<Patient> found = dao.findByNameContains(q);
        list.setAll(found);
    }

    @FXML
    public void onNew() {
        Patient p = showPatientDialog(null);
        if (p != null) {
            // ensure unique identifier
            if (p.getIdentifier() == null || p.getIdentifier().isBlank()) {
                p.setIdentifier("P" + System.currentTimeMillis());
            }
            dao.insert(p);
            refresh();
            returnToDashboard();
        }
    }
    public void returnToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();
            
            // Récupérer le contrôleur et rafraîchir
            DashboardController controller = loader.getController();
            controller.onRefresh();
            
            // Obtenir le stage depuis n'importe quelle fenêtre ouverte
            Stage stage = null;
            
            // Essayer d'obtenir le stage depuis les fenêtres ouvertes
            for (javafx.stage.Window window : javafx.stage.Window.getWindows()) {
                if (window instanceof Stage && window.isShowing()) {
                    stage = (Stage) window;
                    break;
                }
            }
            
            // Si on a trouvé un stage, changer la scène
            if (stage != null) {
                stage.setScene(new Scene(root, 1000, 700));
                stage.setTitle("Gestionnaire de Rendez-vous Hospitaliers (GRH)");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            alertInfo("Erreur lors du retour au dashboard: " + e.getMessage());
        }
    }

    @FXML
    public void onEdit() {
        Patient selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alertInfo("Sélectionnez un patient à modifier.");
            return;
        }
        Patient updated = showPatientDialog(selected);
        if (updated != null) {
            dao.update(updated);
            refresh();
        }
    }

    @FXML
    public void onDelete() {
        Patient selected = table.getSelectionModel().getSelectedItem();
        if (selected == null) {
            alertInfo("Sélectionnez un patient à supprimer.");
            return;
        }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setTitle("Suppression");
        a.setHeaderText("Supprimer le patient " + selected.getName() + " ?");
        Optional<ButtonType> res = a.showAndWait();
        if (res.isPresent() && res.get() == ButtonType.OK) {
            dao.deleteByIdentifier(selected.getIdentifier());
            refresh();
        }
    }

    // crée et affiche un dialog pour créer/modifier un patient
    public Patient showPatientDialog(Patient p0) {
        Dialog<Patient> dialog = new Dialog<>();
        dialog.setTitle(p0 == null ? "Nouveau patient" : "Modifier patient");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField identifierField = new TextField();
        identifierField.setPromptText("Identifiant");
        TextField nameField = new TextField();
        nameField.setPromptText("Nom");
        TextField birthField = new TextField();
        birthField.setPromptText("Date de naissance (YYYY-MM-DD)");
        TextField sexField = new TextField();
        sexField.setPromptText("Sexe");
        TextField phoneField = new TextField();
        phoneField.setPromptText("Téléphone");
        TextField emailField = new TextField();
        emailField.setPromptText("Email");
        TextArea addressArea = new TextArea();
        addressArea.setPrefRowCount(3);
        addressArea.setPromptText("Adresse");

        if (p0 != null) {
            identifierField.setText(p0.getIdentifier());
            identifierField.setEditable(false); // clé métier non modifiable
            nameField.setText(p0.getName());
            birthField.setText(p0.getBirthDate());
            sexField.setText(p0.getSex());
            phoneField.setText(p0.getPhone());
            emailField.setText(p0.getEmail());
            addressArea.setText(p0.getAddress());
        }

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.add(new Label("Identifiant:"), 0, 0);
        grid.add(identifierField, 1, 0);
        grid.add(new Label("Nom:"), 0, 1);
        grid.add(nameField, 1, 1);
        grid.add(new Label("Naissance:"), 0, 2);
        grid.add(birthField, 1, 2);
        grid.add(new Label("Sexe:"), 0, 3);
        grid.add(sexField, 1, 3);
        grid.add(new Label("Téléphone:"), 0, 4);
        grid.add(phoneField, 1, 4);
        grid.add(new Label("Email:"), 0, 5);
        grid.add(emailField, 1, 5);
        grid.add(new Label("Adresse:"), 0, 6);
        grid.add(addressArea, 1, 6);

        dialog.getDialogPane().setContent(grid);

        // validation simple
        // ====== Validation avancée ======
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);

        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {

            StringBuilder errors = new StringBuilder();

            // Réinitialiser styles
            Stream.of(identifierField, nameField, birthField, sexField, phoneField, emailField)
                    .forEach(f -> f.setStyle(""));

            // Identifiant obligatoire si nouveau patient
            if (p0 == null && (identifierField.getText() == null || identifierField.getText().isBlank())) {
                errors.append("L'identifiant est requis.\n");
                identifierField.setStyle("-fx-border-color: red;");
            }

            if (nameField.getText() == null || nameField.getText().isBlank()) {
                errors.append("Le nom est requis.\n");
                nameField.setStyle("-fx-border-color: red;");
            }

            // Vérification date YYYY-MM-DD
            if (!birthField.getText().matches("\\d{4}-\\d{2}-\\d{2}")) {
                errors.append("Date de naissance invalide (format YYYY-MM-DD).\n");
                birthField.setStyle("-fx-border-color: red;");
            }

            // Vérification sexe (M/F)
            if (!sexField.getText().matches("[MFmf]")) {
                errors.append("Sexe invalide (M ou F).\n");
                sexField.setStyle("-fx-border-color: red;");
            }

            // Téléphone : 10 chiffres
            if (!phoneField.getText().matches("\\d{10}")) {
                errors.append("Téléphone invalide (10 chiffres).\n");
                phoneField.setStyle("-fx-border-color: red;");
            }

            // Email : regex simple
            if (!emailField.getText().matches("^(.+)@(.+)$")) {
                errors.append("Email invalide.\n");
                emailField.setStyle("-fx-border-color: red;");
            }

            // Adresse : au moins 5 caractères
            if (addressArea.getText().isBlank() || addressArea.getText().length() < 5) {
                errors.append("Adresse invalide.\n");
                addressArea.setStyle("-fx-border-color: red;");
            } else {
                addressArea.setStyle("");
            }

            if (errors.length() > 0) {
                ev.consume();
                alertInfo(errors.toString());
            }
        });


        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Patient p = p0 == null ? new Patient() : p0;
                p.setIdentifier(identifierField.getText());
                p.setName(nameField.getText());
                p.setBirthDate(birthField.getText());
                p.setSex(sexField.getText());
                p.setPhone(phoneField.getText());
                p.setEmail(emailField.getText());
                p.setAddress(addressArea.getText());
                return p;
            }
            return null;
        });

        Optional<Patient> result = dialog.showAndWait();
        return result.orElse(null);
    }

    private void alertInfo(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setTitle("Information");
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
