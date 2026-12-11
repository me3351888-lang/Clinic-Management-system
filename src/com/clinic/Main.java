package com.clinic;

import com.clinic.db.DatabaseManager;
import com.clinic.ui.LoginFrame;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {
        }

        try {
            DatabaseManager.initializeDatabase();
        } catch (Exception ex) {
            SwingUtilities.invokeLater(() -> JOptionPane.showMessageDialog(
                    null,
                    "Failed to connect or initialize the database:\n" + ex.getMessage() +
                    "\n\nPlease check config/db.properties and ensure your database server (" +
                    DatabaseManager.getDbType() + ") is running and database '" +
                    DatabaseManager.getDbName() + "' exists.",
                    "Database Connection Error",
                    JOptionPane.ERROR_MESSAGE
            ));
            return;
        }

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
