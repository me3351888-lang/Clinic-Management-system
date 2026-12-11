package com.clinic.ui;

import com.clinic.db.DatabaseManager;
import com.clinic.model.Doctor;
import com.clinic.model.User;
import com.clinic.model.UserRole;
import com.clinic.service.BackupService;
import com.clinic.service.ClinicService;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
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
import java.io.File;
import java.util.List;

public class AdminPanel extends JPanel {
    private final ClinicService service;
    private final BackupService backupService = new BackupService();

    private final JTextField usernameField = new JTextField(12);
    private final JPasswordField passwordField = new JPasswordField(12);
    private final JTextField fullNameField = new JTextField(16);
    private final JComboBox<UserRole> roleCombo = new JComboBox<>(UserRole.values());
    private final JComboBox<Doctor> doctorCombo = new JComboBox<>();

    private final JLabel backupStatusLabel = new JLabel("Backups folder: " + DatabaseManager.getBackupDir());

    private final DefaultTableModel userTableModel = new DefaultTableModel(
            new String[]{"ID", "Username", "Full Name", "Role", "Doctor ID", "Active"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable userTable = new JTable(userTableModel);
    private Integer selectedUserId = null;

    public AdminPanel(ClinicService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.BG_CANVAS);
        initUi();
        refresh();
    }

    private void initUi() {
        UiTheme.styleInput(usernameField);
        UiTheme.styleInput(passwordField);
        UiTheme.styleInput(fullNameField);
        UiTheme.styleInput(roleCombo);
        UiTheme.styleInput(doctorCombo);

        // Backup Bar at Top
        JPanel backupCard = UiTheme.cardPanel("Database Backup & Security");
        backupCard.setLayout(new FlowLayout(FlowLayout.LEFT, 10, 4));
        JButton backupNowBtn = UiTheme.createButton("Run Database Backup Now", UiTheme.PRIMARY);
        backupCard.add(backupNowBtn);
        backupCard.add(backupStatusLabel);
        add(backupCard, BorderLayout.NORTH);

        // Users Table
        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(userTable), BorderLayout.CENTER);

        // Create / Manage User Form
        JPanel formCard = UiTheme.cardPanel("User & Role Management (Admin Only)");
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel("Username*:"), gbc);
        gbc.gridx = 1; formCard.add(usernameField, gbc);
        gbc.gridx = 2; formCard.add(new JLabel("Password*:"), gbc);
        gbc.gridx = 3; formCard.add(passwordField, gbc);
        gbc.gridx = 4; formCard.add(new JLabel("Role*:"), gbc);
        gbc.gridx = 5; formCard.add(roleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel("Full Name*:"), gbc);
        gbc.gridx = 1; formCard.add(fullNameField, gbc);
        gbc.gridx = 2; formCard.add(new JLabel("Link Doctor (if DOCTOR):"), gbc);
        gbc.gridx = 3; gbc.gridwidth = 3; formCard.add(doctorCombo, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 4));
        btnRow.setOpaque(false);
        JButton createBtn = UiTheme.createButton("Create User", UiTheme.SUCCESS);
        JButton toggleBtn = UiTheme.createButton("Toggle Active", UiTheme.WARNING);
        JButton resetPwBtn = UiTheme.createButton("Reset Password", UiTheme.PRIMARY);
        btnRow.add(createBtn);
        btnRow.add(toggleBtn);
        btnRow.add(resetPwBtn);

        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 6;
        formCard.add(btnRow, gbc);
        add(formCard, BorderLayout.SOUTH);

        backupNowBtn.addActionListener(e -> runBackup());
        createBtn.addActionListener(e -> createUser());
        toggleBtn.addActionListener(e -> toggleActive());
        resetPwBtn.addActionListener(e -> resetPassword());

        userTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && userTable.getSelectedRow() >= 0) {
                selectedUserId = (Integer) userTableModel.getValueAt(userTable.getSelectedRow(), 0);
            }
        });
    }

    public void refresh() {
        try {
            doctorCombo.removeAllItems();
            for (Doctor d : service.getDoctors("")) {
                doctorCombo.addItem(d);
            }
            List<User> users = service.getUsers();
            userTableModel.setRowCount(0);
            for (User u : users) {
                userTableModel.addRow(new Object[]{
                        u.getId(), u.getUsername(), u.getFullName(), u.getRole(), u.getDoctorId(), u.isActive()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void runBackup() {
        try {
            File file = backupService.performBackup();
            backupStatusLabel.setText("Last backup: " + file.getName() + " (" + file.length() + " bytes)");
            UiTheme.showInfo(this, "Database backup saved to:\n" + file.getAbsolutePath());
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void createUser() {
        try {
            UserRole role = (UserRole) roleCombo.getSelectedItem();
            Doctor doc = (Doctor) doctorCombo.getSelectedItem();
            Integer doctorId = (role == UserRole.DOCTOR && doc != null) ? doc.getDoctorId() : null;
            service.createUser(
                    usernameField.getText(),
                    new String(passwordField.getPassword()),
                    fullNameField.getText(),
                    role,
                    doctorId
            );
            usernameField.setText("");
            passwordField.setText("");
            fullNameField.setText("");
            refresh();
            UiTheme.showInfo(this, "User created successfully.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void toggleActive() {
        if (selectedUserId == null) {
            UiTheme.showError(this, "Please select a user from the table first.");
            return;
        }
        int row = userTable.getSelectedRow();
        boolean current = Boolean.TRUE.equals(userTableModel.getValueAt(row, 5));
        try {
            service.setUserActive(selectedUserId, !current);
            refresh();
            UiTheme.showInfo(this, "User status updated.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void resetPassword() {
        if (selectedUserId == null) {
            UiTheme.showError(this, "Please select a user from the table first.");
            return;
        }
        String newPw = JOptionPane.showInputDialog(this, "Enter new password (min 6 chars):");
        if (newPw == null) return;
        try {
            service.resetUserPassword(selectedUserId, newPw);
            UiTheme.showInfo(this, "Password updated successfully.");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }
}
