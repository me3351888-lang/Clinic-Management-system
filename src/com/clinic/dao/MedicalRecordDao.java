package com.clinic.dao;

import com.clinic.db.DatabaseManager;
import com.clinic.model.MedicalRecord;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDao {

    private static final String BASE_SELECT =
            "SELECT m.id, m.appointment_id, m.diagnosis, m.treatment, m.notes, m.created_at, m.updated_at, " +
            "p.full_name AS patient_name, d.full_name AS doctor_name, a.appointment_date " +
            "FROM medical_records m " +
            "JOIN appointments a ON m.appointment_id = a.id " +
            "JOIN patients p ON a.patient_id = p.id " +
            "JOIN doctors d ON a.doctor_id = d.id ";

    public List<MedicalRecord> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY m.updated_at DESC";
        List<MedicalRecord> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public MedicalRecord findByAppointmentId(int appointmentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE m.appointment_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public void upsert(MedicalRecord record) throws SQLException {
        MedicalRecord existing = findByAppointmentId(record.getAppointmentId());
        if (existing == null) {
            String insertSql = "INSERT INTO medical_records (appointment_id, diagnosis, treatment, notes) VALUES (?, ?, ?, ?)";
            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, record.getAppointmentId());
                ps.setString(2, record.getDiagnosis());
                ps.setString(3, record.getTreatment());
                ps.setString(4, record.getNotes());
                ps.executeUpdate();
            }
        } else {
            String updateSql = "UPDATE medical_records SET diagnosis = ?, treatment = ?, notes = ?, updated_at = CURRENT_TIMESTAMP WHERE appointment_id = ?";
            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setString(1, record.getDiagnosis());
                ps.setString(2, record.getTreatment());
                ps.setString(3, record.getNotes());
                ps.setInt(4, record.getAppointmentId());
                ps.executeUpdate();
            }
        }
    }

    public void delete(int id) throws SQLException {
        String sql = "DELETE FROM medical_records WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ps.executeUpdate();
        }
    }

    private MedicalRecord mapRow(ResultSet rs) throws SQLException {
        MedicalRecord m = new MedicalRecord();
        m.setId(rs.getInt("id"));
        m.setAppointmentId(rs.getInt("appointment_id"));
        m.setDiagnosis(rs.getString("diagnosis"));
        m.setTreatment(rs.getString("treatment"));
        m.setNotes(rs.getString("notes"));
        Timestamp c = rs.getTimestamp("created_at");
        if (c != null) m.setCreatedAt(c.toLocalDateTime());
        Timestamp u = rs.getTimestamp("updated_at");
        if (u != null) m.setUpdatedAt(u.toLocalDateTime());
        m.setPatientName(rs.getString("patient_name"));
        m.setDoctorName(rs.getString("doctor_name"));
        m.setAppointmentDate(String.valueOf(rs.getDate("appointment_date")));
        return m;
    }
}
