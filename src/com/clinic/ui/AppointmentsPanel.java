package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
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
import java.time.LocalDate;
import java.util.List;

public class AppointmentsPanel extends JPanel {
    private final ClinicService service;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(18);
    private final JComboBox<String> statusFilterCombo = new JComboBox<>(new String[]{"ALL", "SCHEDULED", "COMPLETED", "CANCELLED"});

    private final JComboBox<Patient> patientCombo = new JComboBox<>();
    private final JComboBox<Doctor> doctorCombo = new JComboBox<>();
    private final JTextField dateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextField timeField = new JTextField("10:00", 7);
    private final JComboBox<String> statusCombo = new JComboBox<>(new String[]{"SCHEDULED", "COMPLETED", "CANCELLED"});

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{
                    I18n.t("appt.col.id"), I18n.t("appt.col.patient"), I18n.t("appt.col.doctor"),
                    I18n.t("appt.col.date"), I18n.t("appt.col.time"), I18n.t("appt.col.status")
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedId = null;

    public AppointmentsPanel(ClinicService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        refresh();
    }

    private void initUi() {
        boolean canSchedule = AccessControl.hasRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        boolean isDoctor = AccessControl.hasRole(UserRole.DOCTOR);

        UiTheme.styleInput(searchField);
        UiTheme.styleInput(statusFilterCombo);
        UiTheme.styleInput(patientCombo);
        UiTheme.styleInput(doctorCombo);
        UiTheme.styleInput(dateField);
        UiTheme.styleInput(timeField);
        UiTheme.styleInput(statusCombo);

        JPanel topBar = new UiTheme.RoundedPanel(12, UiTheme.surface(), UiTheme.borderColor());
        topBar.setLayout(new FlowLayout(FlowLayout.LEADING, 10, 10));
        topBar.add(new JLabel(I18n.t("appt.search")));
        topBar.add(searchField);
        topBar.add(new JLabel(I18n.t("appt.status")));
        topBar.add(statusFilterCombo);
        JButton searchBtn = UiTheme.createButton(I18n.t("btn.filter"), UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createButton(I18n.t("btn.reset"), UiTheme.NEUTRAL);
        topBar.add(searchBtn);
        topBar.add(resetBtn);
        add(topBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);

        JPanel formCard = UiTheme.cardPanel(I18n.t("appt.card"));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.LINE_START;

        if (canSchedule) {
            gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel(I18n.t("appt.patient")), gbc);
            gbc.gridx = 1; formCard.add(patientCombo, gbc);
            gbc.gridx = 2; formCard.add(new JLabel(I18n.t("appt.doctor")), gbc);
            gbc.gridx = 3; formCard.add(doctorCombo, gbc);

            gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel(I18n.t("appt.date")), gbc);
            gbc.gridx = 1; formCard.add(dateField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel(I18n.t("appt.time")), gbc);
            gbc.gridx = 3; formCard.add(timeField, gbc);

            gbc.gridx = 0; gbc.gridy = 2; formCard.add(new JLabel(I18n.t("appt.status")), gbc);
            gbc.gridx = 1; formCard.add(statusCombo, gbc);
        }

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
        btnRow.setOpaque(false);
        if (canSchedule) {
            JButton scheduleBtn = UiTheme.createButton(I18n.t("appt.schedule"), UiTheme.SUCCESS);
            JButton updateBtn = UiTheme.createButton(I18n.t("appt.update"), UiTheme.PRIMARY);
            JButton cancelBtn = UiTheme.createButton(I18n.t("appt.cancel"), UiTheme.DANGER);
            JButton clearBtn = UiTheme.createButton(I18n.t("btn.clear"), UiTheme.NEUTRAL);
            btnRow.add(scheduleBtn);
            btnRow.add(updateBtn);
            btnRow.add(cancelBtn);
            btnRow.add(clearBtn);

            scheduleBtn.addActionListener(e -> scheduleAppointment());
            updateBtn.addActionListener(e -> updateAppointment());
            cancelBtn.addActionListener(e -> cancelAppointment());
            clearBtn.addActionListener(e -> clearForm());
        }
        if (isDoctor || AccessControl.hasRole(UserRole.ADMIN)) {
            JButton completeBtn = UiTheme.createButton(I18n.t("appt.complete"), UiTheme.WARNING);
            btnRow.add(completeBtn);
            completeBtn.addActionListener(e -> completeAppointment());
        }

        gbc.gridx = 0; gbc.gridy = 3; gbc.gridwidth = 4;
        formCard.add(btnRow, gbc);
        add(formCard, BorderLayout.SOUTH);

        searchBtn.addActionListener(e -> loadAppointments());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilterCombo.setSelectedIndex(0);
            loadAppointments();
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (Integer) tableModel.getValueAt(row, 0);
                dateField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                String timeStr = String.valueOf(tableModel.getValueAt(row, 4));
                timeField.setText(timeStr.length() >= 5 ? timeStr.substring(0, 5) : timeStr);
                statusCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 5)));
            }
        });
    }

    public void refresh() {
        loadCombos();
        loadAppointments();
    }

    private void loadCombos() {
        try {
            patientCombo.removeAllItems();
            for (Patient p : service.getPatients("")) {
                patientCombo.addItem(p);
            }
            doctorCombo.removeAllItems();
            for (Doctor d : service.getDoctors("")) {
                doctorCombo.addItem(d);
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void loadAppointments() {
        try {
            List<Appointment> list = service.getAppointments(
                    searchField.getText(),
                    (String) statusFilterCombo.getSelectedItem()
            );
            tableModel.setRowCount(0);
            for (Appointment a : list) {
                tableModel.addRow(new Object[]{
                        a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                        a.getAppointmentDate(), a.getAppointmentTime(), a.getStatus()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void scheduleAppointment() {
        Patient p = (Patient) patientCombo.getSelectedItem();
        Doctor d = (Doctor) doctorCombo.getSelectedItem();
        if (p == null || d == null) {
            UiTheme.showError(this, I18n.t("appt.msg.need_pd"));
            return;
        }
        try {
            service.scheduleAppointment(p.getPatientId(), d.getDoctorId(), dateField.getText(), timeField.getText());
            clearForm();
            loadAppointments();
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("appt.msg.scheduled"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void updateAppointment() {
        if (selectedId == null) {
            UiTheme.showError(this, I18n.t("appt.msg.select"));
            return;
        }
        Patient p = (Patient) patientCombo.getSelectedItem();
        Doctor d = (Doctor) doctorCombo.getSelectedItem();
        if (p == null || d == null) return;
        try {
            service.updateAppointment(
                    selectedId, p.getPatientId(), d.getDoctorId(),
                    dateField.getText(), timeField.getText(),
                    (String) statusCombo.getSelectedItem()
            );
            clearForm();
            loadAppointments();
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("appt.msg.updated"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void cancelAppointment() {
        if (selectedId == null) {
            UiTheme.showError(this, I18n.t("appt.msg.select"));
            return;
        }
        try {
            service.cancelAppointment(selectedId);
            clearForm();
            loadAppointments();
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("appt.msg.cancelled"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void completeAppointment() {
        if (selectedId == null) {
            UiTheme.showError(this, I18n.t("appt.msg.select"));
            return;
        }
        try {
            service.completeAppointment(selectedId);
            loadAppointments();
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("appt.msg.completed"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void clearForm() {
        selectedId = null;
        dateField.setText(LocalDate.now().toString());
        timeField.setText("10:00");
        statusCombo.setSelectedIndex(0);
        table.clearSelection();
    }
}
