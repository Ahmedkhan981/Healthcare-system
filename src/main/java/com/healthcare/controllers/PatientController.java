package com.healthcare.controllers;

import com.healthcare.config.DatabaseConfig;
import com.healthcare.models.Appointment;
import com.healthcare.models.Bill;
import com.healthcare.models.Prescription;
import com.healthcare.utils.ReceiptGenerator;
import java.io.File;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.animation.FadeTransition;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.util.Duration;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.geometry.Pos;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.RowConstraints;
import javafx.stage.Stage;

public class PatientController extends BaseController {

    @FXML private AnchorPane rootPane;
    @FXML private HBox mainHBox;
    @FXML private VBox sidebar;
    @FXML private Label lblSidebarTitle;
    @FXML private Label lblPatientName;
    @FXML private Label lblSidebarRole;
    @FXML private Button btnToggleTheme;
    @FXML private Button btnSignOut;
    @FXML private GridPane gridMetrics;
    @FXML private StackPane contentStack;
    
    // Sidebar Buttons
    @FXML private Button btnNavDashboard;
    @FXML private Button btnNavBook;
    @FXML private Button btnNavRecords;
    @FXML private Button btnNavBilling;
    
    // Panes
    @FXML private VBox paneDashboard;
    @FXML private VBox paneBook;
    @FXML private VBox paneRecords;
    @FXML private VBox paneBilling;

    // Dashboard widgets
    @FXML private Label lblDashNextAppt;
    @FXML private Label lblDashPrescriptions;
    @FXML private Label lblDashBalance;
    @FXML private TableView<Appointment> tblDashboardAppointments;
    @FXML private TableColumn<Appointment, String> colDashApptDate;
    @FXML private TableColumn<Appointment, String> colDashApptDoctor;
    @FXML private TableColumn<Appointment, String> colDashApptSpecialty;
    @FXML private TableColumn<Appointment, String> colDashApptStatus;
    @FXML private TableColumn<Appointment, String> colDashApptReason;

    // Booking controls
    @FXML private Label lblBookingStatus;
    @FXML private ComboBox<String> cmbBookSpecialty;
    @FXML private ComboBox<String> cmbBookDoctor;
    @FXML private DatePicker dpBookDate;
    @FXML private TextField txtBookReason;
    @FXML private Label lblBookDocName;
    @FXML private Label lblBookDocSpecialty;
    @FXML private Label lblBookDocEmail;
    @FXML private VBox vboxAvailabilityMatrix;

    // Records controls
    @FXML private TableView<Prescription> tblMedicalRecords;
    @FXML private TableColumn<Prescription, String> colRecDate;
    @FXML private TableColumn<Prescription, String> colRecDoctor;
    @FXML private TableColumn<Prescription, String> colRecSpecialty;
    @FXML private TableColumn<Prescription, String> colRecDiagnosis;
    @FXML private TableColumn<Prescription, String> colRecMedications;
    @FXML private TableColumn<Prescription, String> colRecNotes;

    // Billing controls
    @FXML private Label lblBillingStatusMessage;
    @FXML private TableView<Bill> tblBilling;
    @FXML private TableColumn<Bill, Integer> colBillId;
    @FXML private TableColumn<Bill, String> colBillDate;
    @FXML private TableColumn<Bill, Double> colBillTotal;
    @FXML private TableColumn<Bill, Double> colBillPaid;
    @FXML private TableColumn<Bill, String> colBillStatus;
    @FXML private TableColumn<Bill, Void> colBillAction;

    // Session Data
    private int currentUserId;
    private int currentPatientId;
    private String currentUsername;
    
    private final DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private List<DoctorDoc> availableDoctors = new ArrayList<>();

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

    public void setPatientSession(int userId, String username) {
        this.currentUserId = userId;
        this.currentUsername = username;
        
        loadPatientDetails();
        applyTheme(rootPane);
        refreshAllData();
    }

    private void handleResponsiveLayout(double width) {
        if (width < 760) {
            // Collapsed compact sidebar mode
            sidebar.setPrefWidth(70);
            lblSidebarTitle.setVisible(false);
            lblSidebarTitle.setManaged(false);
            lblPatientName.setVisible(false);
            lblPatientName.setManaged(false);
            lblSidebarRole.setVisible(false);
            lblSidebarRole.setManaged(false);
            
            btnNavDashboard.setText("📊");
            btnNavBook.setText("📅");
            btnNavRecords.setText("🩺");
            btnNavBilling.setText("💳");
            btnToggleTheme.setText("🌓");
            btnSignOut.setText("🚪");
            
            btnNavDashboard.setAlignment(Pos.CENTER);
            btnNavBook.setAlignment(Pos.CENTER);
            btnNavRecords.setAlignment(Pos.CENTER);
            btnNavBilling.setAlignment(Pos.CENTER);
            btnToggleTheme.setAlignment(Pos.CENTER);
            btnSignOut.setAlignment(Pos.CENTER);
        } else {
            // Expanded desktop sidebar mode
            sidebar.setPrefWidth(250);
            lblSidebarTitle.setVisible(true);
            lblSidebarTitle.setManaged(true);
            lblPatientName.setVisible(true);
            lblPatientName.setManaged(true);
            lblSidebarRole.setVisible(true);
            lblSidebarRole.setManaged(true);
            
            btnNavDashboard.setText("📊  Dashboard Overview");
            btnNavBook.setText("📅  Book Appointment");
            btnNavRecords.setText("🩺  Medical Records");
            btnNavBilling.setText("💳  Bills & Invoices");
            btnToggleTheme.setText("Theme");
            btnSignOut.setText("Sign Out");
            
            btnNavDashboard.setAlignment(Pos.CENTER_LEFT);
            btnNavBook.setAlignment(Pos.CENTER_LEFT);
            btnNavRecords.setAlignment(Pos.CENTER_LEFT);
            btnNavBilling.setAlignment(Pos.CENTER_LEFT);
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
                rc.setPrefHeight(130);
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
            rc1.setPrefHeight(130);
            RowConstraints rc2 = new RowConstraints();
            rc2.setPrefHeight(130);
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
            rc.setPrefHeight(130);
            grid.getRowConstraints().add(rc);
            
            for (int i = 0; i < numCards; i++) {
                GridPane.setColumnIndex(grid.getChildren().get(i), i);
                GridPane.setRowIndex(grid.getChildren().get(i), 0);
            }
        }
    }

    private void loadPatientDetails() {
        String sql = "SELECT * FROM patients WHERE user_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentUserId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    currentPatientId = rs.getInt("id");
                    lblPatientName.setText("Welcome, " + rs.getString("full_name"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void refreshAllData() {
        loadDashboardData();
        loadBookingFilters();
        loadMedicalRecords();
        loadBillingInvoices();
    }

    private void setupTableColumns() {
        // Dashboard Table Columns
        colDashApptDate.setCellValueFactory(cell -> {
            LocalDateTime dt = cell.getValue().getAppointmentDate();
            return new SimpleStringProperty(dt != null ? dt.format(formatter) : "");
        });
        colDashApptDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colDashApptSpecialty.setCellValueFactory(new PropertyValueFactory<>("doctorSpecialty"));
        colDashApptStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colDashApptReason.setCellValueFactory(new PropertyValueFactory<>("reason"));

        // Medical Records Columns
        colRecDate.setCellValueFactory(new PropertyValueFactory<>("visitDate"));
        colRecDoctor.setCellValueFactory(new PropertyValueFactory<>("doctorName"));
        colRecSpecialty.setCellValueFactory(new PropertyValueFactory<>("doctorSpecialty"));
        colRecDiagnosis.setCellValueFactory(new PropertyValueFactory<>("diagnosis"));
        colRecMedications.setCellValueFactory(new PropertyValueFactory<>("medicineDetails"));
        colRecNotes.setCellValueFactory(new PropertyValueFactory<>("notes"));

        // Billing Columns
        colBillId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colBillDate.setCellValueFactory(new PropertyValueFactory<>("billingDate"));
        colBillTotal.setCellValueFactory(new PropertyValueFactory<>("totalAmount"));
        colBillPaid.setCellValueFactory(new PropertyValueFactory<>("paidAmount"));
        colBillStatus.setCellValueFactory(new PropertyValueFactory<>("status"));

        setupBillingActionsTableColumn();

        // Responsive table columns binding
        colDashApptDate.prefWidthProperty().bind(tblDashboardAppointments.widthProperty().multiply(0.18));
        colDashApptDoctor.prefWidthProperty().bind(tblDashboardAppointments.widthProperty().multiply(0.18));
        colDashApptSpecialty.prefWidthProperty().bind(tblDashboardAppointments.widthProperty().multiply(0.16));
        colDashApptStatus.prefWidthProperty().bind(tblDashboardAppointments.widthProperty().multiply(0.12));
        colDashApptReason.prefWidthProperty().bind(tblDashboardAppointments.widthProperty().multiply(0.35));

        colRecDate.prefWidthProperty().bind(tblMedicalRecords.widthProperty().multiply(0.12));
        colRecDoctor.prefWidthProperty().bind(tblMedicalRecords.widthProperty().multiply(0.15));
        colRecSpecialty.prefWidthProperty().bind(tblMedicalRecords.widthProperty().multiply(0.12));
        colRecDiagnosis.prefWidthProperty().bind(tblMedicalRecords.widthProperty().multiply(0.18));
        colRecMedications.prefWidthProperty().bind(tblMedicalRecords.widthProperty().multiply(0.23));
        colRecNotes.prefWidthProperty().bind(tblMedicalRecords.widthProperty().multiply(0.19));

        colBillId.prefWidthProperty().bind(tblBilling.widthProperty().multiply(0.10));
        colBillDate.prefWidthProperty().bind(tblBilling.widthProperty().multiply(0.18));
        colBillTotal.prefWidthProperty().bind(tblBilling.widthProperty().multiply(0.15));
        colBillPaid.prefWidthProperty().bind(tblBilling.widthProperty().multiply(0.15));
        colBillStatus.prefWidthProperty().bind(tblBilling.widthProperty().multiply(0.15));
        colBillAction.prefWidthProperty().bind(tblBilling.widthProperty().multiply(0.26));
    }

    private void loadDashboardData() {
        ObservableList<Appointment> upcomingAppts = FXCollections.observableArrayList();
        String sql = "SELECT a.*, d.full_name AS doc_name, d.specialty AS doc_specialty " +
                     "FROM appointments a " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "WHERE a.patient_id = ? AND a.status IN ('SCHEDULED', 'RESCHEDULED') " +
                     "ORDER BY a.appointment_date ASC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentPatientId);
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
                    appt.setDoctorName(rs.getString("doc_name"));
                    appt.setDoctorSpecialty(rs.getString("doc_specialty"));
                    upcomingAppts.add(appt);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        tblDashboardAppointments.setItems(upcomingAppts);

        // Next Appointment Metric
        if (!upcomingAppts.isEmpty()) {
            Appointment next = upcomingAppts.get(0);
            lblDashNextAppt.setText(next.getAppointmentDate().format(formatter) + " (" + next.getDoctorName() + ")");
        } else {
            lblDashNextAppt.setText("None Scheduled");
        }

        // Active Prescriptions Metric
        String recsSql = "SELECT COUNT(*) FROM prescriptions WHERE patient_id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(recsSql)) {
            ps.setInt(1, currentPatientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    lblDashPrescriptions.setText(String.valueOf(rs.getInt(1)));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }

        // Outstanding Balance Metric
        String balSql = "SELECT SUM(total_amount - paid_amount) FROM bills WHERE patient_id = ? AND status = 'PENDING'";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(balSql)) {
            ps.setInt(1, currentPatientId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    double balance = rs.getDouble(1);
                    lblDashBalance.setText(String.format("$%.2f", balance));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadBookingFilters() {
        ObservableList<String> specialties = FXCollections.observableArrayList();
        specialties.add("All Specialties");
        availableDoctors.clear();
        
        String sql = "SELECT * FROM doctors";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            
            while (rs.next()) {
                DoctorDoc doc = new DoctorDoc(
                    rs.getInt("id"),
                    rs.getString("full_name"),
                    rs.getString("specialty"),
                    rs.getString("email"),
                    rs.getString("availability_hours")
                );
                availableDoctors.add(doc);
                if (!specialties.contains(doc.specialty)) {
                    specialties.add(doc.specialty);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        cmbBookSpecialty.setItems(specialties);
        cmbBookSpecialty.setValue("All Specialties");
        
        populateDoctorsList("All Specialties");
    }

    private void populateDoctorsList(String specialtyFilter) {
        ObservableList<String> docsList = FXCollections.observableArrayList();
        for (DoctorDoc doc : availableDoctors) {
            if (specialtyFilter.equals("All Specialties") || doc.specialty.equals(specialtyFilter)) {
                docsList.add(doc.fullName);
            }
        }
        cmbBookDoctor.setItems(docsList);
        cmbBookDoctor.setValue(null);
        
        // Clear doctor profiling labels
        lblBookDocName.setText("No doctor selected");
        lblBookDocSpecialty.setText("-");
        lblBookDocEmail.setText("-");
        vboxAvailabilityMatrix.getChildren().clear();
    }

    @FXML
    void handleSpecialtyFilter(ActionEvent event) {
        String specialty = cmbBookSpecialty.getValue();
        if (specialty != null) {
            populateDoctorsList(specialty);
        }
    }

    @FXML
    void handleDoctorSelect(ActionEvent event) {
        String docName = cmbBookDoctor.getValue();
        if (docName == null) return;
        
        for (DoctorDoc doc : availableDoctors) {
            if (doc.fullName.equals(docName)) {
                lblBookDocName.setText(doc.fullName);
                lblBookDocSpecialty.setText(doc.specialty);
                lblBookDocEmail.setText(doc.email);
                
                // Load availability hours representation (JSON parsing fallback)
                vboxAvailabilityMatrix.getChildren().clear();
                String rawMatrix = doc.availability;
                // Parse a mock representation of days/hours
                String[] days = {"Monday", "Tuesday", "Wednesday", "Thursday", "Friday"};
                for (String day : days) {
                    HBox row = new HBox(10);
                    Label lblDay = new Label(day + ":");
                    lblDay.setStyle("-fx-font-weight: bold; -fx-min-width: 90px;");
                    Label lblHours = new Label("09:00 - 17:00 (Available)");
                    lblHours.setStyle("-fx-text-fill: -fx-text-muted;");
                    row.getChildren().addAll(lblDay, lblHours);
                    vboxAvailabilityMatrix.getChildren().add(row);
                }
                break;
            }
        }
    }

    @FXML
    void handleBookSubmit(ActionEvent event) {
        lblBookingStatus.setVisible(false);
        String docName = cmbBookDoctor.getValue();
        LocalDate date = dpBookDate.getValue();
        String reason = txtBookReason.getText().trim();
        
        if (docName == null || date == null || reason.isEmpty()) {
            showAlert(AlertType.WARNING, "Incomplete Details", "Please select a doctor, select a booking date, and specify the reason.");
            return;
        }
        
        if (date.isBefore(LocalDate.now())) {
            showAlert(AlertType.WARNING, "Invalid Date", "Appointments cannot be booked in the past!");
            return;
        }

        // Find doctor id
        int doctorId = -1;
        for (DoctorDoc doc : availableDoctors) {
            if (doc.fullName.equals(docName)) {
                doctorId = doc.id;
                break;
            }
        }
        
        if (doctorId == -1) return;

        // Save Appointment (booking standard hour 10:00 for the selected date)
        LocalDateTime apptDateTime = date.atTime(10, 0); 
        String sql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, status, reason) VALUES (?, ?, ?, 'SCHEDULED', ?)";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentPatientId);
            ps.setInt(2, doctorId);
            ps.setTimestamp(3, Timestamp.valueOf(apptDateTime));
            ps.setString(4, reason);
            ps.executeUpdate();
            
            lblBookingStatus.setText("Appointment requested successfully for " + date.toString() + " at 10:00 AM.");
            lblBookingStatus.setVisible(true);
            
            // Clean forms
            dpBookDate.setValue(null);
            txtBookReason.clear();
            cmbBookDoctor.setValue(null);
            
            // Refresh
            refreshAllData();
            
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Database Error", "Failed to book appointment: " + e.getMessage());
        }
    }

    private void loadMedicalRecords() {
        ObservableList<Prescription> records = FXCollections.observableArrayList();
        String sql = "SELECT pr.*, d.full_name AS doc_name, d.specialty AS doc_specialty, a.appointment_date " +
                     "FROM prescriptions pr " +
                     "JOIN doctors d ON pr.doctor_id = d.id " +
                     "JOIN appointments a ON pr.appointment_id = a.id " +
                     "WHERE pr.patient_id = ? " +
                     "ORDER BY a.appointment_date DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentPatientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Prescription p = new Prescription();
                    p.setId(rs.getInt("id"));
                    p.setDiagnosis(rs.getString("diagnosis"));
                    p.setMedicineDetails(rs.getString("medicine_details"));
                    p.setNotes(rs.getString("notes"));
                    p.setDoctorName(rs.getString("doc_name"));
                    p.setDoctorSpecialty(rs.getString("doc_specialty"));
                    p.setVisitDate(rs.getTimestamp("appointment_date").toLocalDateTime().format(formatter));
                    records.add(p);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        tblMedicalRecords.setItems(records);
    }

    private void loadBillingInvoices() {
        ObservableList<Bill> list = FXCollections.observableArrayList();
        String sql = "SELECT b.*, a.appointment_date " +
                     "FROM bills b " +
                     "JOIN appointments a ON b.appointment_id = a.id " +
                     "WHERE b.patient_id = ? " +
                     "ORDER BY b.created_at DESC";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, currentPatientId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    Bill b = new Bill();
                    b.setId(rs.getInt("id"));
                    b.setAppointmentId(rs.getInt("appointment_id"));
                    b.setTotalAmount(rs.getDouble("total_amount"));
                    b.setPaidAmount(rs.getDouble("paid_amount"));
                    b.setStatus(rs.getString("status"));
                    b.setBillingDate(rs.getTimestamp("appointment_date").toLocalDateTime().format(formatter));
                    b.setReceiptText(rs.getString("receipt_text"));
                    list.add(b);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        tblBilling.setItems(list);
    }

    private void setupBillingActionsTableColumn() {
        colBillAction.setCellFactory(column -> new TableCell<>() {
            private final Button btnPay = new Button("Pay Invoice");
            private final Button btnPrint = new Button("Print Receipt");
            private final HBox container = new HBox(10, btnPay, btnPrint);
            
            {
                btnPay.getStyleClass().add("button");
                btnPay.setStyle("-fx-padding: 4px 8px; -fx-font-size: 11px;");
                btnPrint.getStyleClass().add("button-secondary");
                btnPrint.setStyle("-fx-padding: 4px 8px; -fx-font-size: 11px;");
                
                btnPay.setOnAction(e -> {
                    Bill bill = getTableView().getItems().get(getIndex());
                    handleSettlePayment(bill);
                });
                
                btnPrint.setOnAction(e -> {
                    Bill bill = getTableView().getItems().get(getIndex());
                    handlePrintReceipt(bill);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    Bill bill = getTableView().getItems().get(getIndex());
                    btnPay.setDisable(bill.getStatus().equalsIgnoreCase("PAID"));
                    setGraphic(container);
                }
            }
        });
    }

    private void handleSettlePayment(Bill bill) {
        lblBillingStatusMessage.setVisible(false);
        String sql = "UPDATE bills SET paid_amount = total_amount, status = 'PAID' WHERE id = ?";
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bill.getId());
            ps.executeUpdate();
            
            lblBillingStatusMessage.setText("Invoice INV-" + bill.getId() + " paid successfully! Receipt ready for download.");
            lblBillingStatusMessage.setVisible(true);
            
            refreshAllData();
            
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Payment Error", "Failed to settle payment: " + e.getMessage());
        }
    }

    private void handlePrintReceipt(Bill bill) {
        lblBillingStatusMessage.setVisible(false);
        
        // Fetch doctor/diagnosis/medicines to format receipt beautifully
        String docName = "Metropolitan Healthcare Clinic";
        String diagnosis = "";
        String medications = "";
        
        String sql = "SELECT d.full_name AS doc_name, pr.diagnosis, pr.medicine_details " +
                     "FROM appointments a " +
                     "JOIN doctors d ON a.doctor_id = d.id " +
                     "LEFT JOIN prescriptions pr ON a.id = pr.appointment_id " +
                     "WHERE a.id = ?";
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, bill.getAppointmentId());
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    docName = rs.getString("doc_name");
                    diagnosis = rs.getString("diagnosis");
                    medications = rs.getString("medicine_details");
                }
            }
            
            File downloadedFile = ReceiptGenerator.generateReceiptFile(
                bill, 
                lblPatientName.getText().replace("Welcome, ", ""), 
                docName, 
                bill.getBillingDate(), 
                diagnosis, 
                medications
            );
            
            showAlert(
                AlertType.INFORMATION, 
                "Receipt Downloaded", 
                "Invoice downloaded successfully!\nFile location:\n" + downloadedFile.getAbsolutePath()
            );
            
        } catch (Exception e) {
            showAlert(AlertType.ERROR, "Receipt Error", "Failed to download invoice receipt: " + e.getMessage());
        }
    }

    // Tab Switching logic
    private void clearNavStyles() {
        btnNavDashboard.getStyleClass().clear();
        btnNavDashboard.getStyleClass().add("sidebar-button");
        btnNavBook.getStyleClass().clear();
        btnNavBook.getStyleClass().add("sidebar-button");
        btnNavRecords.getStyleClass().clear();
        btnNavRecords.getStyleClass().add("sidebar-button");
        btnNavBilling.getStyleClass().clear();
        btnNavBilling.getStyleClass().add("sidebar-button");
        
        paneDashboard.setVisible(false);
        paneBook.setVisible(false);
        paneRecords.setVisible(false);
        paneBilling.setVisible(false);
    }

    @FXML
    void showDashboard(ActionEvent event) {
        clearNavStyles();
        btnNavDashboard.getStyleClass().clear();
        btnNavDashboard.getStyleClass().add("sidebar-button-active");
        paneDashboard.setVisible(true);
        animateViewSwitch(paneDashboard);
        loadDashboardData();
    }

    @FXML
    void showBook(ActionEvent event) {
        clearNavStyles();
        btnNavBook.getStyleClass().clear();
        btnNavBook.getStyleClass().add("sidebar-button-active");
        paneBook.setVisible(true);
        animateViewSwitch(paneBook);
    }

    @FXML
    void showRecords(ActionEvent event) {
        clearNavStyles();
        btnNavRecords.getStyleClass().clear();
        btnNavRecords.getStyleClass().add("sidebar-button-active");
        paneRecords.setVisible(true);
        animateViewSwitch(paneRecords);
        loadMedicalRecords();
    }

    @FXML
    void showBilling(ActionEvent event) {
        clearNavStyles();
        btnNavBilling.getStyleClass().clear();
        btnNavBilling.getStyleClass().add("sidebar-button-active");
        paneBilling.setVisible(true);
        animateViewSwitch(paneBilling);
        loadBillingInvoices();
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
            
            // Logout transition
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

    // Lightweight Helper class for doctor elements
    private static class DoctorDoc {
        int id;
        String fullName;
        String specialty;
        String email;
        String availability;
        
        DoctorDoc(int id, String fullName, String specialty, String email, String availability) {
            this.id = id;
            this.fullName = fullName;
            this.specialty = specialty;
            this.email = email;
            this.availability = availability;
        }
    }
}
