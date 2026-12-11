package com.clinic.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public class Doctor {
    private int id;
    private String fullName;
    private String specialization;
    private String phone;
    private String email;
    private BigDecimal consultationFee;
    private LocalDateTime createdAt;

    public Doctor() {}

    public Doctor(int id, String fullName, String specialization, String phone, String email, BigDecimal consultationFee) {
        this.id = id;
        this.fullName = fullName;
        this.specialization = specialization;
        this.phone = phone;
        this.email = email;
        this.consultationFee = consultationFee;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getSpecialization() { return specialization; }
    public void setSpecialization(String specialization) { this.specialization = specialization; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public BigDecimal getConsultationFee() { return consultationFee; }
    public void setConsultationFee(BigDecimal consultationFee) { this.consultationFee = consultationFee; }

    public LocalDateTime getCreatedAt() { return createdAt; }
    public void setCreatedAt(LocalDateTime createdAt) { this.createdAt = createdAt; }

    @Override
    public String toString() {
        return id + " - Dr. " + fullName + " (" + specialization + ")";
    }
}
