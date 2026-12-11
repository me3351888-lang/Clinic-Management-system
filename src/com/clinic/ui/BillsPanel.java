package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.Bill;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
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
import java.time.LocalDate;
import java.util.List;

public class BillsPanel extends JPanel {
    private final ClinicService service;

    private final JComboBox<Appointment> appointmentCombo = new JComboBox<>();
    private final JLabel totalPaidLabel = new JLabel(I18n.t("bill.total") + " -");
    private final JTextField amountField = new JTextField(10);
    private final JTextField billDateField = new JTextField(LocalDate.now().toString(), 10);
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"PAID", "PENDING", "CANCELLED"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{
                    I18n.t("bill.col.id"), I18n.t("bill.col.pid"), I18n.t("bill.col.pname"),
                    I18n.t("bill.col.aid"), I18n.t("bill.col.amount"), I18n.t("bill.col.date"), I18n.t("bill.col.status")
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedBillId = null;

    public BillsPanel(ClinicService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        refresh();
    }

    private void initUi() {
        UiTheme.styleInput(appointmentCombo);
        UiTheme.styleInput(amountField);
        UiTheme.styleInput(billDateField);
        UiTheme.styleInput(statusCombo);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);

        JPanel formCard = UiTheme.cardPanel(I18n.t("bill.card"));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.LINE_START;

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel(I18n.t("bill.appt")), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; formCard.add(appointmentCombo, gbc);
        gbc.gridx = 4; gbc.gridwidth = 2; formCard.add(totalPaidLabel, gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel(I18n.t("bill.amount")), gbc);
        gbc.gridx = 1; formCard.add(amountField, gbc);
        gbc.gridx = 2; formCard.add(new JLabel(I18n.t("bill.date")), gbc);
        gbc.gridx = 3; formCard.add(billDateField, gbc);
        gbc.gridx = 4; formCard.add(new JLabel(I18n.t("bill.status")), gbc);
        gbc.gridx = 5; formCard.add(statusCombo, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
        btnRow.setOpaque(false);
        JButton addBtn = UiTheme.createButton(I18n.t("bill.create"), UiTheme.SUCCESS);
        JButton markPaidBtn = UiTheme.createButton(I18n.t("bill.paid"), UiTheme.PRIMARY);
        JButton cancelBtn = UiTheme.createButton(I18n.t("bill.cancel"), UiTheme.WARNING);
        btnRow.add(addBtn);
        btnRow.add(markPaidBtn);
        btnRow.add(cancelBtn);

        if (AccessControl.hasRole(UserRole.ADMIN)) {
            JButton deleteBtn = UiTheme.createButton(I18n.t("bill.delete"), UiTheme.DANGER);
            btnRow.add(deleteBtn);
            deleteBtn.addActionListener(e -> deleteBill());
        }

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        formCard.add(btnRow, gbc);
        add(formCard, BorderLayout.SOUTH);

        appointmentCombo.addActionListener(e -> updateSummary());
        addBtn.addActionListener(e -> addBill());
        markPaidBtn.addActionListener(e -> changeStatus("PAID"));
        cancelBtn.addActionListener(e -> changeStatus("CANCELLED"));

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                selectedBillId = (Integer) tableModel.getValueAt(table.getSelectedRow(), 0);
            }
        });
    }

    public void refresh() {
        try {
            appointmentCombo.removeAllItems();
            for (Appointment a : service.getAppointments("", "ALL")) {
                appointmentCombo.addItem(a);
            }
            updateSummary();

            List<Bill> list = service.getBills();
            tableModel.setRowCount(0);
            for (Bill b : list) {
                tableModel.addRow(new Object[]{
                        b.getBillId(), b.getPatientId(), b.getPatientName(), b.getAppointmentId(),
                        b.getAmount(), b.getBillDate(), b.getPaymentStatus()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void updateSummary() {
        Appointment a = (Appointment) appointmentCombo.getSelectedItem();
        if (a == null) {
            totalPaidLabel.setText(I18n.t("bill.total") + " -");
            return;
        }
        try {
            BigDecimal paid = service.getTotalPaidForAppointment(a.getAppointmentId());
            totalPaidLabel.setText(I18n.t("bill.total") + " " + paid);
        } catch (Exception ignored) {
            totalPaidLabel.setText(I18n.t("bill.total") + " -");
        }
    }

    private void addBill() {
        Appointment a = (Appointment) appointmentCombo.getSelectedItem();
        if (a == null) {
            UiTheme.showError(this, I18n.t("bill.msg.select_appt"));
            return;
        }
        try {
            service.addBill(
                    a.getPatientId(), a.getAppointmentId(),
                    amountField.getText(), billDateField.getText(),
                    (String) statusCombo.getSelectedItem()
            );
            amountField.setText("");
            refresh();
            UiTheme.showInfo(this, I18n.t("bill.msg.created"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void changeStatus(String newStatus) {
        if (selectedBillId == null) {
            UiTheme.showError(this, I18n.t("bill.msg.select_row"));
            return;
        }
        try {
            service.updateBillStatus(selectedBillId, newStatus);
            refresh();
            UiTheme.showInfo(this, newStatus);
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void deleteBill() {
        if (selectedBillId == null) {
            UiTheme.showError(this, I18n.t("bill.msg.select_row"));
            return;
        }
        try {
            service.deleteBill(selectedBillId);
            selectedBillId = null;
            refresh();
            UiTheme.showInfo(this, I18n.t("bill.msg.deleted"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }
}
