package com.clinic.ui;

import javax.swing.AbstractCellEditor;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.border.Border;
import javax.swing.border.TitledBorder;
import javax.swing.plaf.basic.BasicArrowButton;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableCellEditor;
import javax.swing.table.TableCellRenderer;
import javax.swing.table.TableColumn;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Container;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.Window;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.List;
import java.util.function.IntConsumer;

public final class UiTheme {
    private static boolean darkMode = false;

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

    public static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font SECTION_FONT = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font BODY_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font SMALL_FONT = new Font("Segoe UI", Font.PLAIN, 11);

    private UiTheme() {}

    public static boolean isDark() { return darkMode; }
    public static void setDark(boolean dark) { darkMode = dark; }
    public static void toggleDark() { darkMode = !darkMode; }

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

    public static JButton createSmallButton(String text, Color bg) {
        ModernButton btn = new ModernButton(text, bg);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 11));
        btn.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        return btn;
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
            Border pad = BorderFactory.createEmptyBorder(6, 10, 6, 10);
            comp.setBorder(BorderFactory.createCompoundBorder(line, pad));
        } else if (comp instanceof JComboBox<?> combo) {
            combo.setBackground(inputBg());
            combo.setForeground(textPrimary());
            combo.setOpaque(true);
            combo.setBorder(BorderFactory.createLineBorder(inputBorder(), 1, true));
            combo.setPreferredSize(new Dimension(Math.max(combo.getPreferredSize().width, 160), 34));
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
        table.setRowHeight(38);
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
        header.setPreferredSize(new Dimension(0, 38));
        header.setReorderingAllowed(false);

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

    public static void setupActionColumn(JTable table, int colIndex, int minWidth, List<ActionSpec> actions) {
        TableColumn col = table.getColumnModel().getColumn(colIndex);
        col.setMinWidth(minWidth);
        col.setPreferredWidth(minWidth);
        col.setCellRenderer(new ActionCellRenderer(actions));
        col.setCellEditor(new ActionCellEditor(table, actions));
    }

    public static void applyStatusColumn(JTable table, int colIndex) {
        TableColumn col = table.getColumnModel().getColumn(colIndex);
        col.setMinWidth(115);
        col.setCellRenderer(new StatusBadgeRenderer());
    }

    public static void styleStatusCombo(JComboBox<String> combo) {
        styleInput(combo);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                lbl.setFont(BODY_FONT);
                lbl.setBorder(BorderFactory.createEmptyBorder(5, 8, 5, 8));
                lbl.setText(value != null ? I18n.tStatus(value.toString()) : "");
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
    }

    public static boolean showConfirmDialog(Component parent, String title, String message, Color confirmColor, String confirmText) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 16));
        root.setBackground(surface());
        root.setBorder(BorderFactory.createEmptyBorder(20, 24, 18, 24));

        JLabel msgLbl = new JLabel("<html><div style='width:320px'>" + message + "</div></html>");
        msgLbl.setFont(BODY_FONT);
        msgLbl.setForeground(textPrimary());
        root.add(msgLbl, BorderLayout.CENTER);

        final boolean[] confirmed = {false};
        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        btnRow.setOpaque(false);
        JButton cancelBtn = createButton(I18n.t("btn.cancel_dlg"), NEUTRAL);
        JButton okBtn = createButton(confirmText, confirmColor);
        btnRow.add(cancelBtn);
        btnRow.add(okBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        cancelBtn.addActionListener(e -> dlg.dispose());
        okBtn.addActionListener(e -> {
            confirmed[0] = true;
            dlg.dispose();
        });

        dlg.setContentPane(root);
        I18n.applyOrientation(dlg);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
        return confirmed[0];
    }

    public static void showFormDialog(Component parent, String title, JPanel formPanel, Runnable onSave) {
        Window owner = SwingUtilities.getWindowAncestor(parent);
        JDialog dlg = new JDialog(owner, title, JDialog.ModalityType.APPLICATION_MODAL);
        dlg.setResizable(false);

        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(surface());
        root.setBorder(BorderFactory.createEmptyBorder(18, 22, 16, 22));

        JLabel header = new JLabel(title);
        header.setFont(new Font("Segoe UI", Font.BOLD, 16));
        header.setForeground(darkMode ? ACCENT : PRIMARY);
        root.add(header, BorderLayout.NORTH);

        formPanel.setOpaque(false);
        applyLabelColors(formPanel);
        root.add(formPanel, BorderLayout.CENTER);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.TRAILING, 8, 0));
        btnRow.setOpaque(false);
        JButton cancelBtn = createButton(I18n.t("btn.cancel_dlg"), NEUTRAL);
        JButton saveBtn = createButton(I18n.t("btn.save"), SUCCESS);
        btnRow.add(cancelBtn);
        btnRow.add(saveBtn);
        root.add(btnRow, BorderLayout.SOUTH);

        cancelBtn.addActionListener(e -> dlg.dispose());
        saveBtn.addActionListener(e -> {
            try {
                onSave.run();
                dlg.dispose();
            } catch (Exception ex) {
                showError(dlg, ex);
            }
        });

        dlg.setContentPane(root);
        dlg.getRootPane().setDefaultButton(saveBtn);
        I18n.applyOrientation(dlg);
        dlg.pack();
        dlg.setLocationRelativeTo(owner);
        dlg.setVisible(true);
    }

    public static GridBagConstraints formGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.LINE_START;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        return gbc;
    }

    public static void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.0;
        JLabel lbl = new JLabel(label);
        lbl.setFont(SECTION_FONT);
        lbl.setForeground(textPrimary());
        panel.add(lbl, gbc);

        gbc.gridx = 1;
        gbc.weightx = 1.0;
        styleInput(field);
        if (field instanceof JTextField || field instanceof JPasswordField) {
            field.setPreferredSize(new Dimension(260, 34));
        }
        panel.add(field, gbc);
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

    public record ActionSpec(String label, Color color, IntConsumer handler) {}

    private static class StatusBadgeRenderer extends JPanel implements TableCellRenderer {
        private final JLabel badge = new JLabel();

        StatusBadgeRenderer() {
            setLayout(new FlowLayout(FlowLayout.CENTER, 0, 6));
            badge.setFont(new Font("Segoe UI", Font.BOLD, 11));
            badge.setOpaque(true);
            badge.setBorder(BorderFactory.createEmptyBorder(3, 10, 3, 10));
            add(badge);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            setBackground(isSelected ? (darkMode ? PRIMARY_DARK_SEL : PRIMARY_LIGHT)
                    : (row % 2 == 0 ? surface() : tableAlt()));
            String raw = value == null ? "" : value.toString().trim().toUpperCase();
            badge.setText(I18n.tStatus(raw));

            switch (raw) {
                case "COMPLETED", "PAID", "TRUE" -> {
                    badge.setBackground(darkMode ? new Color(20, 83, 45) : new Color(220, 252, 231));
                    badge.setForeground(darkMode ? new Color(134, 239, 172) : new Color(21, 128, 61));
                }
                case "SCHEDULED" -> {
                    badge.setBackground(darkMode ? new Color(12, 74, 110) : new Color(224, 242, 254));
                    badge.setForeground(darkMode ? new Color(125, 211, 252) : new Color(3, 105, 161));
                }
                case "PENDING" -> {
                    badge.setBackground(darkMode ? new Color(120, 53, 15) : new Color(254, 243, 199));
                    badge.setForeground(darkMode ? new Color(252, 211, 77) : new Color(180, 83, 9));
                }
                case "CANCELLED", "FALSE" -> {
                    badge.setBackground(darkMode ? new Color(127, 29, 29) : new Color(254, 226, 226));
                    badge.setForeground(darkMode ? new Color(252, 165, 165) : new Color(185, 28, 28));
                }
                default -> {
                    badge.setBackground(borderColor());
                    badge.setForeground(textPrimary());
                }
            }
            return this;
        }
    }

    private static class ActionCellRenderer implements TableCellRenderer {
        private final List<ActionSpec> actions;

        ActionCellRenderer(List<ActionSpec> actions) {
            this.actions = actions;
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected,
                                                       boolean hasFocus, int row, int column) {
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
            p.setBackground(isSelected ? (darkMode ? PRIMARY_DARK_SEL : PRIMARY_LIGHT)
                    : (row % 2 == 0 ? surface() : tableAlt()));
            for (ActionSpec a : actions) {
                p.add(createSmallButton(a.label(), a.color()));
            }
            I18n.applyOrientation(p);
            return p;
        }
    }

    private static class ActionCellEditor extends AbstractCellEditor implements TableCellEditor {
        private final JTable table;
        private final List<ActionSpec> actions;
        private int currentRow = -1;

        ActionCellEditor(JTable table, List<ActionSpec> actions) {
            this.table = table;
            this.actions = actions;
        }

        @Override
        public Component getTableCellEditorComponent(JTable t, Object value, boolean isSelected, int row, int column) {
            this.currentRow = row;
            JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 6, 4));
            p.setBackground(darkMode ? PRIMARY_DARK_SEL : PRIMARY_LIGHT);
            for (ActionSpec a : actions) {
                JButton btn = createSmallButton(a.label(), a.color());
                btn.addActionListener(e -> {
                    int r = currentRow;
                    fireEditingStopped();
                    if (r >= 0 && r < table.getRowCount()) {
                        a.handler().accept(r);
                    }
                });
                p.add(btn);
            }
            I18n.applyOrientation(p);
            return p;
        }

        @Override
        public Object getCellEditorValue() {
            return "";
        }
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
