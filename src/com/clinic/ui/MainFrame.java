package com.clinic.ui;

import com.clinic.model.User;
import com.clinic.model.UserRole;
import com.clinic.service.BackupService;
import com.clinic.service.ClinicService;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class MainFrame extends JFrame {
    private final ClinicService service = new ClinicService();
    private final User currentUser;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentCards = new JPanel(cardLayout);
    private final JLabel pageTitleLabel = new JLabel();
    private final List<NavButton> navButtons = new ArrayList<>();
    private String activeCardKey = "Patients";

    private PatientsPanel patientsPanel;
    private DoctorsPanel doctorsPanel;
    private AppointmentsPanel appointmentsPanel;
    private MedicalRecordsPanel medicalRecordsPanel;
    private BillsPanel billsPanel;
    private AdminPanel adminPanel;

    public MainFrame(User user) {
        this(user, "Patients");
    }

    public MainFrame(User user, String initialCardKey) {
        this.currentUser = user;
        this.activeCardKey = initialCardKey != null ? initialCardKey : "Patients";
        setTitle(I18n.t("app.title"));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 770);
        setMinimumSize(new Dimension(980, 640));
        setLocationRelativeTo(null);
        initUi();
        I18n.applyOrientation(this);
    }

    private void initUi() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.bgCanvas());

        // --- Sidebar ---
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(235, 0));

        JPanel brandBox = new JPanel(new BorderLayout());
        brandBox.setOpaque(false);
        brandBox.setBorder(BorderFactory.createEmptyBorder(20, 20, 18, 16));
        JLabel appTitle = new JLabel(I18n.t("app.brand"));
        appTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        appTitle.setForeground(Color.WHITE);
        JLabel appSub = new JLabel(I18n.t("app.sub"));
        appSub.setFont(UiTheme.SMALL_FONT);
        appSub.setForeground(UiTheme.ACCENT);
        brandBox.add(appTitle, BorderLayout.NORTH);
        brandBox.add(appSub, BorderLayout.SOUTH);
        sidebar.add(brandBox, BorderLayout.NORTH);

        JPanel navList = new JPanel();
        navList.setOpaque(false);
        navList.setLayout(new BoxLayout(navList, BoxLayout.Y_AXIS));
        navList.setBorder(BorderFactory.createEmptyBorder(6, 12, 12, 12));

        Runnable refreshAll = this::refreshAllTabs;
        patientsPanel = new PatientsPanel(service, refreshAll);
        doctorsPanel = new DoctorsPanel(service, refreshAll);
        appointmentsPanel = new AppointmentsPanel(service, refreshAll);

        addNavItem(navList, "Patients", I18n.t("nav.patients"), patientsPanel);
        addNavItem(navList, "Doctors", I18n.t("nav.doctors"), doctorsPanel);
        addNavItem(navList, "Appointments", I18n.t("nav.appointments"), appointmentsPanel);

        if (currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.DOCTOR) {
            medicalRecordsPanel = new MedicalRecordsPanel(service);
            addNavItem(navList, "Medical Records", I18n.t("nav.records"), medicalRecordsPanel);
        }

        if (currentUser.getRole() == UserRole.ADMIN || currentUser.getRole() == UserRole.RECEPTIONIST) {
            billsPanel = new BillsPanel(service);
            addNavItem(navList, "Bills", I18n.t("nav.bills"), billsPanel);
        }

        if (currentUser.getRole() == UserRole.ADMIN) {
            adminPanel = new AdminPanel(service);
            addNavItem(navList, "Admin & Backups", I18n.t("nav.admin"), adminPanel);
            BackupService.startScheduledBackups();
        }

        sidebar.add(navList, BorderLayout.CENTER);

        JPanel sideFooter = new JPanel(new BorderLayout(0, 8));
        sideFooter.setOpaque(false);
        sideFooter.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(30, 41, 59)),
                BorderFactory.createEmptyBorder(14, 16, 16, 16)
        ));
        JLabel sideUser = new JLabel("<html><b style='color:white'>" + currentUser.getFullName() +
                "</b><br><span style='color:#14b8a6'>" + currentUser.getRole() + "</span></html>");
        sideUser.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton logoutBtn = UiTheme.createButton(I18n.t("btn.logout"), UiTheme.DANGER);
        sideFooter.add(sideUser, BorderLayout.CENTER);
        sideFooter.add(logoutBtn, BorderLayout.SOUTH);
        sidebar.add(sideFooter, BorderLayout.SOUTH);

        root.add(sidebar, BorderLayout.LINE_START);

        // --- Main Area ---
        JPanel mainArea = new JPanel(new BorderLayout(0, 12));
        mainArea.setBackground(UiTheme.bgCanvas());
        mainArea.setBorder(BorderFactory.createEmptyBorder(14, 18, 16, 18));

        JPanel topBar = new UiTheme.RoundedPanel(12, UiTheme.surface(), UiTheme.borderColor());
        topBar.setLayout(new BorderLayout());
        topBar.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        pageTitleLabel.setFont(UiTheme.TITLE_FONT);
        pageTitleLabel.setForeground(UiTheme.textPrimary());
        topBar.add(pageTitleLabel, BorderLayout.LINE_START);

        JPanel rightControls = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        rightControls.setOpaque(false);

        JButton langBtn = UiTheme.createButton(I18n.t("btn.lang"), UiTheme.NEUTRAL);
        JButton themeBtn = UiTheme.createButton(
                UiTheme.isDark() ? I18n.t("btn.theme.light") : I18n.t("btn.theme.dark"),
                UiTheme.themeToggleBg()
        );
        JLabel rolePill = new JLabel("  " + currentUser.getRole() + "  ");
        rolePill.setFont(new Font("Segoe UI", Font.BOLD, 11));
        rolePill.setForeground(UiTheme.isDark() ? UiTheme.ACCENT : UiTheme.PRIMARY);
        rolePill.setOpaque(true);
        rolePill.setBackground(UiTheme.isDark() ? UiTheme.SIDEBAR_BG : UiTheme.PRIMARY_LIGHT);
        rolePill.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));

        rightControls.add(langBtn);
        rightControls.add(themeBtn);
        rightControls.add(rolePill);
        topBar.add(rightControls, BorderLayout.LINE_END);

        mainArea.add(topBar, BorderLayout.NORTH);

        contentCards.setOpaque(false);
        mainArea.add(contentCards, BorderLayout.CENTER);

        root.add(mainArea, BorderLayout.CENTER);
        setContentPane(root);

        // Restore active card
        NavButton initialBtn = navButtons.isEmpty() ? null : navButtons.get(0);
        for (NavButton b : navButtons) {
            if (b.cardKey.equals(activeCardKey)) {
                initialBtn = b;
                break;
            }
        }
        if (initialBtn != null) {
            selectNav(initialBtn);
        }

        langBtn.addActionListener(e -> {
            I18n.toggleLanguage();
            reloadFrame();
        });
        themeBtn.addActionListener(e -> {
            UiTheme.toggleDark();
            reloadFrame();
        });
        logoutBtn.addActionListener(e -> {
            BackupService.stopScheduledBackups();
            service.logout();
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private void reloadFrame() {
        String currentCard = activeCardKey;
        dispose();
        new MainFrame(currentUser, currentCard).setVisible(true);
    }

    private void addNavItem(JPanel container, String cardKey, String label, JPanel panel) {
        contentCards.add(panel, cardKey);
        NavButton btn = new NavButton(label, cardKey);
        navButtons.add(btn);
        container.add(btn);
        container.add(Box.createVerticalStrut(6));
    }

    private void selectNav(NavButton activeBtn) {
        activeCardKey = activeBtn.cardKey;
        for (NavButton b : navButtons) {
            b.setActive(b == activeBtn);
        }
        pageTitleLabel.setText(activeBtn.getText());
        cardLayout.show(contentCards, activeBtn.cardKey);
    }

    private void refreshAllTabs() {
        if (patientsPanel != null) patientsPanel.refresh();
        if (doctorsPanel != null) doctorsPanel.refresh();
        if (appointmentsPanel != null) appointmentsPanel.refresh();
        if (medicalRecordsPanel != null) medicalRecordsPanel.refresh();
        if (billsPanel != null) billsPanel.refresh();
        if (adminPanel != null) adminPanel.refresh();
    }

    private class NavButton extends JButton {
        private final String cardKey;
        private boolean active = false;
        private boolean hovered = false;

        NavButton(String text, String cardKey) {
            super(text);
            this.cardKey = cardKey;
            setHorizontalAlignment(SwingConstants.LEADING);
            setFont(new Font("Segoe UI", Font.BOLD, 13));
            setForeground(UiTheme.SIDEBAR_TEXT);
            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
            setPreferredSize(new Dimension(205, 40));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 14, 8, 14));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; repaint(); }
            });
            addActionListener(e -> selectNav(this));
        }

        void setActive(boolean active) {
            this.active = active;
            setForeground(active ? Color.WHITE : UiTheme.SIDEBAR_TEXT);
            repaint();
        }

        @Override
        protected void paintComponent(Graphics g) {
            if (active || hovered) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(active ? UiTheme.PRIMARY : UiTheme.SIDEBAR_HOVER);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
                g2.dispose();
            }
            super.paintComponent(g);
        }
    }
}
