package com.healthcare.models;

public class Doctor {
    private int id;
    private int userId;
    private String fullName;
    private String specialty;
    private String email;
    private String phone;
    private String availabilityHours; // Store raw JSON or structured string

    public Doctor() {}

    public Doctor(int id, int userId, String fullName, String specialty, String email, String phone, String availabilityHours) {
        this.id = id;
        this.userId = userId;
        this.fullName = fullName;
        this.specialty = specialty;
        this.email = email;
        this.phone = phone;
        this.availabilityHours = availabilityHours;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getSpecialty() { return specialty; }
    public void setSpecialty(String specialty) { this.specialty = specialty; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getAvailabilityHours() { return availabilityHours; }
    public void setAvailabilityHours(String availabilityHours) { this.availabilityHours = availabilityHours; }
}
