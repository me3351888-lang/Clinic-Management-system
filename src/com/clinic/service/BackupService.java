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

public class BackupService {
    private static final DateTimeFormatter TS_FORMAT = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss");
    private static final List<String> TABLES = List.of(
            "patients", "doctors", "appointments", "medical_records", "bills", "users"
    );
    private static final List<String> ORDER_COLS = List.of(
            "patient_id", "doctor_id", "appointment_id", "record_id", "bill_id", "user_id"
    );

    public File performBackup() throws IOException, SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        File backupDir = new File(DatabaseManager.getBackupDir());
        if (!backupDir.exists() && !backupDir.mkdirs()) {
            throw new IOException("Could not create backup directory: " + backupDir.getAbsolutePath());
        }

        String timestamp = LocalDateTime.now().format(TS_FORMAT);
        File outFile = new File(backupDir, "clinic_backup_" + timestamp + ".sql");

        if ("postgres".equals(DatabaseManager.getDbType()) && tryPgDump(outFile)) {
            return outFile;
        }

        exportViaJdbc(outFile);
        return outFile;
    }

    private boolean tryPgDump(File outFile) {
        String[] candidates = {
                "C:\\Program Files\\PostgreSQL\\18\\bin\\pg_dump.exe",
                "C:\\Program Files\\PostgreSQL\\17\\bin\\pg_dump.exe",
                "C:\\Program Files\\PostgreSQL\\16\\bin\\pg_dump.exe",
                "pg_dump"
        };
        for (String exe : candidates) {
            if (exe.contains("\\") && !new File(exe).exists()) {
                continue;
            }
            try {
                ProcessBuilder pb = new ProcessBuilder(
                        exe,
                        "-h", DatabaseManager.getHost(),
                        "-p", DatabaseManager.getPort(),
                        "-U", DatabaseManager.getUser(),
                        "-d", DatabaseManager.getDbName(),
                        "-f", outFile.getAbsolutePath()
                );
                pb.environment().put("PGPASSWORD", DatabaseManager.getPassword());
                Process p = pb.start();
                int exit = p.waitFor();
                if (exit == 0 && outFile.exists() && outFile.length() > 0) {
                    return true;
                }
            } catch (Exception ignored) {
            }
        }
        return false;
    }

    private void exportViaJdbc(File outFile) throws IOException, SQLException {
        try (Connection conn = DatabaseManager.getConnection();
             BufferedWriter writer = new BufferedWriter(new FileWriter(outFile, StandardCharsets.UTF_8))) {
            writer.write("-- Clinic Management System SQL Backup\n");
            writer.write("-- Generated at: " + LocalDateTime.now() + "\n");
            writer.write("-- Database: " + DatabaseManager.getDbType() + " / " + DatabaseManager.getDbName() + "\n\n");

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
