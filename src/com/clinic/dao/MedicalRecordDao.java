package com.clinic.dao;

import com.clinic.db.DatabaseManager;
import com.clinic.model.MedicalRecord;

import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordDao {

    private static final String BASE_SELECT =
            "SELECT m.record_id, m.patient_id, m.appointment_id, m.diagnosis, m.treatment, m.record_date, m.notes, " +
            "p.patient_name, d.doctor_name, a.appointment_date " +
            "FROM medical_records m " +
            "JOIN appointments a ON m.appointment_id = a.appointment_id " +
            "JOIN patients p ON m.patient_id = p.patient_id " +
            "JOIN doctors d ON a.doctor_id = d.doctor_id ";

    public List<MedicalRecord> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY m.record_date DESC, m.record_id DESC";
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
            String insertSql = "INSERT INTO medical_records (patient_id, appointment_id, diagnosis, treatment, record_date, notes) VALUES (?, ?, ?, ?, ?, ?)";
            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(insertSql)) {
                ps.setInt(1, record.getPatientId());
                ps.setInt(2, record.getAppointmentId());
                ps.setString(3, record.getDiagnosis());
                ps.setString(4, record.getTreatment());
                ps.setDate(5, Date.valueOf(record.getRecordDate()));
                ps.setString(6, record.getNotes());
                ps.executeUpdate();
            }
        } else {
            String updateSql = "UPDATE medical_records SET patient_id = ?, diagnosis = ?, treatment = ?, record_date = ?, notes = ? WHERE appointment_id = ?";
            try (Connection conn = DatabaseManager.getConnection();
                 PreparedStatement ps = conn.prepareStatement(updateSql)) {
                ps.setInt(1, record.getPatientId());
                ps.setString(2, record.getDiagnosis());
                ps.setString(3, record.getTreatment());
                ps.setDate(4, Date.valueOf(record.getRecordDate()));
                ps.setString(5, record.getNotes());
                ps.setInt(6, record.getAppointmentId());
                ps.executeUpdate();
            }
        }
    }

    public void delete(int recordId) throws SQLException {
        String sql = "DELETE FROM medical_records WHERE record_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, recordId);
            ps.executeUpdate();
        }
    }

    private MedicalRecord mapRow(ResultSet rs) throws SQLException {
        MedicalRecord m = new MedicalRecord();
        m.setRecordId(rs.getInt("record_id"));
        m.setPatientId(rs.getInt("patient_id"));
        m.setAppointmentId(rs.getInt("appointment_id"));
        m.setDiagnosis(rs.getString("diagnosis"));
        m.setTreatment(rs.getString("treatment"));
        Date rd = rs.getDate("record_date");
        if (rd != null) m.setRecordDate(rd.toLocalDate());
        m.setNotes(rs.getString("notes"));
        m.setPatientName(rs.getString("patient_name"));
        m.setDoctorName(rs.getString("doctor_name"));
        m.setAppointmentDate(String.valueOf(rs.getDate("appointment_date")));
        return m;
    }
}
