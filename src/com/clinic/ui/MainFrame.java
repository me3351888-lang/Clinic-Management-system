package com.clinic.ui;

import com.clinic.model.User;
import com.clinic.model.UserRole;
import com.clinic.service.ClinicService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;

public class MainFrame extends JFrame {
    private final ClinicService service = new ClinicService();
    private final User currentUser;

    private PatientsPanel patientsPanel;
    private DoctorsPanel doctorsPanel;
    private AppointmentsPanel appointmentsPanel;
    private MedicalRecordsPanel medicalRecordsPanel;
    private PaymentsPanel paymentsPanel;
    private AdminPanel adminPanel;

    public MainFrame(User user) {
        this.currentUser = user;
        setTitle("Clinic Management System - " + user.getFullName() + " [" + user.getRole() + "]");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1080, 720);
        setLocationRelativeTo(null);
        initUi();
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout(8, 8));
        root.setBackground(UiTheme.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(8, 10, 10, 10));

        // Top Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(Color.WHITE);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                BorderFactory.createEmptyBorder(8, 14, 8, 14)
        ));

        JLabel title = new JLabel("Clinic Management System");
        title.setFont(UiTheme.TITLE_FONT);
        title.setForeground(UiTheme.PRIMARY);
        header.add(title, BorderLayout.WEST);

        JPanel rightInfo = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightInfo.setOpaque(false);
        JLabel userLabel = new JLabel("Logged in: " + currentUser.getFullName() + " (" + currentUser.getRole() + ")");
        userLabel.setFont(UiTheme.SECTION_FONT);
        JButton logoutBtn = UiTheme.createButton("Logout", UiTheme.DANGER);
        rightInfo.add(userLabel);
        rightInfo.add(logoutBtn);
        header.add(rightInfo, BorderLayout.EAST);

        root.add(header, BorderLayout.NORTH);

        // Role-Based Tabs
        JTabbedPane tabs = new JTabbedPane();
        tabs.setFont(UiTheme.SECTION_FONT);

        Runnable refreshAll = this::refreshAllTabs;

        patientsPanel = new PatientsPanel(service, refreshAll);
        doctorsPanel = new DoctorsPanel(service, refreshAll);
        appointmentsPanel = new AppointmentsPanel(service, refreshAll);

        tabs.addTab("Patients", patientsPanel);
        tabs.addTab("Doctors", doctorsPanel);
        tabs.addTab("Appointments", appointmentsPanel);

        if (currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.DOCTOR) {
            medicalRecordsPanel = new MedicalRecordsPanel(service);
            tabs.addTab("Medical Records", medicalRecordsPanel);
        }

        if (currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.RECEPTIONIST) {
            paymentsPanel = new PaymentsPanel(service);
            tabs.addTab("Payments", paymentsPanel);
        }

        if (currentUser.getRole() == UserRole.ADMIN) {
            adminPanel = new AdminPanel(service);
            tabs.addTab("Admin & Backups", adminPanel);
        }

        root.add(tabs, BorderLayout.CENTER);
        setContentPane(root);

        logoutBtn.addActionListener(e -> {
            service.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void refreshAllTabs() {
        if (patientsPanel != null) patientsPanel.refresh();
        if (doctorsPanel != null) doctorsPanel.refresh();
        if (appointmentsPanel != null) appointmentsPanel.refresh();
        if (medicalRecordsPanel != null) medicalRecordsPanel.refresh();
        if (paymentsPanel != null) paymentsPanel.refresh();
        if (adminPanel != null) adminPanel.refresh();
    }
}
