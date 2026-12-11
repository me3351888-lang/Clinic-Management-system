package com.clinic.service;

import com.clinic.db.DatabaseManager;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;

import java.io.BufferedWriter;
import java.io.File;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.ResultSetMetaData;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class BackupService {
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final List<String> TABLES = List.of(
            "patients", "doctors", "appointments", "medical_records", "bills", "users"
    );
    private static final List<String> ORDER_COLS = List.of(
            "patient_id", "doctor_id", "appointment_id", "record_id", "bill_id", "user_id"
    );

    private static ScheduledExecutorService scheduler;

    public File performBackup() throws IOException, SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        return performBackupInternal("clinic_backup_");
    }

    public static synchronized void startScheduledBackups() {
        stopScheduledBackups();
        int intervalMinutes = DatabaseManager.getBackupIntervalMinutes();
        BackupService service = new BackupService();
        scheduler = Executors.newSingleThreadScheduledExecutor(r -> {
            Thread t = new Thread(r, "clinic-auto-backup");
            t.setDaemon(true);
            return t;
        });
        scheduler.scheduleAtFixedRate(() -> {
            try {
                service.performBackupInternal("clinic_auto_backup_");
            } catch (Exception ignored) {
                // Background backup failure shouldn't crash UI
            }
        }, intervalMinutes, intervalMinutes, TimeUnit.MINUTES);
    }

    public static synchronized void stopScheduledBackups() {
        if (scheduler != null) {
            scheduler.shutdownNow();
            scheduler = null;
        }
    }

    private File performBackupInternal(String prefix) throws IOException, SQLException {
        File backupDir = new File(DatabaseManager.getBackupDir());
        if (!backupDir.exists() && !backupDir.mkdirs()) {
            throw new IOException("Could not create backup directory: " + backupDir.getAbsolutePath());
        }

        String timestamp = LocalDateTime.now().format(TS_FORMAT);
        File outFile = new File(backupDir, prefix + timestamp + ".sql");
        exportViaJdbc(outFile);
        return outFile;
    }

    private void exportViaJdbc(File outFile) throws IOException, SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             BufferedWriter writer = new BufferedWriter(new FileWriter(outFile, StandardCharsets.UTF_8))) {
            writer.write("-- Clinic Management System (MySQL) SQL Backup\n");
            writer.write("-- Generated at: " + LocalDateTime.now() + "\n");
            writer.write("-- Database: " + DatabaseManager.getDbName() + "\n\n");

            for (int t = 0; t < TABLES.size(); t++) {
                String table = TABLES.get(t);
                String orderCol = ORDER_COLS.get(t);
                writer.write("-- Table: " + table + "\n");
                try (Statement st = conn.createStatement();
                     ResultSet rs = st.executeQuery("SELECT * FROM " + table + " ORDER BY " + orderCol)) {
                    ResultSetMetaData meta = rs.getMetaData();
                    int colCount = meta.getColumnCount();
                    while (rs.next()) {
                        StringBuilder cols = new StringBuilder();
                        StringBuilder vals = new StringBuilder();
                        for (int i = 1; i <= colCount; i++) {
                            if (i > 1) {
                                cols.append(", ");
                                vals.append(", ");
                            }
                            cols.append(meta.getColumnName(i));
                            Object val = rs.getObject(i);
                            if (val == null) {
                                vals.append("NULL");
                            } else if (val instanceof Number || val instanceof Boolean) {
                                vals.append(val.toString());
                            } else {
                                String escaped = val.toString().replace("'", "''");
                                vals.append("'").append(escaped).append("'");
                            }
                        }
                        writer.write("INSERT INTO " + table + " (" + cols + ") VALUES (" + vals + ");\n");
                    }
                }
                writer.write("\n");
            }
        }
    }
}
