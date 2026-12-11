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

    private final JLabel backupStatusLabel = new JLabel(I18n.t("admin.backup_dir") + " " + DatabaseManager.getBackupDir());

    private final DefaultTableModel userTableModel = new DefaultTableModel(
            new String[]{
                    I18n.t("admin.col.id"), I18n.t("admin.col.username"), I18n.t("admin.col.fullname"),
                    I18n.t("admin.col.role"), I18n.t("admin.col.docid"), I18n.t("admin.col.active")
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable userTable = new JTable(userTableModel);
    private Integer selectedUserId = null;

    public AdminPanel(ClinicService service) {
        this.service = service;
        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        refresh();
    }

    private void initUi() {
        UiTheme.styleInput(usernameField);
        UiTheme.styleInput(passwordField);
        UiTheme.styleInput(fullNameField);
        UiTheme.styleInput(roleCombo);
        UiTheme.styleInput(doctorCombo);

        JPanel backupCard = UiTheme.cardPanel(I18n.t("admin.backup_card"));
        backupCard.setLayout(new FlowLayout(FlowLayout.LEADING, 10, 4));
        JButton backupNowBtn = UiTheme.createButton(I18n.t("admin.backup_btn"), UiTheme.PRIMARY);
        backupCard.add(backupNowBtn);
        backupCard.add(backupStatusLabel);
        add(backupCard, BorderLayout.NORTH);

        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(userTable), BorderLayout.CENTER);

        JPanel formCard = UiTheme.cardPanel(I18n.t("admin.user_card"));
        formCard.setLayout(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 6, 4, 6);
        gbc.anchor = GridBagConstraints.LINE_START;

        gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel(I18n.t("admin.username")), gbc);
        gbc.gridx = 1; formCard.add(usernameField, gbc);
        gbc.gridx = 2; formCard.add(new JLabel(I18n.t("admin.password")), gbc);
        gbc.gridx = 3; formCard.add(passwordField, gbc);
        gbc.gridx = 4; formCard.add(new JLabel(I18n.t("admin.role")), gbc);
        gbc.gridx = 5; formCard.add(roleCombo, gbc);

        gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel(I18n.t("admin.fullname")), gbc);
        gbc.gridx = 1; formCard.add(fullNameField, gbc);
        gbc.gridx = 2; formCard.add(new JLabel(I18n.t("admin.link_doc")), gbc);
        gbc.gridx = 3; gbc.gridwidth = 3; formCard.add(doctorCombo, gbc);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
        btnRow.setOpaque(false);
        JButton createBtn = UiTheme.createButton(I18n.t("admin.create_user"), UiTheme.SUCCESS);
        JButton toggleBtn = UiTheme.createButton(I18n.t("admin.toggle_active"), UiTheme.WARNING);
        JButton resetPwBtn = UiTheme.createButton(I18n.t("admin.reset_pw"), UiTheme.PRIMARY);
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
            backupStatusLabel.setText(I18n.t("admin.last_backup") + " " + file.getName() + " (" + file.length() + " bytes)");
            UiTheme.showInfo(this, I18n.t("admin.msg.backup_saved") + "\n" + file.getAbsolutePath());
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
            UiTheme.showInfo(this, I18n.t("admin.msg.user_created"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void toggleActive() {
        if (selectedUserId == null) {
            UiTheme.showError(this, I18n.t("admin.msg.select_user"));
            return;
        }
        int row = userTable.getSelectedRow();
        boolean current = Boolean.TRUE.equals(userTableModel.getValueAt(row, 5));
        try {
            service.setUserActive(selectedUserId, !current);
            refresh();
            UiTheme.showInfo(this, I18n.t("admin.msg.status_updated"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void resetPassword() {
        if (selectedUserId == null) {
            UiTheme.showError(this, I18n.t("admin.msg.select_user"));
            return;
        }
        String newPw = JOptionPane.showInputDialog(this, I18n.t("admin.msg.enter_pw"));
        if (newPw == null) return;
        try {
            service.resetUserPassword(selectedUserId, newPw);
            UiTheme.showInfo(this, I18n.t("admin.msg.pw_updated"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }
}
