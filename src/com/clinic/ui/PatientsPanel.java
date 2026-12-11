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
import java.util.List;

public class PatientsPanel extends JPanel {
    private final ClinicService service;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(20);
    private final JTextField nameField = new JTextField(16);
    private final JTextField ageField = new JTextField(6);
    private final JTextField phoneField = new JTextField(14);
    private final JComboBox<String> genderCombo = new JComboBox<>(new String[]{"Male", "Female", "Unspecified"});
    private final JTextField addressField = new JTextField(22);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Full Name", "Age", "Phone", "Gender", "Address"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedId = null;

    public PatientsPanel(ClinicService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BG_LIGHT);
        initUi();
        loadPatients("");
    }

    private void initUi() {
        boolean canEdit = AccessControl.hasRole(UserRole.ADMIN, UserRole.RECEPTIONIST);

        // Top Search Bar
        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchBar.setBackground(UiTheme.BG_LIGHT);
        searchBar.add(new JLabel("Search (Name / Phone):"));
        searchBar.add(searchField);
        JButton searchBtn = UiTheme.createButton("Search", UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createButton("Show All", UiTheme.NEUTRAL);
        searchBar.add(searchBtn);
        searchBar.add(resetBtn);
        add(searchBar, BorderLayout.NORTH);

        // Center Table
        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom Form
        if (canEdit) {
            JPanel formCard = UiTheme.cardPanel("Patient Details");
            formCard.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 6, 4, 6);
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Full Name*:"), gbc);
            gbc.gridx = 1; formCard.add(nameField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel("Age*:"), gbc);
            gbc.gridx = 3; formCard.add(ageField, gbc);
            gbc.gridx = 4; formCard.add(new JLabel("Gender:"), gbc);
            gbc.gridx = 5; formCard.add(genderCombo, gbc);

            gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel("Phone*:"), gbc);
            gbc.gridx = 1; formCard.add(phoneField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel("Address:"), gbc);
            gbc.gridx = 3; gbc.gridwidth = 3; formCard.add(addressField, gbc);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            btnRow.setOpaque(false);
            JButton addBtn = UiTheme.createButton("Add Patient", UiTheme.SUCCESS);
            JButton updateBtn = UiTheme.createButton("Update Selected", UiTheme.PRIMARY);
            JButton deleteBtn = UiTheme.createButton("Delete Selected", UiTheme.DANGER);
            JButton clearBtn = UiTheme.createButton("Clear Form", UiTheme.NEUTRAL);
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
                ageField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                phoneField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                genderCombo.setSelectedItem(String.valueOf(tableModel.getValueAt(row, 4)));
                addressField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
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
                        p.getId(), p.getFullName(), p.getAge(), p.getPhone(), p.getGender(), p.getAddress()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void addPatient() {
        try {
            service.addPatient(
                    nameField.getText(), ageField.getText(), phoneField.getText(),
                    (String) genderCombo.getSelectedItem(), addressField.getText()
            );
            clearForm();
            loadPatients(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, "Patient added successfully.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void updatePatient() {
        if (selectedId == null) {
            UiTheme.showError(this, "Please select a patient from the table first.");
            return;
        }
        try {
            service.updatePatient(
                    selectedId, nameField.getText(), ageField.getText(), phoneField.getText(),
                    (String) genderCombo.getSelectedItem(), addressField.getText()
            );
            clearForm();
            loadPatients(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, "Patient updated successfully.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void deletePatient() {
        if (selectedId == null) {
            UiTheme.showError(this, "Please select a patient from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete selected patient and all their appointments?", "Confirm Delete", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            service.deletePatient(selectedId);
            clearForm();
            loadPatients(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, "Patient deleted.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        ageField.setText("");
        phoneField.setText("");
        genderCombo.setSelectedIndex(0);
        addressField.setText("");
        table.clearSelection();
    }
}
