package com.clinic.ui;

import com.clinic.db.DatabaseManager;
import com.clinic.model.User;
import com.clinic.service.ClinicService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.RenderingHints;

public class LoginFrame extends JFrame {
    private final ClinicService clinicService = new ClinicService();
    private final JTextField usernameField = new JTextField(20);
    private final JPasswordField passwordField = new JPasswordField(20);

    public LoginFrame() {
        setTitle(I18n.t("login.title"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 480);
        setLocationRelativeTo(null);
        setResizable(false);
        initUi();
        I18n.applyOrientation(this);
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.surface());

        // Brand Panel
        JPanel brandPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                GradientPaint gp = new GradientPaint(
                        0, 0, UiTheme.SIDEBAR_BG,
                        getWidth(), getHeight(), UiTheme.PRIMARY
                );
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());

                g2.setColor(new Color(255, 255, 255, 28));
                g2.fillRoundRect(36, 42, 48, 48, 12, 12);
                g2.setColor(UiTheme.ACCENT);
                g2.fillRoundRect(56, 51, 8, 30, 4, 4);
                g2.fillRoundRect(45, 62, 30, 8, 4, 4);
                g2.dispose();
            }
        };
        brandPanel.setPreferredSize(new Dimension(295, 0));
        brandPanel.setLayout(new BoxLayout(brandPanel, BoxLayout.Y_AXIS));
        brandPanel.setBorder(BorderFactory.createEmptyBorder(115, 32, 32, 28));

        JLabel brandTitle = new JLabel(I18n.t("app.brand"));
        brandTitle.setFont(new Font("Segoe UI", Font.BOLD, 26));
        brandTitle.setForeground(Color.WHITE);

        JLabel brandSub = new JLabel("<html><div style='width:210px;line-height:1.5;'>"
                + I18n.t("app.desc") + "</div></html>");
        brandSub.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        brandSub.setForeground(new Color(203, 213, 225));

        JLabel dbBadge = new JLabel("  MySQL (" + DatabaseManager.getDbName() + ")  ");
        dbBadge.setFont(new Font("Segoe UI", Font.BOLD, 11));
        dbBadge.setForeground(UiTheme.PRIMARY_LIGHT);
        dbBadge.setOpaque(true);
        dbBadge.setBackground(new Color(255, 255, 255, 24));
        dbBadge.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));

        brandPanel.add(brandTitle);
        brandPanel.add(Box.createVerticalStrut(12));
        brandPanel.add(brandSub);
        brandPanel.add(Box.createVerticalGlue());
        brandPanel.add(dbBadge);

        // Right Login Form Container
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setBackground(UiTheme.surface());

        // Top-right toggles (Language + Theme)
        JPanel topControls = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 10));
        topControls.setOpaque(false);
        JButton langBtn = UiTheme.createButton(I18n.t("btn.lang"), UiTheme.NEUTRAL);
        JButton themeBtn = UiTheme.createButton(
                UiTheme.isDark() ? I18n.t("btn.theme.light") : I18n.t("btn.theme.dark"),
                UiTheme.themeToggleBg()
        );
        topControls.add(langBtn);
        topControls.add(themeBtn);
        rightContainer.add(topControls, BorderLayout.NORTH);

        JPanel rightPanel = new JPanel(new GridBagLayout());
        rightPanel.setBackground(UiTheme.surface());
        rightPanel.setBorder(BorderFactory.createEmptyBorder(6, 36, 24, 36));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.gridx = 0;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel heading = new JLabel(I18n.t("login.welcome"));
        heading.setFont(new Font("Segoe UI", Font.BOLD, 22));
        heading.setForeground(UiTheme.textPrimary());
        gbc.gridy = 0;
        gbc.insets = new Insets(0, 0, 4, 0);
        rightPanel.add(heading, gbc);

        JLabel subHeading = new JLabel(I18n.t("login.subtitle"));
        subHeading.setFont(UiTheme.BODY_FONT);
        subHeading.setForeground(UiTheme.textMuted());
        gbc.gridy = 1;
        gbc.insets = new Insets(0, 0, 18, 0);
        rightPanel.add(subHeading, gbc);

        JLabel userLbl = new JLabel(I18n.t("login.username"));
        userLbl.setFont(UiTheme.SECTION_FONT);
        userLbl.setForeground(UiTheme.textPrimary());
        gbc.gridy = 2;
        gbc.insets = new Insets(0, 0, 6, 0);
        rightPanel.add(userLbl, gbc);

        UiTheme.styleInput(usernameField);
        usernameField.setPreferredSize(new Dimension(280, 36));
        gbc.gridy = 3;
        gbc.insets = new Insets(0, 0, 14, 0);
        rightPanel.add(usernameField, gbc);

        JLabel passLbl = new JLabel(I18n.t("login.password"));
        passLbl.setFont(UiTheme.SECTION_FONT);
        passLbl.setForeground(UiTheme.textPrimary());
        gbc.gridy = 4;
        gbc.insets = new Insets(0, 0, 6, 0);
        rightPanel.add(passLbl, gbc);

        UiTheme.styleInput(passwordField);
        passwordField.setPreferredSize(new Dimension(280, 36));
        gbc.gridy = 5;
        gbc.insets = new Insets(0, 0, 20, 0);
        rightPanel.add(passwordField, gbc);

        JButton loginBtn = UiTheme.createButton(I18n.t("login.signin"), UiTheme.PRIMARY);
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        loginBtn.setPreferredSize(new Dimension(280, 40));
        gbc.gridy = 6;
        gbc.insets = new Insets(0, 0, 16, 0);
        rightPanel.add(loginBtn, gbc);

        JPanel demoBar = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
        demoBar.setOpaque(false);
        JLabel demoLbl = new JLabel(I18n.t("login.quickfill"));
        demoLbl.setFont(UiTheme.SMALL_FONT);
        demoLbl.setForeground(UiTheme.textMuted());
        demoBar.add(demoLbl);
        demoBar.add(createDemoChip(I18n.t("login.role.admin"), "admin", "admin123"));
        demoBar.add(createDemoChip(I18n.t("login.role.reception"), "reception", "rec123"));
        demoBar.add(createDemoChip(I18n.t("login.role.doctor"), "doctor", "doc123"));
        gbc.gridy = 7;
        gbc.insets = new Insets(0, 0, 0, 0);
        rightPanel.add(demoBar, gbc);

        rightContainer.add(rightPanel, BorderLayout.CENTER);

        root.add(brandPanel, BorderLayout.LINE_START);
        root.add(rightContainer, BorderLayout.CENTER);
        setContentPane(root);

        loginBtn.addActionListener(e -> doLogin());
        getRootPane().setDefaultButton(loginBtn);

        langBtn.addActionListener(e -> {
            I18n.toggleLanguage();
            reloadFrame();
        });
        themeBtn.addActionListener(e -> {
            UiTheme.toggleDark();
            reloadFrame();
        });
    }

    private void reloadFrame() {
        String u = usernameField.getText();
        dispose();
        LoginFrame fresh = new LoginFrame();
        fresh.usernameField.setText(u);
        fresh.setVisible(true);
    }

    private JButton createDemoChip(String label, String user, String pass) {
        JButton chip = new JButton(label);
        chip.setFont(UiTheme.SMALL_FONT);
        chip.setForeground(UiTheme.isDark() ? UiTheme.ACCENT : UiTheme.PRIMARY);
        chip.setBackground(UiTheme.isDark() ? UiTheme.SIDEBAR_HOVER : UiTheme.PRIMARY_LIGHT);
        chip.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        chip.setFocusPainted(false);
        chip.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        chip.addActionListener(e -> {
            usernameField.setText(user);
            passwordField.setText(pass);
        });
        return chip;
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
