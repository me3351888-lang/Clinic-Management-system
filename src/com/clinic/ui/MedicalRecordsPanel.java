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

public class MedicalRecordsPanel extends JPanel {
    private final ClinicService service;

    private final JComboBox<Appointment> appointmentCombo = new JComboBox<>();
    private final JTextField recordDateField = new JTextField(LocalDate.now().toString(), 10);
    private final JTextArea diagnosisArea = new JTextArea(3, 30);
    private final JTextArea treatmentArea = new JTextArea(3, 30);
    private final JTextArea notesArea = new JTextArea(2, 30);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{
                    I18n.t("rec.col.id"), I18n.t("rec.col.pid"), I18n.t("rec.col.pname"),
                    I18n.t("rec.col.aid"), I18n.t("rec.col.diag"), I18n.t("rec.col.treat"),
                    I18n.t("rec.col.date"), I18n.t("rec.col.notes")
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedRecordId = null;

    public MedicalRecordsPanel(ClinicService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        refresh();
    }

    private void initUi() {
        UiTheme.styleInput(appointmentCombo);
        UiTheme.styleInput(recordDateField);
        UiTheme.styleInput(diagnosisArea);
        UiTheme.styleInput(treatmentArea);
        UiTheme.styleInput(notesArea);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);

        JPanel formCard = UiTheme.cardPanel(I18n.t("rec.card"));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.FIRST_LINE_START;
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel(I18n.t("rec.appt")), gbc);
        gbc.gridx = 1; formCard.add(appointmentCombo, gbc);
        gbc.gridx = 2; formCard.add(new JLabel(I18n.t("rec.date")), gbc);
        gbc.gridx = 3; formCard.add(recordDateField, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel(I18n.t("rec.diagnosis")), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; formCard.add(new JScrollPane(diagnosisArea), gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 2; formCard.add(new JLabel(I18n.t("rec.treatment")), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; formCard.add(new JScrollPane(treatmentArea), gbc);

        gbc.gridwidth = 1;
        gbc.gridx = 0; gbc.gridy = 3; formCard.add(new JLabel(I18n.t("rec.notes")), gbc);
        gbc.gridx = 1; gbc.gridwidth = 3; formCard.add(new JScrollPane(notesArea), gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
        btnRow.setOpaque(false);
        JButton saveBtn = UiTheme.createButton(I18n.t("rec.save"), UiTheme.SUCCESS);
        JButton loadBtn = UiTheme.createButton(I18n.t("rec.load"), UiTheme.PRIMARY);
        JButton clearBtn = UiTheme.createButton(I18n.t("btn.clear"), UiTheme.NEUTRAL);
        btnRow.add(saveBtn);
        btnRow.add(loadBtn);
        btnRow.add(clearBtn);

        if (AccessControl.hasRole(UserRole.ADMIN)) {
            JButton deleteBtn = UiTheme.createButton(I18n.t("rec.delete"), UiTheme.DANGER);
            btnRow.add(deleteBtn);
            deleteBtn.addActionListener(e -> deleteRecord());
        }

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 4;
        formCard.add(btnRow, gbc);
        add(formCard, BorderLayout.SOUTH);

        saveBtn.addActionListener(e -> saveRecord());
        loadBtn.addActionListener(e -> loadForSelectedAppointment());
        clearBtn.addActionListener(e -> clearForm());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedRecordId = (Integer) tableModel.getValueAt(row, 0);
                int apptId = (Integer) tableModel.getValueAt(row, 3);
                selectAppointmentInCombo(apptId);
                diagnosisArea.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                treatmentArea.setText(String.valueOf(tableModel.getValueAt(row, 5)));
                recordDateField.setText(String.valueOf(tableModel.getValueAt(row, 6)));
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
                        m.getRecordId(), m.getPatientId(), m.getPatientName(), m.getAppointmentId(),
                        m.getDiagnosis(), m.getTreatment(), m.getRecordDate(), m.getNotes()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void selectAppointmentInCombo(int apptId) {
        for (int i = 0; i < appointmentCombo.getItemCount(); i++) {
            if (appointmentCombo.getItemAt(i).getAppointmentId() == apptId) {
                appointmentCombo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void loadForSelectedAppointment() {
        Appointment a = (Appointment) appointmentCombo.getSelectedItem();
        if (a == null) return;
        try {
            MedicalRecord m = service.getMedicalRecordByAppointment(a.getAppointmentId());
            if (m == null) {
                diagnosisArea.setText("");
                treatmentArea.setText("");
                recordDateField.setText(LocalDate.now().toString());
                notesArea.setText("");
                UiTheme.showInfo(this, I18n.t("rec.msg.none"));
            } else {
                selectedRecordId = m.getRecordId();
                diagnosisArea.setText(m.getDiagnosis());
                treatmentArea.setText(m.getTreatment());
                recordDateField.setText(m.getRecordDate() != null ? m.getRecordDate().toString() : LocalDate.now().toString());
                notesArea.setText(m.getNotes());
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void saveRecord() {
        Appointment a = (Appointment) appointmentCombo.getSelectedItem();
        if (a == null) {
            UiTheme.showError(this, I18n.t("rec.msg.select_appt"));
            return;
        }
        try {
            service.saveMedicalRecord(
                    a.getPatientId(), a.getAppointmentId(),
                    diagnosisArea.getText(), treatmentArea.getText(),
                    recordDateField.getText(), notesArea.getText()
            );
            clearForm();
            refresh();
            UiTheme.showInfo(this, I18n.t("rec.msg.saved"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void deleteRecord() {
        if (selectedRecordId == null) {
            UiTheme.showError(this, I18n.t("rec.msg.select_row"));
            return;
        }
        try {
            service.deleteMedicalRecord(selectedRecordId);
            clearForm();
            refresh();
            UiTheme.showInfo(this, I18n.t("rec.msg.deleted"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void clearForm() {
        selectedRecordId = null;
        recordDateField.setText(LocalDate.now().toString());
        diagnosisArea.setText("");
        treatmentArea.setText("");
        notesArea.setText("");
        table.clearSelection();
    }
}
