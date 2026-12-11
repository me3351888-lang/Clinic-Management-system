package com.clinic.ui;

import com.clinic.model.Doctor;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.JButton;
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

public class DoctorsPanel extends JPanel {
    private final ClinicService service;
    private final Runnable onDataChanged;

    private final JTextField searchField = new JTextField(20);
    private final JTextField nameField = new JTextField(16);
    private final JTextField phoneField = new JTextField(14);
    private final JTextField emailField = new JTextField(18);
    private final JTextField specField = new JTextField(16);

    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{
                    I18n.t("doctors.col.id"), I18n.t("doctors.col.name"),
                    I18n.t("doctors.col.phone"), I18n.t("doctors.col.email"), I18n.t("doctors.col.spec")
            }, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) { return false; }
    };
    private final JTable table = new JTable(tableModel);
    private Integer selectedId = null;

    public DoctorsPanel(ClinicService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;
        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        loadDoctors("");
    }

    private void initUi() {
        boolean isAdmin = AccessControl.hasRole(UserRole.ADMIN);

        UiTheme.styleInput(searchField);
        UiTheme.styleInput(nameField);
        UiTheme.styleInput(phoneField);
        UiTheme.styleInput(emailField);
        UiTheme.styleInput(specField);

        JPanel searchBar = new UiTheme.RoundedPanel(12, UiTheme.surface(), UiTheme.borderColor());
        searchBar.setLayout(new FlowLayout(FlowLayout.LEADING, 10, 10));
        searchBar.add(new JLabel(I18n.t("doctors.search")));
        searchBar.add(searchField);
        JButton searchBtn = UiTheme.createButton(I18n.t("btn.search"), UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createButton(I18n.t("btn.showall"), UiTheme.NEUTRAL);
        searchBar.add(searchBtn);
        searchBar.add(resetBtn);
        add(searchBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);

        if (isAdmin) {
            JPanel formCard = UiTheme.cardPanel(I18n.t("doctors.card"));
            formCard.setLayout(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(4, 6, 4, 6);
            gbc.anchor = GridBagConstraints.LINE_START;

            gbc.gridx = 0; gbc.gridy = 0; formCard.add(new JLabel(I18n.t("doctors.name")), gbc);
            gbc.gridx = 1; formCard.add(nameField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel(I18n.t("doctors.spec")), gbc);
            gbc.gridx = 3; formCard.add(specField, gbc);

            gbc.gridx = 0; gbc.gridy = 1; formCard.add(new JLabel(I18n.t("doctors.phone")), gbc);
            gbc.gridx = 1; formCard.add(phoneField, gbc);
            gbc.gridx = 2; formCard.add(new JLabel(I18n.t("doctors.email")), gbc);
            gbc.gridx = 3; formCard.add(emailField, gbc);

            JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 4));
            btnRow.setOpaque(false);
            JButton addBtn = UiTheme.createButton(I18n.t("doctors.add"), UiTheme.SUCCESS);
            JButton updateBtn = UiTheme.createButton(I18n.t("doctors.update"), UiTheme.PRIMARY);
            JButton deleteBtn = UiTheme.createButton(I18n.t("doctors.delete"), UiTheme.DANGER);
            JButton clearBtn = UiTheme.createButton(I18n.t("btn.clear"), UiTheme.NEUTRAL);
            btnRow.add(addBtn);
            btnRow.add(updateBtn);
            btnRow.add(deleteBtn);
            btnRow.add(clearBtn);

            gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 4;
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
                phoneField.setText(String.valueOf(tableModel.getValueAt(row, 2)));
                emailField.setText(String.valueOf(tableModel.getValueAt(row, 3)));
                specField.setText(String.valueOf(tableModel.getValueAt(row, 4)));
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
                        d.getDoctorId(), d.getDoctorName(), d.getPhone(), d.getEmail(), d.getSpecialization()
                });
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void addDoctor() {
        try {
            service.addDoctor(nameField.getText(), phoneField.getText(), emailField.getText(), specField.getText());
            clearForm();
            loadDoctors(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("doctors.msg.added"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void updateDoctor() {
        if (selectedId == null) {
            UiTheme.showError(this, I18n.t("doctors.msg.select"));
            return;
        }
        try {
            service.updateDoctor(selectedId, nameField.getText(), phoneField.getText(), emailField.getText(), specField.getText());
            clearForm();
            loadDoctors(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("doctors.msg.updated"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void deleteDoctor() {
        if (selectedId == null) {
            UiTheme.showError(this, I18n.t("doctors.msg.select"));
            return;
        }
        int confirm = JOptionPane.showConfirmDialog(
                this, I18n.t("doctors.msg.confirm_del"), I18n.t("msg.confirm"), JOptionPane.YES_NO_OPTION
        );
        if (confirm != JOptionPane.YES_OPTION) return;
        try {
            service.deleteDoctor(selectedId);
            clearForm();
            loadDoctors(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("doctors.msg.deleted"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void clearForm() {
        selectedId = null;
        nameField.setText("");
        phoneField.setText("");
        emailField.setText("");
        specField.setText("");
        table.clearSelection();
    }
}
