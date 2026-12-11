package com.clinic.ui;

import com.clinic.model.Doctor;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.service.ClinicService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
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

public class DoctorsPanel extends JPanel {
    private final ClinicService service;
    private final Runnable onDataChanged;
    private final boolean isAdmin = AccessControl.hasRole(UserRole.ADMIN);

    private final JTextField searchField = new JTextField(20);
    private final DefaultTableModel tableModel;
    private final JTable table;

    public DoctorsPanel(ClinicService service, Runnable onDataChanged) {
        this.service = service;
        this.onDataChanged = onDataChanged;

        String[] cols = isAdmin
                ? new String[]{
                        I18n.t("doctors.col.id"), I18n.t("doctors.col.name"),
                        I18n.t("doctors.col.phone"), I18n.t("doctors.col.email"),
                        I18n.t("doctors.col.spec"), I18n.t("col.actions")
                  }
                : new String[]{
                        I18n.t("doctors.col.id"), I18n.t("doctors.col.name"),
                        I18n.t("doctors.col.phone"), I18n.t("doctors.col.email"),
                        I18n.t("doctors.col.spec")
                  };

        this.tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return isAdmin && column == 5;
            }
        };
        this.table = new JTable(tableModel);

        setLayout(new BorderLayout(10, 12));
        setBackground(UiTheme.bgCanvas());
        initUi();
        UiTheme.applyLabelColors(this);
        loadDoctors("");
    }

    private void initUi() {
        UiTheme.styleInput(searchField);

        JPanel topBar = new UiTheme.RoundedPanel(12, UiTheme.surface(), UiTheme.borderColor());
        topBar.setLayout(new BorderLayout(10, 0));
        topBar.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JPanel searchGroup = new JPanel(new FlowLayout(FlowLayout.LEADING, 8, 0));
        searchGroup.setOpaque(false);
        searchGroup.add(new JLabel(I18n.t("doctors.search")));
        searchGroup.add(searchField);
        JButton searchBtn = UiTheme.createButton(I18n.t("btn.search"), UiTheme.PRIMARY);
        JButton resetBtn = UiTheme.createButton(I18n.t("btn.showall"), UiTheme.NEUTRAL);
        searchGroup.add(searchBtn);
        searchGroup.add(resetBtn);
        topBar.add(searchGroup, BorderLayout.LINE_START);

        if (isAdmin) {
            JButton addBtn = UiTheme.createButton("+ " + I18n.t("doctors.add"), UiTheme.SUCCESS);
            topBar.add(addBtn, BorderLayout.LINE_END);
            addBtn.addActionListener(e -> openDoctorDialog(null));
        }
        add(topBar, BorderLayout.NORTH);

        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        add(UiTheme.wrapTable(table), BorderLayout.CENTER);

        if (isAdmin) {
            UiTheme.setupActionColumn(table, 5, 155, List.of(
                    new UiTheme.ActionSpec(I18n.t("btn.edit"), UiTheme.PRIMARY, this::editRow),
                    new UiTheme.ActionSpec(I18n.t("btn.delete"), UiTheme.DANGER, this::deleteRow)
            ));
        }

        searchBtn.addActionListener(e -> loadDoctors(searchField.getText()));
        resetBtn.addActionListener(e -> {
            searchField.setText("");
            loadDoctors("");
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
                if (isAdmin) {
                    tableModel.addRow(new Object[]{
                            d.getDoctorId(), d.getDoctorName(), d.getPhone(), d.getEmail(), d.getSpecialization(), ""
                    });
                } else {
                    tableModel.addRow(new Object[]{
                            d.getDoctorId(), d.getDoctorName(), d.getPhone(), d.getEmail(), d.getSpecialization()
                    });
                }
            }
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void editRow(int row) {
        Doctor d = new Doctor();
        d.setDoctorId((Integer) tableModel.getValueAt(row, 0));
        d.setDoctorName(String.valueOf(tableModel.getValueAt(row, 1)));
        d.setPhone(String.valueOf(tableModel.getValueAt(row, 2)));
        d.setEmail(String.valueOf(tableModel.getValueAt(row, 3)));
        d.setSpecialization(String.valueOf(tableModel.getValueAt(row, 4)));
        openDoctorDialog(d);
    }

    private void deleteRow(int row) {
        int id = (Integer) tableModel.getValueAt(row, 0);
        boolean ok = UiTheme.showConfirmDialog(
                this, I18n.t("msg.confirm"), I18n.t("doctors.msg.confirm_del"),
                UiTheme.DANGER, I18n.t("btn.delete")
        );
        if (!ok) return;
        try {
            service.deleteDoctor(id);
            loadDoctors(searchField.getText());
            onDataChanged.run();
            UiTheme.showInfo(this, I18n.t("doctors.msg.deleted"));
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }

    private void openDoctorDialog(Doctor existing) {
        JTextField nameField = new JTextField(existing != null ? existing.getDoctorName() : "");
        JTextField specField = new JTextField(existing != null ? existing.getSpecialization() : "");
        JTextField phoneField = new JTextField(existing != null ? existing.getPhone() : "");
        JTextField emailField = new JTextField(existing != null ? existing.getEmail() : "");

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = UiTheme.formGbc();
        UiTheme.addFormRow(form, gbc, 0, I18n.t("doctors.name"), nameField);
        UiTheme.addFormRow(form, gbc, 1, I18n.t("doctors.spec"), specField);
        UiTheme.addFormRow(form, gbc, 2, I18n.t("doctors.phone"), phoneField);
        UiTheme.addFormRow(form, gbc, 3, I18n.t("doctors.email"), emailField);

        String title = existing == null ? I18n.t("doctors.add") : I18n.t("doctors.update");
        UiTheme.showFormDialog(this, title, form, () -> {
            try {
                if (existing == null) {
                    service.addDoctor(nameField.getText(), phoneField.getText(), emailField.getText(), specField.getText());
                } else {
                    service.updateDoctor(existing.getDoctorId(), nameField.getText(), phoneField.getText(), emailField.getText(), specField.getText());
                }
                loadDoctors(searchField.getText());
                onDataChanged.run();
                UiTheme.showInfo(this, existing == null ? I18n.t("doctors.msg.added") : I18n.t("doctors.msg.updated"));
            } catch (Exception ex) {
                throw new RuntimeException(ex.getMessage(), ex);
            }
        });
    }
}
