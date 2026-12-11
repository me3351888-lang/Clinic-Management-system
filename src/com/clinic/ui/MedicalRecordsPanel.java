package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.MedicalRecord;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;
import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.List;

public class MedicalRecordsPanel extends JPanel {
    private final ClinicService service;

    private final JComboBox<Appointment> appointmentCombo = new JComboBox<>();
    private final JTextArea diagnosisArea = new JTextArea(3, 30);
    private final JTextArea treatmentArea = new JTextArea(3, 30);
    private final JTextArea notesArea = new JTextArea(2, 30);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Appt #", "Patient", "Doctor", "Date", "Diagnosis", "Treatment", "Notes"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedRecordId = null;

    public MedicalRecordsPanel(ClinicService service) {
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

        JPanel formCard = UiTheme.cardPanel("Medical Record (1-to-1 per Appointment)");
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Appointment*:"), gbc);
        gbc.gridx = 1; formCard.add(appointmentCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel("Diagnosis*:"), gbc);
        gbc.gridx = 1; formCard.add(new JScrollPane(diagnosisArea), gbc);

        gbc.gridx = 0; gbc.gridy = 2; formCard.add(new JLabel("Treatment*:"), gbc);
        gbc.gridx = 1; formCard.add(new JScrollPane(treatmentArea), gbc);

        gbc.gridx = 0; gbc.gridy = 3; formCard.add(new JLabel("Medical Notes:"), gbc);
        gbc.gridx = 1; formCard.add(new JScrollPane(notesArea), gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setOpaque(false);
        JButton saveBtn = UiTheme.createButton("Save / Update Record", UiTheme.SUCCESS);
        JButton loadBtn = UiTheme.createButton("Load for Selected Appt", UiTheme.PRIMARY);
        JButton clearBtn = UiTheme.createButton("Clear", UiTheme.NEUTRAL);
        btnRow.add(saveBtn);
        btnRow.add(loadBtn);
        btnRow.add(clearBtn);

        if (AccessControl.hasRole(UserRole.ADMIN)) {
            JButton deleteBtn = UiTheme.createButton("Delete Record", UiTheme.DANGER);
            btnRow.add(deleteBtn);
            deleteBtn.addActionListener(e -> deleteRecord());
        }

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        formCard.add(btnRow, gbc);
        add(formCard, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> saveRecord());
        loadBtn.addActionListener(e -> loadForSelectedAppointment());
        clearBtn.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedRecordId = (Integer) tableModel.getValueAt(row, 0);
                int apptId = (Integer) tableModel.getValueAt(row, 1);
                selectAppointmentInCombo(apptId);
                diagnosisArea.setText(String.valueOf(tableModel.getValueAt(row, 5)));
                treatmentArea.setText(String.valueOf(tableModel.getValueAt(row, 6)));
                notesArea.setText(String.valueOf(tableModel.getValueAt(row, 7)));
            }
        });
    }

    public void refresh() {
        try {
            appointmentCombo.removeAllItems();
            for (Appointment a : service.getAppointments("", "ALL")) {
                appointmentCombo.addItem(a);
            }
            List<MedicalRecord> list = service.getMedicalRecords();
            tableModel.setRowCount(0);
            for (MedicalRecord m : list) {
                tableModel.addRow(new Object[]{
                        m.getId(), m.getAppointmentId(), m.getPatientName(), m.getDoctorName(),
                        m.getAppointmentDate(), m.getDiagnosis(), m.getTreatment(), m.getNotes()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void selectAppointmentInCombo(int apptId) {
        for (int i = 0; i < appointmentCombo.getItemCount(); i++) {
            if (appointmentCombo.getItemAt(i).getId() == apptId) {
                appointmentCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void loadForSelectedAppointment() {
        Appointment a = (Appointment) appointmentCombo.getSelectedItem();
        if (a == null) return;
        try {
            MedicalRecord m = service.getMedicalRecordByAppointment(a.getId());
            if (m == null) {
                diagnosisArea.setText("");
                treatmentArea.setText("");
                notesArea.setText("");
                UiTheme.showInfo(this, "No medical record exists yet for this appointment. You can create one now.");
            } else {
                selectedRecordId = m.getId();
                diagnosisArea.setText(m.getDiagnosis());
                treatmentArea.setText(m.getTreatment());
                notesArea.setText(m.getNotes());
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void saveRecord() {
        Appointment a = (Appointment) appointmentCombo.getSelectedItem();
        if (a == null) {
            UiTheme.showError(this, "Please select an appointment.");
            return;
        }
        try {
            service.saveMedicalRecord(a.getId(), diagnosisArea.getText(), treatmentArea.getText(), notesArea.getText());
            clearForm();
            refresh();
            UiTheme.showInfo(this, "Medical record saved.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void deleteRecord() {
        if (selectedRecordId == null) {
            UiTheme.showError(this, "Please select a record from the table first.");
            return;
        }
        try {
            service.deleteMedicalRecord(selectedRecordId);
            clearForm();
            refresh();
            UiTheme.showInfo(this, "Medical record deleted.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void clearForm() {
        selectedRecordId = null;
        diagnosisArea.setText("");
        treatmentArea.setText("");
        notesArea.setText("");
        table.clearSelection();
    }
}
