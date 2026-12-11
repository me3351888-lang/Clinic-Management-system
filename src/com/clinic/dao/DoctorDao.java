package com.clinic.dao;

import com.clinic.db.DatabaseManager;
import com.clinic.model.Doctor;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class DoctorDao {

    public List<Doctor> findAll() throws SQLException {
        String sql = "SELECT doctor_id, doctor_name, phone, email, specialization FROM doctors ORDER BY doctor_id DESC";
        List<Doctor> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Doctor> search(String keyword) throws SQLException {
        String sql = "SELECT doctor_id, doctor_name, phone, email, specialization FROM doctors " +
                     "WHERE LOWER(doctor_name) LIKE ? OR LOWER(specialization) LIKE ? ORDER BY doctor_id DESC";
        List<Doctor> list = new ArrayList<>();
        String pattern = "%" + keyword.trim().toLowerCase() + "%";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setString(2, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public int insert(Doctor doctor) throws SQLException {
        String sql = "INSERT INTO doctors (doctor_name, phone, email, specialization) VALUES (?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, doctor.getDoctorName());
            ps.setString(2, doctor.getPhone());
            ps.setString(3, doctor.getEmail());
            ps.setString(4, doctor.getSpecialization());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void update(Doctor doctor) throws SQLException {
        String sql = "UPDATE doctors SET doctor_name = ?, phone = ?, email = ?, specialization = ? WHERE doctor_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, doctor.getDoctorName());
            ps.setString(2, doctor.getPhone());
            ps.setString(3, doctor.getEmail());
            ps.setString(4, doctor.getSpecialization());
            ps.setInt(5, doctor.getDoctorId());
            ps.executeUpdate();
        }
    }

    public void delete(int doctorId) throws SQLException {
        String sql = "DELETE FROM doctors WHERE doctor_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, doctorId);
            ps.executeUpdate();
        }
    }

    private Doctor mapRow(ResultSet rs) throws SQLException {
        Doctor d = new Doctor();
        d.setDoctorId(rs.getInt("doctor_id"));
        d.setDoctorName(rs.getString("doctor_name"));
        d.setPhone(rs.getString("phone"));
        d.setEmail(rs.getString("email"));
        d.setSpecialization(rs.getString("specialization"));
        return d;
    }
}
