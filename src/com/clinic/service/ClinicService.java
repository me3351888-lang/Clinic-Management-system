package com.clinic.service;

import com.clinic.dao.AppointmentDao;
import com.clinic.dao.DoctorDao;
import com.clinic.dao.MedicalRecordDao;
import com.clinic.dao.PatientDao;
import com.clinic.dao.PaymentDao;
import com.clinic.dao.UserDao;
import com.clinic.model.Appointment;
import com.clinic.model.Doctor;
import com.clinic.model.MedicalRecord;
import com.clinic.model.Patient;
import com.clinic.model.Payment;
import com.clinic.model.User;
import com.clinic.model.UserRole;
import com.clinic.security.AccessControl;
import com.clinic.security.InputValidator;
import com.clinic.security.PasswordUtil;
import com.clinic.security.SessionContext;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

public class ClinicService {
    private final UserDao userDao = new UserDao();
    private final PatientDao patientDao = new PatientDao();
    private final DoctorDao doctorDao = new DoctorDao();
    private final AppointmentDao appointmentDao = new AppointmentDao();
    private final MedicalRecordDao medicalRecordDao = new MedicalRecordDao();
    private final PaymentDao paymentDao = new PaymentDao();

    // --- Authentication ---
    public User login(String username, String password) throws SQLException {
        String cleanUser = InputValidator.requireNonBlank(username, "Username");
        String cleanPass = InputValidator.requireNonBlank(password, "Password");
        User user = userDao.findByUsername(cleanUser);
        if (user == null || !user.isActive() || !PasswordUtil.verifyPassword(cleanPass, user.getPasswordHash())) {
            throw new SecurityException("Invalid username or password, or account is disabled.");
        }
        SessionContext.login(user);
        return user;
    }

    public void logout() {
        SessionContext.logout();
    }

    // --- Patients ---
    public List<Patient> getPatients(String keyword) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST, UserRole.DOCTOR);
        if (keyword == null || keyword.trim().isEmpty()) {
            return patientDao.findAll();
        }
        return patientDao.search(keyword);
    }

    public int addPatient(String name, String ageText, String phone, String gender, String address) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        Patient p = new Patient();
        p.setFullName(InputValidator.requireNonBlank(name, "Patient Name"));
        p.setAge(InputValidator.parseAge(ageText));
        p.setPhone(InputValidator.validatePhone(phone, "Phone Number"));
        p.setGender(gender == null || gender.isBlank() ? "Unspecified" : gender.trim());
        p.setAddress(address == null ? "" : address.trim());
        return patientDao.insert(p);
    }

    public void updatePatient(int id, String name, String ageText, String phone, String gender, String address) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        Patient p = new Patient();
        p.setId(id);
        p.setFullName(InputValidator.requireNonBlank(name, "Patient Name"));
        p.setAge(InputValidator.parseAge(ageText));
        p.setPhone(InputValidator.validatePhone(phone, "Phone Number"));
        p.setGender(gender == null || gender.isBlank() ? "Unspecified" : gender.trim());
        p.setAddress(address == null ? "" : address.trim());
        patientDao.update(p);
    }

    public void deletePatient(int id) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        patientDao.delete(id);
    }

    // --- Doctors ---
    public List<Doctor> getDoctors(String keyword) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST, UserRole.DOCTOR);
        if (keyword == null || keyword.trim().isEmpty()) {
            return doctorDao.findAll();
        }
        return doctorDao.search(keyword);
    }

    public int addDoctor(String name, String specialization, String phone, String email, String feeText) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        Doctor d = new Doctor();
        d.setFullName(InputValidator.requireNonBlank(name, "Doctor Name"));
        d.setSpecialization(InputValidator.requireNonBlank(specialization, "Specialization"));
        d.setPhone(InputValidator.validatePhone(phone, "Phone Number"));
        d.setEmail(InputValidator.validateOptionalEmail(email));
        d.setConsultationFee(InputValidator.parseNonNegativeAmount(feeText, "Consultation Fee"));
        return doctorDao.insert(d);
    }

    public void updateDoctor(int id, String name, String specialization, String phone, String email, String feeText) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        Doctor d = new Doctor();
        d.setId(id);
        d.setFullName(InputValidator.requireNonBlank(name, "Doctor Name"));
        d.setSpecialization(InputValidator.requireNonBlank(specialization, "Specialization"));
        d.setPhone(InputValidator.validatePhone(phone, "Phone Number"));
        d.setEmail(InputValidator.validateOptionalEmail(email));
        d.setConsultationFee(InputValidator.parseNonNegativeAmount(feeText, "Consultation Fee"));
        doctorDao.update(d);
    }

    public void deleteDoctor(int id) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        doctorDao.delete(id);
    }

    // --- Appointments ---
    public List<Appointment> getAppointments(String keyword, String statusFilter) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST, UserRole.DOCTOR);
        User current = SessionContext.getCurrentUser();
        if (current.getRole() == UserRole.DOCTOR && current.getDoctorId() != null) {
            return appointmentDao.findByDoctorId(current.getDoctorId());
        }
        if ((keyword == null || keyword.trim().isEmpty()) && (statusFilter == null || "ALL".equals(statusFilter))) {
            return appointmentDao.findAll();
        }
        return appointmentDao.search(keyword, statusFilter);
    }

    public int scheduleAppointment(int patientId, int doctorId, String dateText, String timeText, String notes) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        LocalDate date = InputValidator.parseDate(dateText, "Appointment Date");
        LocalTime time = InputValidator.parseTime(timeText, "Appointment Time");
        if (appointmentDao.hasDoctorConflict(doctorId, date, time, null)) {
            throw new IllegalStateException(
                    "Appointment conflict: The selected doctor already has a scheduled appointment on " + date + " at " + time + "."
            );
        }
        Appointment a = new Appointment();
        a.setPatientId(patientId);
        a.setDoctorId(doctorId);
        a.setAppointmentDate(date);
        a.setAppointmentTime(time);
        a.setStatus("SCHEDULED");
        a.setNotes(notes == null ? "" : notes.trim());
        return appointmentDao.insert(a);
    }

    public void updateAppointment(int id, int patientId, int doctorId, String dateText, String timeText, String status, String notes) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        LocalDate date = InputValidator.parseDate(dateText, "Appointment Date");
        LocalTime time = InputValidator.parseTime(timeText, "Appointment Time");
        String cleanStatus = InputValidator.requireNonBlank(status, "Status").toUpperCase();
        if ("SCHEDULED".equals(cleanStatus) && appointmentDao.hasDoctorConflict(doctorId, date, time, id)) {
            throw new IllegalStateException(
                    "Appointment conflict: The selected doctor already has another scheduled appointment on " + date + " at " + time + "."
            );
        }
        Appointment a = new Appointment();
        a.setId(id);
        a.setPatientId(patientId);
        a.setDoctorId(doctorId);
        a.setAppointmentDate(date);
        a.setAppointmentTime(time);
        a.setStatus(cleanStatus);
        a.setNotes(notes == null ? "" : notes.trim());
        appointmentDao.update(a);
    }

    public void cancelAppointment(int id) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        appointmentDao.updateStatus(id, "CANCELLED");
    }

    public void completeAppointment(int id) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.DOCTOR);
        appointmentDao.updateStatus(id, "COMPLETED");
    }

    // --- Medical Records ---
    public List<MedicalRecord> getMedicalRecords() throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.DOCTOR);
        return medicalRecordDao.findAll();
    }

    public MedicalRecord getMedicalRecordByAppointment(int appointmentId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.DOCTOR);
        return medicalRecordDao.findByAppointmentId(appointmentId);
    }

    public void saveMedicalRecord(int appointmentId, String diagnosis, String treatment, String notes) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.DOCTOR);
        MedicalRecord m = new MedicalRecord();
        m.setAppointmentId(appointmentId);
        m.setDiagnosis(InputValidator.requireNonBlank(diagnosis, "Diagnosis"));
        m.setTreatment(InputValidator.requireNonBlank(treatment, "Treatment"));
        m.setNotes(notes == null ? "" : notes.trim());
        medicalRecordDao.upsert(m);
    }

    public void deleteMedicalRecord(int id) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        medicalRecordDao.delete(id);
    }

    // --- Payments ---
    public List<Payment> getPayments() throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        return paymentDao.findAll();
    }

    public BigDecimal getTotalPaidForAppointment(int appointmentId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        return paymentDao.getTotalPaidForAppointment(appointmentId);
    }

    public int recordPayment(int appointmentId, String amountText, String method, String status, String notes) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        Payment p = new Payment();
        p.setAppointmentId(appointmentId);
        p.setAmount(InputValidator.parsePositiveAmount(amountText, "Payment Amount"));
        p.setPaymentMethod(InputValidator.requireNonBlank(method, "Payment Method").toUpperCase());
        p.setPaymentStatus(InputValidator.requireNonBlank(status, "Payment Status").toUpperCase());
        p.setNotes(notes == null ? "" : notes.trim());
        return paymentDao.insert(p);
    }

    public void updatePaymentStatus(int id, String status) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        paymentDao.updateStatus(id, InputValidator.requireNonBlank(status, "Payment Status").toUpperCase());
    }

    public void deletePayment(int id) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        paymentDao.delete(id);
    }

    // --- Users (Admin Only) ---
    public List<User> getUsers() throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        return userDao.findAll();
    }

    public int createUser(String username, String password, String fullName, UserRole role, Integer doctorId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        String validUsername = InputValidator.validateUsername(username);
        String validPass = InputValidator.requireNonBlank(password, "Password");
        if (validPass.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        User u = new User();
        u.setUsername(validUsername);
        u.setPasswordHash(PasswordUtil.hashPassword(validPass));
        u.setFullName(InputValidator.requireNonBlank(fullName, "Full Name"));
        u.setRole(role);
        u.setDoctorId(role == UserRole.DOCTOR ? doctorId : null);
        u.setActive(true);
        return userDao.insert(u);
    }

    public void setUserActive(int userId, boolean active) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        User current = SessionContext.getCurrentUser();
        if (current != null && current.getId() == userId && !active) {
            throw new IllegalArgumentException("You cannot deactivate your own account while logged in.");
        }
        userDao.setActive(userId, active);
    }

    public void resetUserPassword(int userId, String newPassword) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        String validPass = InputValidator.requireNonBlank(newPassword, "New Password");
        if (validPass.length() < 6) {
            throw new IllegalArgumentException("Password must be at least 6 characters.");
        }
        userDao.updatePassword(userId, PasswordUtil.hashPassword(validPass));
    }
}
