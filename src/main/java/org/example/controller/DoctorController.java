package org.example.controller;

import org.example.dao.DoctorDAO;
import org.example.model.Doctor;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.List;

public class DoctorController {
    @FXML private TextField searchField;
    @FXML private TableView<Doctor> table;
    @FXML private TableColumn<Doctor, String> colId;
    @FXML private TableColumn<Doctor, String> colName;
    @FXML private TableColumn<Doctor, String> colSpec;

    private final DoctorDAO dao = new DoctorDAO();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colSpec.setCellValueFactory(new PropertyValueFactory<>("specialty"));
        refresh();
    }

    private void refresh() {
        List<Doctor> list = dao.findAll();
        table.setItems(FXCollections.observableArrayList(list));
    }

    @FXML
    public void onSearch() {
        String q = searchField.getText();
        if (q == null || q.isBlank()) { refresh(); return; }
        table.setItems(FXCollections.observableArrayList(dao.findAll().stream().filter(d -> d.getName().toLowerCase().contains(q.toLowerCase()) || d.getSpecialty().toLowerCase().contains(q.toLowerCase())).toList()));
    }

    @FXML
    public void onNew() {
        Doctor d = new Doctor();
        d.setName("Dr Exemple");
        d.setSpecialty("Généraliste");
        dao.insert(d);
        refresh();
    }
}

