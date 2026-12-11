package com.clinic.ui;

import java.awt.Component;
import java.awt.ComponentOrientation;
import java.util.HashMap;
import java.util.Map;

public final class I18n {
    private static boolean arabic = false;
    private static final Map<String, String> EN = new HashMap<>();
    private static final Map<String, String> AR = new HashMap<>();

    static {
        // Common & App
        add("app.title", "Clinic Connect - Clinic Management System", "كلينك كونكت - نظام إدارة العيادة");
        add("app.brand", "Clinic Connect", "كلينك كونكت");
        add("app.sub", "Management System", "نظام إدارة العيادة");
        add("app.desc",
                "Smart Clinic Management System for Patients, Doctors, Appointments, Medical Records & Bills.",
                "نظام ذكي متكامل لإدارة المرضى والأطباء والمواعيد والسجلات الطبية والفواتير.");

        // Toggles
        add("btn.lang", "العربية", "English");
        add("btn.theme.dark", "Dark Mode", "الوضع الداكن");
        add("btn.theme.light", "Light Mode", "الوضع الفاتح");

        // Login
        add("login.title", "Clinic Connect - Sign In", "كلينك كونكت - تسجيل الدخول");
        add("login.welcome", "Welcome Back", "مرحباً بعودتك");
        add("login.subtitle", "Sign in to access your clinic workspace", "سجّل الدخول للوصول إلى لوحة عمل العيادة");
        add("login.username", "Username", "اسم المستخدم");
        add("login.password", "Password", "كلمة المرور");
        add("login.signin", "Sign In", "تسجيل الدخول");
        add("login.quickfill", "Quick Fill:", "تعبئة سريعة:");
        add("login.role.admin", "Admin", "مدير");
        add("login.role.reception", "Reception", "استقبال");
        add("login.role.doctor", "Doctor", "طبيب");

        // Navigation & Header
        add("nav.patients", "Patients", "المرضى");
        add("nav.doctors", "Doctors", "الأطباء");
        add("nav.appointments", "Appointments", "المواعيد");
        add("nav.records", "Medical Records", "السجلات الطبية");
        add("nav.bills", "Bills & Fees", "الفواتير والرسوم");
        add("nav.admin", "Admin & Backups", "الإدارة والنسخ الاحتياطي");
        add("btn.logout", "Sign Out", "تسجيل الخروج");

        // Common Buttons & Messages
        add("btn.search", "Search", "بحث");
        add("btn.showall", "Show All", "عرض الكل");
        add("btn.filter", "Filter", "تصفية");
        add("btn.reset", "Reset", "إعادة ضبط");
        add("btn.clear", "Clear Form", "مسح الحقول");
        add("btn.save", "Save", "حفظ");
        add("btn.cancel_dlg", "Cancel", "إلغاء");
        add("btn.edit", "Edit", "تعديل");
        add("btn.delete", "Delete", "حذف");
        add("col.actions", "Actions", "الإجراءات");
        add("msg.error", "Error", "خطأ");
        add("msg.success", "Success", "تم بنجاح");
        add("msg.confirm", "Confirm Delete", "تأكيد الحذف");
        add("msg.confirm_action", "Confirm Action", "تأكيد الإجراء");

        // Patients
        add("patients.search", "Search (Name / Phone):", "بحث (الاسم / الهاتف):");
        add("patients.card", "Patient Details", "بيانات المريض");
        add("patients.name", "Patient Name*:", "اسم المريض*:");
        add("patients.dob", "Date of Birth (YYYY-MM-DD)*:", "تاريخ الميلاد (YYYY-MM-DD)*:");
        add("patients.gender", "Gender:", "النوع:");
        add("patients.phone", "Phone*:", "رقم الهاتف*:");
        add("patients.address", "Address:", "العنوان:");
        add("patients.email", "Email:", "البريد الإلكتروني:");
        add("patients.add", "Add Patient", "إضافة مريض");
        add("patients.update", "Update Selected", "تعديل المحدد");
        add("patients.delete", "Delete Selected", "حذف المحدد");
        add("patients.col.id", "ID", "الرقم");
        add("patients.col.name", "Patient Name", "اسم المريض");
        add("patients.col.dob", "Date of Birth", "تاريخ الميلاد");
        add("patients.col.age", "Age", "العمر");
        add("patients.col.gender", "Gender", "النوع");
        add("patients.col.phone", "Phone", "الهاتف");
        add("patients.col.address", "Address", "العنوان");
        add("patients.col.email", "Email", "البريد الإلكتروني");
        add("patients.msg.select", "Please select a patient from the table first.", "يرجى اختيار مريض من الجدول أولاً.");
        add("patients.msg.added", "Patient added successfully.", "تمت إضافة المريض بنجاح.");
        add("patients.msg.updated", "Patient updated successfully.", "تم تحديث بيانات المريض بنجاح.");
        add("patients.msg.confirm_del", "Delete selected patient and all their appointments?", "هل تريد حذف المريض المحدد وجميع مواعيده؟");
        add("patients.msg.deleted", "Patient deleted.", "تم حذف المريض.");

        // Doctors
        add("doctors.search", "Search (Name / Specialization):", "بحث (الاسم / التخصص):");
        add("doctors.card", "Doctor Details (Admin)", "بيانات الطبيب (المدير)");
        add("doctors.name", "Doctor Name*:", "اسم الطبيب*:");
        add("doctors.spec", "Specialization*:", "التخصص*:");
        add("doctors.phone", "Phone*:", "رقم الهاتف*:");
        add("doctors.email", "Email:", "البريد الإلكتروني:");
        add("doctors.add", "Add Doctor", "إضافة طبيب");
        add("doctors.update", "Update Selected", "تعديل المحدد");
        add("doctors.delete", "Delete Selected", "حذف المحدد");
        add("doctors.col.id", "ID", "الرقم");
        add("doctors.col.name", "Doctor Name", "اسم الطبيب");
        add("doctors.col.phone", "Phone", "الهاتف");
        add("doctors.col.email", "Email", "البريد الإلكتروني");
        add("doctors.col.spec", "Specialization", "التخصص");
        add("doctors.msg.select", "Please select a doctor from the table first.", "يرجى اختيار طبيب من الجدول أولاً.");
        add("doctors.msg.added", "Doctor added successfully.", "تمت إضافة الطبيب بنجاح.");
        add("doctors.msg.updated", "Doctor updated successfully.", "تم تحديث بيانات الطبيب بنجاح.");
        add("doctors.msg.confirm_del", "Delete selected doctor? (Fails if doctor has existing appointments)", "هل تريد حذف الطبيب المحدد؟ (يفشل إذا كان لديه مواعيد مسجلة)");
        add("doctors.msg.deleted", "Doctor deleted.", "تم حذف الطبيب.");

        // Appointments
        add("appt.search", "Search (Patient / Doctor):", "بحث (المريض / الطبيب):");
        add("appt.status", "Status:", "الحالة:");
        add("appt.card", "Appointment Management", "إدارة المواعيد");
        add("appt.patient", "Patient*:", "المريض*:");
        add("appt.doctor", "Doctor*:", "الطبيب*:");
        add("appt.date", "Date (YYYY-MM-DD)*:", "التاريخ (YYYY-MM-DD)*:");
        add("appt.time", "Time (HH:MM)*:", "الوقت (HH:MM)*:");
        add("appt.schedule", "Schedule Appointment", "حجز موعد");
        add("appt.update", "Update Selected", "تعديل المحدد");
        add("appt.cancel", "Cancel Selected", "إلغاء المحدد");
        add("appt.complete", "Mark Completed", "تحديد كمكتمل");
        add("appt.edit_status", "Status", "تعديل الحالة");
        add("appt.msg.status_updated", "Appointment status updated.", "تم تحديث حالة الموعد.");
        add("appt.col.id", "ID", "الرقم");
        add("appt.col.patient", "Patient", "المريض");
        add("appt.col.doctor", "Doctor", "الطبيب");
        add("appt.col.date", "Date", "التاريخ");
        add("appt.col.time", "Time", "الوقت");
        add("appt.col.status", "Status", "الحالة");
        add("appt.msg.need_pd", "Please ensure at least one patient and one doctor exist.", "يرجى التأكد من وجود مريض واحد وطبيب واحد على الأقل.");
        add("appt.msg.scheduled", "Appointment scheduled successfully.", "تم حجز الموعد بنجاح.");
        add("appt.msg.select", "Please select an appointment first.", "يرجى اختيار موعد من الجدول أولاً.");
        add("appt.msg.updated", "Appointment updated.", "تم تحديث الموعد.");
        add("appt.msg.cancelled", "Appointment cancelled.", "تم إلغاء الموعد.");
        add("appt.msg.completed", "Appointment marked as COMPLETED.", "تم تحديد الموعد كمكتمل.");

        // Medical Records
        add("rec.card", "Medical Records (1-to-1 per Appointment)", "السجلات الطبية (سجل واحد لكل موعد)");
        add("rec.appt", "Appointment*:", "الموعد*:");
        add("rec.date", "Record Date (YYYY-MM-DD)*:", "تاريخ السجل (YYYY-MM-DD)*:");
        add("rec.diagnosis", "Diagnosis*:", "التشخيص*:");
        add("rec.treatment", "Treatment*:", "العلاج*:");
        add("rec.notes", "Notes:", "ملاحظات:");
        add("rec.save", "Save / Update Record", "حفظ / تحديث السجل");
        add("rec.load", "Load for Selected Appt", "تحميل سجل الموعد");
        add("rec.delete", "Delete Record", "حذف السجل");
        add("rec.col.id", "Record ID", "رقم السجل");
        add("rec.col.pid", "Patient ID", "رقم المريض");
        add("rec.col.pname", "Patient", "المريض");
        add("rec.col.aid", "Appt ID", "رقم الموعد");
        add("rec.col.diag", "Diagnosis", "التشخيص");
        add("rec.col.treat", "Treatment", "العلاج");
        add("rec.col.date", "Record Date", "تاريخ السجل");
        add("rec.col.notes", "Notes", "ملاحظات");
        add("rec.msg.none", "No medical record exists yet for this appointment. You can create one now.", "لا يوجد سجل طبي لهذا الموعد بعد. يمكنك إنشاؤه الآن.");
        add("rec.msg.select_appt", "Please select an appointment.", "يرجى اختيار موعد.");
        add("rec.msg.saved", "Medical record saved.", "تم حفظ السجل الطبي.");
        add("rec.msg.select_row", "Please select a record from the table first.", "يرجى اختيار سجل من الجدول أولاً.");
        add("rec.msg.deleted", "Medical record deleted.", "تم حذف السجل الطبي.");

        // Bills
        add("bill.card", "Bills (Multiple Bills per Appointment)", "الفواتير (فواتير متعددة لكل موعد)");
        add("bill.appt", "Appointment*:", "الموعد*:");
        add("bill.total", "Total Paid for Appt:", "إجمالي المدفوع للموعد:");
        add("bill.amount", "Amount*:", "المبلغ*:");
        add("bill.date", "Bill Date (YYYY-MM-DD)*:", "تاريخ الفاتورة (YYYY-MM-DD)*:");
        add("bill.status", "Payment Status:", "حالة الدفع:");
        add("bill.create", "Create Bill", "إنشاء فاتورة");
        add("bill.edit", "Edit Status", "تعديل الحالة");
        add("bill.paid", "Mark PAID", "مدفوعة");
        add("bill.cancel", "Cancel Bill", "إلغاء");
        add("bill.delete", "Delete Bill", "حذف الفاتورة");
        add("bill.msg.confirm_del", "Delete this bill record?", "هل تريد حذف سجل الفاتورة هذا؟");
        add("rec.msg.confirm_del", "Delete this medical record?", "هل تريد حذف هذا السجل الطبي؟");
        add("appt.msg.confirm_cancel", "Cancel this appointment?", "هل تريد إلغاء هذا الموعد؟");
        add("bill.col.id", "Bill ID", "رقم الفاتورة");
        add("bill.col.pid", "Patient ID", "رقم المريض");
        add("bill.col.pname", "Patient", "المريض");
        add("bill.col.aid", "Appt ID", "رقم الموعد");
        add("bill.col.amount", "Amount", "المبلغ");
        add("bill.col.date", "Bill Date", "تاريخ الفاتورة");
        add("bill.col.status", "Payment Status", "حالة الدفع");
        add("bill.msg.select_appt", "Please select an appointment.", "يرجى اختيار موعد.");
        add("bill.msg.created", "Bill recorded.", "تم تسجيل الفاتورة بنجاح.");
        add("bill.msg.select_row", "Please select a bill row first.", "يرجى اختيار فاتورة من الجدول أولاً.");
        add("bill.msg.deleted", "Bill deleted.", "تم حذف الفاتورة.");

        // Admin
        add("admin.backup_card", "Database Backup & Security", "النسخ الاحتياطي والأمان");
        add("admin.backup_btn", "Run Database Backup Now", "تنفيذ نسخة احتياطية الآن");
        add("admin.backup_dir", "Backups folder:", "مجلد النسخ الاحتياطية:");
        add("admin.auto_backup", "Auto-backup every", "نسخ تلقائي كل");
        add("admin.minutes", "min", "دقيقة");
        add("admin.last_backup", "Last backup:", "آخر نسخة احتياطية:");
        add("admin.user_card", "User & Role Management (Admin Only)", "إدارة المستخدمين والصلاحيات (للمدير فقط)");
        add("admin.username", "Username*:", "اسم المستخدم*:");
        add("admin.password", "Password*:", "كلمة المرور*:");
        add("admin.role", "Role*:", "الدور*:");
        add("admin.fullname", "Full Name*:", "الاسم الكامل*:");
        add("admin.link_doc", "Link Doctor (if DOCTOR):", "ربط بطبيب (لدور الطبيب):");
        add("admin.create_user", "Create User", "إنشاء مستخدم");
        add("admin.toggle_active", "Toggle Active", "تفعيل / تعطيل");
        add("admin.reset_pw", "Reset Password", "إعادة تعيين كلمة المرور");
        add("admin.col.id", "ID", "الرقم");
        add("admin.col.username", "Username", "اسم المستخدم");
        add("admin.col.fullname", "Full Name", "الاسم الكامل");
        add("admin.col.role", "Role", "الدور");
        add("admin.col.docid", "Doctor ID", "رقم الطبيب");
        add("admin.col.active", "Active", "نشط");
        add("admin.msg.user_created", "User created successfully.", "تم إنشاء المستخدم بنجاح.");
        add("admin.msg.select_user", "Please select a user from the table first.", "يرجى اختيار مستخدم من الجدول أولاً.");
        add("admin.msg.status_updated", "User status updated.", "تم تحديث حالة المستخدم.");
        add("admin.msg.enter_pw", "Enter new password (min 6 chars):", "أدخل كلمة المرور الجديدة (6 أحرف على الأقل):");
        add("admin.msg.pw_updated", "Password updated successfully.", "تم تحديث كلمة المرور بنجاح.");
        add("admin.msg.backup_saved", "Database backup saved to:", "تم حفظ النسخة الاحتياطية في:");

        // Status translations
        add("status.ALL", "All", "الكل");
        add("status.SCHEDULED", "Scheduled", "مجدول");
        add("status.COMPLETED", "Completed", "مكتمل");
        add("status.CANCELLED", "Cancelled", "ملغي");
        add("status.PAID", "Paid", "مدفوعة");
        add("status.PENDING", "Pending", "قيد الانتظار");
        add("status.ACTIVE", "Active", "نشط");
        add("status.INACTIVE", "Inactive", "معطل");
    }

    private I18n() {}

    private static void add(String key, String en, String ar) {
        EN.put(key, en);
        AR.put(key, ar);
    }

    public static boolean isArabic() {
        return arabic;
    }

    public static void setArabic(boolean ar) {
        arabic = ar;
    }

    public static void toggleLanguage() {
        arabic = !arabic;
    }

    public static String t(String key) {
        Map<String, String> map = arabic ? AR : EN;
        return map.getOrDefault(key, key);
    }

    public static String tStatus(String raw) {
        if (raw == null) return "";
        String norm = raw.trim().toUpperCase();
        if ("TRUE".equals(norm)) norm = "ACTIVE";
        if ("FALSE".equals(norm)) norm = "INACTIVE";
        String key = "status." + norm;
        Map<String, String> map = arabic ? AR : EN;
        return map.getOrDefault(key, raw);
    }

    public static void applyOrientation(Component c) {
        c.applyComponentOrientation(arabic ? ComponentOrientation.RIGHT_TO_LEFT : ComponentOrientation.LEFT_TO_RIGHT);
    }
}
