-- Clinic Management System (MySQL) SQL Backup
-- Generated at: 2026-12-11T20:09:20.225121400
-- Database: clinic_db

-- Table: patients

-- Table: doctors
INSERT INTO doctors (doctor_id, doctor_name, phone, email, specialization) VALUES (1, 'Ahmed Hassan', '+201001234567', 'dr.ahmed@clinic.local', 'General Medicine');

-- Table: appointments

-- Table: medical_records

-- Table: bills

-- Table: users
INSERT INTO users (user_id, username, password_hash, full_name, role, doctor_id, is_active) VALUES (1, 'admin', '2Ajq6Wgu/Qej3mdMh8Qfxg==:VNQn2LWQG30ZqsqRpTQAv2SrA5Ae39O2X26j/eifhwk=', 'System Administrator', 'ADMIN', NULL, true);
INSERT INTO users (user_id, username, password_hash, full_name, role, doctor_id, is_active) VALUES (2, 'reception', 'Vexk0xE89y8QpughXif0jQ==:EzDLc/ky2xzfoT+FMXu6/ADHqjDeKGXPt6fpfYMSwQQ=', 'Front Desk Receptionist', 'RECEPTIONIST', NULL, true);
INSERT INTO users (user_id, username, password_hash, full_name, role, doctor_id, is_active) VALUES (3, 'doctor', 'j9e8BuHE0hGJ62Z3dPql8A==:wrD8hZydJ+/syHqVKExLm0yEf9aoxRhj1tl5hXeeyjg=', 'Dr. Ahmed Hassan', 'DOCTOR', 1, true);

