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
            PROPS.setProperty("db.type", "mysql");
            PROPS.setProperty("db.host", "localhost");
            PROPS.setProperty("db.port", "3306");
            PROPS.setProperty("db.name", "clinic_db");
            PROPS.setProperty("db.user", "root");
            PROPS.setProperty("db.password", "");
            PROPS.setProperty("backup.dir", "backups");
        }
    }

    public static String getDbType() {
        return PROPS.getProperty("db.type", "mysql").trim().toLowerCase();
    }

    public static String getHost() {
        return PROPS.getProperty("db.host", "localhost").trim();
    }

    public static String getPort() {
        return PROPS.getProperty("db.port", "3306").trim();
    }

    public static String getDbName() {
        return PROPS.getProperty("db.name", "clinic_db").trim();
    }

    public static String getUser() {
        return PROPS.getProperty("db.user", "root").trim();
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
                patient_id SERIAL PRIMARY KEY,
                patient_name VARCHAR(120) NOT NULL,
                date_of_birth DATE NOT NULL,
                gender VARCHAR(15) DEFAULT 'Unspecified',
                phone VARCHAR(30) NOT NULL,
                address VARCHAR(255) DEFAULT '',
                email VARCHAR(120) DEFAULT ''
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS doctors (
                doctor_id SERIAL PRIMARY KEY,
                doctor_name VARCHAR(120) NOT NULL,
                phone VARCHAR(30) NOT NULL,
                email VARCHAR(120) DEFAULT '',
                specialization VARCHAR(100) NOT NULL
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS appointments (
                appointment_id SERIAL PRIMARY KEY,
                patient_id INT NOT NULL REFERENCES patients(patient_id) ON DELETE CASCADE,
                doctor_id INT NOT NULL REFERENCES doctors(doctor_id) ON DELETE RESTRICT,
                appointment_date DATE NOT NULL,
                appointment_time TIME NOT NULL,
                status VARCHAR(20) NOT NULL DEFAULT 'SCHEDULED' CHECK (status IN ('SCHEDULED', 'COMPLETED', 'CANCELLED'))
            )
            """);
        st.execute("""
            CREATE UNIQUE INDEX IF NOT EXISTS uq_doctor_active_slot
            ON appointments (doctor_id, appointment_date, appointment_time)
            WHERE status = 'SCHEDULED'
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS medical_records (
                record_id SERIAL PRIMARY KEY,
                patient_id INT NOT NULL REFERENCES patients(patient_id) ON DELETE CASCADE,
                appointment_id INT NOT NULL UNIQUE REFERENCES appointments(appointment_id) ON DELETE CASCADE,
                diagnosis TEXT NOT NULL,
                treatment TEXT NOT NULL,
                record_date DATE NOT NULL,
                notes TEXT DEFAULT ''
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS bills (
                bill_id SERIAL PRIMARY KEY,
                patient_id INT NOT NULL REFERENCES patients(patient_id) ON DELETE CASCADE,
                appointment_id INT NOT NULL REFERENCES appointments(appointment_id) ON DELETE CASCADE,
                amount NUMERIC(10, 2) NOT NULL CHECK (amount > 0),
                bill_date DATE NOT NULL,
                payment_status VARCHAR(20) NOT NULL DEFAULT 'PAID' CHECK (payment_status IN ('PAID', 'PENDING', 'CANCELLED'))
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS users (
                user_id SERIAL PRIMARY KEY,
                username VARCHAR(60) NOT NULL UNIQUE,
                password_hash VARCHAR(255) NOT NULL,
                full_name VARCHAR(120) NOT NULL,
                role VARCHAR(20) NOT NULL CHECK (role IN ('ADMIN', 'RECEPTIONIST', 'DOCTOR')),
                doctor_id INT NULL REFERENCES doctors(doctor_id) ON DELETE SET NULL,
                is_active BOOLEAN NOT NULL DEFAULT TRUE
            )
            """);
    }

    private static void initMySqlSchema(Statement st) throws SQLException {
        st.execute("""
            CREATE TABLE IF NOT EXISTS patients (
                patient_id INT AUTO_INCREMENT PRIMARY KEY,
                patient_name VARCHAR(120) NOT NULL,
                date_of_birth DATE NOT NULL,
                gender VARCHAR(15) DEFAULT 'Unspecified',
                phone VARCHAR(30) NOT NULL,
                address VARCHAR(255) DEFAULT '',
                email VARCHAR(120) DEFAULT ''
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS doctors (
                doctor_id INT AUTO_INCREMENT PRIMARY KEY,
                doctor_name VARCHAR(120) NOT NULL,
                phone VARCHAR(30) NOT NULL,
                email VARCHAR(120) DEFAULT '',
                specialization VARCHAR(100) NOT NULL
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS appointments (
                appointment_id INT AUTO_INCREMENT PRIMARY KEY,
                patient_id INT NOT NULL,
                doctor_id INT NOT NULL,
                appointment_date DATE NOT NULL,
                appointment_time TIME NOT NULL,
                status ENUM('SCHEDULED', 'COMPLETED', 'CANCELLED') NOT NULL DEFAULT 'SCHEDULED',
                CONSTRAINT fk_appt_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,
                CONSTRAINT fk_appt_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) ON DELETE RESTRICT
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS medical_records (
                record_id INT AUTO_INCREMENT PRIMARY KEY,
                patient_id INT NOT NULL,
                appointment_id INT NOT NULL UNIQUE,
                diagnosis TEXT NOT NULL,
                treatment TEXT NOT NULL,
                record_date DATE NOT NULL,
                notes TEXT,
                CONSTRAINT fk_medrec_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,
                CONSTRAINT fk_medrec_appt FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id) ON DELETE CASCADE
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS bills (
                bill_id INT AUTO_INCREMENT PRIMARY KEY,
                patient_id INT NOT NULL,
                appointment_id INT NOT NULL,
                amount DECIMAL(10, 2) NOT NULL,
                bill_date DATE NOT NULL,
                payment_status ENUM('PAID', 'PENDING', 'CANCELLED') NOT NULL DEFAULT 'PAID',
                CONSTRAINT fk_bill_patient FOREIGN KEY (patient_id) REFERENCES patients(patient_id) ON DELETE CASCADE,
                CONSTRAINT fk_bill_appt FOREIGN KEY (appointment_id) REFERENCES appointments(appointment_id) ON DELETE CASCADE
            )
            """);
        st.execute("""
            CREATE TABLE IF NOT EXISTS users (
                user_id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(60) NOT NULL UNIQUE,
                password_hash VARCHAR(255) NOT NULL,
                full_name VARCHAR(120) NOT NULL,
                role ENUM('ADMIN', 'RECEPTIONIST', 'DOCTOR') NOT NULL,
                doctor_id INT NULL,
                is_active BOOLEAN NOT NULL DEFAULT TRUE,
                CONSTRAINT fk_user_doctor FOREIGN KEY (doctor_id) REFERENCES doctors(doctor_id) ON DELETE SET NULL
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
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery("SELECT doctor_id FROM doctors ORDER BY doctor_id LIMIT 1")) {
            if (rs.next()) {
                sampleDoctorId = rs.getInt(1);
            }
        }
        if (sampleDoctorId == null) {
            try (PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO doctors (doctor_name, phone, email, specialization) VALUES (?, ?, ?, ?)",
                    Statement.RETURN_GENERATED_KEYS)) {
                ps.setString(1, "Ahmed Hassan");
                ps.setString(2, "+201001234567");
                ps.setString(3, "dr.ahmed@clinic.local");
                ps.setString(4, "General Medicine");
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
            ps.setString(1, "admin");
            ps.setString(2, PasswordUtil.hashPassword("admin123"));
            ps.setString(3, "System Administrator");
            ps.setString(4, "ADMIN");
            ps.setNull(5, java.sql.Types.INTEGER);
            ps.executeUpdate();

            ps.setString(1, "reception");
            ps.setString(2, PasswordUtil.hashPassword("rec123"));
            ps.setString(3, "Front Desk Receptionist");
            ps.setString(4, "RECEPTIONIST");
            ps.setNull(5, java.sql.Types.INTEGER);
            ps.executeUpdate();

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
