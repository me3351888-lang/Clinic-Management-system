package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import com.clinic.model.Patient;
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
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class AppointmentsPanel extends JPanel {
    private final ClinicService service;
    private final Runnable onDataChanged;
    private final boolean canSchedule = AccessControl.hasRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
    private final boolean isDoctor = AccessControl.hasRole(UserRole.DOCTOR);

    private final JTextField searchField = new JTextField(16);
    private final JComboBox<String> statusFilterCombo = new JComboBox<>(new String[]{"ALL", "SCHEDULED", "COMPLETED", "CANCELLED"});
    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<Appointment> currentList = new ArrayList<>();

    public AppointmentsPanel(ClinicService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        String[] cols = new String[]{
                I18n.t("appt.col.id"), I18n.t("appt.col.patient"), I18n.t("appt.col.doctor"),
                I18n.t("appt.col.date"), I18n.t("appt.col.time"), I18n.t("appt.col.status"), I18n.t("col.actions")
        };
        this.tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        this.table = new JTable(tableModel);

        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        loadAppointments();
    }

    private void initUi() {
        UiTheme.styleInput(searchField);
        UiTheme.styleStatusCombo(statusFilterCombo);

        JPanel topBar = new UiTheme.RoundedPanel(12, UiTheme.surface(), UiTheme.borderColor());
        topBar.setLayout(new BorderLayout(10, 0));
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel filterGroup = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        filterGroup.setOpaque(false);
        filterGroup.add(new JLabel(I18n.t("appt.search")));
        filterGroup.add(searchField);
        filterGroup.add(new JLabel(I18n.t("appt.status")));
        filterGroup.add(statusFilterCombo);
        JButton searchBtn = UiTheme.createButton(I18n.t("btn.filter"), UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createButton(I18n.t("btn.reset"), UiTheme.NEUTRAL);
        filterGroup.add(searchBtn);
        filterGroup.add(resetBtn);
        topBar.add(filterGroup, BorderLayout.LINE_START);

        if (canSchedule) {
            JButton addBtn = UiTheme.createButton("+ " + I18n.t("appt.schedule"), UiTheme.SUCCESS);
            topBar.add(addBtn, BorderLayout.LINE_END);
            addBtn.addActionListener(e -> openAppointmentDialog(null));
        }
        add(topBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);
        UiTheme.applyStatusColumn(table, 5);

        List<UiTheme.ActionSpec> actions = new ArrayList<>();
        if (canSchedule) {
            actions.add(new UiTheme.ActionSpec(I18n.t("btn.edit"), UiTheme.PRIMARY, this::editRow));
        }
        actions.add(new UiTheme.ActionSpec(I18n.t("appt.edit_status"), UiTheme.WARNING, this::openStatusDialog));
        if (canSchedule) {
            actions.add(new UiTheme.ActionSpec(I18n.t("btn.cancel_dlg"), UiTheme.DANGER, this::cancelRow));
        }
        int width = Math.max(130, actions.size() * 95);
        UiTheme.setupActionColumn(table, 6, width, actions);

        searchBtn.addActionListener(e -> loadAppointments());
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            statusFilterCombo.setSelectedIndex(0);
            loadAppointments();
        });
    }

    public void refresh() {
        loadAppointments();
    }

    private void loadAppointments() {
        try {
            currentList = service.getAppointments(
                    searchField.getText(),
                    (String) statusFilterCombo.getSelectedItem()
            );
            tableModel.setRowCount(0);
            for (Appointment a : currentList) {
                tableModel.addRow(new Object[]{
                        a.getAppointmentId(), a.getPatientName(), a.getDoctorName(),
                        a.getAppointmentDate(), a.getAppointmentTime(), a.getStatus(), ""
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void editRow(int row) {
        if (row >= 0 && row < currentList.size()) {
            openAppointmentDialog(currentList.get(row));
        }
    }

    private void openStatusDialog(int row) {
        int id = (Integer) tableModel.getValueAt(row, 0);
        String currentStatus = String.valueOf(tableModel.getValueAt(row, 5));
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"SCHEDULED", "COMPLETED", "CANCELLED"});
        statusCombo.setSelectedItem(currentStatus);

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("appt.status"), statusCombo);
        UiTheme.styleStatusCombo(statusCombo);

        UiTheme.showFormDialog(this, I18n.t("appt.edit_status"), form, () -> {
            String newStatus = (String) statusCombo.getSelectedItem();
            try {
                service.updateAppointmentStatus(id, newStatus);
                loadAppointments();
                onDataChanged.run();
                UiTheme.showInfo(this, I18n.t("appt.msg.status_updated") + " (" + I18n.tStatus(newStatus) + ")");
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }

    private void completeRow(int row) {
        int id = (Integer) tableModel.getValueAt(row, 0);
        try {
            service.completeAppointment(id);
            loadAppointments();
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("appt.msg.completed"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void cancelRow(int row) {
        int id = (Integer) tableModel.getValueAt(row, 0);
        boolean ok = UiTheme.showConfirmDialog(
                this, I18n.t("msg.confirm_action"), I18n.t("appt.msg.confirm_cancel"),
                UiTheme.DANGER, I18n.t("btn.cancel_dlg")
        );
        if (!ok) return;
        try {
            service.cancelAppointment(id);
            loadAppointments();
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("appt.msg.cancelled"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void openAppointmentDialog(Appointment existing) {
        List<Patient> patients;
        List<Doctor> doctors;
        try {
            patients = service.getPatients("");
            doctors = service.getDoctors("");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
            return;
        }
        if (patients.isEmpty() || doctors.isEmpty()) {
            UiTheme.showError(this, I18n.t("appt.msg.need_pd"));
            return;
        }

        JComboBox<Patient> patientCombo = new JComboBox<>(patients.toArray(new Patient[0]));
        JComboBox<Doctor> doctorCombo = new JComboBox<>(doctors.toArray(new Doctor[0]));
        JTextField dateField = new JTextField(existing != null && existing.getAppointmentDate() != null
                ? existing.getAppointmentDate().toString() : LocalDate.now().toString());
        JTextField timeField = new JTextField(existing != null && existing.getAppointmentTime() != null
                ? existing.getAppointmentTime().toString().substring(0, 5) : "10:00");
        JComboBox<String> statusCombo = new JComboBox<>(new String[]{"SCHEDULED", "COMPLETED", "CANCELLED"});

        if (existing != null) {
            for (int i = 0; i < patientCombo.getItemCount(); i++) {
                if (patientCombo.getItemAt(i).getPatientId() == existing.getPatientId()) {
                    patientCombo.setSelectedIndex(i);
                    break;
                }
            }
            for (int i = 0; i < doctorCombo.getItemCount(); i++) {
                if (doctorCombo.getItemAt(i).getDoctorId() == existing.getDoctorId()) {
                    doctorCombo.setSelectedIndex(i);
                    break;
                }
            }
            statusCombo.setSelectedItem(existing.getStatus());
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("appt.patient"), patientCombo);
        UiTheme.addFormRow(form, gbc, 1, I18n.t("appt.doctor"), doctorCombo);
        UiTheme.addFormRow(form, gbc, 2, I18n.t("appt.date"), dateField);
        UiTheme.addFormRow(form, gbc, 3, I18n.t("appt.time"), timeField);
        if (existing != null) {
            UiTheme.addFormRow(form, gbc, 4, I18n.t("appt.status"), statusCombo);
            UiTheme.styleStatusCombo(statusCombo);
        }

        String title = existing == null ? I18n.t("appt.schedule") : I18n.t("appt.update");
        UiTheme.showFormDialog(this, title, form, () -> {
            Patient p = (Patient) patientCombo.getSelectedItem();
            Doctor d = (Doctor) doctorCombo.getSelectedItem();
            try {
                if (existing == null) {
                    service.scheduleAppointment(p.getPatientId(), d.getDoctorId(), dateField.getText(), timeField.getText());
                } else {
                    service.updateAppointment(
                            existing.getAppointmentId(), p.getPatientId(), d.getDoctorId(),
                            dateField.getText(), timeField.getText(), (String) statusCombo.getSelectedItem()
                    );
                }
                loadAppointments();
                onDataChanged.run();
                UiTheme.showInfo(this, existing == null ? I18n.t("appt.msg.scheduled") : I18n.t("appt.msg.updated"));
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }
}
