package com.clinic.service;

import com.clinic.dao.AppointmentDao;
import com.clinic.dao.BillDao;
import com.clinic.dao.DoctorDao;
import com.clinic.dao.MedicalRecordDao;
import com.clinic.dao.PatientDao;
import com.clinic.dao.UserDao;
import com.clinic.model.Appointment;
import com.clinic.model.Bill;
import com.clinic.model.Doctor;
import com.clinic.model.MedicalRecord;
import com.clinic.model.Patient;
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
    private final BillDao billDao = new BillDao();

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

    public int addPatient(String name, String dobText, String gender, String phone, String address, String email) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        Patient p = new Patient();
        p.setPatientName(InputValidator.requireNonBlank(name, "Patient Name"));
        p.setDateOfBirth(InputValidator.parseDate(dobText, "Date of Birth"));
        p.setGender(gender == null || gender.isBlank() ? "Unspecified" : gender.trim());
        p.setPhone(InputValidator.validatePhone(phone, "Phone"));
        p.setAddress(address == null ? "" : address.trim());
        p.setEmail(InputValidator.validateOptionalEmail(email));
        return patientDao.insert(p);
    }

    public void updatePatient(int patientId, String name, String dobText, String gender, String phone, String address, String email) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        Patient p = new Patient();
        p.setPatientId(patientId);
        p.setPatientName(InputValidator.requireNonBlank(name, "Patient Name"));
        p.setDateOfBirth(InputValidator.parseDate(dobText, "Date of Birth"));
        p.setGender(gender == null || gender.isBlank() ? "Unspecified" : gender.trim());
        p.setPhone(InputValidator.validatePhone(phone, "Phone"));
        p.setAddress(address == null ? "" : address.trim());
        p.setEmail(InputValidator.validateOptionalEmail(email));
        patientDao.update(p);
    }

    public void deletePatient(int patientId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        patientDao.delete(patientId);
    }

    // --- Doctors ---
    public List<Doctor> getDoctors(String keyword) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST, UserRole.DOCTOR);
        if (keyword == null || keyword.trim().isEmpty()) {
            return doctorDao.findAll();
        }
        return doctorDao.search(keyword);
    }

    public int addDoctor(String name, String phone, String email, String specialization) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        Doctor d = new Doctor();
        d.setDoctorName(InputValidator.requireNonBlank(name, "Doctor Name"));
        d.setPhone(InputValidator.validatePhone(phone, "Phone"));
        d.setEmail(InputValidator.validateOptionalEmail(email));
        d.setSpecialization(InputValidator.requireNonBlank(specialization, "Specialization"));
        return doctorDao.insert(d);
    }

    public void updateDoctor(int doctorId, String name, String phone, String email, String specialization) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        Doctor d = new Doctor();
        d.setDoctorId(doctorId);
        d.setDoctorName(InputValidator.requireNonBlank(name, "Doctor Name"));
        d.setPhone(InputValidator.validatePhone(phone, "Phone"));
        d.setEmail(InputValidator.validateOptionalEmail(email));
        d.setSpecialization(InputValidator.requireNonBlank(specialization, "Specialization"));
        doctorDao.update(d);
    }

    public void deleteDoctor(int doctorId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        doctorDao.delete(doctorId);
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

    public int scheduleAppointment(int patientId, int doctorId, String dateText, String timeText) throws SQLException {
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
        return appointmentDao.insert(a);
    }

    public void updateAppointment(int appointmentId, int patientId, int doctorId, String dateText, String timeText, String status) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        LocalDate date = InputValidator.parseDate(dateText, "Appointment Date");
        LocalTime time = InputValidator.parseTime(timeText, "Appointment Time");
        String cleanStatus = InputValidator.requireNonBlank(status, "Status").toUpperCase();
        if ("SCHEDULED".equals(cleanStatus) && appointmentDao.hasDoctorConflict(doctorId, date, time, appointmentId)) {
            throw new IllegalStateException(
                    "Appointment conflict: The selected doctor already has another scheduled appointment on " + date + " at " + time + "."
            );
        }
        Appointment a = new Appointment();
        a.setAppointmentId(appointmentId);
        a.setPatientId(patientId);
        a.setDoctorId(doctorId);
        a.setAppointmentDate(date);
        a.setAppointmentTime(time);
        a.setStatus(cleanStatus);
        appointmentDao.update(a);
    }

    public void cancelAppointment(int appointmentId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        appointmentDao.updateStatus(appointmentId, "CANCELLED");
    }

    public void completeAppointment(int appointmentId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.DOCTOR);
        appointmentDao.updateStatus(appointmentId, "COMPLETED");
    }

    public void updateAppointmentStatus(int appointmentId, String status) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST, UserRole.DOCTOR);
        String cleanStatus = InputValidator.requireNonBlank(status, "Status").toUpperCase();
        if (!"SCHEDULED".equals(cleanStatus) && !"COMPLETED".equals(cleanStatus) && !"CANCELLED".equals(cleanStatus)) {
            throw new IllegalArgumentException("Invalid appointment status: " + cleanStatus);
        }
        appointmentDao.updateStatus(appointmentId, cleanStatus);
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

    public void saveMedicalRecord(int patientId, int appointmentId, String diagnosis, String treatment, String recordDateText, String notes) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.DOCTOR);
        MedicalRecord m = new MedicalRecord();
        m.setPatientId(patientId);
        m.setAppointmentId(appointmentId);
        m.setDiagnosis(InputValidator.requireNonBlank(diagnosis, "Diagnosis"));
        m.setTreatment(InputValidator.requireNonBlank(treatment, "Treatment"));
        m.setRecordDate(InputValidator.parseDate(recordDateText, "Record Date"));
        m.setNotes(notes == null ? "" : notes.trim());
        medicalRecordDao.upsert(m);
    }

    public void deleteMedicalRecord(int recordId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        medicalRecordDao.delete(recordId);
    }

    // --- Bills ---
    public List<Bill> getBills() throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        return billDao.findAll();
    }

    public BigDecimal getTotalPaidForAppointment(int appointmentId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        return billDao.getTotalPaidForAppointment(appointmentId);
    }

    public int addBill(int patientId, int appointmentId, String amountText, String billDateText, String paymentStatus) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        Bill b = new Bill();
        b.setPatientId(patientId);
        b.setAppointmentId(appointmentId);
        b.setAmount(InputValidator.parsePositiveAmount(amountText, "Amount"));
        b.setBillDate(InputValidator.parseDate(billDateText, "Bill Date"));
        b.setPaymentStatus(InputValidator.requireNonBlank(paymentStatus, "Payment Status").toUpperCase());
        return billDao.insert(b);
    }

    public void updateBillStatus(int billId, String status) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN, UserRole.RECEPTIONIST);
        billDao.updateStatus(billId, InputValidator.requireNonBlank(status, "Payment Status").toUpperCase());
    }

    public void deleteBill(int billId) throws SQLException {
        AccessControl.requireAnyRole(UserRole.ADMIN);
        billDao.delete(billId);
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
