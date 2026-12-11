package com.clinic.ui;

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
import java.util.List;

public class PatientsPanel extends JPanel {
    private final ClinicService service;
    private final Runnable onDataChanged;
    private final boolean canEdit = AccessControl.hasRole(UserRole.ADMIN, UserRole.RECEPTIONIST);

    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel tableModel;
    private final JTable table;

    public PatientsPanel(ClinicService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        String[] cols = canEdit
                ? new String[]{
                        I18n.t("patients.col.id"), I18n.t("patients.col.name"), I18n.t("patients.col.dob"),
                        I18n.t("patients.col.age"), I18n.t("patients.col.gender"), I18n.t("patients.col.phone"),
                        I18n.t("patients.col.address"), I18n.t("patients.col.email"), I18n.t("col.actions")
                  }
                : new String[]{
                        I18n.t("patients.col.id"), I18n.t("patients.col.name"), I18n.t("patients.col.dob"),
                        I18n.t("patients.col.age"), I18n.t("patients.col.gender"), I18n.t("patients.col.phone"),
                        I18n.t("patients.col.address"), I18n.t("patients.col.email")
                  };

        this.tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return canEdit && column == 8;
            }
        };
        this.table = new JTable(tableModel);

        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        loadPatients("");
    }

    private void initUi() {
        UiTheme.styleInput(searchField);

        JPanel topBar = new UiTheme.RoundedPanel(12, UiTheme.surface(), UiTheme.borderColor());
        topBar.setLayout(new BorderLayout(10, 0));
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        searchGroup.setOpaque(false);
        searchGroup.add(new JLabel(I18n.t("patients.search")));
        searchGroup.add(searchField);
        JButton searchBtn = UiTheme.createButton(I18n.t("btn.search"), UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createButton(I18n.t("btn.showall"), UiTheme.NEUTRAL);
        searchGroup.add(searchBtn);
        searchGroup.add(resetBtn);
        topBar.add(searchGroup, BorderLayout.LINE_START);

        if (canEdit) {
            JButton addBtn = UiTheme.createButton("+ " + I18n.t("patients.add"), UiTheme.SUCCESS);
            topBar.add(addBtn, BorderLayout.LINE_END);
            addBtn.addActionListener(e -> openPatientDialog(null));
        }
        add(topBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);

        if (canEdit) {
            UiTheme.setupActionColumn(table, 8, 155, List.of(
                    new UiTheme.ActionSpec(I18n.t("btn.edit"), UiTheme.PRIMARY, this::editRow),
                    new UiTheme.ActionSpec(I18n.t("btn.delete"), UiTheme.DANGER, this::deleteRow)
            ));
        }

        searchBtn.addActionListener(e -> loadPatients(searchField.getText()));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadPatients("");
        });
    }

    public void refresh() {
        loadPatients(searchField.getText());
    }

    private void loadPatients(String keyword) {
        try {
            List<Patient> list = service.getPatients(keyword);
            tableModel.setRowCount(0);
            for (Patient p : list) {
                if (canEdit) {
                    tableModel.addRow(new Object[]{
                            p.getPatientId(), p.getPatientName(), p.getDateOfBirth(), p.getAge(),
                            p.getGender(), p.getPhone(), p.getAddress(), p.getEmail(), ""
                    });
                } else {
                    tableModel.addRow(new Object[]{
                            p.getPatientId(), p.getPatientName(), p.getDateOfBirth(), p.getAge(),
                            p.getGender(), p.getPhone(), p.getAddress(), p.getEmail()
                    });
                }
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void editRow(int row) {
        Patient p = new Patient();
        p.setPatientId((Integer) tableModel.getValueAt(row, 0));
        p.setPatientName(String.valueOf(tableModel.getValueAt(row, 1)));
        p.setDateOfBirth(java.time.LocalDate.parse(String.valueOf(tableModel.getValueAt(row, 2))));
        p.setGender(String.valueOf(tableModel.getValueAt(row, 4)));
        p.setPhone(String.valueOf(tableModel.getValueAt(row, 5)));
        p.setAddress(String.valueOf(tableModel.getValueAt(row, 6)));
        p.setEmail(String.valueOf(tableModel.getValueAt(row, 7)));
        openPatientDialog(p);
    }

    private void deleteRow(int row) {
        int id = (Integer) tableModel.getValueAt(row, 0);
        boolean ok = UiTheme.showConfirmDialog(
                this, I18n.t("msg.confirm"), I18n.t("patients.msg.confirm_del"),
                UiTheme.DANGER, I18n.t("btn.delete")
        );
        if (!ok) return;
        try {
            service.deletePatient(id);
            loadPatients(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("patients.msg.deleted"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void openPatientDialog(Patient existing) {
        JTextField nameField = new JTextField(existing != null ? existing.getPatientName() : "");
        JTextField dobField = new JTextField(existing != null && existing.getDateOfBirth() != null ? existing.getDateOfBirth().toString() : "1995-01-01");
        JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Unspecified"});
        if (existing != null) genderCombo.setSelectedItem(existing.getGender());
        JTextField phoneField = new JTextField(existing != null ? existing.getPhone() : "");
        JTextField addressField = new JTextField(existing != null ? existing.getAddress() : "");
        JTextField emailField = new JTextField(existing != null ? existing.getEmail() : "");

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("patients.name"), nameField);
        UiTheme.addFormRow(form, gbc, 1, I18n.t("patients.dob"), dobField);
        UiTheme.addFormRow(form, gbc, 2, I18n.t("patients.gender"), genderCombo);
        UiTheme.addFormRow(form, gbc, 3, I18n.t("patients.phone"), phoneField);
        UiTheme.addFormRow(form, gbc, 4, I18n.t("patients.address"), addressField);
        UiTheme.addFormRow(form, gbc, 5, I18n.t("patients.email"), emailField);

        String title = existing == null ? I18n.t("patients.add") : I18n.t("patients.update");
        UiTheme.showFormDialog(this, title, form, () -> {
            try {
                if (existing == null) {
                    service.addPatient(
                            nameField.getText(), dobField.getText(),
                            (String) genderCombo.getSelectedItem(), phoneField.getText(),
                            addressField.getText(), emailField.getText()
                    );
                } else {
                    service.updatePatient(
                            existing.getPatientId(), nameField.getText(), dobField.getText(),
                            (String) genderCombo.getSelectedItem(), phoneField.getText(),
                            addressField.getText(), emailField.getText()
                    );
                }
                loadPatients(searchField.getText());
                onDataChanged.run();
                UiTheme.showInfo(this, existing == null ? I18n.t("patients.msg.added") : I18n.t("patients.msg.updated"));
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }
}
