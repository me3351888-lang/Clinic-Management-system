package com.clinic.db;

import com.clinic.security.PasswordUtil;

import java.io.FileInputStream;
import java.io.IOException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public final class DatabaseManager {
    private static final String CONFIG_PATH = "config/db.properties";
    private static final Properties PROPS = new Properties();

    static {
        loadConfig();
    }

    private DatabaseManager() {}

    public static void loadConfig() {
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH)) {
            PROPS.load(fis);
        } catch (IOException e) {
            // Fallback defaults if config file is missing
            PROPS.setProperty("db.type", "postgres");
            PROPS.setProperty("db.host", "localhost");
            PROPS.setProperty("db.port", "5432");
            PROPS.setProperty("db.name", "clinic_db");
            PROPS.setProperty("db.user", "postgres");
            PROPS.setProperty("db.password", "postgres");
            PROPS.setProperty("backup.dir", "backups");
        }
    }

    public static String getDbType() {
        return PROPS.getProperty("db.type", "postgres").trim().toLowerCase();
    }

    public static String getHost() {
        return PROPS.getProperty("db.host", "localhost").trim();
    }

    public static String getPort() {
        return PROPS.getProperty("db.port", "5432").trim();
    }

    public static String getDbName() {
        return PROPS.getProperty("db.name", "clinic_db").trim();
    }

    public static String getUser() {
        return PROPS.getProperty("db.user", "postgres").trim();
    }

    public static String getPassword() {
        return PROPS.getProperty("db.password", "");
    }

    public static String getBackupDir() {
        return PROPS.getProperty("backup.dir", "backups").trim();
    }

    public static String getJdbcUrl() {
        String type = getDbType();
        if ("mysql".equals(type)) {
            return String.format(
                    "jdbc:mysql://%s:%s/%s?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    getHost(), getPort(), getDbName()
            );
        }
        return String.format("jdbc:postgresql://%s:%s/%s", getHost(), getPort(), getDbName());
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(getJdbcUrl(), getUser(), getPassword());
    }

    public static void initializeDatabase() throws SQLException {
        String type = getDbType();
        if ("mysql".equals(type)) {
            String baseUrl = String.format(
                    "jdbc:mysql://%s:%s/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC",
                    getHost(), getPort()
            );
            try (Connection rootConn = DriverManager.getConnection(baseUrl, getUser(), getPassword());
                 Statement st = rootConn.createStatement()) {
                st.executeUpdate("CREATE DATABASE IF NOT EXISTS `" + getDbName() + "` CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci");
            }
        }
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            if ("mysql".equals(type)) {
                initMySqlSchema(st);
            } else {
                initPostgresSchema(st);
            }
            seedDefaultData(conn);
        }
    }

    private static void initPostgresSchema(Statement st) throws SQLException {
        st.execute("""
            CREATE TABLE IF NOT EXISTS patients (
                id SERIAL PRIMARY KEY,
                full_name VARCHAR(120) NOT NULL,
                age INT NOT NULL CHECK (age >= 0 AND age <= 130),
                phone VARCHAR(30) NOT NULL,
                gender VARCHAR(15) DEFAULT 'Unspecified',
                address VARCHAR(255) DEFAULT '',
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS doctors (
                id SERIAL PRIMARY KEY,
                full_name VARCHAR(120) NOT NULL,
                specialization VARCHAR(100) NOT NULL,
                phone VARCHAR(30) NOT NULL,
                email VARCHAR(120) DEFAULT '',
                consultation_fee NUMERIC(10, 2) NOT NULL DEFAULT 0.00 CHECK (consultation_fee >= 0),
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS appointments (
                id SERIAL PRIMARY KEY,
                patient_id INT NOT NULL REFERENCES patients(id) ON DELETE CASCADE,
                doctor_id INT NOT NULL REFERENCES doctors(id) ON DELETE RESTRICT,
                appointment_date DATE NOT NULL,
                appointment_time TIME NOT NULL,
                status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED')),
                notes TEXT DEFAULT '',
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
        st.execute("""
            CREATE UNIQUE INDEX IF NOT EXISTS uq_doctor_active_slot
            ON appointments (doctor_id, appointment_date, appointment_time)
            WHERE status = 'SCHEDULED'
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS medical_records (
                id SERIAL PRIMARY KEY,
                appointment_id INT NOT NULL UNIQUE REFERENCES appointments(id) ON DELETE CASCADE,
                diagnosis TEXT NOT NULL,
                treatment TEXT NOT NULL,
                notes TEXT DEFAULT '',
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS payments (
                id SERIAL PRIMARY KEY,
                appointment_id INT NOT NULL REFERENCES appointments(id) ON DELETE CASCADE,
                amount NUMERIC(10, 2) NOT NULL CHECK (amount > 0),
                payment_method VARCHAR(20) NOT NULL DEFAULT 'CASH' CHECK (payment_method IN ('CASH', 'CARD', 'INSURANCE')),
                payment_status VARCHAR(20) NOT NULL DEFAULT 'PAID' CHECK (payment_status IN ('PAID', 'PENDING', 'REFUNDED')),
                paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                notes VARCHAR(255) DEFAULT ''
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id SERIAL PRIMARY KEY,
                username VARCHAR(60) NOT NULL UNIQUE,
                password_hash VARCHAR(255) NOT NULL,
                full_name VARCHAR(120) NOT NULL,
                role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'RECEPTIONIST', 'DOCTOR')),
                doctor_id INT NULL REFERENCES doctors(id) ON DELETE SET NULL,
                is_active BOOLEAN NOT NULL DEFAULT TRUE,
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
    }

    private static void initMySqlSchema(Statement st) throws SQLException {
        st.execute("""
            CREATE TABLE IF NOT EXISTS patients (
                id INT AUTO_INCREMENT PRIMARY KEY,
                full_name VARCHAR(120) NOT NULL,
                age INT NOT NULL,
                phone VARCHAR(30) NOT NULL,
                gender VARCHAR(15) DEFAULT 'Unspecified',
                address VARCHAR(255) DEFAULT '',
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS doctors (
                id INT AUTO_INCREMENT PRIMARY KEY,
                full_name VARCHAR(120) NOT NULL,
                specialization VARCHAR(100) NOT NULL,
                phone VARCHAR(30) NOT NULL,
                email VARCHAR(120) DEFAULT '',
                consultation_fee DECIMAL(10, 2) NOT NULL DEFAULT 0.00,
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS appointments (
                id INT AUTO_INCREMENT PRIMARY KEY,
                patient_id INT NOT NULL,
                doctor_id INT NOT NULL,
                appointment_date DATE NOT NULL,
                appointment_time TIME NOT NULL,
                status ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
                notes TEXT,
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id) REFERENCES patients(id) ON DELETE CASCADE,
                CONSTRAINT fk_appt_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE RESTRICT
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS medical_records (
                id INT AUTO_INCREMENT PRIMARY KEY,
                appointment_id INT NOT NULL UNIQUE,
                diagnosis TEXT NOT NULL,
                treatment TEXT NOT NULL,
                notes TEXT,
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
                CONSTRAINT fk_medrec_appt FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS payments (
                id INT AUTO_INCREMENT PRIMARY KEY,
                appointment_id INT NOT NULL,
                amount DECIMAL(10, 2) NOT NULL,
                payment_method ENUM('CASH', 'CARD', 'INSURANCE') NOT NULL DEFAULT 'CASH',
                payment_status ENUM('PAID', 'PENDING', 'REFUNDED') NOT NULL DEFAULT 'PAID',
                paid_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                notes VARCHAR(255) DEFAULT '',
                CONSTRAINT fk_payment_appt FOREIGN KEY (appointment_id) REFERENCES appointments(id) ON DELETE CASCADE
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS users (
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(60) NOT NULL UNIQUE,
                password_hash VARCHAR(255) NOT NULL,
                full_name VARCHAR(120) NOT NULL,
                role ENUM('ADMIN', 'RECEPTIONIST', 'DOCTOR') NOT NULL,
                doctor_id INT NULL,
                is_active BOOLEAN NOT NULL DEFAULT TRUE,
                created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
                CONSTRAINT fk_user_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(id) ON DELETE SET NULL
            )
            """);
    }

    private static void seedDefaultData(Connection conn) throws SQLException {
        int userCount = 0;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT COUNT(*) FROM users")) {
            if (rs.next()) {
                userCount = rs.getInt(1);
            }
        }
        if (userCount > 0) {
            return;
        }

        Integer sampleDoctorId = null;
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT id FROM doctors ORDER BY id LIMIT 1")) {
            if (rs.next()) {
                sampleDoctorId = rs.getInt(1);
            }
        }
        if (sampleDoctorId == null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO doctors (full_name, specialization, phone, email, consultation_fee) VALUES (?, ?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "Ahmed Hassan");
                ps.setString(2, "General Medicine");
                ps.setString(3, "+201001234567");
                ps.setString(4, "dr.ahmed@clinic.local");
                ps.setBigDecimal(5, new java.math.BigDecimal("250.00"));
                ps.executeUpdate();
                try (ResultSet keys = ps.getGeneratedKeys()) {
                    if (keys.next()) {
                        sampleDoctorId = keys.getInt(1);
                    }
                }
            }
        }

        String insertUserSql = "INSERT INTO users (username, password_hash, full_name, role, doctor_id, is_active) VALUES (?, ?, ?, ?, ?, TRUE)";
        try (PreparedStatement ps = conn.prepareStatement(insertUserSql)) {
            // Admin
            ps.setString(1, "admin");
            ps.setString(2, PasswordUtil.hashPassword("admin123"));
            ps.setString(3, "System Administrator");
            ps.setString(4, "ADMIN");
            ps.setNull(5, java.sql.Types.INTEGER);
            ps.executeUpdate();

            // Receptionist
            ps.setString(1, "reception");
            ps.setString(2, PasswordUtil.hashPassword("rec123"));
            ps.setString(3, "Front Desk Receptionist");
            ps.setString(4, "RECEPTIONIST");
            ps.setNull(5, java.sql.Types.INTEGER);
            ps.executeUpdate();

            // Doctor
            ps.setString(1, "doctor");
            ps.setString(2, PasswordUtil.hashPassword("doc123"));
            ps.setString(3, "Dr. Ahmed Hassan");
            ps.setString(4, "DOCTOR");
            if (sampleDoctorId != null) {
                ps.setInt(5, sampleDoctorId);
            } else {
                ps.setNull(5, java.sql.Types.INTEGER);
            }
            ps.executeUpdate();
        }
    }
}
