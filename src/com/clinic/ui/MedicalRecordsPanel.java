package com.clinic.ui;

import com.clinic.model.Appointment;
import com.clinic.model.MedicalRecord;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.BorderFactory;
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
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class MedicalRecordsPanel extends JPanel {
    private final ClinicService service;
    private final boolean isAdmin = AccessControl.hasRole(UserRole.ADMIN);

    private final DefaultTableModel tableModel;
    private final JTable table;
    private List<MedicalRecord> currentList = new ArrayList<>();

    public MedicalRecordsPanel(ClinicService service) {
        this.service = service;

        String[] cols = new String[]{
                I18n.t("rec.col.id"), I18n.t("rec.col.pid"), I18n.t("rec.col.pname"),
                I18n.t("rec.col.aid"), I18n.t("rec.col.diag"), I18n.t("rec.col.treat"),
                I18n.t("rec.col.date"), I18n.t("rec.col.notes"), I18n.t("col.actions")
        };
        this.tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 8;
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

        JLabel titleLbl = new JLabel(I18n.t("rec.card"));
        titleLbl.setFont(UiTheme.SECTION_FONT);
        topBar.add(titleLbl, BorderLayout.LINE_START);

        JButton addBtn = UiTheme.createButton("+ " + I18n.t("rec.save"), UiTheme.SUCCESS);
        topBar.add(addBtn, BorderLayout.LINE_END);
        addBtn.addActionListener(e -> openRecordDialog(null));
        add(topBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);

        List<UiTheme.ActionSpec> actions = new ArrayList<>();
        actions.add(new UiTheme.ActionSpec(I18n.t("btn.edit"), UiTheme.PRIMARY, this::editRow));
        if (isAdmin) {
            actions.add(new UiTheme.ActionSpec(I18n.t("btn.delete"), UiTheme.DANGER, this::deleteRow));
        }
        UiTheme.setupActionColumn(table, 8, isAdmin ? 155 : 90, actions);
    }

    public void refresh() {
        try {
            currentList = service.getMedicalRecords();
            tableModel.setRowCount(0);
            for (MedicalRecord m : currentList) {
                tableModel.addRow(new Object[]{
                        m.getRecordId(), m.getPatientId(), m.getPatientName(), m.getAppointmentId(),
                        m.getDiagnosis(), m.getTreatment(), m.getRecordDate(), m.getNotes(), ""
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void editRow(int row) {
        if (row >= 0 && row < currentList.size()) {
            openRecordDialog(currentList.get(row));
        }
    }

    private void deleteRow(int row) {
        int id = (Integer) tableModel.getValueAt(row, 0);
        boolean ok = UiTheme.showConfirmDialog(
                this, I18n.t("msg.confirm"), I18n.t("rec.msg.confirm_del"),
                UiTheme.DANGER, I18n.t("btn.delete")
        );
        if (!ok) return;
        try {
            service.deleteMedicalRecord(id);
            refresh();
            UiTheme.showInfo(this, I18n.t("rec.msg.deleted"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void openRecordDialog(MedicalRecord existing) {
        List<Appointment> appts;
        try {
            appts = service.getAppointments("", "ALL");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
            return;
        }
        if (appts.isEmpty()) {
            UiTheme.showError(this, I18n.t("rec.msg.select_appt"));
            return;
        }

        JComboBox<Appointment> appointmentCombo = new JComboBox<>(appts.toArray(new Appointment[0]));
        JTextField recordDateField = new JTextField(existing != null && existing.getRecordDate() != null
                ? existing.getRecordDate().toString() : LocalDate.now().toString());
        JTextArea diagnosisArea = new JTextArea(existing != null ? existing.getDiagnosis() : "", 3, 24);
        JTextArea treatmentArea = new JTextArea(existing != null ? existing.getTreatment() : "", 3, 24);
        JTextArea notesArea = new JTextArea(existing != null ? existing.getNotes() : "", 2, 24);

        if (existing != null) {
            for (int i = 0; i < appointmentCombo.getItemCount(); i++) {
                if (appointmentCombo.getItemAt(i).getAppointmentId() == existing.getAppointmentId()) {
                    appointmentCombo.setSelectedIndex(i);
                    break;
                }
            }
        }

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("rec.appt"), appointmentCombo);
        UiTheme.addFormRow(form, gbc, 1, I18n.t("rec.date"), recordDateField);

        UiTheme.styleInput(diagnosisArea);
        UiTheme.styleInput(treatmentArea);
        UiTheme.styleInput(notesArea);

        JScrollPane diagScroll = new JScrollPane(diagnosisArea);
        diagScroll.setPreferredSize(new Dimension(280, 68));
        JScrollPane treatScroll = new JScrollPane(treatmentArea);
        treatScroll.setPreferredSize(new Dimension(280, 68));
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setPreferredSize(new Dimension(280, 52));

        UiTheme.addFormRow(form, gbc, 2, I18n.t("rec.diagnosis"), diagScroll);
        UiTheme.addFormRow(form, gbc, 3, I18n.t("rec.treatment"), treatScroll);
        UiTheme.addFormRow(form, gbc, 4, I18n.t("rec.notes"), notesScroll);

        UiTheme.showFormDialog(this, I18n.t("rec.card"), form, () -> {
            Appointment a = (Appointment) appointmentCombo.getSelectedItem();
            try {
                service.saveMedicalRecord(
                        a.getPatientId(), a.getAppointmentId(),
                        diagnosisArea.getText(), treatmentArea.getText(),
                        recordDateField.getText(), notesArea.getText()
                );
                refresh();
                UiTheme.showInfo(this, I18n.t("rec.msg.saved"));
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }
}
