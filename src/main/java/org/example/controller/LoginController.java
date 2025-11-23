package org.example.controller;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.stage.Stage;
import org.example.dao.DoctorDAO;
import org.example.model.Doctor;

public class LoginController {

    @FXML private TextField txtIdentifier;
    @FXML private PasswordField txtPassword;
    @FXML private ComboBox<String> cmbRole;
    @FXML private Button btnLogin;
    @FXML private Label lblError;

    private final DoctorDAO doctorDAO = new DoctorDAO();

    @FXML
    public void initialize() {
        // Remplir le ComboBox des rôles
        cmbRole.getItems().addAll("Admin", "Médecin");
        cmbRole.setValue("Médecin");
        
        // Cacher le message d'erreur au départ
        if (lblError != null) {
            lblError.setVisible(false);
        }
    }

    @FXML
    private void onLogin() {
        // Récupérer les données
        String identifier = txtIdentifier.getText();
        String selectedRole = cmbRole.getValue();

        // Validation
        if (identifier == null || identifier.isBlank()) {
            showError("Veuillez saisir un identifiant");
            return;
        }
        

        // Tentative d'authentification
        Doctor user = doctorDAO.authenticate(identifier);

        if (user == null) {
            showError("Identifiant ou mot de passe incorrect");
            return;
        }

        // Vérifier le rôle
        boolean isAdmin = user.isAdmin();
        if (selectedRole.equals("Admin") && !isAdmin) {
            showError("Cet identifiant n'est pas un compte Admin");
            return;
        }
        if (selectedRole.equals("Médecin") && isAdmin) {
            showError("Cet identifiant est un compte Admin, pas Médecin");
            return;
        }

        // Connexion réussie !
        System.out.println("✅ Connexion réussie : " + user.getName() + " (" + user.getSpeciality() + ")");
        
        // Redirection selon le rôle
        if (isAdmin) {
            redirectToDashboard(user);
        } else {
            redirectToMedecinProfile(user);
            
        }
    }

    private void redirectToDashboard(Doctor admin) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/dashboard.fxml"));
            Parent root = loader.load();
            
            // Passer l'utilisateur connecté au Dashboard
            DashboardController controller = loader.getController();
            controller.setCurrentUser(admin);
            
            // Changer de scène
            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.setScene(new Scene(root, 1000, 700));
            stage.setTitle("GRH - Dashboard Admin");
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors du chargement du dashboard");
        }
    }

    private void redirectToMedecinProfile(Doctor doctor) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/medcin-profile.fxml"));
            Parent root = loader.load();
            
            // Passer le médecin connecté à son profil
            MedecinProfileController controller = loader.getController();
            controller.setCurrentDoctor(doctor);
            
            // Changer de scène
            Stage stage = (Stage) btnLogin.getScene().getWindow();
            stage.setScene(new Scene(root, 900, 600));
            stage.setTitle("GRH - Profil Médecin : " + doctor.getName());
            
        } catch (Exception e) {
            e.printStackTrace();
            showError("Erreur lors du chargement du profil médecin");
        }
    }

    private void showError(String message) {
        if (lblError != null) {
            lblError.setText(message);
            lblError.setVisible(true);
        } else {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Erreur");
            alert.setHeaderText(null);
            alert.setContentText(message);
            alert.showAndWait();
        }
    }

    @FXML
    private void onCancel() {
        System.exit(0);
    }
}