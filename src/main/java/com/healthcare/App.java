package com.healthcare;

import com.healthcare.config.DatabaseConfig;
import com.healthcare.security.PasswordHasher;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.sql.Connection;
import javafx.application.Platform;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.stream.Collectors;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;

public class App extends Application {
    @Override
    public void start(Stage stage) throws Exception {
        try {
            // NEW DIAGNOSTIC: Tell JavaFX NOT to close the app if the window vanishes
            Platform.setImplicitExit(false);
            System.out.println(
                    "[DIAGNOSTIC] Implicit exit disabled. The app should now stay alive even if the window drops.");

            setupDatabaseStructure();

            System.out.println("[DIAGNOSTIC] Database setup complete. Attempting to locate and load login.fxml...");
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/fxml/login.fxml"));
            Parent root = loader.load();

            System.out.println("[DIAGNOSTIC] login.fxml successfully loaded into memory!");
            Scene scene = new Scene(root);

            stage.setTitle("Metropolitan Healthcare Console");
            stage.setScene(scene);
            stage.setResizable(true);
            stage.setMinWidth(420);
            stage.setMinHeight(600);

            System.out.println("[DIAGNOSTIC] Displaying primary stage...");
            stage.show();
            System.out.println("[DIAGNOSTIC] Stage is showing successfully!");

        } catch (Throwable t) {
            System.err.println("\n!!! CRITICAL ERROR ATTEMPTING TO LAUNCH JAVAFX WINDOW !!!");
            t.printStackTrace();
            System.exit(1);
        }
    }

    @Override
    public void stop() throws Exception {
        // NEW DIAGNOSTIC: Force a stack trace to see EXACTLY what triggered the
        // shutdown
        System.out.println("\n==========================================================");
        System.out.println("[DIAGNOSTIC] stop() has been called! Printing invocation stack:");
        Thread.dumpStack();
        System.out.println("==========================================================\n");

        DatabaseConfig.shutdown();
        super.stop();
    }

    /**
     * Inspects the database, runs schema.sql if empty, and seeds demo actors
     * automatically.
     */
    private void setupDatabaseStructure() {
        try (Connection conn = DatabaseConfig.getConnection()) {
            System.out.println("Checking database schema structure...");

            // Check if users table exists by querying information_schema
            boolean tablesExist = false;
            String checkSql = "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'healthcare_db' AND table_name = 'users'";
            try (PreparedStatement ps = conn.prepareStatement(checkSql);
                    ResultSet rs = ps.executeQuery()) {
                if (rs.next() && rs.getInt(1) > 0) {
                    tablesExist = true;
                }
            }

            if (!tablesExist) {
                System.out.println("No schema detected. Creating schema tables...");
                executeSchemaSql(conn);
            } else {
                System.out.println("Schema structure is intact.");
            }

            // Seed demo actors if database is clean
            seedDemoData(conn);

        } catch (Exception e) {
            System.err.println("Database initialization warning: " + e.getMessage());
            e.printStackTrace();
        }
    }

    private void executeSchemaSql(Connection conn) throws Exception {
        try (InputStream in = getClass().getResourceAsStream("/schema.sql");
                BufferedReader reader = new BufferedReader(new InputStreamReader(in))) {

            String schemaSql = reader.lines().collect(Collectors.joining("\n"));

            // Split by ';' and execute each statement
            try (Statement stmt = conn.createStatement()) {
                for (String part : schemaSql.split(";")) {
                    String trimmed = part.trim();
                    if (!trimmed.isEmpty()) {
                        stmt.execute(trimmed);
                    }
                }
            }
            System.out.println("Schema tables successfully created.");
        }
    }

    private void seedDemoData(Connection conn) {
        try {
            // Check if users exist
            String countSql = "SELECT COUNT(*) FROM users";
            try (Statement stmt = conn.createStatement();
                    ResultSet rs = stmt.executeQuery(countSql)) {
                if (rs.next() && rs.getInt(1) > 0) {
                    System.out.println("Database already populated. Skipping seeding.");
                    return;
                }
            }

            System.out.println("Database is empty. Seeding clinic demo data...");
            conn.setAutoCommit(false);

            // 1. Seed Administrator
            String adminUserSql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, ?)";
            try (PreparedStatement ps = conn.prepareStatement(adminUserSql)) {
                ps.setString(1, "admin");
                ps.setString(2, PasswordHasher.hash("admin123"));
                ps.setString(3, "ADMIN");
                ps.executeUpdate();
            }

            // 2. Seed Doctor 1
            int docId1 = -1;
            try (PreparedStatement ps = conn.prepareStatement(adminUserSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "doctor");
                ps.setString(2, PasswordHasher.hash("doctor123"));
                ps.setString(3, "DOCTOR");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        String docDetailsSql = "INSERT INTO doctors (user_id, full_name, specialty, email, phone) VALUES (?, ?, ?, ?, ?)";
                        try (PreparedStatement psDoc = conn.prepareStatement(docDetailsSql,
                                Statement.RETURN_GENERATED_KEYS)) {
                            psDoc.setInt(1, userId);
                            psDoc.setString(2, "Elizabeth Blackwell");
                            psDoc.setString(3, "Cardiology");
                            psDoc.setString(4, "blackwell@metropolitan.com");
                            psDoc.setString(5, "(555) 019-9300");
                            psDoc.executeUpdate();
                            try (ResultSet rsD = psDoc.getGeneratedKeys()) {
                                if (rsD.next())
                                    docId1 = rsD.getInt(1);
                            }
                        }
                    }
                }
            }

            // 2b. Seed Doctor 2
            int docId2 = -1;
            try (PreparedStatement ps = conn.prepareStatement(adminUserSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "doctor2");
                ps.setString(2, PasswordHasher.hash("doctor123"));
                ps.setString(3, "DOCTOR");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        String docDetailsSql = "INSERT INTO doctors (user_id, full_name, specialty, email, phone) VALUES (?, ?, ?, ?, ?)";
                        try (PreparedStatement psDoc = conn.prepareStatement(docDetailsSql,
                                Statement.RETURN_GENERATED_KEYS)) {
                            psDoc.setInt(1, userId);
                            psDoc.setString(2, "Gregory House");
                            psDoc.setString(3, "Diagnostics");
                            psDoc.setString(4, "house@metropolitan.com");
                            psDoc.setString(5, "(555) 019-9400");
                            psDoc.executeUpdate();
                            try (ResultSet rsD = psDoc.getGeneratedKeys()) {
                                if (rsD.next())
                                    docId2 = rsD.getInt(1);
                            }
                        }
                    }
                }
            }

            // 3. Seed Patient
            int patId = -1;
            try (PreparedStatement ps = conn.prepareStatement(adminUserSql, Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "patient");
                ps.setString(2, PasswordHasher.hash("patient123"));
                ps.setString(3, "PATIENT");
                ps.executeUpdate();
                try (ResultSet rs = ps.getGeneratedKeys()) {
                    if (rs.next()) {
                        int userId = rs.getInt(1);
                        String patDetailsSql = "INSERT INTO patients (user_id, full_name, email, phone, dob, gender) VALUES (?, ?, ?, ?, ?, ?)";
                        try (PreparedStatement psPat = conn.prepareStatement(patDetailsSql,
                                Statement.RETURN_GENERATED_KEYS)) {
                            psPat.setInt(1, userId);
                            psPat.setString(2, "John Doe");
                            psPat.setString(3, "johndoe@gmail.com");
                            psPat.setString(4, "(555) 123-9876");
                            psPat.setString(5, "1988-04-12");
                            psPat.setString(6, "Male");
                            psPat.executeUpdate();
                            try (ResultSet rsP = psPat.getGeneratedKeys()) {
                                if (rsP.next())
                                    patId = rsP.getInt(1);
                            }
                        }
                    }
                }
            }

            // 4. Seed basic Appointments history & future slots
            if (patId != -1 && docId1 != -1 && docId2 != -1) {
                // Completed Appointment with prescription & bill
                String apptSql = "INSERT INTO appointments (patient_id, doctor_id, appointment_date, status, reason) VALUES (?, ?, ?, ?, ?)";
                int apptId = -1;
                try (PreparedStatement ps = conn.prepareStatement(apptSql, Statement.RETURN_GENERATED_KEYS)) {
                    ps.setInt(1, patId);
                    ps.setInt(2, docId1);
                    ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now().minusDays(3)));
                    ps.setString(4, "COMPLETED");
                    ps.setString(5, "Chest pain checkup");
                    ps.executeUpdate();
                    try (ResultSet rs = ps.getGeneratedKeys()) {
                        if (rs.next())
                            apptId = rs.getInt(1);
                    }
                }

                if (apptId != -1) {
                    // Seed prescription
                    String presSql = "INSERT INTO prescriptions (appointment_id, patient_id, doctor_id, diagnosis, medicine_details, notes, bill_total) VALUES (?, ?, ?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(presSql)) {
                        ps.setInt(1, apptId);
                        ps.setInt(2, patId);
                        ps.setInt(3, docId1);
                        ps.setString(4, "Mild Arrhythmia");
                        ps.setString(5, "Metoprolol - 25mg - Daily morning");
                        ps.setString(6, "Ensure proper hydration and avoid caffeine for two weeks.");
                        ps.setDouble(7, 150.00);
                        ps.executeUpdate();
                    }

                    // Seed bill
                    String billSql = "INSERT INTO bills (appointment_id, patient_id, total_amount, paid_amount, status) VALUES (?, ?, ?, ?, ?)";
                    try (PreparedStatement ps = conn.prepareStatement(billSql)) {
                        ps.setInt(1, apptId);
                        ps.setInt(2, patId);
                        ps.setDouble(3, 150.00);
                        ps.setDouble(4, 150.00);
                        ps.setString(5, "PAID");
                        ps.executeUpdate();
                    }
                }

                // Scheduled upcoming appointment
                try (PreparedStatement ps = conn.prepareStatement(apptSql)) {
                    ps.setInt(1, patId);
                    ps.setInt(2, docId2);
                    ps.setTimestamp(3, Timestamp.valueOf(LocalDateTime.now().plusDays(4).withHour(10).withMinute(0)));
                    ps.setString(4, "SCHEDULED");
                    ps.setString(5, "Consultation for persistent migraines");
                    ps.executeUpdate();
                }
            }

            conn.commit();
            System.out.println("Clinic demo data successfully seeded!");

        } catch (Exception e) {
            try {
                conn.rollback();
            } catch (Exception se) {
                se.printStackTrace();
            }
            System.err.println("Failed to seed demo data: " + e.getMessage());
            e.printStackTrace();
        } finally {
            try {
                conn.setAutoCommit(true);
            } catch (Exception se) {
                se.printStackTrace();
            }
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
