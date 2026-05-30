package com.healthcare.controllers;

import com.healthcare.config.DatabaseConfig;
import com.healthcare.models.Appointment;
import com.healthcare.models.Prescription;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.geometry.Pos;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

public class DoctorController extends BaseController {

    @FXML private AnchorPane rootPane;
    @FXML private HBox mainHBox;
    @FXML private VBox sidebar;
    @FXML private Label lblSidebarTitle;
    @FXML private Label lblDoctorName;
    @FXML private Label lblDoctorSpecialty;
    @FXML private Button btnToggleTheme;
    @FXML private Button btnSignOut;
    @FXML private StackPane contentStack;
    
    // Sidebar
    @FXML private Button btnNavSchedule;
    @FXML private Button btnNavConsult;
    
    // Panes
    @FXML private VBox paneSchedule;
    @FXML private VBox paneConsult;
    
    // Schedule Pane Widgets
    @FXML private Label lblScheduleStatus;
    @FXML private TableView<Appointment> tblAppointments;
    @FXML private TableColumn<Appointment, Integer> colApptId;
    @FXML private TableColumn<Appointment, String> colApptPatient;
    @FXML private TableColumn<Appointment, String> colApptDate;
    @FXML private TableColumn<Appointment, String> colApptStatus;
    @FXML private TableColumn<Appointment, String> colApptReason;
    
    @FXML private Label lblSelectedApptInfo;
    @FXML private DatePicker dpRescheduleDate;
    @FXML private TextField txtRescheduleTime;
    @FXML private Button btnRescheduleSubmit;
    @FXML private Button btnCancelSubmit;

    // Consultation Pane Widgets
    @FXML private Label lblConsultPatientName;
    @FXML private VBox vboxPatientHistory;
    @FXML private Label lblConsultStatus;
    @FXML private TextField txtConsultDiagnosis;
    @FXML private TextArea txtConsultMedicines;
    @FXML private TextArea txtConsultNotes;
    @FXML private TextField txtConsultBillAmount;
    @FXML private Button btnConsultSubmit;

    // Session Data
    private int currentUserId;
    private int currentDoctorId;
    private String currentUsername;
    private String specialty;
    
    private Appointment selectedAppointment;
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");

    @FXML
    public void initialize() {
        setupTableColumns();
        
        // Setup responsiveness listener
        rootPane.sceneProperty().addListener((obs, oldScene, newScene) -> {
            if (newScene != null) {
                newScene.widthProperty().addListener((o, oldVal, newVal) -> {
                    handleResponsiveLayout(newVal.doubleValue());
                });
                // Initial check
                javafx.application.Platform.runLater(() -> handleResponsiveLayout(newScene.getWidth()));
            }
        });
    }

    public void setDoctorSession(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = username;
        
        loadDoctorDetails();
        applyTheme(rootPane);
        refreshAllData();
    }

    private void handleResponsiveLayout(double width) {
        if (width < 760) {
            // Collapsed compact sidebar mode
            sidebar.setPrefWidth(70);
            lblSidebarTitle.setVisible(false);
            lblSidebarTitle.setManaged(false);
            lblDoctorName.setVisible(false);
            lblDoctorName.setManaged(false);
            lblDoctorSpecialty.setVisible(false);
            lblDoctorSpecialty.setManaged(false);
            
            btnNavSchedule.setText("📅");
            btnNavConsult.setText("🩺");
            btnToggleTheme.setText("🌓");
            btnSignOut.setText("🚪");
            
            btnNavSchedule.setAlignment(Pos.CENTER);
            btnNavConsult.setAlignment(Pos.CENTER);
            btnToggleTheme.setAlignment(Pos.CENTER);
            btnSignOut.setAlignment(Pos.CENTER);
        } else {
            // Expanded desktop sidebar mode
            sidebar.setPrefWidth(250);
            lblSidebarTitle.setVisible(true);
            lblSidebarTitle.setManaged(true);
            lblDoctorName.setVisible(true);
            lblDoctorName.setManaged(true);
            lblDoctorSpecialty.setVisible(true);
            lblDoctorSpecialty.setManaged(true);
            
            btnNavSchedule.setText("📅  Schedule & Appointments");
            btnNavConsult.setText("🩺  Patient Consultation");
            btnToggleTheme.setText("Theme");
            btnSignOut.setText("Sign Out");
            
            btnNavSchedule.setAlignment(Pos.CENTER_LEFT);
            btnNavConsult.setAlignment(Pos.CENTER_LEFT);
            btnToggleTheme.setAlignment(Pos.CENTER_LEFT);
            btnSignOut.setAlignment(Pos.CENTER_LEFT);
        }
    }

    private void loadDoctorDetails() {
        String sql = "SELECT * FROM doctors WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentDoctorId = rs.getInt("id");
                    specialty = rs.getString("specialty");
                    lblDoctorName.setText("Welcome, Dr. " + rs.getString("full_name"));
                    lblDoctorSpecialty.setText("ROLE: DOCTOR (" + specialty.toUpperCase() + ")");
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refreshAllData() {
        loadDoctorAppointments();
    }

    private void setupTableColumns() {
        colApptId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colApptPatient.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colApptDate.setCellValueFactory(cell -> {
            LocalDateTime dt = cell.getValue().getAppointmentDate();
            return new SimpleStringProperty(dt != null ? dt.format(formatter) : "");
        });
        colApptStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colApptReason.setCellValueFactory(new PropertyValueFactory<>("reason"));

        colApptId.prefWidthProperty().bind(tblAppointments.widthProperty().multiply(0.10));
        colApptPatient.prefWidthProperty().bind(tblAppointments.widthProperty().multiply(0.25));
        colApptDate.prefWidthProperty().bind(tblAppointments.widthProperty().multiply(0.20));
        colApptStatus.prefWidthProperty().bind(tblAppointments.widthProperty().multiply(0.15));
        colApptReason.prefWidthProperty().bind(tblAppointments.widthProperty().multiply(0.30));
    }

    private void loadDoctorAppointments() {
        ObservableList<Appointment> list = FXCollections.observableArrayList();
        String sql = "SELECT a.*, p.full_name AS pat_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "WHERE a.doctor_id = ? " +
                     "ORDER BY a.appointment_date ASC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentDoctorId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Appointment appt = new Appointment(
                        rs.getInt("id"),
                        rs.getInt("patient_id"),
                        rs.getInt("doctor_id"),
                        rs.getTimestamp("appointment_date").toLocalDateTime(),
                        rs.getString("status"),
                        rs.getString("reason")
                    );
                    appt.setPatientName(rs.getString("pat_name"));
                    list.add(appt);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        tblAppointments.setItems(list);
    }

    @FXML
    void handleApptTableSelection(MouseEvent event) {
        selectedAppointment = tblAppointments.getSelectionModel().getSelectedItem();
        if (selectedAppointment == null) return;
        
        lblSelectedApptInfo.setText("Reschedule Appointment ID " + selectedAppointment.getId() + " for " + selectedAppointment.getPatientName());
        dpRescheduleDate.setValue(selectedAppointment.getAppointmentDate().toLocalDate());
        txtRescheduleTime.setText(selectedAppointment.getAppointmentDate().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        
        // Populate patient consultation view properties automatically
        lblConsultPatientName.setText("Patient: " + selectedAppointment.getPatientName());
        loadPatientMedicalHistory(selectedAppointment.getPatientId());
    }

    @FXML
    void handleReschedule(ActionEvent event) {
        lblScheduleStatus.setVisible(false);
        if (selectedAppointment == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select an appointment from the table first.");
            return;
        }

        LocalDate newDate = dpRescheduleDate.getValue();
        String newTimeStr = txtRescheduleTime.getText().trim();
        
        if (newDate == null || newTimeStr.isEmpty()) {
            showAlert(AlertType.WARNING, "Incomplete Details", "Please select rescheduled date and time.");
            return;
        }

        try {
            LocalTime newTime = LocalTime.parse(newTimeStr);
            LocalDateTime newDateTime = LocalDateTime.of(newDate, newTime);
            
            String sql = "UPDATE appointments SET appointment_date = ?, status = 'RESCHEDULED' WHERE id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setTimestamp(1, Timestamp.valueOf(newDateTime));
                ps.setInt(2, selectedAppointment.getId());
                ps.executeUpdate();
                
                lblScheduleStatus.setText("Appointment " + selectedAppointment.getId() + " rescheduled successfully!");
                lblScheduleStatus.setVisible(true);
                
                refreshAllData();
            }
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Error", "Failed to reschedule: " + e.getMessage() + "\nEnsure time is in HH:MM format.");
        }
    }

    @FXML
    void handleCancel(ActionEvent event) {
        lblScheduleStatus.setVisible(false);
        if (selectedAppointment == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select an appointment from the table first.");
            return;
        }

        String sql = "UPDATE appointments SET status = 'CANCELLED' WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedAppointment.getId());
            ps.executeUpdate();
            
            lblScheduleStatus.setText("Appointment " + selectedAppointment.getId() + " cancelled successfully!");
            lblScheduleStatus.setVisible(true);
            
            refreshAllData();
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Error", "Failed to cancel appointment: " + e.getMessage());
        }
    }

    private void loadPatientMedicalHistory(int patientId) {
        vboxPatientHistory.getChildren().clear();
        String sql = "SELECT pr.*, d.full_name AS doc_name, a.appointment_date " +
                     "FROM prescriptions pr " +
                     "JOIN doctors d ON pr.doctor_id = d.id " +
                     "JOIN appointments a ON pr.appointment_id = a.id " +
                     "WHERE pr.patient_id = ? " +
                     "ORDER BY a.appointment_date DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            try (ResultSet rs = ps.executeQuery()) {
                boolean hasHistory = false;
                while (rs.next()) {
                    hasHistory = true;
                    VBox card = new VBox(5);
                    card.setStyle("-fx-background-color: -fx-bg-secondary; -fx-padding: 10px; -fx-background-radius: 6px; -fx-border-color: -fx-border-color-custom; -fx-border-width: 1px;");
                    
                    Label lblDate = new Label("Date: " + rs.getTimestamp("appointment_date").toLocalDateTime().format(formatter));
                    lblDate.setStyle("-fx-font-weight: bold; -fx-font-size: 12px;");
                    
                    Label lblDoc = new Label("Consultant: Dr. " + rs.getString("doc_name"));
                    lblDoc.setStyle("-fx-font-size: 11px; -fx-text-fill: -fx-text-primary;");
                    
                    Label lblDiag = new Label("Diagnosis: " + rs.getString("diagnosis"));
                    lblDiag.setStyle("-fx-font-weight: bold; -fx-font-size: 12px; -fx-text-fill: -fx-primary-accent;");
                    
                    Label lblMeds = new Label("Medicines: " + rs.getString("medicine_details"));
                    lblMeds.setStyle("-fx-font-size: 11px; -fx-text-fill: -fx-text-muted;");
                    lblMeds.setWrapText(true);
                    
                    Label lblNotes = new Label("Notes: " + rs.getString("notes"));
                    lblNotes.setStyle("-fx-font-size: 11px; -fx-text-fill: -fx-text-muted;");
                    lblNotes.setWrapText(true);
                    
                    card.getChildren().addAll(lblDate, lblDoc, lblDiag, lblMeds, lblNotes);
                    vboxPatientHistory.getChildren().add(card);
                }
                
                if (!hasHistory) {
                    Label lblNoHistory = new Label("No past medical consultation records found for this patient.");
                    lblNoHistory.setStyle("-fx-text-fill: -fx-text-muted; -fx-font-style: italic;");
                    vboxPatientHistory.getChildren().add(lblNoHistory);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    void handleConsultSubmit(ActionEvent event) {
        lblConsultStatus.setVisible(false);
        if (selectedAppointment == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a scheduled patient visit from the schedule table first.");
            return;
        }

        String diagnosis = txtConsultDiagnosis.getText().trim();
        String medicines = txtConsultMedicines.getText().trim();
        String notes = txtConsultNotes.getText().trim();
        String billStr = txtConsultBillAmount.getText().trim();
        
        if (diagnosis.isEmpty() || medicines.isEmpty() || billStr.isEmpty()) {
            showAlert(AlertType.WARNING, "Missing Data", "Diagnosis, Medications, and Bill Total are required *");
            return;
        }

        double billAmount = 0;
        try {
            billAmount = Double.parseDouble(billStr);
        } catch (NumberFormatException e) {
            showAlert(AlertType.WARNING, "Invalid Bill Amount", "Please input a valid numeric decimal total (e.g. 150.00)");
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);
            
            // 1. Insert Prescription
            String presSql = "INSERT INTO prescriptions (appointment_id, patient_id, doctor_id, diagnosis, medicine_details, notes, bill_total) VALUES (?, ?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psPres = conn.prepareStatement(presSql)) {
                psPres.setInt(1, selectedAppointment.getId());
                psPres.setInt(2, selectedAppointment.getPatientId());
                psPres.setInt(3, currentDoctorId);
                psPres.setString(4, diagnosis);
                psPres.setString(5, medicines);
                psPres.setString(6, notes);
                psPres.setDouble(7, billAmount);
                psPres.executeUpdate();
            }
            
            // 2. Insert Invoice Bill
            String billSql = "INSERT INTO bills (appointment_id, patient_id, total_amount, paid_amount, status) VALUES (?, ?, ?, 0.00, 'PENDING')";
            try (PreparedStatement psBill = conn.prepareStatement(billSql)) {
                psBill.setInt(1, selectedAppointment.getId());
                psBill.setInt(2, selectedAppointment.getPatientId());
                psBill.setDouble(3, billAmount);
                psBill.executeUpdate();
            }
            
            // 3. Mark appointment COMPLETED
            String apptSql = "UPDATE appointments SET status = 'COMPLETED' WHERE id = ?";
            try (PreparedStatement psAppt = conn.prepareStatement(apptSql)) {
                psAppt.setInt(1, selectedAppointment.getId());
                psAppt.executeUpdate();
            }
            
            conn.commit();
            
            lblConsultStatus.setText("Consultation logs stored successfully! Appointment completed.");
            lblConsultStatus.setVisible(true);
            
            // Clear inputs
            txtConsultDiagnosis.clear();
            txtConsultMedicines.clear();
            txtConsultNotes.clear();
            txtConsultBillAmount.clear();
            lblConsultPatientName.setText("No Patient Selected");
            vboxPatientHistory.getChildren().clear();
            selectedAppointment = null;
            
            refreshAllData();
            
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception se) { se.printStackTrace(); }
            }
            showAlert(AlertType.ERROR, "Database Transaction Error", "Failed to submit logs: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception se) { se.printStackTrace(); }
            }
        }
    }

    private void clearNavStyles() {
        btnNavSchedule.getStyleClass().clear();
        btnNavSchedule.getStyleClass().add("sidebar-button");
        btnNavConsult.getStyleClass().clear();
        btnNavConsult.getStyleClass().add("sidebar-button");
        
        paneSchedule.setVisible(false);
        paneConsult.setVisible(false);
    }

    @FXML
    void showSchedule(ActionEvent event) {
        clearNavStyles();
        btnNavSchedule.getStyleClass().clear();
        btnNavSchedule.getStyleClass().add("sidebar-button-active");
        paneSchedule.setVisible(true);
        animateViewSwitch(paneSchedule);
        loadDoctorAppointments();
    }

    @FXML
    void showConsult(ActionEvent event) {
        clearNavStyles();
        btnNavConsult.getStyleClass().clear();
        btnNavConsult.getStyleClass().add("sidebar-button-active");
        paneConsult.setVisible(true);
        animateViewSwitch(paneConsult);
    }

    @FXML
    void handleThemeToggle(ActionEvent event) {
        toggleTheme(rootPane);
    }

    @FXML
    void handleLogout(ActionEvent event) {
        try {
            Parent loginRoot = FXMLLoader.load(getClass().getResource("/fxml/login.fxml"));
            Stage stage = (Stage) rootPane.getScene().getWindow();
            
            FadeTransition fade = new FadeTransition(Duration.millis(200), rootPane);
            fade.setFromValue(1.0);
            fade.setToValue(0.1);
            fade.setOnFinished(e -> {
                Scene scene = stage.getScene();
                applyTheme(loginRoot);
                scene.setRoot(loginRoot);
                FadeTransition fadeIn = new FadeTransition(Duration.millis(200), loginRoot);
                fadeIn.setFromValue(0.1);
                fadeIn.setToValue(1.0);
                fadeIn.play();
            });
            fade.play();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
