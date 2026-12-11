package com.clinic.dao;

import com.clinic.db.DatabaseManager;
import com.clinic.model.Bill;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class BillDao {

    private static final String BASE_SELECT =
            "SELECT b.bill_id, b.patient_id, b.appointment_id, b.amount, b.bill_date, b.payment_status, " +
            "p.patient_name, a.appointment_date " +
            "FROM bills b " +
            "JOIN patients p ON b.patient_id = p.patient_id " +
            "JOIN appointments a ON b.appointment_id = a.appointment_id ";

    public List<Bill> findAll() throws SQLException {
        String sql = BASE_SELECT + "ORDER BY b.bill_date DESC, b.bill_id DESC";
        List<Bill> list = new ArrayList<>();
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public BigDecimal getTotalPaidForAppointment(int appointmentId) throws SQLException {
        String sql = "SELECT COALESCE(SUM(amount), 0) FROM bills WHERE appointment_id = ? AND payment_status = 'PAID'";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, appointmentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    BigDecimal val = rs.getBigDecimal(1);
                    return val != null ? val : BigDecimal.ZERO;
                }
            }
        }
        return BigDecimal.ZERO;
    }

    public int insert(Bill bill) throws SQLException {
        String sql = "INSERT INTO bills (patient_id, appointment_id, amount, bill_date, payment_status) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, bill.getPatientId());
            ps.setInt(2, bill.getAppointmentId());
            ps.setBigDecimal(3, bill.getAmount());
            ps.setDate(4, Date.valueOf(bill.getBillDate()));
            ps.setString(5, bill.getPaymentStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    return keys.getInt(1);
                }
            }
        }
        return -1;
    }

    public void updateStatus(int billId, String status) throws SQLException {
        String sql = "UPDATE bills SET payment_status = ? WHERE bill_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, billId);
            ps.executeUpdate();
        }
    }

    public void delete(int billId) throws SQLException {
        String sql = "DELETE FROM bills WHERE bill_id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, billId);
            ps.executeUpdate();
        }
    }

    private Bill mapRow(ResultSet rs) throws SQLException {
        Bill b = new Bill();
        b.setBillId(rs.getInt("bill_id"));
        b.setPatientId(rs.getInt("patient_id"));
        b.setAppointmentId(rs.getInt("appointment_id"));
        b.setAmount(rs.getBigDecimal("amount"));
        Date bd = rs.getDate("bill_date");
        if (bd != null) b.setBillDate(bd.toLocalDate());
        b.setPaymentStatus(rs.getString("payment_status"));
        b.setPatientName(rs.getString("patient_name"));
        b.setAppointmentDate(String.valueOf(rs.getDate("appointment_date")));
        return b;
    }
}
