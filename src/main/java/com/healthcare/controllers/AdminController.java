package com.healthcare.controllers;

import com.healthcare.config.DatabaseConfig;
import com.healthcare.models.Appointment;
import com.healthcare.models.Doctor;
import com.healthcare.models.Patient;
import com.healthcare.security.PasswordHasher;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.animation.FadeTransition;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.input.MouseEvent;
import javafx.geometry.Pos;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.RowConstraints;
import javafx.stage.Stage;
import javafx.util.Duration;

public class AdminController extends BaseController {

    @FXML private AnchorPane rootPane;
    @FXML private HBox mainHBox;
    @FXML private VBox sidebar;
    @FXML private Label lblSidebarTitle;
    @FXML private Label lblAdminWelcome;
    @FXML private Label lblSidebarRole;
    @FXML private Button btnToggleTheme;
    @FXML private Button btnSignOut;
    @FXML private GridPane gridMetrics;
    @FXML private HBox chartsContainer;
    @FXML private StackPane contentStack;
    
    // Sidebar
    @FXML private Button btnNavAnalytics;
    @FXML private Button btnNavDoctors;
    @FXML private Button btnNavPatients;
    @FXML private Button btnNavAppts;
    
    // Panes
    @FXML private VBox paneAnalytics;
    @FXML private VBox paneDoctors;
    @FXML private VBox panePatients;
    @FXML private VBox paneAppts;

    // Analytics Controls
    @FXML private Label lblStatRevenue;
    @FXML private Label lblStatPending;
    @FXML private Label lblStatAppts;
    @FXML private BarChart<String, Number> chartWorkloads;
    @FXML private PieChart chartStatus;

    // Doctors CRUD Controls
    @FXML private Label lblDoctorStatus;
    @FXML private TableView<Doctor> tblDoctors;
    @FXML private TableColumn<Doctor, Integer> colDocId;
    @FXML private TableColumn<Doctor, String> colDocName;
    @FXML private TableColumn<Doctor, String> colDocSpecialty;
    @FXML private TableColumn<Doctor, String> colDocEmail;
    @FXML private TableColumn<Doctor, String> colDocPhone;
    @FXML private TextField txtDocName;
    @FXML private TextField txtDocSpecialty;
    @FXML private TextField txtDocEmail;
    @FXML private TextField txtDocPhone;
    @FXML private TextField txtDocUsername;
    @FXML private TextField txtDocPassword;

    // Patients CRUD Controls
    @FXML private Label lblPatientStatus;
    @FXML private TableView<Patient> tblPatients;
    @FXML private TableColumn<Patient, Integer> colPatId;
    @FXML private TableColumn<Patient, String> colPatName;
    @FXML private TableColumn<Patient, String> colPatEmail;
    @FXML private TableColumn<Patient, String> colPatPhone;
    @FXML private TableColumn<Patient, String> colPatDob;
    @FXML private TableColumn<Patient, String> colPatGender;
    @FXML private TextField txtPatName;
    @FXML private TextField txtPatEmail;
    @FXML private TextField txtPatPhone;
    @FXML private DatePicker dpPatDob;
    @FXML private ComboBox<String> cmbPatGender;
    @FXML private TextField txtPatUsername;
    @FXML private TextField txtPatPassword;

    // Appointments Override Controls
    @FXML private Label lblApptStatus;
    @FXML private TableView<Appointment> tblAppts;
    @FXML private TableColumn<Appointment, Integer> colApptId;
    @FXML private TableColumn<Appointment, String> colApptPatName;
    @FXML private TableColumn<Appointment, String> colApptDocName;
    @FXML private TableColumn<Appointment, String> colApptDate;
    @FXML private TableColumn<Appointment, String> colApptStatus;
    @FXML private TableColumn<Appointment, String> colApptReason;
    @FXML private Label lblSelectedApptInfo;
    @FXML private DatePicker dpOverrideDate;
    @FXML private TextField txtOverrideTime;
    @FXML private ComboBox<String> cmbOverrideStatus;

    // Session Data
    private int currentUserId;
    private String currentUsername;
    
    private Doctor selectedDoctor;
    private Patient selectedPatient;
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

    public void setAdminSession(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = username;
        
        applyTheme(rootPane);
        refreshAllData();
    }

    private void handleResponsiveLayout(double width) {
        if (width < 760) {
            // Collapsed compact sidebar mode
            sidebar.setPrefWidth(70);
            lblSidebarTitle.setVisible(false);
            lblSidebarTitle.setManaged(false);
            lblAdminWelcome.setVisible(false);
            lblAdminWelcome.setManaged(false);
            lblSidebarRole.setVisible(false);
            lblSidebarRole.setManaged(false);
            
            btnNavAnalytics.setText("📊");
            btnNavDoctors.setText("🩺");
            btnNavPatients.setText("👤");
            btnNavAppts.setText("📅");
            btnToggleTheme.setText("🌓");
            btnSignOut.setText("🚪");
            
            btnNavAnalytics.setAlignment(Pos.CENTER);
            btnNavDoctors.setAlignment(Pos.CENTER);
            btnNavPatients.setAlignment(Pos.CENTER);
            btnNavAppts.setAlignment(Pos.CENTER);
            btnToggleTheme.setAlignment(Pos.CENTER);
            btnSignOut.setAlignment(Pos.CENTER);
        } else {
            // Expanded desktop sidebar mode
            sidebar.setPrefWidth(250);
            lblSidebarTitle.setVisible(true);
            lblSidebarTitle.setManaged(true);
            lblAdminWelcome.setVisible(true);
            lblAdminWelcome.setManaged(true);
            lblSidebarRole.setVisible(true);
            lblSidebarRole.setManaged(true);
            
            btnNavAnalytics.setText("📊  Clinic Analytics");
            btnNavDoctors.setText("🩺  Manage Doctors (CRUD)");
            btnNavPatients.setText("👤  Manage Patients (CRUD)");
            btnNavAppts.setText("📅  Appointment Overrides");
            btnToggleTheme.setText("Theme");
            btnSignOut.setText("Sign Out");
            
            btnNavAnalytics.setAlignment(Pos.CENTER_LEFT);
            btnNavDoctors.setAlignment(Pos.CENTER_LEFT);
            btnNavPatients.setAlignment(Pos.CENTER_LEFT);
            btnNavAppts.setAlignment(Pos.CENTER_LEFT);
            btnToggleTheme.setAlignment(Pos.CENTER_LEFT);
            btnSignOut.setAlignment(Pos.CENTER_LEFT);
        }
        
        // Also make metrics grid responsive
        if (gridMetrics != null) {
            makeGridResponsive(gridMetrics, width);
        }
    }

    private void makeGridResponsive(GridPane grid, double width) {
        grid.getColumnConstraints().clear();
        grid.getRowConstraints().clear();
        
        int numCards = grid.getChildren().size();
        if (width < 600) {
            // 1 column vertical stacking
            for (int i = 0; i < numCards; i++) {
                ColumnConstraints cc = new ColumnConstraints();
                cc.setPercentWidth(100);
                grid.getColumnConstraints().add(cc);
                
                RowConstraints rc = new RowConstraints();
                rc.setPrefHeight(100);
                grid.getRowConstraints().add(rc);
                
                GridPane.setColumnIndex(grid.getChildren().get(i), 0);
                GridPane.setRowIndex(grid.getChildren().get(i), i);
            }
        } else if (width < 900) {
            // 2 columns
            ColumnConstraints cc = new ColumnConstraints();
            cc.setPercentWidth(50);
            grid.getColumnConstraints().addAll(cc, cc);
            
            RowConstraints rc1 = new RowConstraints();
            rc1.setPrefHeight(100);
            RowConstraints rc2 = new RowConstraints();
            rc2.setPrefHeight(100);
            grid.getRowConstraints().addAll(rc1, rc2);
            
            for (int i = 0; i < numCards; i++) {
                GridPane.setColumnIndex(grid.getChildren().get(i), i % 2);
                GridPane.setRowIndex(grid.getChildren().get(i), i / 2);
            }
        } else {
            // 3 columns horizontal (desktop)
            for (int i = 0; i < 3; i++) {
                ColumnConstraints cc = new ColumnConstraints();
                cc.setPercentWidth(100.0 / 3.0);
                grid.getColumnConstraints().add(cc);
            }
            RowConstraints rc = new RowConstraints();
            rc.setPrefHeight(100);
            grid.getRowConstraints().add(rc);
            
            for (int i = 0; i < numCards; i++) {
                GridPane.setColumnIndex(grid.getChildren().get(i), i);
                GridPane.setRowIndex(grid.getChildren().get(i), 0);
            }
        }
    }

    private void refreshAllData() {
        loadAnalyticsData();
        loadDoctorsData();
        loadPatientsData();
        loadAppointmentsData();
    }

    private void setupTableColumns() {
        // Doctor columns
        colDocId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colDocName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colDocSpecialty.setCellValueFactory(new PropertyValueFactory<>("specialty"));
        colDocEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colDocPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));

        // Patient columns
        colPatId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colPatName.setCellValueFactory(new PropertyValueFactory<>("fullName"));
        colPatEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colPatPhone.setCellValueFactory(new PropertyValueFactory<>("phone"));
        colPatDob.setCellValueFactory(new PropertyValueFactory<>("dob"));
        colPatGender.setCellValueFactory(new PropertyValueFactory<>("gender"));

        // Appointment columns
        colApptId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colApptPatName.setCellValueFactory(new PropertyValueFactory<>("patientName"));
        colApptDocName.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colApptDate.setCellValueFactory(cell -> {
            LocalDateTime dt = cell.getValue().getAppointmentDate();
            return new SimpleStringProperty(dt != null ? dt.format(formatter) : "");
        });
        colApptStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colApptReason.setCellValueFactory(new PropertyValueFactory<>("reason"));

        // Responsive table columns binding
        colDocId.prefWidthProperty().bind(tblDoctors.widthProperty().multiply(0.10));
        colDocName.prefWidthProperty().bind(tblDoctors.widthProperty().multiply(0.25));
        colDocSpecialty.prefWidthProperty().bind(tblDoctors.widthProperty().multiply(0.20));
        colDocEmail.prefWidthProperty().bind(tblDoctors.widthProperty().multiply(0.25));
        colDocPhone.prefWidthProperty().bind(tblDoctors.widthProperty().multiply(0.20));

        colPatId.prefWidthProperty().bind(tblPatients.widthProperty().multiply(0.10));
        colPatName.prefWidthProperty().bind(tblPatients.widthProperty().multiply(0.25));
        colPatEmail.prefWidthProperty().bind(tblPatients.widthProperty().multiply(0.25));
        colPatPhone.prefWidthProperty().bind(tblPatients.widthProperty().multiply(0.15));
        colPatDob.prefWidthProperty().bind(tblPatients.widthProperty().multiply(0.15));
        colPatGender.prefWidthProperty().bind(tblPatients.widthProperty().multiply(0.10));

        colApptId.prefWidthProperty().bind(tblAppts.widthProperty().multiply(0.10));
        colApptPatName.prefWidthProperty().bind(tblAppts.widthProperty().multiply(0.20));
        colApptDocName.prefWidthProperty().bind(tblAppts.widthProperty().multiply(0.20));
        colApptDate.prefWidthProperty().bind(tblAppts.widthProperty().multiply(0.18));
        colApptStatus.prefWidthProperty().bind(tblAppts.widthProperty().multiply(0.12));
        colApptReason.prefWidthProperty().bind(tblAppts.widthProperty().multiply(0.20));
    }

    // ==========================================
    // MODULE 1: CLINIC ANALYTICS
    // ==========================================
    private void loadAnalyticsData() {
        // Statistics
        try (Connection conn = DatabaseConfig.getConnection()) {
            // Revenue
            String revSql = "SELECT SUM(paid_amount) FROM bills";
            try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(revSql)) {
                if (rs.next()) {
                    lblStatRevenue.setText(String.format("$%.2f", rs.getDouble(1)));
                }
            }
            
            // Pending Receivables
            String pendSql = "SELECT SUM(total_amount - paid_amount) FROM bills WHERE status = 'PENDING'";
            try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(pendSql)) {
                if (rs.next()) {
                    lblStatPending.setText(String.format("$%.2f", rs.getDouble(1)));
                }
            }
            
            // Total appointments
            String apptSql = "SELECT COUNT(*) FROM appointments";
            try (Statement s = conn.createStatement(); ResultSet rs = s.executeQuery(apptSql)) {
                if (rs.next()) {
                    lblStatAppts.setText(String.valueOf(rs.getInt(1)));
                }
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Workloads Chart (Bar Chart)
        chartWorkloads.getData().clear();
        XYChart.Series<String, Number> workloadSeries = new XYChart.Series<>();
        workloadSeries.setName("Consultations");
        
        String wlSql = "SELECT d.full_name, COUNT(a.id) AS num_appts " +
                       "FROM doctors d " +
                       "LEFT JOIN appointments a ON d.id = a.doctor_id " +
                       "GROUP BY d.id";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(wlSql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                workloadSeries.getData().add(new XYChart.Data<>(rs.getString("full_name"), rs.getInt("num_appts")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        chartWorkloads.getData().add(workloadSeries);

        // Status Chart (Pie Chart)
        chartStatus.getData().clear();
        String stSql = "SELECT status, COUNT(*) AS cnt FROM appointments GROUP BY status";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(stSql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                chartStatus.getData().add(new PieChart.Data(rs.getString("status"), rs.getInt("cnt")));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ==========================================
    // MODULE 2: DOCTORS CRUD
    // ==========================================
    private void loadDoctorsData() {
        ObservableList<Doctor> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM doctors ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Doctor(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("specialty"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("availability_hours")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        tblDoctors.setItems(list);
    }

    @FXML
    void handleDocTableSelection(MouseEvent event) {
        selectedDoctor = tblDoctors.getSelectionModel().getSelectedItem();
        if (selectedDoctor == null) return;
        
        txtDocName.setText(selectedDoctor.getFullName());
        txtDocSpecialty.setText(selectedDoctor.getSpecialty());
        txtDocEmail.setText(selectedDoctor.getEmail());
        txtDocPhone.setText(selectedDoctor.getPhone());
        
        // Fetch username from users table
        String userSql = "SELECT username FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(userSql)) {
            ps.setInt(1, selectedDoctor.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtDocUsername.setText(rs.getString("username"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        txtDocPassword.setText(""); // Keep password blank
    }

    @FXML
    void handleDocCreate(ActionEvent event) {
        lblDoctorStatus.setVisible(false);
        String name = txtDocName.getText().trim();
        String specialty = txtDocSpecialty.getText().trim();
        String email = txtDocEmail.getText().trim();
        String phone = txtDocPhone.getText().trim();
        String username = txtDocUsername.getText().trim();
        String password = txtDocPassword.getText();

        if (name.isEmpty() || specialty.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showAlert(AlertType.WARNING, "Missing Fields", "Required fields: Name, Specialty, Email, Username, Password.");
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // Create User
            String userSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'DOCTOR')";
            int userId = -1;
            try (PreparedStatement psUser = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, username);
                psUser.setString(2, PasswordHasher.hash(password));
                psUser.executeUpdate();
                try (ResultSet generatedKeys = psUser.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        userId = generatedKeys.getInt(1);
                    }
                }
            }

            // Create Doctor
            String docSql = "INSERT INTO doctors (user_id, full_name, specialty, email, phone) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psDoc = conn.prepareStatement(docSql)) {
                psDoc.setInt(1, userId);
                psDoc.setString(2, name);
                psDoc.setString(3, specialty);
                psDoc.setString(4, email);
                psDoc.setString(5, phone.isEmpty() ? null : phone);
                psDoc.executeUpdate();
            }

            conn.commit();
            lblDoctorStatus.setText("Doctor Dr. " + name + " registered successfully!");
            lblDoctorStatus.setVisible(true);
            
            clearDocFields(null);
            refreshAllData();

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception se) { se.printStackTrace(); }
            }
            showAlert(AlertType.ERROR, "Registration Error", "Failed to register doctor: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception se) { se.printStackTrace(); }
            }
        }
    }

    @FXML
    void handleDocUpdate(ActionEvent event) {
        lblDoctorStatus.setVisible(false);
        if (selectedDoctor == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a doctor to update from the table.");
            return;
        }

        String name = txtDocName.getText().trim();
        String specialty = txtDocSpecialty.getText().trim();
        String email = txtDocEmail.getText().trim();
        String phone = txtDocPhone.getText().trim();
        String username = txtDocUsername.getText().trim();
        String password = txtDocPassword.getText();

        if (name.isEmpty() || specialty.isEmpty() || email.isEmpty() || username.isEmpty()) {
            showAlert(AlertType.WARNING, "Incomplete details", "Required fields: Name, Specialty, Email, Username.");
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // Update user
            if (!password.isEmpty()) {
                String uSql = "UPDATE users SET username = ?, password_hash = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(uSql)) {
                    ps.setString(1, username);
                    ps.setString(2, PasswordHasher.hash(password));
                    ps.setInt(3, selectedDoctor.getUserId());
                    ps.executeUpdate();
                }
            } else {
                String uSql = "UPDATE users SET username = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(uSql)) {
                    ps.setString(1, username);
                    ps.setInt(2, selectedDoctor.getUserId());
                    ps.executeUpdate();
                }
            }

            // Update doctor details
            String dSql = "UPDATE doctors SET full_name = ?, specialty = ?, email = ?, phone = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(dSql)) {
                ps.setString(1, name);
                ps.setString(2, specialty);
                ps.setString(3, email);
                ps.setString(4, phone.isEmpty() ? null : phone);
                ps.setInt(5, selectedDoctor.getId());
                ps.executeUpdate();
            }

            conn.commit();
            lblDoctorStatus.setText("Dr. " + name + " profile updated successfully.");
            lblDoctorStatus.setVisible(true);
            
            clearDocFields(null);
            refreshAllData();

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception se) { se.printStackTrace(); }
            }
            showAlert(AlertType.ERROR, "Update Error", "Failed to update profile: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception se) { se.printStackTrace(); }
            }
        }
    }

    @FXML
    void handleDocDelete(ActionEvent event) {
        lblDoctorStatus.setVisible(false);
        if (selectedDoctor == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a doctor to remove.");
            return;
        }

        // Deleting the user cascades and deletes doctor & appointments
        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedDoctor.getUserId());
            ps.executeUpdate();
            
            lblDoctorStatus.setText("Doctor deleted successfully.");
            lblDoctorStatus.setVisible(true);
            
            clearDocFields(null);
            refreshAllData();
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Delete Error", "Failed to delete: " + e.getMessage());
        }
    }

    @FXML
    void clearDocFields(ActionEvent event) {
        selectedDoctor = null;
        txtDocName.clear();
        txtDocSpecialty.clear();
        txtDocEmail.clear();
        txtDocPhone.clear();
        txtDocUsername.clear();
        txtDocPassword.clear();
    }

    // ==========================================
    // MODULE 3: PATIENTS CRUD
    // ==========================================
    private void loadPatientsData() {
        ObservableList<Patient> list = FXCollections.observableArrayList();
        String sql = "SELECT * FROM patients ORDER BY id ASC";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(new Patient(
                    rs.getInt("id"),
                    rs.getInt("user_id"),
                    rs.getString("full_name"),
                    rs.getString("email"),
                    rs.getString("phone"),
                    rs.getString("dob"),
                    rs.getString("gender")
                ));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        tblPatients.setItems(list);
    }

    @FXML
    void handlePatTableSelection(MouseEvent event) {
        selectedPatient = tblPatients.getSelectionModel().getSelectedItem();
        if (selectedPatient == null) return;
        
        txtPatName.setText(selectedPatient.getFullName());
        txtPatEmail.setText(selectedPatient.getEmail());
        txtPatPhone.setText(selectedPatient.getPhone());
        
        if (selectedPatient.getDob() != null) {
            dpPatDob.setValue(LocalDate.parse(selectedPatient.getDob()));
        } else {
            dpPatDob.setValue(null);
        }
        cmbPatGender.setValue(selectedPatient.getGender());
        
        // Username
        String sql = "SELECT username FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedPatient.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    txtPatUsername.setText(rs.getString("username"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        txtPatPassword.setText("");
    }

    @FXML
    void handlePatCreate(ActionEvent event) {
        lblPatientStatus.setVisible(false);
        String name = txtPatName.getText().trim();
        String email = txtPatEmail.getText().trim();
        String phone = txtPatPhone.getText().trim();
        LocalDate dob = dpPatDob.getValue();
        String gender = cmbPatGender.getValue();
        String username = txtPatUsername.getText().trim();
        String password = txtPatPassword.getText();

        if (name.isEmpty() || email.isEmpty() || username.isEmpty() || password.isEmpty()) {
            showAlert(AlertType.WARNING, "Missing Fields", "Required fields: Full Name, Email, Username, Password.");
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // Create User
            String userSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'PATIENT')";
            int userId = -1;
            try (PreparedStatement psUser = conn.prepareStatement(userSql, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, username);
                psUser.setString(2, PasswordHasher.hash(password));
                psUser.executeUpdate();
                try (ResultSet generatedKeys = psUser.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        userId = generatedKeys.getInt(1);
                    }
                }
            }

            // Create Patient
            String patSql = "INSERT INTO patients (user_id, full_name, email, phone, dob, gender) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psPat = conn.prepareStatement(patSql)) {
                psPat.setInt(1, userId);
                psPat.setString(2, name);
                psPat.setString(3, email);
                psPat.setString(4, phone.isEmpty() ? null : phone);
                psPat.setString(5, dob == null ? null : dob.toString());
                psPat.setString(6, gender == null ? null : gender);
                psPat.executeUpdate();
            }

            conn.commit();
            lblPatientStatus.setText("Patient registered successfully!");
            lblPatientStatus.setVisible(true);
            
            clearPatFields(null);
            refreshAllData();

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception se) { se.printStackTrace(); }
            }
            showAlert(AlertType.ERROR, "Registration Error", "Failed to register patient: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception se) { se.printStackTrace(); }
            }
        }
    }

    @FXML
    void handlePatUpdate(ActionEvent event) {
        lblPatientStatus.setVisible(false);
        if (selectedPatient == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a patient to update.");
            return;
        }

        String name = txtPatName.getText().trim();
        String email = txtPatEmail.getText().trim();
        String phone = txtPatPhone.getText().trim();
        LocalDate dob = dpPatDob.getValue();
        String gender = cmbPatGender.getValue();
        String username = txtPatUsername.getText().trim();
        String password = txtPatPassword.getText();

        if (name.isEmpty() || email.isEmpty() || username.isEmpty()) {
            showAlert(AlertType.WARNING, "Missing Fields", "Required: Full Name, Email, Username.");
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false);

            // Update user
            if (!password.isEmpty()) {
                String uSql = "UPDATE users SET username = ?, password_hash = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(uSql)) {
                    ps.setString(1, username);
                    ps.setString(2, PasswordHasher.hash(password));
                    ps.setInt(3, selectedPatient.getUserId());
                    ps.executeUpdate();
                }
            } else {
                String uSql = "UPDATE users SET username = ? WHERE id = ?";
                try (PreparedStatement ps = conn.prepareStatement(uSql)) {
                    ps.setString(1, username);
                    ps.setInt(2, selectedPatient.getUserId());
                    ps.executeUpdate();
                }
            }

            // Update patient
            String pSql = "UPDATE patients SET full_name = ?, email = ?, phone = ?, dob = ?, gender = ? WHERE id = ?";
            try (PreparedStatement ps = conn.prepareStatement(pSql)) {
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, phone.isEmpty() ? null : phone);
                ps.setString(4, dob == null ? null : dob.toString());
                ps.setString(5, gender == null ? null : gender);
                ps.setInt(6, selectedPatient.getId());
                ps.executeUpdate();
            }

            conn.commit();
            lblPatientStatus.setText("Patient profiles updated.");
            lblPatientStatus.setVisible(true);
            
            clearPatFields(null);
            refreshAllData();

        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (Exception se) { se.printStackTrace(); }
            }
            showAlert(AlertType.ERROR, "Update Error", "Failed to update profile: " + e.getMessage());
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (Exception se) { se.printStackTrace(); }
            }
        }
    }

    @FXML
    void handlePatDelete(ActionEvent event) {
        lblPatientStatus.setVisible(false);
        if (selectedPatient == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select a patient to delete.");
            return;
        }

        String sql = "DELETE FROM users WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedPatient.getUserId());
            ps.executeUpdate();
            
            lblPatientStatus.setText("Patient deleted successfully.");
            lblPatientStatus.setVisible(true);
            
            clearPatFields(null);
            refreshAllData();
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Delete Error", "Failed to delete: " + e.getMessage());
        }
    }

    @FXML
    void clearPatFields(ActionEvent event) {
        selectedPatient = null;
        txtPatName.clear();
        txtPatEmail.clear();
        txtPatPhone.clear();
        dpPatDob.setValue(null);
        cmbPatGender.setValue(null);
        txtPatUsername.clear();
        txtPatPassword.clear();
    }

    // ==========================================
    // MODULE 4: APPOINTMENT OVERRIDES
    // ==========================================
    private void loadAppointmentsData() {
        ObservableList<Appointment> list = FXCollections.observableArrayList();
        String sql = "SELECT a.*, p.full_name AS pat_name, d.full_name AS doc_name " +
                     "FROM appointments a " +
                     "JOIN patients p ON a.patient_id = p.id " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "ORDER BY a.appointment_date DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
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
                appt.setDoctorName(rs.getString("doc_name"));
                list.add(appt);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        tblAppts.setItems(list);
    }

    @FXML
    void handleApptTableSelection(MouseEvent event) {
        selectedAppointment = tblAppts.getSelectionModel().getSelectedItem();
        if (selectedAppointment == null) return;
        
        lblSelectedApptInfo.setText("Override Booking ID " + selectedAppointment.getId() + "\nPatient: " + selectedAppointment.getPatientName() + "\nDoctor: " + selectedAppointment.getDoctorName());
        dpOverrideDate.setValue(selectedAppointment.getAppointmentDate().toLocalDate());
        txtOverrideTime.setText(selectedAppointment.getAppointmentDate().toLocalTime().format(DateTimeFormatter.ofPattern("HH:mm")));
        cmbOverrideStatus.setValue(selectedAppointment.getStatus());
    }

    @FXML
    void handleOverrideSubmit(ActionEvent event) {
        lblApptStatus.setVisible(false);
        if (selectedAppointment == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select an appointment to override.");
            return;
        }

        LocalDate date = dpOverrideDate.getValue();
        String timeStr = txtOverrideTime.getText().trim();
        String status = cmbOverrideStatus.getValue();

        if (date == null || timeStr.isEmpty() || status == null) {
            showAlert(AlertType.WARNING, "Incomplete Details", "Please select rescheduled date, time, and status.");
            return;
        }

        try {
            LocalTime time = LocalTime.parse(timeStr);
            LocalDateTime dateTime = LocalDateTime.of(date, time);
            
            String sql = "UPDATE appointments SET appointment_date = ?, status = ? WHERE id = ?";
            try (Connection conn = DatabaseConfig.getConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setTimestamp(1, Timestamp.valueOf(dateTime));
                ps.setString(2, status);
                ps.setInt(3, selectedAppointment.getId());
                ps.executeUpdate();
                
                lblApptStatus.setText("Appointment " + selectedAppointment.getId() + " override updated!");
                lblApptStatus.setVisible(true);
                
                // Clear selection
                selectedAppointment = null;
                lblSelectedApptInfo.setText("Select an appointment from the table to perform an override.");
                dpOverrideDate.setValue(null);
                txtOverrideTime.clear();
                cmbOverrideStatus.setValue(null);
                
                refreshAllData();
            }
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Override Error", "Failed to apply override values: " + e.getMessage() + "\nEnsure time is HH:MM");
        }
    }

    @FXML
    void handleOverrideDelete(ActionEvent event) {
        lblApptStatus.setVisible(false);
        if (selectedAppointment == null) {
            showAlert(AlertType.WARNING, "No Selection", "Please select an appointment to delete.");
            return;
        }

        String sql = "DELETE FROM appointments WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, selectedAppointment.getId());
            ps.executeUpdate();
            
            lblApptStatus.setText("Booking deleted successfully!");
            lblApptStatus.setVisible(true);
            
            selectedAppointment = null;
            lblSelectedApptInfo.setText("Select an appointment from the table to perform an override.");
            dpOverrideDate.setValue(null);
            txtOverrideTime.clear();
            cmbOverrideStatus.setValue(null);
            
            refreshAllData();
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Override Error", "Failed to delete: " + e.getMessage());
        }
    }

    // Sidebar Toggling
    private void clearNavStyles() {
        btnNavAnalytics.getStyleClass().clear();
        btnNavAnalytics.getStyleClass().add("sidebar-button");
        btnNavDoctors.getStyleClass().clear();
        btnNavDoctors.getStyleClass().add("sidebar-button");
        btnNavPatients.getStyleClass().clear();
        btnNavPatients.getStyleClass().add("sidebar-button");
        btnNavAppts.getStyleClass().clear();
        btnNavAppts.getStyleClass().add("sidebar-button");

        paneAnalytics.setVisible(false);
        paneDoctors.setVisible(false);
        panePatients.setVisible(false);
        paneAppts.setVisible(false);
    }

    @FXML
    void showAnalytics(ActionEvent event) {
        clearNavStyles();
        btnNavAnalytics.getStyleClass().clear();
        btnNavAnalytics.getStyleClass().add("sidebar-button-active");
        paneAnalytics.setVisible(true);
        animateViewSwitch(paneAnalytics);
        loadAnalyticsData();
    }

    @FXML
    void showDoctors(ActionEvent event) {
        clearNavStyles();
        btnNavDoctors.getStyleClass().clear();
        btnNavDoctors.getStyleClass().add("sidebar-button-active");
        paneDoctors.setVisible(true);
        animateViewSwitch(paneDoctors);
    }

    @FXML
    void showPatients(ActionEvent event) {
        clearNavStyles();
        btnNavPatients.getStyleClass().clear();
        btnNavPatients.getStyleClass().add("sidebar-button-active");
        panePatients.setVisible(true);
        animateViewSwitch(panePatients);
    }

    @FXML
    void showAppts(ActionEvent event) {
        clearNavStyles();
        btnNavAppts.getStyleClass().clear();
        btnNavAppts.getStyleClass().add("sidebar-button-active");
        paneAppts.setVisible(true);
        animateViewSwitch(paneAppts);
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
