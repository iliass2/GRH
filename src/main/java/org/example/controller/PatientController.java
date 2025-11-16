package org.example.controller;

import org.example.dao.PatientDAO;
import org.example.model.Patient;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class PatientController {
    @FXML private TextField searchField;
    @FXML private TableView<Patient> table;
    @FXML private TableColumn<Patient, String> colIdentifier;
    @FXML private TableColumn<Patient, String> colName;
    @FXML private TableColumn<Patient, String> colPhone;
    @FXML private TableColumn<Patient, String> colEmail;

    private final PatientDAO dao = new PatientDAO();

    @FXML
    public void initialize() {
        colIdentifier.setCellValueFactory(new PropertyValueFactory<>("identifier"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        refreshTable();
    }

    private void refreshTable() {
        List<Patient> all = dao.findAll();
        table.setItems(FXCollections.observableArrayList(all));
    }

    @FXML
    public void onSearch() {
        String q = searchField.getText();
        if (q == null || q.isBlank()) { refreshTable(); return; }
        Patient p = dao.findByIdentifier(q);
        if (p != null) {
            table.setItems(FXCollections.observableArrayList(List.of(p)));
        } else {
            // simple name search
            table.setItems(FXCollections.observableArrayList(dao.findAll().stream().filter(x -> x.getName().toLowerCase().contains(q.toLowerCase())).toList()));
        }
    }

    @FXML
    public void onNew() {
        // For brevity: open a dialog or another pane to add a patient. Implement as needed.
        Patient p = new Patient();
        p.setIdentifier("P" + System.currentTimeMillis());
        p.setName("Nom Exempel");
        p.setPhone("00000000");
        p.setEmail("ex@example.com");
        dao.insert(p);
        refreshTable();
    }
}
