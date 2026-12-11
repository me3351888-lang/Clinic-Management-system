package com.clinic.ui;

import com.clinic.db.DatabaseManager;
import com.clinic.model.Doctor;
import com.clinic.model.User;
import com.clinic.model.UserRole;
import com.clinic.service.BackupService;
import com.clinic.service.ClinicService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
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
import java.io.File;
import java.util.List;

public class AdminPanel extends JPanel {
    private final ClinicService service;
    private final BackupService backupService = new BackupService();

    private final JLabel backupStatusLabel = new JLabel(
            I18n.t("admin.backup_dir") + " " + DatabaseManager.getBackupDir() +
            " | " + I18n.t("admin.auto_backup") + " " + DatabaseManager.getBackupIntervalMinutes() + " " + I18n.t("admin.minutes")
    );
    private final DefaultTableModel userTableModel;
    private final JTable userTable;

    public AdminPanel(ClinicService service) {
        this.service = service;

        String[] cols = new String[]{
                I18n.t("admin.col.id"), I18n.t("admin.col.username"), I18n.t("admin.col.fullname"),
                I18n.t("admin.col.role"), I18n.t("admin.col.docid"), I18n.t("admin.col.active"), I18n.t("col.actions")
        };
        this.userTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == 6;
            }
        };
        this.userTable = new JTable(userTableModel);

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

        JPanel leftGroup = new JPanel(new FlowLayout(FlowLayout.LEADING, 10, 0));
        leftGroup.setOpaque(false);
        JButton backupNowBtn = UiTheme.createButton(I18n.t("admin.backup_btn"), UiTheme.PRIMARY);
        leftGroup.add(backupNowBtn);
        leftGroup.add(backupStatusLabel);
        topBar.add(leftGroup, BorderLayout.LINE_START);

        JButton createUserBtn = UiTheme.createButton("+ " + I18n.t("admin.create_user"), UiTheme.SUCCESS);
        topBar.add(createUserBtn, BorderLayout.LINE_END);
        add(topBar, BorderLayout.NORTH);

        userTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(userTable), BorderLayout.CENTER);
        UiTheme.applyStatusColumn(userTable, 5);

        UiTheme.setupActionColumn(userTable, 6, 225, List.of(
                new UiTheme.ActionSpec(I18n.t("admin.toggle_active"), UiTheme.WARNING, this::toggleActiveRow),
                new UiTheme.ActionSpec(I18n.t("admin.reset_pw"), UiTheme.PRIMARY, this::resetPasswordRow)
        ));

        backupNowBtn.addActionListener(e -> runBackup());
        createUserBtn.addActionListener(e -> openCreateUserDialog());
    }

    public void refresh() {
        try {
            List<User> users = service.getUsers();
            userTableModel.setRowCount(0);
            for (User u : users) {
                userTableModel.addRow(new Object[]{
                        u.getId(), u.getUsername(), u.getFullName(), u.getRole(), u.getDoctorId(), u.isActive(), ""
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

    private void openCreateUserDialog() {
        List<Doctor> doctors;
        try {
            doctors = service.getDoctors("");
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
            return;
        }

        JTextField usernameField = new JTextField();
        JPasswordField passwordField = new JPasswordField();
        JTextField fullNameField = new JTextField();
        JComboBox<UserRole> roleCombo = new JComboBox<>(UserRole.values());
        JComboBox<Doctor> doctorCombo = new JComboBox<>(doctors.toArray(new Doctor[0]));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("admin.username"), usernameField);
        UiTheme.addFormRow(form, gbc, 1, I18n.t("admin.password"), passwordField);
        UiTheme.addFormRow(form, gbc, 2, I18n.t("admin.fullname"), fullNameField);
        UiTheme.addFormRow(form, gbc, 3, I18n.t("admin.role"), roleCombo);
        UiTheme.addFormRow(form, gbc, 4, I18n.t("admin.link_doc"), doctorCombo);

        UiTheme.showFormDialog(this, I18n.t("admin.create_user"), form, () -> {
            UserRole role = (UserRole) roleCombo.getSelectedItem();
            Doctor doc = (Doctor) doctorCombo.getSelectedItem();
            Integer doctorId = (role == UserRole.DOCTOR && doc != null) ? doc.getDoctorId() : null;
            try {
                service.createUser(
                        usernameField.getText(),
                        new String(passwordField.getPassword()),
                        fullNameField.getText(),
                        role,
                        doctorId
                );
                refresh();
                UiTheme.showInfo(this, I18n.t("admin.msg.user_created"));
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }

    private void toggleActiveRow(int row) {
        int userId = (Integer) userTableModel.getValueAt(row, 0);
        boolean current = Boolean.TRUE.equals(userTableModel.getValueAt(row, 5));
        try {
            service.setUserActive(userId, !current);
            refresh();
            UiTheme.showInfo(this, I18n.t("admin.msg.status_updated"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void resetPasswordRow(int row) {
        int userId = (Integer) userTableModel.getValueAt(row, 0);
        JPasswordField pwField = new JPasswordField();
        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("admin.msg.enter_pw"), pwField);

        UiTheme.showFormDialog(this, I18n.t("admin.reset_pw"), form, () -> {
            try {
                service.resetUserPassword(userId, new String(pwField.getPassword()));
                UiTheme.showInfo(this, I18n.t("admin.msg.pw_updated"));
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }
}
