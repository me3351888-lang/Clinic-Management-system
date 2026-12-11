package com.clinic.ui;

import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class UiTheme {
    private static boolean darkMode = false;

    // Static Brand & Semantic Tokens
    public static final Color PRIMARY = new Color(15, 118, 110);        // #0F766E
    public static final Color PRIMARY_LIGHT = new Color(204, 251, 241); // #CCFBF1
    public static final Color PRIMARY_DARK_SEL = new Color(19, 78, 74); // #134E4A
    public static final Color ACCENT = new Color(20, 184, 166);        // #14B8A6

    public static final Color SIDEBAR_BG = new Color(15, 23, 42);      // #0F172A
    public static final Color SIDEBAR_HOVER = new Color(30, 41, 59);   // #1E293B
    public static final Color SIDEBAR_TEXT = new Color(203, 213, 225); // #CBD5E1

    public static final Color SUCCESS = new Color(22, 163, 74);        // #16A34A
    public static final Color DANGER = new Color(220, 38, 38);         // #DC2626
    public static final Color WARNING = new Color(217, 119, 6);        // #D97706
    public static final Color NEUTRAL = new Color(100, 116, 139);      // #64748B

    // Typography
    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 11);

    private UiTheme() {}

    public static boolean isDark() { return darkMode; }
    public static void setDark(boolean dark) { darkMode = dark; }
    public static void toggleDark() { darkMode = !darkMode; }

    // Dynamic Theme Tokens
    public static Color bgCanvas() {
        return darkMode ? new Color(11, 17, 32) : new Color(241, 245, 249);
    }

    public static Color surface() {
        return darkMode ? new Color(30, 41, 59) : Color.WHITE;
    }

    public static Color borderColor() {
        return darkMode ? new Color(51, 65, 85) : new Color(226, 232, 240);
    }

    public static Color textPrimary() {
        return darkMode ? new Color(241, 245, 249) : new Color(15, 23, 42);
    }

    public static Color textMuted() {
        return darkMode ? new Color(148, 163, 184) : new Color(100, 116, 139);
    }

    public static Color tableAlt() {
        return darkMode ? new Color(22, 32, 50) : new Color(248, 250, 252);
    }

    public static Color tableHeaderBg() {
        return darkMode ? new Color(15, 23, 42) : new Color(248, 250, 252);
    }

    public static Color tableHeaderFg() {
        return darkMode ? new Color(226, 232, 240) : new Color(51, 65, 85);
    }

    public static Color inputBg() {
        return darkMode ? new Color(15, 23, 42) : Color.WHITE;
    }

    public static Color inputBorder() {
        return darkMode ? new Color(71, 85, 105) : new Color(203, 213, 225);
    }

    public static Color themeToggleBg() {
        return darkMode ? new Color(51, 65, 85) : new Color(30, 41, 59);
    }

    public static JButton createButton(String text, Color bg) {
        return new ModernButton(text, bg);
    }

    public static JPanel cardPanel(String title) {
        RoundedPanel p = new RoundedPanel(12, surface(), borderColor());
        p.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createEmptyBorder(2, 2, 2, 2),
                BorderFactory.createTitledBorder(
                        BorderFactory.createEmptyBorder(6, 10, 8, 10),
                        title,
                        TitledBorder.LEADING,
                        TitledBorder.TOP,
                        SECTION_FONT,
                        darkMode ? ACCENT : PRIMARY
                )
        ));
        return p;
    }

    @SuppressWarnings("unchecked")
    public static void styleInput(JComponent comp) {
        comp.setFont(BODY_FONT);
        if (comp instanceof JTextField || comp instanceof JPasswordField) {
            comp.setBackground(inputBg());
            comp.setForeground(textPrimary());
            comp.setOpaque(true);
            if (comp instanceof JTextField tf) {
                tf.setCaretColor(textPrimary());
            }
            Border line = BorderFactory.createLineBorder(inputBorder(), 1, true);
            Border pad = BorderFactory.createEmptyBorder(5, 8, 5, 8);
            comp.setBorder(BorderFactory.createCompoundBorder(line, pad));
        } else if (comp instanceof JComboBox<?> combo) {
            combo.setBackground(inputBg());
            combo.setForeground(textPrimary());
            combo.setOpaque(true);
            combo.setBorder(BorderFactory.createLineBorder(inputBorder(), 1, true));
            combo.setPreferredSize(new Dimension(Math.max(combo.getPreferredSize().width, 140), 32));
            combo.setUI(new ThemedComboBoxUI());
            combo.setRenderer(new DefaultListCellRenderer() {
                @Override
                public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                              boolean isSelected, boolean cellHasFocus) {
                    JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                    lbl.setFont(BODY_FONT);
                    lbl.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                    if (isSelected) {
                        lbl.setBackground(darkMode ? PRIMARY_DARK_SEL : PRIMARY_LIGHT);
                        lbl.setForeground(textPrimary());
                    } else {
                        lbl.setBackground(inputBg());
                        lbl.setForeground(textPrimary());
                    }
                    return lbl;
                }
            });
        } else if (comp instanceof JTextArea ta) {
            ta.setBackground(inputBg());
            ta.setForeground(textPrimary());
            ta.setCaretColor(textPrimary());
            ta.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(inputBorder(), 1, true),
                    BorderFactory.createEmptyBorder(6, 8, 6, 8)
            ));
        }
    }

    public static void applyLabelColors(Container container) {
        for (Component c : container.getComponents()) {
            if (c instanceof JLabel lbl) {
                lbl.setForeground(textPrimary());
            } else if (c instanceof Container child) {
                applyLabelColors(child);
            }
        }
    }

    public static void styleTable(JTable table) {
        table.setFont(BODY_FONT);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(borderColor());
        table.setBackground(surface());
        table.setForeground(textPrimary());
        table.setSelectionBackground(darkMode ? PRIMARY_DARK_SEL : PRIMARY_LIGHT);
        table.setSelectionForeground(textPrimary());
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setBackground(tableHeaderBg());
        header.setForeground(tableHeaderFg());
        header.setPreferredSize(new Dimension(0, 36));
        header.setReorderingAllowed(false);

        // Custom header renderer so Windows L&F cannot override background to white
        DefaultTableCellRenderer headerRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
                lbl.setBackground(tableHeaderBg());
                lbl.setForeground(tableHeaderFg());
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 1, 0, borderColor()),
                        BorderFactory.createEmptyBorder(0, 10, 0, 10)
                ));
                return lbl;
            }
        };
        header.setDefaultRenderer(headerRenderer);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(t, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? surface() : tableAlt());
                    c.setForeground(textPrimary());
                } else {
                    c.setBackground(darkMode ? PRIMARY_DARK_SEL : PRIMARY_LIGHT);
                    c.setForeground(textPrimary());
                }
                setBorder(BorderFactory.createEmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        table.setDefaultRenderer(Object.class, cellRenderer);
        table.setDefaultRenderer(Integer.class, cellRenderer);
    }

    public static JScrollPane wrapTable(JTable table) {
        styleTable(table);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(borderColor(), 1, true));
        scroll.getViewport().setBackground(surface());
        scroll.setBackground(surface());
        return scroll;
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, I18n.t("msg.error"), JOptionPane.ERROR_MESSAGE);
    }

    public static void showError(Component parent, Exception ex) {
        String msg = ex.getMessage() != null ? ex.getMessage() : ex.getClass().getSimpleName();
        JOptionPane.showMessageDialog(parent, msg, I18n.t("msg.error"), JOptionPane.ERROR_MESSAGE);
    }

    public static void showInfo(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, I18n.t("msg.success"), JOptionPane.INFORMATION_MESSAGE);
    }

    private static class ThemedComboBoxUI extends BasicComboBoxUI {
        @Override
        protected JButton createArrowButton() {
            BasicArrowButton btn = new BasicArrowButton(
                    BasicArrowButton.SOUTH,
                    inputBg(),
                    inputBg(),
                    textMuted(),
                    inputBg()
            );
            btn.setBorder(BorderFactory.createEmptyBorder());
            return btn;
        }

        @Override
        protected ComboPopup createPopup() {
            BasicComboPopup popup = new BasicComboPopup(comboBox);
            popup.setBorder(BorderFactory.createLineBorder(inputBorder(), 1));
            popup.getList().setBackground(inputBg());
            popup.getList().setForeground(textPrimary());
            return popup;
        }

        @Override
        public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
            g.setColor(inputBg());
            g.fillRect(bounds.x, bounds.y, bounds.width, bounds.height);
        }
    }

    public static class ModernButton extends JButton {
        private final Color baseColor;
        private final Color hoverColor;
        private final Color pressedColor;
        private boolean hovered = false;
        private boolean pressed = false;

        public ModernButton(String text, Color baseColor) {
            super(text);
            this.baseColor = baseColor;
            this.hoverColor = adjust(baseColor, -14);
            this.pressedColor = adjust(baseColor, -28);

            setContentAreaFilled(false);
            setFocusPainted(false);
            setBorderPainted(false);
            setOpaque(false);
            setForeground(Color.WHITE);
            setFont(new Font("Segoe UI", Font.BOLD, 12));
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(8, 16, 8, 16));

            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) { hovered = true; repaint(); }
                @Override
                public void mouseExited(MouseEvent e) { hovered = false; pressed = false; repaint(); }
                @Override
                public void mousePressed(MouseEvent e) { pressed = true; repaint(); }
                @Override
                public void mouseReleased(MouseEvent e) { pressed = false; repaint(); }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            Color fill = pressed ? pressedColor : (hovered ? hoverColor : baseColor);
            g2.setColor(fill);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 8, 8);
            g2.dispose();
            super.paintComponent(g);
        }

        private static Color adjust(Color c, int delta) {
            int r = Math.max(0, Math.min(255, c.getRed() + delta));
            int g = Math.max(0, Math.min(255, c.getGreen() + delta));
            int b = Math.max(0, Math.min(255, c.getBlue() + delta));
            return new Color(r, g, b);
        }
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private final Color bgColor;
        private final Color borderColor;

        public RoundedPanel(int radius, Color bgColor, Color borderColor) {
            this.radius = radius;
            this.bgColor = bgColor;
            this.borderColor = borderColor;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(bgColor);
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, radius, radius);
            }
            g2.dispose();
            super.paintComponent(g);
        }
    }
}
