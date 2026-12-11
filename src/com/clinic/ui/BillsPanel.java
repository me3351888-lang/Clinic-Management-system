package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.Bill;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class BillsPanel extends JPanel {
    private final ClinicService service;
    private final boolean isAdmin = AccessControl.hasRole(UserRole.ADMIN);

    private final DefaultTableModel tableModel;
    private final JTable table;

    public BillsPanel(ClinicService service) {
        this.service = service;

        String[] cols = new String[]{
                I18n.t("bill.col.id"), I18n.t("bill.col.pid"), I18n.t("bill.col.pname"),
                I18n.t("bill.col.aid"), I18n.t("bill.col.amount"), I18n.t("bill.col.date"),
                I18n.t("bill.col.status"), I18n.t("col.actions")
        };
        this.tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 7;
            }
        };
        this.table = new JTable(tableModel);

        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        refresh();
    }

    private void initUi() {
        JPanel topBar = new UiTheme.RoundedPanel(12, UiTheme.surface(), UiTheme.borderColor());
        topBar.setLayout(new BorderLayout(10, 0));
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel titleLbl = new JLabel(I18n.t("bill.card"));
        titleLbl.setFont(UiTheme.SECTION_FONT);
        topBar.add(titleLbl, BorderLayout.LINE_START);

        JButton addBtn = UiTheme.createButton("+ " + I18n.t("bill.create"), UiTheme.SUCCESS);
        topBar.add(addBtn, BorderLayout.LINE_END);
        addBtn.addActionListener(e -> openCreateBillDialog());
        add(topBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);
        UiTheme.applyStatusColumn(table, 6);

        List<UiTheme.ActionSpec> actions = new ArrayList<>();
        actions.add(new UiTheme.ActionSpec(I18n.t("bill.edit"), UiTheme.PRIMARY, this::openStatusDialog));
        if (isAdmin) {
            actions.add(new UiTheme.ActionSpec(I18n.t("btn.delete"), UiTheme.DANGER, this::deleteRow));
        }
        UiTheme.setupActionColumn(table, 7, isAdmin ? 175 : 105, actions);
    }

    public void refresh() {
        try {
            List<Bill> list = service.getBills();
            tableModel.setRowCount(0);
            for (Bill b : list) {
                tableModel.addRow(new Object[]{
                        b.getBillId(), b.getPatientId(), b.getPatientName(), b.getAppointmentId(),
                        b.getAmount(), b.getBillDate(), b.getPaymentStatus(), ""
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void openCreateBillDialog() {
        List<Appointment> appts;
        try {
            appts = service.getAppointments("", "ALL");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
            return;
        }
        if (appts.isEmpty()) {
            UiTheme.showError(this, I18n.t("bill.msg.select_appt"));
            return;
        }

        JComboBox<Appointment> appointmentCombo = new JComboBox<>(appts.toArray(new Appointment[0]));
        JLabel totalLabel = new JLabel("-");
        JTextField amountField = new JTextField();
        JTextField billDateField = new JTextField(LocalDate.now().toString());
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"PAID", "PENDING", "CANCELLED"});

        Runnable updateSum = () -> {
            Appointment a = (Appointment) appointmentCombo.getSelectedItem();
            if (a != null) {
                try {
                    BigDecimal paid = service.getTotalPaidForAppointment(a.getAppointmentId());
                    totalLabel.setText(String.valueOf(paid));
                } catch (Exception ignored) {
                    totalLabel.setText("-");
                }
            }
        };
        appointmentCombo.addActionListener(e -> updateSum.run());
        updateSum.run();

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("bill.appt"), appointmentCombo);
        UiTheme.addFormRow(form, gbc, 1, I18n.t("bill.total"), totalLabel);
        UiTheme.addFormRow(form, gbc, 2, I18n.t("bill.amount"), amountField);
        UiTheme.addFormRow(form, gbc, 3, I18n.t("bill.date"), billDateField);
        UiTheme.addFormRow(form, gbc, 4, I18n.t("bill.status"), statusCombo);
        UiTheme.styleStatusCombo(statusCombo);

        UiTheme.showFormDialog(this, I18n.t("bill.create"), form, () -> {
            Appointment a = (Appointment) appointmentCombo.getSelectedItem();
            try {
                service.addBill(
                        a.getPatientId(), a.getAppointmentId(),
                        amountField.getText(), billDateField.getText(),
                        (String) statusCombo.getSelectedItem()
                );
                refresh();
                UiTheme.showInfo(this, I18n.t("bill.msg.created"));
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }

    private void openStatusDialog(int row) {
        int billId = (Integer) tableModel.getValueAt(row, 0);
        String currentStatus = String.valueOf(tableModel.getValueAt(row, 6));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"PAID", "PENDING", "CANCELLED"});
        statusCombo.setSelectedItem(currentStatus);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("bill.status"), statusCombo);
        UiTheme.styleStatusCombo(statusCombo);

        UiTheme.showFormDialog(this, I18n.t("bill.edit"), form, () -> {
            String newStatus = (String) statusCombo.getSelectedItem();
            try {
                service.updateBillStatus(billId, newStatus);
                refresh();
                UiTheme.showInfo(this, I18n.tStatus(newStatus));
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }

    private void deleteRow(int row) {
        int billId = (Integer) tableModel.getValueAt(row, 0);
        boolean ok = UiTheme.showConfirmDialog(
                this, I18n.t("msg.confirm"), I18n.t("bill.msg.confirm_del"),
                UiTheme.DANGER, I18n.t("btn.delete")
        );
        if (!ok) return;
        try {
            service.deleteBill(billId);
            refresh();
            UiTheme.showInfo(this, I18n.t("bill.msg.deleted"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }
}
