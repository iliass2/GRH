package org.example.controller;

import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.GridPane;
import org.example.dao.DoctorDAO;
import org.example.model.Doctor;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import org.example.dao.DoctorDAO;
import org.example.model.Doctor;
import java.util.Optional;
// ... vos autres imports existants
import java.util.List;
import java.util.Optional;

public class DoctorController {

    @FXML private TextField searchField;
    @FXML private TableView<Doctor> table;
    @FXML private TableColumn<Doctor, String> colIdentifier;
    @FXML private TableColumn<Doctor, String> colName;
    @FXML private TableColumn<Doctor, String> colSpeciality;
    @FXML private TableColumn<Doctor, String> colPhone;
   
    private final DoctorDAO dao = new DoctorDAO();
    private final ObservableList<Doctor> list = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        colIdentifier.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("identifier"));
        colName.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("name"));
        colSpeciality.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("speciality"));
        colPhone.setCellValueFactory(new javafx.scene.control.cell.PropertyValueFactory<>("phone"));

        table.setItems(list);
        refresh();
    }

    private void refresh() {
        list.setAll(dao.findAll());
    }
       // Ajouter un attribut pour stocker le stage
    private Stage currentStage;

    // Ajouter un setter pour définir le stage
    public void setStage(Stage stage) {
        this.currentStage = stage;
    }
    private Stage dialogStage;

    public void setDialogStage(Stage stage) {
        this.dialogStage = stage;
    }


    public void onNew() {
        Doctor d = showDoctorDialog(null);
        if (d != null) {
            // ensure unique identifier
            if (d.getIdentifier() == null || d.getIdentifier().isBlank()) {
                d.setIdentifier("D" + System.currentTimeMillis());
            }
            dao.insert(d);
            refresh();
            // Fermer la fenêtre
            if (dialogStage != null) {
                dialogStage.close();
            }
            
           
        }
    }

    private void returnToDashboard() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashbord.fxml"));
            Parent root = loader.load();
            
            // Récupérer le contrôleur et rafraîchir
            DashboardController controller = loader.getController();
            controller.onRefresh();
            
            // Utiliser le stage stocké
            if (currentStage != null) {
                currentStage.setScene(new Scene(root, 1000, 700));
                currentStage.setTitle("Gestionnaire de Rendez-vous Hospitaliers (GRH)");
            }
            
        } catch (Exception e) {
            e.printStackTrace();
            alertInfo("Erreur lors du retour au dashboard: " + e.getMessage());
        }
    }
    private void alertInfo(String message) {
    Alert alert = new Alert(Alert.AlertType.INFORMATION);
    alert.setTitle("Information");
    alert.setHeaderText(null);
    alert.setContentText(message);
    alert.showAndWait();
}

    @FXML
    public void onSearch() {
        String q = searchField.getText();
        if (q == null || q.isBlank()) {
            refresh();
            return;
        }
        list.setAll(dao.findByNameOrSpeciality(q));
    }

    @FXML
    public void onNewD() {
        Doctor d = showDoctorDialog(null);
        if (d != null) {
            d.setIdentifier("D" + System.currentTimeMillis());
            dao.insert(d);
            refresh();
        }
    }

    @FXML
    public void onEdit() {
        Doctor d = table.getSelectionModel().getSelectedItem();
        if (d == null) {
            alert("Sélectionnez un médecin.");
            return;
        }
        Doctor updated = showDoctorDialog(d);
        if (updated != null) {
            dao.update(updated);
            refresh();
        }
    }

    @FXML
    public void onDelete() {
        Doctor d = table.getSelectionModel().getSelectedItem();
        if (d == null) {
            alert("Sélectionnez un médecin.");
            return;
        }
        Alert a = new Alert(Alert.AlertType.CONFIRMATION);
        a.setHeaderText("Supprimer " + d.getName() + " ?");
        Optional<ButtonType> r = a.showAndWait();
        if (r.isPresent() && r.get() == ButtonType.OK) {
            dao.delete(d.getIdentifier());
            refresh();
        }
    }

    public Doctor showDoctorDialog(Doctor d0) {
        Dialog<Doctor> dialog = new Dialog<>();
        dialog.setTitle(d0 == null ? "Nouveau médecin" : "Modifier médecin");
        dialog.getDialogPane().getButtonTypes().addAll(ButtonType.OK, ButtonType.CANCEL);

        TextField nameF = new TextField();
        nameF.setPromptText("Nom");

        TextField specF = new TextField();
        specF.setPromptText("Spécialité");

        TextField phoneF = new TextField();
        phoneF.setPromptText("Téléphone");

        TextField emailF = new TextField();
        emailF.setPromptText("Email");

        TextField daysF = new TextField();
        daysF.setPromptText("Jours de travail");

        TextField hoursF = new TextField();
        hoursF.setPromptText("Heures de travail");

        if (d0 != null) {
            nameF.setText(d0.getName());
            specF.setText(d0.getSpeciality());
            phoneF.setText(d0.getPhone());
            emailF.setText(d0.getEmail());
            daysF.setText(d0.getWorkDays());
            hoursF.setText(d0.getWorkHours());
        }

        GridPane grid = new GridPane();
        grid.setHgap(8);
        grid.setVgap(8);
        grid.add(new Label("Nom:"), 0, 0);
        grid.add(nameF, 1, 0);
        grid.add(new Label("Spécialité:"), 0, 1);
        grid.add(specF, 1, 1);
        grid.add(new Label("Téléphone:"), 0, 2);
        grid.add(phoneF, 1, 2);
        grid.add(new Label("Email:"), 0, 3);
        grid.add(emailF, 1, 3);
        grid.add(new Label("Jours:"), 0, 4);
        grid.add(daysF, 1, 4);
        grid.add(new Label("Heures:"), 0, 5);
        grid.add(hoursF, 1, 5);

        dialog.getDialogPane().setContent(grid);
        // ======== VALIDATION DES CHAMPS ========
        Button okButton = (Button) dialog.getDialogPane().lookupButton(ButtonType.OK);

        okButton.addEventFilter(javafx.event.ActionEvent.ACTION, ev -> {

            StringBuilder errors = new StringBuilder();

            // Réinitialiser les styles
            nameF.setStyle("");
            specF.setStyle("");
            phoneF.setStyle("");
            emailF.setStyle("");
            daysF.setStyle("");
            hoursF.setStyle("");

            // Nom requis
            if (nameF.getText().isBlank()) {
                errors.append("Le nom est obligatoire.\n");
                nameF.setStyle("-fx-border-color: red;");
            }

            // Spécialité requise
            if (specF.getText().isBlank()) {
                errors.append("La spécialité est obligatoire.\n");
                specF.setStyle("-fx-border-color: red;");
            }

            // Téléphone (10 chiffres)
            if (!phoneF.getText().matches("\\d{10}")) {
                errors.append("Téléphone invalide (10 chiffres).\n");
                phoneF.setStyle("-fx-border-color: red;");
            }

            // Email simple
            if (!emailF.getText().matches("^(.+)@(.+)$")) {
                errors.append("Email invalide.\n");
                emailF.setStyle("-fx-border-color: red;");
            }

            // Jours de travail
            if (daysF.getText().isBlank()) {
                errors.append("Veuillez saisir les jours de travail du médecin.\n");
                daysF.setStyle("-fx-border-color: red;");
            }

            // Heures de travail
            if (hoursF.getText().isBlank()) {
                errors.append("Veuillez saisir les heures de travail du médecin.\n");
                hoursF.setStyle("-fx-border-color: red;");
            }

            // S'il y a des erreurs : empêcher la fermeture du dialog
            if (errors.length() > 0) {
                ev.consume();
                Alert alert = new Alert(Alert.AlertType.ERROR);
                alert.setTitle("Champs invalides");
                alert.setHeaderText("Veuillez corriger les erreurs suivantes :");
                alert.setContentText(errors.toString());
                alert.showAndWait();
            }
        });

        dialog.setResultConverter(btn -> {
            if (btn == ButtonType.OK) {
                Doctor d = d0 == null ? new Doctor() : d0;
                d.setName(nameF.getText());
                d.setSpeciality(specF.getText());
                d.setPhone(phoneF.getText());
                d.setEmail(emailF.getText());
                d.setWorkDays(daysF.getText());
                d.setWorkHours(hoursF.getText());
                return d;
            }
            return null;
        });

        Optional<Doctor> res = dialog.showAndWait();
        return res.orElse(null);
    }

    private void alert(String msg) {
        Alert a = new Alert(Alert.AlertType.INFORMATION);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}
