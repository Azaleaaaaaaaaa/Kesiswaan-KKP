package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.FeedbackCategoryDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.FeedbackDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.FeedbackResponseDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackCategory;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackResponse;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.model.User;

import java.util.ArrayList;
import java.util.List;

/**
 * Lapisan logika bisnis Kotak Aspirasi & Feedback Siswa dan Guru (FDB-01 s/d FDB-07).
 */
public class FeedbackService {

    private final FeedbackCategoryDao categoryDao;
    private final FeedbackDao feedbackDao;
    private final FeedbackResponseDao responseDao;
    private final StudentDao studentDao;
    private final TeacherDao teacherDao;
    private final ClassRoomDao classRoomDao;

    public FeedbackService() {
        this.categoryDao = new FeedbackCategoryDao();
        this.feedbackDao = new FeedbackDao();
        this.responseDao = new FeedbackResponseDao();
        this.studentDao = new StudentDao();
        this.teacherDao = new TeacherDao();
        this.classRoomDao = new ClassRoomDao();
    }

    /**
     * Mencari profil siswa yang terhubung dengan akun pengguna (melalui user_id, NIS, NISN, atau Nama).
     * Melakukan auto-linking user_id ke tabel students jika profil ditemukan.
     */
    public Student resolveStudentForUser(User user) {
        if (user == null) {
            return null;
        }

        // 1. Cek langsung via user_id
        Student s = studentDao.findByUserId(user.getId());
        if (s != null) {
            return s;
        }

        String uname = user.getUsername() != null ? user.getUsername().trim() : "";
        String fname = user.getFullName() != null ? user.getFullName().trim() : "";

        // 2. Cek via NIS jika username berupa NIS
        if (!uname.isEmpty()) {
            s = studentDao.findByNis(uname);
        }

        // 3. Cek via NISN jika username berupa NISN (misal akun 10 digit Dapodik)
        if (s == null && !uname.isEmpty()) {
            s = studentDao.findByNisn(uname);
        }

        // 4. Cek via kesamaan Nama Lengkap
        if (s == null && !fname.isEmpty()) {
            s = studentDao.findByFullName(fname);
        }

        // 5. Cek via username jika username diisi nama
        if (s == null && !uname.isEmpty() && !uname.matches("\\d+")) {
            s = studentDao.findByFullName(uname);
        }

        // Jika ditemukan kecocokan, lakukan auto-link user_id ke database agar login berikutnya instan
        if (s != null && (s.getUserId() == null || s.getUserId() != user.getId())) {
            try {
                studentDao.updateUserId(s.getId(), user.getId());
                s.setUserId(user.getId());
            } catch (Exception ignored) {
                // Abaikan error auto-link agar tidak memblokir sesi pengguna
            }
        }

        return s;
    }

    public List<FeedbackCategory> getAllCategories() {
        return categoryDao.findAll();
    }

    /**
     * Mengambil kategori aspirasi khusus pendidik/staf (dikunci hanya pada kategori target sekolah/Admin).
     * Mengecualikan kategori konseling BK dan penanganan wali kelas yang dikhususkan untuk peserta didik.
     */
    public List<FeedbackCategory> getTeacherCategories() {
        List<FeedbackCategory> all = getAllCategories();
        List<FeedbackCategory> list = new ArrayList<>();
        for (FeedbackCategory fc : all) {
            if (fc.getDefaultTargetRole() != Role.GURU_BK && fc.getDefaultTargetRole() != Role.WALI_KELAS) {
                list.add(fc);
            }
        }
        return list;
    }

    /**
     * Mengambil kategori usulan yang disesuaikan dan diprioritaskan dengan peran pendidik aktif:
     * - Guru Pengajar: Kurikulum & Proses Pembelajaran, Sarana Prasarana, Tata Kelola
     * - Guru Piket: Tata Tertib & Operasional Piket, Sarana Prasarana, Tata Kelola
     * - Wali Kelas: Kurikulum, Sarana Prasarana, Tata Tertib, Tata Kelola
     */
    public List<FeedbackCategory> getCategoriesForTeacherRole(Role role) {
        List<FeedbackCategory> base = getTeacherCategories();
        if (role == null) {
            return base;
        }

        List<FeedbackCategory> sorted = new ArrayList<>(base);
        if (role == Role.GURU_PIKET) {
            sorted.sort((a, b) -> {
                boolean aPiket = a.getName().toLowerCase().contains("piket") || a.getName().toLowerCase().contains("tertib");
                boolean bPiket = b.getName().toLowerCase().contains("piket") || b.getName().toLowerCase().contains("tertib");
                if (aPiket && !bPiket) return -1;
                if (!aPiket && bPiket) return 1;
                return 0;
            });
        } else if (role == Role.GURU) {
            sorted.sort((a, b) -> {
                boolean aKbm = a.getName().toLowerCase().contains("kurikulum") || a.getName().toLowerCase().contains("pembelajaran");
                boolean bKbm = b.getName().toLowerCase().contains("kurikulum") || b.getName().toLowerCase().contains("pembelajaran");
                if (aKbm && !bKbm) return -1;
                if (!aKbm && bKbm) return 1;
                return 0;
            });
        }
        return sorted;
    }

    public int saveCategory(FeedbackCategory category, User currentUser) {
        if (currentUser == null || currentUser.getRole() != Role.ADMIN) {
            throw new SecurityException("Hanya Admin yang diizinkan mengelola master kategori aspirasi.");
        }
        if (category == null || category.getName() == null || category.getName().isBlank()) {
            throw new IllegalArgumentException("Nama kategori aspirasi tidak boleh kosong.");
        }
        return categoryDao.save(category);
    }

    /**
     * Pengiriman aspirasi baru oleh siswa (FDB-01 / UC-23).
     */
    public int submitFeedback(int studentId, int categoryId, String subject, String content, User currentUser) {
        if (currentUser == null) {
            throw new SecurityException("Sesi pengguna tidak ditemukan. Silakan login kembali.");
        }
        if (studentId <= 0) {
            throw new IllegalArgumentException("Identitas siswa pengirim tidak valid.");
        }
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Kategori aspirasi wajib dipilih.");
        }
        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subjek/judul aspirasi tidak boleh kosong.");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Isi pesan aspirasi tidak boleh kosong.");
        }

        // Jika pengirim adalah SISWA, pastikan ia hanya mengirim atas nama dirinya sendiri (jika terhubung)
        if (currentUser.getRole() == Role.SISWA) {
            Student linked = resolveStudentForUser(currentUser);
            if (linked != null && linked.getId() != studentId) {
                throw new SecurityException("Siswa tidak diizinkan mengirim aspirasi atas nama siswa lain.");
            }
        }

        Feedback f = new Feedback();
        f.setStudentId(studentId);
        f.setSenderUserId(currentUser.getId());
        f.setSenderRole(currentUser.getRole() == Role.SISWA ? "SISWA" : currentUser.getRole().name());
        f.setCategoryId(categoryId);
        f.setSubject(subject.trim());
        f.setContent(content.trim());
        f.setStatus(FeedbackStatus.BARU);
        f.setHidden(false);
        return feedbackDao.insert(f);
    }

    /**
     * Pengiriman aspirasi/usulan kedinasan oleh Guru / Tenaga Pendidik.
     */
    public int submitTeacherFeedback(int categoryId, String subject, String content, User currentUser) {
        if (currentUser == null) {
            throw new SecurityException("Sesi pengguna tidak ditemukan. Silakan login kembali.");
        }
        if (currentUser.getRole() == Role.SISWA) {
            throw new SecurityException("Siswa harus menggunakan formulir aspirasi siswa.");
        }
        if (categoryId <= 0) {
            throw new IllegalArgumentException("Kategori aspirasi wajib dipilih.");
        }

        FeedbackCategory cat = categoryDao.findById(categoryId);
        if (cat != null && (cat.getDefaultTargetRole() == Role.GURU_BK || cat.getDefaultTargetRole() == Role.WALI_KELAS)) {
            throw new IllegalArgumentException("Kategori ini khusus untuk aspirasi siswa. Pendidik harus memilih kategori usulan kedinasan sekolah.");
        }

        if (subject == null || subject.trim().isEmpty()) {
            throw new IllegalArgumentException("Subjek/judul usulan tidak boleh kosong.");
        }
        if (content == null || content.trim().isEmpty()) {
            throw new IllegalArgumentException("Isi pesan aspirasi tidak boleh kosong.");
        }

        Feedback f = new Feedback();
        f.setStudentId(0);
        f.setSenderUserId(currentUser.getId());
        f.setSenderRole(currentUser.getRole().name());
        f.setCategoryId(categoryId);
        f.setSubject(subject.trim());
        f.setContent(content.trim());
        f.setStatus(FeedbackStatus.BARU);
        f.setHidden(false);
        return feedbackDao.insert(f);
    }

    /**
     * Daftar aspirasi masuk umum untuk staf sekolah (FDB-03).
     */
    public List<Feedback> getInboxForStaff(Integer categoryId,
                                           String status,
                                           String keyword,
                                           String startDate,
                                           String endDate,
                                           boolean includeHidden,
                                           User currentUser) {
        ensureStaffAccess(currentUser);
        if (currentUser.getRole() == Role.GURU || currentUser.getRole() == Role.GURU_PIKET) {
            return getTeacherFeedbacksForStaff(categoryId, status, keyword, startDate, endDate, includeHidden, currentUser);
        }
        if (currentUser.getRole() == Role.WALI_KELAS || currentUser.getRole() == Role.GURU_BK) {
            return getStudentFeedbacksForStaff(categoryId, status, keyword, startDate, endDate, includeHidden, currentUser);
        }
        boolean allowHidden = includeHidden && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH);
        return feedbackDao.findAll(categoryId, status, keyword, startDate, endDate, allowHidden);
    }

    /**
     * Tab 1: Aspirasi Siswa Masuk untuk Staff.
     */
    public List<Feedback> getStudentFeedbacksForStaff(Integer categoryId,
                                                      String status,
                                                      String keyword,
                                                      String startDate,
                                                      String endDate,
                                                      boolean includeHidden,
                                                      User currentUser) {
        ensureStaffAccess(currentUser);
        boolean allowHidden = includeHidden && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH);

        if (currentUser.getRole() == Role.GURU || currentUser.getRole() == Role.GURU_PIKET) {
            return new ArrayList<>();
        }

        if (currentUser.getRole() == Role.WALI_KELAS) {
            Integer homeroomClassId = resolveHomeroomClassIdForUser(currentUser);
            return feedbackDao.findFeedbacks(categoryId, status, keyword, startDate, endDate, allowHidden,
                    "SISWA", null, homeroomClassId, null);
        }

        if (currentUser.getRole() == Role.GURU_BK) {
            return feedbackDao.findFeedbacks(categoryId, status, keyword, startDate, endDate, allowHidden,
                    "SISWA", null, null, Role.GURU_BK);
        }

        return feedbackDao.findFeedbacks(categoryId, status, keyword, startDate, endDate, allowHidden,
                "SISWA", null, null, null);
    }

    /**
     * Tab 2: Aspirasi Guru/Staf untuk Staff.
     */
    public List<Feedback> getTeacherFeedbacksForStaff(Integer categoryId,
                                                      String status,
                                                      String keyword,
                                                      String startDate,
                                                      String endDate,
                                                      boolean includeHidden,
                                                      User currentUser) {
        ensureStaffAccess(currentUser);
        boolean allowHidden = includeHidden && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH);

        if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH) {
            return feedbackDao.findFeedbacks(categoryId, status, keyword, startDate, endDate, allowHidden,
                    "TEACHER", null, null, null);
        }

        // For GURU, GURU_PIKET, WALI_KELAS, GURU_BK: only their own submissions
        return feedbackDao.findFeedbacks(categoryId, status, keyword, startDate, endDate, allowHidden,
                "TEACHER", currentUser.getId(), null, null);
    }

    /**
     * Mengambil seluruh aspirasi yang dikirimkan oleh pengguna yang sedang aktif.
     */
    public List<Feedback> getMyFeedbacks(User currentUser) {
        if (currentUser == null) {
            throw new SecurityException("Sesi pengguna tidak ditemukan.");
        }
        return feedbackDao.findBySenderUserId(currentUser.getId());
    }

    public Integer resolveHomeroomClassIdForUser(User user) {
        if (user == null) return null;
        Teacher teacher = teacherDao.findByUserId(user.getId());
        if (teacher == null && user.getUsername() != null) {
            teacher = teacherDao.findByNip(user.getUsername());
        }
        if (teacher != null) {
            ClassRoom cr = classRoomDao.findByHomeroomTeacherId(teacher.getId());
            if (cr != null) {
                return cr.getId();
            }
        }
        return null;
    }

    /**
     * Daftar riwayat aspirasi milik seorang siswa (FDB-05 / UC-24).
     * Siswa hanya boleh melihat aspirasi miliknya sendiri.
     */
    public List<Feedback> getFeedbackHistoryForStudent(int studentId, User currentUser) {
        if (currentUser == null) {
            throw new SecurityException("Sesi pengguna tidak ditemukan.");
        }
        if (currentUser.getRole() == Role.SISWA) {
            Student linked = resolveStudentForUser(currentUser);
            if (linked != null && linked.getId() != studentId) {
                throw new SecurityException("Akses ditolak: Siswa hanya dapat melihat aspirasi miliknya sendiri.");
            }
        }
        return feedbackDao.findByStudentId(studentId);
    }

    public Feedback getFeedbackById(int feedbackId, User currentUser) {
        if (currentUser == null) {
            throw new SecurityException("Sesi pengguna tidak ditemukan.");
        }
        Feedback f = feedbackDao.findById(feedbackId);
        if (f == null) {
            return null;
        }
        if (currentUser.getRole() == Role.SISWA) {
            Student linked = resolveStudentForUser(currentUser);
            if (linked != null && linked.getId() != f.getStudentId()) {
                throw new SecurityException("Akses ditolak: Siswa hanya dapat membuka aspirasi miliknya sendiri.");
            }
        } else if (currentUser.getRole() == Role.GURU || currentUser.getRole() == Role.GURU_PIKET) {
            if (f.getSenderUserId() == null || f.getSenderUserId() != currentUser.getId()) {
                throw new SecurityException("Akses ditolak: Guru Pengajar dan Guru Piket hanya dapat membuka aspirasi miliknya sendiri.");
            }
        }
        return f;
    }

    /**
     * Menandai aspirasi berstatus BARU menjadi DIBACA saat dibuka oleh petugas sekolah (FDB-04).
     */
    public void markAsReadIfNew(int feedbackId, User currentUser) {
        ensureStaffAccess(currentUser);
        Feedback f = feedbackDao.findById(feedbackId);
        if (f != null && f.getStatus() == FeedbackStatus.BARU) {
            if (currentUser.getRole() != Role.GURU && currentUser.getRole() != Role.GURU_PIKET) {
                if (f.getSenderUserId() == null || f.getSenderUserId() != currentUser.getId()) {
                    feedbackDao.updateStatus(feedbackId, FeedbackStatus.DIBACA);
                }
            }
        }
    }

    /**
     * Memberikan tanggapan tertulis resmi atas aspirasi siswa/guru (FDB-06 / UC-27).
     */
    public int addOfficialResponse(int feedbackId, String responseText, FeedbackStatus targetStatus, User responder) {
        ensureStaffAccess(responder);
        if (responder.getRole() == Role.KEPALA_SEKOLAH) {
            throw new SecurityException("Akun Kepala Sekolah hanya memiliki hak pemantauan (read-only) pada kotak aspirasi.");
        }
        if (responder.getRole() == Role.GURU || responder.getRole() == Role.GURU_PIKET) {
            throw new SecurityException("Guru Pengajar dan Guru Piket tidak memiliki akses untuk memberikan tanggapan resmi atas aspirasi.");
        }
        if (feedbackId <= 0) {
            throw new IllegalArgumentException("ID aspirasi tidak valid.");
        }
        if (responseText == null || responseText.trim().isEmpty()) {
            throw new IllegalArgumentException("Teks tanggapan resmi tidak boleh kosong.");
        }

        Feedback f = feedbackDao.findById(feedbackId);
        if (f == null) {
            throw new IllegalArgumentException("Aspirasi ID " + feedbackId + " tidak ditemukan.");
        }

        if (responder.getRole() == Role.WALI_KELAS) {
            if (!f.isStudentSender()) {
                throw new SecurityException("Wali Kelas tidak diizinkan menanggapi aspirasi sesama pendidik.");
            }
        }

        FeedbackResponse response = new FeedbackResponse();
        response.setFeedbackId(feedbackId);
        response.setResponderUserId(responder.getId());
        response.setResponseText(responseText.trim());
        int id = responseDao.insert(response);

        FeedbackStatus nextStatus = targetStatus != null ? targetStatus : FeedbackStatus.SELESAI;
        feedbackDao.updateStatus(feedbackId, nextStatus);
        return id;
    }

    public boolean updateStatus(int feedbackId, FeedbackStatus newStatus, User actor) {
        ensureStaffAccess(actor);
        if (actor.getRole() == Role.KEPALA_SEKOLAH) {
            throw new SecurityException("Akun Kepala Sekolah hanya memiliki hak pemantauan (read-only) pada kotak aspirasi.");
        }
        if (actor.getRole() == Role.GURU || actor.getRole() == Role.GURU_PIKET) {
            throw new SecurityException("Guru Pengajar dan Guru Piket tidak memiliki akses memperbarui status aspirasi.");
        }
        if (newStatus == null) {
            throw new IllegalArgumentException("Status aspirasi tidak boleh kosong.");
        }
        return feedbackDao.updateStatus(feedbackId, newStatus);
    }

    /**
     * Moderasi / sembunyikan pesan tidak pantas khusus Admin (FDB-07 / UC-28).
     */
    public boolean setHiddenModeration(int feedbackId, boolean hidden, User actor) {
        if (actor == null || actor.getRole() != Role.ADMIN) {
            throw new SecurityException("Hanya Administrator yang memiliki wewenang menyembunyikan/memoderasi aspirasi.");
        }
        return feedbackDao.setHidden(feedbackId, hidden);
    }

    public List<FeedbackResponse> getResponses(int feedbackId) {
        return responseDao.findByFeedbackId(feedbackId);
    }

    public int countUnreadFeedback() {
        return feedbackDao.countUnread();
    }

    public int countUnreadFeedbackForRole(User currentUser) {
        if (currentUser == null) return 0;
        if (currentUser.getRole() == Role.GURU || currentUser.getRole() == Role.GURU_PIKET) {
            List<Feedback> myFbs = feedbackDao.findBySenderUserId(currentUser.getId());
            int c = 0;
            for (Feedback f : myFbs) {
                if (f.getStatus() == FeedbackStatus.BARU) c++;
            }
            return c;
        }
        if (currentUser.getRole() == Role.WALI_KELAS || currentUser.getRole() == Role.GURU_BK) {
            return feedbackDao.countUnreadBySenderType("SISWA");
        }
        return feedbackDao.countUnread();
    }

    public void ensureAdminOrKepsek(User user) {
        if (user == null || (user.getRole() != Role.ADMIN && user.getRole() != Role.KEPALA_SEKOLAH)) {
            throw new SecurityException("Akses ditolak: Hanya Administrator dan Kepala Sekolah yang berhak mengakses dan mencetak laporan aspirasi.");
        }
    }

    public List<Feedback> getFeedbackReportData(String senderType,
                                                Integer categoryId,
                                                String status,
                                                String keyword,
                                                String startDate,
                                                String endDate,
                                                User currentUser) {
        ensureAdminOrKepsek(currentUser);
        String sType = ("SEMUA".equalsIgnoreCase(senderType) || senderType == null || senderType.isBlank()) ? null : senderType;
        String stat = ("SEMUA".equalsIgnoreCase(status) || "SEMUA STATUS".equalsIgnoreCase(status) || status == null || status.isBlank()) ? null : status;
        return feedbackDao.findFeedbacks(categoryId, stat, keyword, startDate, endDate, true,
                sType, null, null, null);
    }

    private void ensureStaffAccess(User user) {
        if (user == null || (user.getRole() != Role.ADMIN
                && user.getRole() != Role.KEPALA_SEKOLAH
                && user.getRole() != Role.GURU_BK
                && user.getRole() != Role.WALI_KELAS
                && user.getRole() != Role.GURU
                && user.getRole() != Role.GURU_PIKET)) {
            throw new SecurityException("Akses ditolak: Hanya staf sekolah yang berwenang mengakses kotak aspirasi.");
        }
    }
}
