package com.clinic.ui;

import com.clinic.db.DatabaseManager;
import com.clinic.model.User;
import com.clinic.service.ClinicService;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class LoginFrame extends JFrame {
    private final ClinicService clinicService = new ClinicService();
    private final JTextField usernameField = new JTextField(18);
    private final JPasswordField passwordField = new JPasswordField(18);

    public LoginFrame() {
        setTitle("Clinic Management System - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(430, 340);
        setLocationRelativeTo(null);
        setResizable(false);
        initUi();
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout(10, 10));
        root.setBackground(UiTheme.BG_LIGHT);
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        JLabel title = new JLabel("Clinic Management System", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 20));
        title.setForeground(UiTheme.PRIMARY);
        root.add(title, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(Color.WHITE);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 225, 232)),
                BorderFactory.createEmptyBorder(16, 16, 16, 16)
        ));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1;
        form.add(usernameField, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        form.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        form.add(passwordField, gbc);

        JButton loginBtn = UiTheme.createButton("Sign In", UiTheme.PRIMARY);
        gbc.gridx = 0; gbc.gridy = 2; gbc.gridwidth = 2;
        gbc.insets = new Insets(14, 6, 4, 6);
        form.add(loginBtn, gbc);

        root.add(form, BorderLayout.CENTER);

        JLabel footer = new JLabel(
                "<html><center>DB: " + DatabaseManager.getDbType().toUpperCase() +
                " (" + DatabaseManager.getDbName() + ")<br/>" +
                "<span style='color:#607d8b'>Demo: admin/admin123 | reception/rec123 | doctor/doc123</span></center></html>",
                SwingConstants.CENTER
        );
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);

        loginBtn.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginBtn);
    }

    private void doLogin() {
        try {
            User user = clinicService.login(usernameField.getText(), new String(passwordField.getPassword()));
            dispose();
            MainFrame main = new MainFrame(user);
            main.setVisible(true);
        } catch (Exception ex) {
            UiTheme.showError(this, ex);
        }
    }
}
