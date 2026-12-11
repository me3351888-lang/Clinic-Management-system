package com.clinic.ui;

import com.clinic.model.Patient;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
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
import java.util.List;

public class PatientsPanel extends JPanel {
    private final ClinicService service;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(20);
    private final JTextField nameField = new JTextField(16);
    private final JTextField dobField = new JTextField("1995-01-01", 10);
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Unspecified"});
    private final JTextField phoneField = new JTextField(14);
    private final JTextField addressField = new JTextField(18);
    private final JTextField emailField = new JTextField(16);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{
                    I18n.t("patients.col.id"), I18n.t("patients.col.name"), I18n.t("patients.col.dob"),
                    I18n.t("patients.col.age"), I18n.t("patients.col.gender"), I18n.t("patients.col.phone"),
                    I18n.t("patients.col.address"), I18n.t("patients.col.email")
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedId = null;

    public PatientsPanel(ClinicService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        loadPatients("");
    }

    private void initUi() {
        boolean canEdit = AccessControl.hasRole(UserRole.ADMIN, UserRole.RECEPTIONIST);

        UiTheme.styleInput(searchField);
        UiTheme.styleInput(nameField);
        UiTheme.styleInput(dobField);
        UiTheme.styleInput(genderCombo);
        UiTheme.styleInput(phoneField);
        UiTheme.styleInput(addressField);
        UiTheme.styleInput(emailField);

        JPanel searchBar = new UiTheme.RoundedPanel(12, UiTheme.surface(), UiTheme.borderColor());
        searchBar.setLayout(new FlowLayout(FlowLayout.LEADING, 10, 10));
        searchBar.add(new JLabel(I18n.t("patients.search")));
        searchBar.add(searchField);
        JButton searchBtn = UiTheme.createButton(I18n.t("btn.search"), UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createButton(I18n.t("btn.showall"), UiTheme.NEUTRAL);
        searchBar.add(searchBtn);
        searchBar.add(resetBtn);
        add(searchBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);

        if (canEdit) {
            JPanel formCard = UiTheme.cardPanel(I18n.t("patients.card"));
            formCard.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 6, 4, 6);
            gbc.anchor = GridBagConstraints.LINE_START;

            gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel(I18n.t("patients.name")), gbc);
            gbc.gridx = 1; formCard.add(nameField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel(I18n.t("patients.dob")), gbc);
            gbc.gridx = 3; formCard.add(dobField, gbc);
            gbc.gridx = 4; formCard.add(new JLabel(I18n.t("patients.gender")), gbc);
            gbc.gridx = 5; formCard.add(genderCombo, gbc);

            gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel(I18n.t("patients.phone")), gbc);
            gbc.gridx = 1; formCard.add(phoneField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel(I18n.t("patients.address")), gbc);
            gbc.gridx = 3; formCard.add(addressField, gbc);
            gbc.gridx = 4; formCard.add(new JLabel(I18n.t("patients.email")), gbc);
            gbc.gridx = 5; formCard.add(emailField, gbc);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
            btnRow.setOpaque(false);
            JButton addBtn = UiTheme.createButton(I18n.t("patients.add"), UiTheme.SUCCESS);
            JButton updateBtn = UiTheme.createButton(I18n.t("patients.update"), UiTheme.PRIMARY);
            JButton deleteBtn = UiTheme.createButton(I18n.t("patients.delete"), UiTheme.DANGER);
            JButton clearBtn = UiTheme.createButton(I18n.t("btn.clear"), UiTheme.NEUTRAL);
            btnRow.add(addBtn);
            btnRow.add(updateBtn);
            btnRow.add(deleteBtn);
            btnRow.add(clearBtn);

            gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
            formCard.add(btnRow, gbc);
            add(formCard, BorderLayout.SOUTH);

            addBtn.addActionListener(e -> addPatient());
            updateBtn.addActionListener(e -> updatePatient());
            deleteBtn.addActionListener(e -> deletePatient());
            clearBtn.addActionListener(e -> clearForm());
        }

        searchBtn.addActionListener(e -> loadPatients(searchField.getText()));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadPatients("");
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (Integer) tableModel.getValueAt(row, 0);
                nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                dobField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                genderCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 4)));
                phoneField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
                addressField.setText(String.valueOf(tableModel.getValueAt(row, 6)));
                emailField.setText(String.valueOf(tableModel.getValueAt(row, 7)));
            }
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
                tableModel.addRow(new Object[]{
                        p.getPatientId(), p.getPatientName(), p.getDateOfBirth(), p.getAge(),
                        p.getGender(), p.getPhone(), p.getAddress(), p.getEmail()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void addPatient() {
        try {
            service.addPatient(
                    nameField.getText(), dobField.getText(),
                    (String) genderCombo.getSelectedItem(), phoneField.getText(),
                    addressField.getText(), emailField.getText()
            );
            clearForm();
            loadPatients(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("patients.msg.added"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void updatePatient() {
        if (selectedId == null) {
            UiTheme.showError(this, I18n.t("patients.msg.select"));
            return;
        }
        try {
            service.updatePatient(
                    selectedId, nameField.getText(), dobField.getText(),
                    (String) genderCombo.getSelectedItem(), phoneField.getText(),
                    addressField.getText(), emailField.getText()
            );
            clearForm();
            loadPatients(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("patients.msg.updated"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void deletePatient() {
        if (selectedId == null) {
            UiTheme.showError(this, I18n.t("patients.msg.select"));
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this, I18n.t("patients.msg.confirm_del"), I18n.t("msg.confirm"), JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            service.deletePatient(selectedId);
            clearForm();
            loadPatients(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("patients.msg.deleted"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        dobField.setText("1995-01-01");
        genderCombo.setSelectedIndex(0);
        phoneField.setText("");
        addressField.setText("");
        emailField.setText("");
        table.clearSelection();
    }
}
