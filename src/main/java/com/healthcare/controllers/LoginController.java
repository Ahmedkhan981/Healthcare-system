package com.healthcare.controllers;

import com.healthcare.config.DatabaseConfig;
import com.healthcare.security.PasswordHasher;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDate;
import javafx.animation.FadeTransition;
import javafx.scene.Scene;
import javafx.util.Duration;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.AnchorPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

public class LoginController extends BaseController {

    @FXML private AnchorPane rootPane;
    @FXML private HBox mainHBox;
    @FXML private VBox brandingPane;
    @FXML private Button btnThemeToggle;
    @FXML private Button btnTabSignIn;
    @FXML private Button btnTabSignUp;
    @FXML private StackPane formStack;
    
    // Sign In Controls
    @FXML private VBox paneSignIn;
    @FXML private Label lblSignInError;
    @FXML private TextField txtSignInUsername;
    @FXML private PasswordField txtSignInPassword;
    @FXML private ComboBox<String> cmbSignInRole;
    
    // Sign Up Controls
    @FXML private VBox paneSignUp;
    @FXML private Label lblSignUpError;
    @FXML private TextField txtSignUpUsername;
    @FXML private PasswordField txtSignUpPassword;
    @FXML private TextField txtSignUpName;
    @FXML private TextField txtSignUpEmail;
    @FXML private TextField txtSignUpPhone;
    @FXML private DatePicker dpSignUpDob;
    @FXML private ComboBox<String> cmbSignUpGender;

    @FXML
    public void initialize() {
        // Initialize theme styling on startup
        applyTheme(rootPane);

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

    private void handleResponsiveLayout(double width) {
        if (width < 760) {
            // Mobile/Tablet mode: Hide the branding pane
            if (brandingPane.isVisible()) {
                brandingPane.setVisible(false);
                brandingPane.setManaged(false);
            }
        } else {
            // Laptop/Computer mode: Show the branding pane
            if (!brandingPane.isVisible()) {
                brandingPane.setVisible(true);
                brandingPane.setManaged(true);
            }
        }
    }


    @FXML
    void handleThemeToggle(ActionEvent event) {
        toggleTheme(rootPane);
    }

    @FXML
    void showSignInTab(ActionEvent event) {
        btnTabSignIn.getStyleClass().clear();
        btnTabSignIn.getStyleClass().add("sidebar-button-active");
        btnTabSignUp.getStyleClass().clear();
        btnTabSignUp.getStyleClass().add("sidebar-button");
        
        paneSignIn.setVisible(true);
        paneSignUp.setVisible(false);
        animateViewSwitch(paneSignIn);
    }

    @FXML
    void showSignUpTab(ActionEvent event) {
        btnTabSignUp.getStyleClass().clear();
        btnTabSignUp.getStyleClass().add("sidebar-button-active");
        btnTabSignIn.getStyleClass().clear();
        btnTabSignIn.getStyleClass().add("sidebar-button");
        
        paneSignIn.setVisible(false);
        paneSignUp.setVisible(true);
        animateViewSwitch(paneSignUp);
    }

    @FXML
    void handleSignInSubmit(ActionEvent event) {
        lblSignInError.setVisible(false);
        
        String username = txtSignInUsername.getText().trim();
        String password = txtSignInPassword.getText();
        String selectedRole = cmbSignInRole.getValue();
        
        if (username.isEmpty() || password.isEmpty() || selectedRole == null) {
            lblSignInError.setText("Please fill in all sign-in fields.");
            lblSignInError.setVisible(true);
            return;
        }

        String dbRole = selectedRole.toUpperCase();
        String sql;
        if ("DOCTOR".equals(dbRole)) {
            sql = "SELECT u.* FROM users u JOIN doctors d ON u.id = d.user_id WHERE (u.username = ? OR d.full_name = ?) AND u.role = 'DOCTOR'";
        } else if ("PATIENT".equals(dbRole)) {
            sql = "SELECT u.* FROM users u JOIN patients p ON u.id = p.user_id WHERE (u.username = ? OR p.full_name = ?) AND u.role = 'PATIENT'";
        } else {
            sql = "SELECT * FROM users WHERE username = ? AND role = 'ADMIN'";
        }
        
        try (Connection conn = DatabaseConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            if ("DOCTOR".equals(dbRole) || "PATIENT".equals(dbRole)) {
                ps.setString(1, username);
                ps.setString(2, username);
            } else {
                ps.setString(1, username);
            }
            
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    String hashed = rs.getString("password_hash");
                    int userId = rs.getInt("id");
                    String realUsername = rs.getString("username");
                    
                    if (PasswordHasher.verify(password, hashed)) {
                        // Routing to proper dashboards
                        routeUser(userId, realUsername, dbRole);
                    } else {
                        lblSignInError.setText("Incorrect password.");
                        lblSignInError.setVisible(true);
                    }
                } else {
                    lblSignInError.setText("No user registered with this role.");
                    lblSignInError.setVisible(true);
                }
            }
            
        } catch (Exception e) {
            lblSignInError.setText("Database Connection Error: " + e.getMessage());
            lblSignInError.setVisible(true);
            e.printStackTrace();
        }
    }

    @FXML
    void handleSignUpSubmit(ActionEvent event) {
        lblSignUpError.setVisible(false);
        
        String username = txtSignUpUsername.getText().trim();
        String password = txtSignUpPassword.getText();
        String name = txtSignUpName.getText().trim();
        String email = txtSignUpEmail.getText().trim();
        String phone = txtSignUpPhone.getText().trim();
        LocalDate dob = dpSignUpDob.getValue();
        String gender = cmbSignUpGender.getValue();
        
        if (username.isEmpty() || password.isEmpty() || name.isEmpty() || email.isEmpty()) {
            lblSignUpError.setText("Username, Password, Full Name, and Email are required *");
            lblSignUpError.setVisible(true);
            return;
        }

        Connection conn = null;
        try {
            conn = DatabaseConfig.getConnection();
            conn.setAutoCommit(false); // Transaction to insert into both tables
            
            // Check username availability
            String checkSql = "SELECT id FROM users WHERE username = ?";
            try (PreparedStatement checkPs = conn.prepareStatement(checkSql)) {
                checkPs.setString(1, username);
                try (ResultSet rs = checkPs.executeQuery()) {
                    if (rs.next()) {
                        lblSignUpError.setText("Username is already taken.");
                        lblSignUpError.setVisible(true);
                        conn.rollback();
                        return;
                    }
                }
            }
            
            // Hash password
            String hashed = PasswordHasher.hash(password);
            
            // Insert User
            String insertUserSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'PATIENT')";
            int userId = -1;
            try (PreparedStatement psUser = conn.prepareStatement(insertUserSql, Statement.RETURN_GENERATED_KEYS)) {
                psUser.setString(1, username);
                psUser.setString(2, hashed);
                psUser.executeUpdate();
                
                try (ResultSet generatedKeys = psUser.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        userId = generatedKeys.getInt(1);
                    }
                }
            }
            
            if (userId == -1) {
                throw new SQLException("Failed to create user entry.");
            }
            
            // Insert Patient Details
            String insertPatSql = "INSERT INTO patients (user_id, full_name, email, phone, dob, gender) VALUES (?, ?, ?, ?, ?, ?)";
            try (PreparedStatement psPat = conn.prepareStatement(insertPatSql)) {
                psPat.setInt(1, userId);
                psPat.setString(2, name);
                psPat.setString(3, email);
                psPat.setString(4, phone.isEmpty() ? null : phone);
                psPat.setString(5, dob == null ? null : dob.toString());
                psPat.setString(6, gender == null ? null : gender);
                psPat.executeUpdate();
            }
            
            conn.commit();
            showAlert(AlertType.INFORMATION, "Success", "Patient Account created successfully! Please Sign In.");
            showSignInTab(null);
            
        } catch (Exception e) {
            if (conn != null) {
                try { conn.rollback(); } catch (SQLException se) { se.printStackTrace(); }
            }
            lblSignUpError.setText("Error during signup: " + e.getMessage());
            lblSignUpError.setVisible(true);
            e.printStackTrace();
        } finally {
            if (conn != null) {
                try { conn.close(); } catch (SQLException se) { se.printStackTrace(); }
            }
        }
    }

    private void routeUser(int userId, String username, String role) throws IOException {
        String fxmlFile = "";
        Object controller = null;
        
        FXMLLoader loader = new FXMLLoader();
        
        switch (role) {
            case "PATIENT":
                fxmlFile = "/fxml/patient.fxml";
                loader.setLocation(getClass().getResource(fxmlFile));
                Parent patientRoot = loader.load();
                PatientController patCtrl = loader.getController();
                patCtrl.setPatientSession(userId, username);
                replaceSceneRoot(patientRoot);
                break;
                
            case "DOCTOR":
                fxmlFile = "/fxml/doctor.fxml";
                loader.setLocation(getClass().getResource(fxmlFile));
                Parent doctorRoot = loader.load();
                DoctorController docCtrl = loader.getController();
                docCtrl.setDoctorSession(userId, username);
                replaceSceneRoot(doctorRoot);
                break;
                
            case "ADMIN":
                fxmlFile = "/fxml/admin.fxml";
                loader.setLocation(getClass().getResource(fxmlFile));
                Parent adminRoot = loader.load();
                AdminController adminCtrl = loader.getController();
                adminCtrl.setAdminSession(userId, username);
                replaceSceneRoot(adminRoot);
                break;
        }
    }

    private void replaceSceneRoot(Parent newRoot) {
        Stage stage = (Stage) rootPane.getScene().getWindow();
        Scene scene = stage.getScene();
        
        // Beautiful Fade Transition when switching portal stages
        FadeTransition fade = new FadeTransition(Duration.millis(250), scene.getRoot());
        fade.setFromValue(1.0);
        fade.setToValue(0.1);
        fade.setOnFinished(e -> {
            applyTheme(newRoot);
            scene.setRoot(newRoot);
            FadeTransition fadeIn = new FadeTransition(Duration.millis(250), newRoot);
            fadeIn.setFromValue(0.1);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        fade.play();
    }
}
