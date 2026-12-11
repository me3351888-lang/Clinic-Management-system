package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.Payment;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.math.BigDecimal;
import java.util.List;

public class PaymentsPanel extends JPanel {
    private final ClinicService service;

    private final JComboBox<Appointment> appointmentCombo = new JComboBox<>();
    private final JLabel balanceLabel = new JLabel("Fee: - | Total Paid: -");
    private final JTextField amountField = new JTextField(10);
    private final JComboBox<String> methodCombo = new JComboBox<>(new String[]{"CASH", "CARD", "INSURANCE"});
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"PAID", "PENDING", "REFUNDED"});
    private final JTextField notesField = new JTextField(20);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Appt #", "Patient", "Appt Date", "Amount", "Method", "Status", "Paid At", "Notes"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedPaymentId = null;

    public PaymentsPanel(ClinicService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BG_LIGHT);
        initUi();
        refresh();
    }

    private void initUi() {
        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel formCard = UiTheme.cardPanel("Payments & Medical Fees (Multiple Payments per Appointment)");
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Appointment*:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; formCard.add(appointmentCombo, gbc);
        gbc.gridx = 4; gbc.gridwidth = 2; formCard.add(balanceLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel("Amount*:"), gbc);
        gbc.gridx = 1; formCard.add(amountField, gbc);
        gbc.gridx = 2; formCard.add(new JLabel("Method:"), gbc);
        gbc.gridx = 3; formCard.add(methodCombo, gbc);
        gbc.gridx = 4; formCard.add(new JLabel("Status:"), gbc);
        gbc.gridx = 5; formCard.add(statusCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 2; formCard.add(new JLabel("Notes:"), gbc);
        gbc.gridx = 1; gbc.gridwidth = 5; formCard.add(notesField, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setOpaque(false);
        JButton addBtn = UiTheme.createButton("Record Payment", UiTheme.SUCCESS);
        JButton markPaidBtn = UiTheme.createButton("Mark PAID", UiTheme.PRIMARY);
        JButton refundBtn = UiTheme.createButton("Mark REFUNDED", UiTheme.WARNING);
        btnRow.add(addBtn);
        btnRow.add(markPaidBtn);
        btnRow.add(refundBtn);

        if (AccessControl.hasRole(UserRole.ADMIN)) {
            JButton deleteBtn = UiTheme.createButton("Delete Payment", UiTheme.DANGER);
            btnRow.add(deleteBtn);
            deleteBtn.addActionListener(e -> deletePayment());
        }

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 6;
        formCard.add(btnRow, gbc);
        add(formCard, BorderLayout.SOUTH);

        appointmentCombo.addActionListener(e -> updateBalanceSummary());
        addBtn.addActionListener(e -> recordPayment());
        markPaidBtn.addActionListener(e -> changeStatus("PAID"));
        refundBtn.addActionListener(e -> changeStatus("REFUNDED"));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                selectedPaymentId = (Integer) tableModel.getValueAt(table.getSelectedRow(), 0);
            }
        });
    }

    public void refresh() {
        try {
            appointmentCombo.removeAllItems();
            for (Appointment a : service.getAppointments("", "ALL")) {
                appointmentCombo.addItem(a);
            }
            updateBalanceSummary();

            List<Payment> list = service.getPayments();
            tableModel.setRowCount(0);
            for (Payment p : list) {
                tableModel.addRow(new Object[]{
                        p.getId(), p.getAppointmentId(), p.getPatientName(), p.getAppointmentDate(),
                        p.getAmount(), p.getPaymentMethod(), p.getPaymentStatus(), p.getPaidAt(), p.getNotes()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void updateBalanceSummary() {
        Appointment a = (Appointment) appointmentCombo.getSelectedItem();
        if (a == null) {
            balanceLabel.setText("Fee: - | Total Paid: -");
            return;
        }
        try {
            BigDecimal paid = service.getTotalPaidForAppointment(a.getId());
            BigDecimal fee = a.getConsultationFee() != null ? a.getConsultationFee() : BigDecimal.ZERO;
            balanceLabel.setText("Fee: " + fee + " | Total Paid: " + paid);
        } catch (Exception ignored) {
            balanceLabel.setText("Fee: - | Total Paid: -");
        }
    }

    private void recordPayment() {
        Appointment a = (Appointment) appointmentCombo.getSelectedItem();
        if (a == null) {
            UiTheme.showError(this, "Please select an appointment.");
            return;
        }
        try {
            service.recordPayment(
                    a.getId(), amountField.getText(),
                    (String) methodCombo.getSelectedItem(),
                    (String) statusCombo.getSelectedItem(),
                    notesField.getText()
            );
            amountField.setText("");
            notesField.setText("");
            refresh();
            UiTheme.showInfo(this, "Payment recorded.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void changeStatus(String newStatus) {
        if (selectedPaymentId == null) {
            UiTheme.showError(this, "Please select a payment row first.");
            return;
        }
        try {
            service.updatePaymentStatus(selectedPaymentId, newStatus);
            refresh();
            UiTheme.showInfo(this, "Payment status updated to " + newStatus + ".");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void deletePayment() {
        if (selectedPaymentId == null) {
            UiTheme.showError(this, "Please select a payment row first.");
            return;
        }
        try {
            service.deletePayment(selectedPaymentId);
            selectedPaymentId = null;
            refresh();
            UiTheme.showInfo(this, "Payment deleted.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }
}
