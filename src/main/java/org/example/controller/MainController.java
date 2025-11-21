package org.example.controller;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Node;
import javafx.scene.layout.StackPane;
import java.io.IOException;
public class MainController {
    @FXML
    private StackPane contentPane;
    

    @FXML
    public void initialize() {
        showPatients();
    }
    @FXML
    public void showHome() {
        loadPane("/fxml/dashboard.fxml");  
        System.out.println("hhhhhhhhhhhhhhhhhhhhhhhhhh");// Au lieu de home.fxml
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
    public void showReports() {
        loadPane("/fxml/reports.fxml");
    }


    @FXML
    public void showAppointments() {
        loadPane("/fxml/appointments.fxml");
    }

    private void loadPane(String resource) {
        try {
            Node node = FXMLLoader.load(getClass().getResource(resource));
            contentPane.getChildren().setAll(node);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
    
}
