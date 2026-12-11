package com.clinic.dao;

import com.clinic.db.DatabaseManager;
import com.clinic.model.Patient;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class PatientDao {

    public List<Patient> findAll() throws SQLException {
        String sql = "SELECT patient_id, patient_name, date_of_birth, gender, phone, address, email FROM patients ORDER BY patient_id DESC";
        List<Patient> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Patient> search(String keyword) throws SQLException {
        String sql = "SELECT patient_id, patient_name, date_of_birth, gender, phone, address, email FROM patients " +
                     "WHERE LOWER(patient_name) LIKE ? OR phone LIKE ? ORDER BY patient_id DESC";
        List<Patient> list = new ArrayList<>();
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, "%" + keyword.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(Patient patient) throws SQLException {
        String sql = "INSERT INTO patients (patient_name, date_of_birth, gender, phone, address, email) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, patient.getPatientName());
            ps.setDate(2, Date.valueOf(patient.getDateOfBirth()));
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getAddress());
            ps.setString(6, patient.getEmail());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void update(Patient patient) throws SQLException {
        String sql = "UPDATE patients SET patient_name = ?, date_of_birth = ?, gender = ?, phone = ?, address = ?, email = ? WHERE patient_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, patient.getPatientName());
            ps.setDate(2, Date.valueOf(patient.getDateOfBirth()));
            ps.setString(3, patient.getGender());
            ps.setString(4, patient.getPhone());
            ps.setString(5, patient.getAddress());
            ps.setString(6, patient.getEmail());
            ps.setInt(7, patient.getPatientId());
            ps.executeUpdate();
        }
    }

    public void delete(int patientId) throws SQLException {
        String sql = "DELETE FROM patients WHERE patient_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, patientId);
            ps.executeUpdate();
        }
    }

    private Patient mapRow(ResultSet rs) throws SQLException {
        Patient p = new Patient();
        p.setPatientId(rs.getInt("patient_id"));
        p.setPatientName(rs.getString("patient_name"));
        Date dob = rs.getDate("date_of_birth");
        if (dob != null) p.setDateOfBirth(dob.toLocalDate());
        p.setGender(rs.getString("gender"));
        p.setPhone(rs.getString("phone"));
        p.setAddress(rs.getString("address"));
        p.setEmail(rs.getString("email"));
        return p;
    }
}
