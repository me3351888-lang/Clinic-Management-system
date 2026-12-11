package com.clinic.ui;

import com.clinic.model.Doctor;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.JButton;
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

public class DoctorsPanel extends JPanel {
    private final ClinicService service;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(20);
    private final JTextField nameField = new JTextField(16);
    private final JTextField specField = new JTextField(16);
    private final JTextField phoneField = new JTextField(14);
    private final JTextField emailField = new JTextField(18);
    private final JTextField feeField = new JTextField(8);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Full Name", "Specialization", "Phone", "Email", "Fee"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedId = null;

    public DoctorsPanel(ClinicService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(10, 10));
        setBackground(UiTheme.BG_LIGHT);
        initUi();
        loadDoctors("");
    }

    private void initUi() {
        boolean isAdmin = AccessControl.hasRole(UserRole.ADMIN);

        JPanel searchBar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        searchBar.setBackground(UiTheme.BG_LIGHT);
        searchBar.add(new JLabel("Search (Name / Specialization):"));
        searchBar.add(searchField);
        JButton searchBtn = UiTheme.createButton("Search", UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createButton("Show All", UiTheme.NEUTRAL);
        searchBar.add(searchBtn);
        searchBar.add(resetBtn);
        add(searchBar, BorderLayout.NORTH);

        UiTheme.styleTable(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(new JScrollPane(table), BorderLayout.CENTER);

        if (isAdmin) {
            JPanel formCard = UiTheme.cardPanel("Doctor Details (Admin)");
            formCard.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 6, 4, 6);
            gbc.anchor = GridBagConstraints.WEST;

            gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Doctor Name*:"), gbc);
            gbc.gridx = 1; formCard.add(nameField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel("Specialization*:"), gbc);
            gbc.gridx = 3; formCard.add(specField, gbc);
            gbc.gridx = 4; formCard.add(new JLabel("Fee*:"), gbc);
            gbc.gridx = 5; formCard.add(feeField, gbc);

            gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel("Phone*:"), gbc);
            gbc.gridx = 1; formCard.add(phoneField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel("Email:"), gbc);
            gbc.gridx = 3; gbc.gridwidth = 3; formCard.add(emailField, gbc);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
            btnRow.setOpaque(false);
            JButton addBtn = UiTheme.createButton("Add Doctor", UiTheme.SUCCESS);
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

            addBtn.addActionListener(e -> addDoctor());
            updateBtn.addActionListener(e -> updateDoctor());
            deleteBtn.addActionListener(e -> deleteDoctor());
            clearBtn.addActionListener(e -> clearForm());
        }

        searchBtn.addActionListener(e -> loadDoctors(searchField.getText()));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadDoctors("");
        });

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() >= 0) {
                int row = table.getSelectedRow();
                selectedId = (Integer) tableModel.getValueAt(row, 0);
                nameField.setText(String.valueOf(tableModel.getValueAt(row, 1)));
                specField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                phoneField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                emailField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
                feeField.setText(String.valueOf(tableModel.getValueAt(row, 5)));
            }
        });
    }

    public void refresh() {
        loadDoctors(searchField.getText());
    }

    private void loadDoctors(String keyword) {
        try {
            List<Doctor> list = service.getDoctors(keyword);
            tableModel.setRowCount(0);
            for (Doctor d : list) {
                tableModel.addRow(new Object[]{
                        d.getId(), d.getFullName(), d.getSpecialization(), d.getPhone(), d.getEmail(), d.getConsultationFee()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void addDoctor() {
        try {
            service.addDoctor(
                    nameField.getText(), specField.getText(), phoneField.getText(),
                    emailField.getText(), feeField.getText()
            );
            clearForm();
            loadDoctors(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, "Doctor added successfully.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void updateDoctor() {
        if (selectedId == null) {
            UiTheme.showError(this, "Please select a doctor from the table first.");
            return;
        }
        try {
            service.updateDoctor(
                    selectedId, nameField.getText(), specField.getText(), phoneField.getText(),
                    emailField.getText(), feeField.getText()
            );
            clearForm();
            loadDoctors(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, "Doctor updated successfully.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void deleteDoctor() {
        if (selectedId == null) {
            UiTheme.showError(this, "Please select a doctor from the table first.");
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this, "Delete selected doctor? (Fails if doctor has existing appointments)", "Confirm Delete", JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            service.deleteDoctor(selectedId);
            clearForm();
            loadDoctors(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, "Doctor deleted.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        specField.setText("");
        phoneField.setText("");
        emailField.setText("");
        feeField.setText("");
        table.clearSelection();
    }
}
