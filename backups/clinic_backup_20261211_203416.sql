-- Clinic Management System (MySQL) SQL Backup
-- Generated at: 2026-12-11T20:34:16.406520300
-- Database: clinic_db

-- Table: patients
INSERT INTO patients (patient_id, patient_name, date_of_birth, gender, phone, address, email) VALUES (1, 'بسطويسي', '1995-01-01', 'Male', '01228317491', 'اي حاجة', 'test@test.com');

-- Table: doctors
INSERT INTO doctors (doctor_id, doctor_name, phone, email, specialization) VALUES (1, 'Ahmed Hassan', '+201001234567', 'dr.ahmed@clinic.local', 'General Medicine');
INSERT INTO doctors (doctor_id, doctor_name, phone, email, specialization) VALUES (2, 'سسسس', '0374746464', 'test@test.com', 'سسس');

-- Table: appointments
INSERT INTO appointments (appointment_id, patient_id, doctor_id, appointment_date, appointment_time, status) VALUES (1, 1, 1, '2026-12-11', '10:00:00', 'COMPLETED');

-- Table: medical_records
INSERT INTO medical_records (record_id, patient_id, appointment_id, diagnosis, treatment, record_date, notes) VALUES (1, 1, 1, 'sddddddddddddd', 'ddddddddddddddddddddddddddd', '2026-12-11', 'ddddddddddddddddddd');

-- Table: bills
INSERT INTO bills (bill_id, patient_id, appointment_id, amount, bill_date, payment_status) VALUES (1, 1, 1, 5000.00, '2026-12-11', 'PENDING');

-- Table: users
INSERT INTO users (user_id, username, password_hash, full_name, role, doctor_id, is_active) VALUES (1, 'admin', '2Ajq6Wgu/Qej3mdMh8Qfxg==:VNQn2LWQG30ZqsqRpTQAv2SrA5Ae39O2X26j/eifhwk=', 'System Administrator', 'ADMIN', NULL, true);
INSERT INTO users (user_id, username, password_hash, full_name, role, doctor_id, is_active) VALUES (2, 'reception', 'Vexk0xE89y8QpughXif0jQ==:EzDLc/ky2xzfoT+FMXu6/ADHqjDeKGXPt6fpfYMSwQQ=', 'Front Desk Receptionist', 'RECEPTIONIST', NULL, true);
INSERT INTO users (user_id, username, password_hash, full_name, role, doctor_id, is_active) VALUES (3, 'doctor', 'j9e8BuHE0hGJ62Z3dPql8A==:wrD8hZydJ+/syHqVKExLm0yEf9aoxRhj1tl5hXeeyjg=', 'Dr. Ahmed Hassan', 'DOCTOR', 1, true);
INSERT INTO users (user_id, username, password_hash, full_name, role, doctor_id, is_active) VALUES (4, 'mans', '00X6k6tKoqTjSVURJHptug==:ciS/aqfEYrkcSCiCvATkuBKVk3wipNJliGQr6hfYvKQ=', 'mohamed elsayed', 'RECEPTIONIST', NULL, true);
INSERT INTO users (user_id, username, password_hash, full_name, role, doctor_id, is_active) VALUES (5, 'ssssssss', 'dUXig0BBCwhtZ4jmDK6REQ==:IZV5sI1Sfb8cPfJNd2qFnUgT8sMnu87xP4v/C0vlwKw=', 'dddddd', 'ADMIN', NULL, false);

