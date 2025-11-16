package org.example.controller;
import org.example.dao.AppointmentDAO;
import org.example.model.Appointment;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;
import java.time.LocalDateTime;
import java.util.List;
public class AppointmentController {
    @FXML private TableView<Appointment> table;
    @FXML private TableColumn<Appointment, String> colPatient;
    @FXML private TableColumn<Appointment, String> colDoctor;
    @FXML private TableColumn<Appointment, LocalDateTime> colStart;
    @FXML private TableColumn<Appointment, LocalDateTime> colEnd;
    @FXML private TableColumn<Appointment, String> colStatus;


    private final AppointmentDAO dao = new AppointmentDAO();


    @FXML
    public void initialize() {
        colPatient.setCellValueFactory(new PropertyValueFactory<>("patientIdentifier"));
        colDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorId"));
        colStart.setCellValueFactory(new PropertyValueFactory<>("start"));
        colEnd.setCellValueFactory(new PropertyValueFactory<>("end"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        refresh();
    }


    private void refresh() {
// Simplified: load all appointments for demo
        List<Appointment> list = dao.findByDoctorAndDate("", "");
        table.setItems(FXCollections.observableArrayList(list));
    }


    @FXML
    public void onNew() {
        Appointment a = new Appointment();
        a.setPatientIdentifier("P123");
        a.setDoctorId("");
        a.setStart(LocalDateTime.now().plusDays(1));
        a.setEnd(LocalDateTime.now().plusDays(1).plusMinutes(30));
        a.setStatus("SCHEDULED");
        if (dao.isSlotAvailable(a.getDoctorId(), a.getStart(), a.getEnd())) {
            dao.insert(a);
        }
        refresh();
    }


    @FXML
    public void onCheck() {
// Could open dialog to check availability - left as exercise
    }
}
