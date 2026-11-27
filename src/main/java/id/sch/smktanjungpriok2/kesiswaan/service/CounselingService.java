package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.dao.CounselingDao;
import id.sch.smktanjungpriok2.kesiswaan.model.CounselingSession;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Layanan bisnis bimbingan konseling privat.
 * Memenuhi persyaratan kerahasiaan ketat (SRS v1.1 KNS-03 / NFR-02):
 * Catatan bimbingan konseling HANYA boleh diakses oleh GURU_BK dan ADMIN.
 */
public class CounselingService {

    private final CounselingDao counselingDao;

    public CounselingService() {
        this(new CounselingDao());
    }

    public CounselingService(CounselingDao counselingDao) {
        this.counselingDao = counselingDao;
    }

    public boolean canAccess(User user) {
        if (user == null || user.getRole() == null) {
            return false;
        }
        return user.getRole() == Role.GURU_BK || user.getRole() == Role.ADMIN || user.getRole() == Role.KEPALA_SEKOLAH;
    }

    private void enforceCounselingAccess(User user) {
        if (!canAccess(user)) {
            throw new SecurityException("Akses Ditolak: Data bimbingan konseling bersifat privat dan hanya boleh diakses oleh Guru BK, Administrator, atau Kepala Sekolah.");
        }
    }

    public int recordSession(CounselingSession session, User currentUser) {
        enforceCounselingAccess(currentUser);
        if (currentUser != null && currentUser.getRole() == Role.KEPALA_SEKOLAH) {
            throw new SecurityException("Akun Kepala Sekolah hanya memiliki hak supervisi (read-only) pada layanan bimbingan konseling.");
        }

        if (session == null) {
            throw new IllegalArgumentException("Data sesi konseling tidak boleh kosong.");
        }
        if (session.getStudentId() <= 0) {
            throw new IllegalArgumentException("Siswa yang dikonseling wajib dipilih.");
        }
        if (session.getProblemCategory() == null || session.getProblemCategory().trim().isEmpty()) {
            throw new IllegalArgumentException("Kategori permasalahan konseling wajib diisi.");
        }
        if (session.getDiscussionSummary() == null || session.getDiscussionSummary().trim().isEmpty()) {
            throw new IllegalArgumentException("Ringkasan pembahasan konseling wajib diisi.");
        }

        validateSessionDate(session.getSessionDate());

        return counselingDao.insertCounseling(session);
    }

    public boolean updateSession(CounselingSession session, User currentUser) {
        enforceCounselingAccess(currentUser);
        if (currentUser != null && currentUser.getRole() == Role.KEPALA_SEKOLAH) {
            throw new SecurityException("Akun Kepala Sekolah hanya memiliki hak supervisi (read-only) pada layanan bimbingan konseling.");
        }

        if (session == null || session.getId() <= 0) {
            throw new IllegalArgumentException("Sesi konseling yang akan diperbarui tidak valid.");
        }
        validateSessionDate(session.getSessionDate());

        return counselingDao.updateCounseling(session);
    }

    public boolean deleteSession(int id, User currentUser) {
        enforceCounselingAccess(currentUser);
        if (currentUser != null && currentUser.getRole() == Role.KEPALA_SEKOLAH) {
            throw new SecurityException("Akun Kepala Sekolah tidak memiliki hak menghapus data sesi konseling.");
        }
        return counselingDao.deleteCounseling(id);
    }

    public List<CounselingSession> getSessions(Integer studentId, String status, String startDate, String endDate, User currentUser) {
        enforceCounselingAccess(currentUser);
        return counselingDao.findAllSessions(studentId, status, startDate, endDate);
    }

    public int getActiveCasesCount(User currentUser) {
        if (!canAccess(currentUser)) {
            return 0;
        }
        return counselingDao.countActiveCases();
    }

    private void validateSessionDate(String dateStr) {
        if (dateStr == null || dateStr.trim().isEmpty()) {
            throw new IllegalArgumentException("Tanggal sesi konseling tidak boleh kosong.");
        }
        LocalDate date;
        try {
            date = LocalDate.parse(dateStr, DateTimeFormatter.ISO_LOCAL_DATE);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Format tanggal harus YYYY-MM-DD: " + dateStr);
        }
        if (date.isAfter(LocalDate.now())) {
            throw new IllegalArgumentException("Tanggal sesi konseling tidak boleh di masa depan (" + dateStr + ").");
        }
    }
}
