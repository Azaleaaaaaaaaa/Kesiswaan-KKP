package id.sch.smktanjungpriok2.kesiswaan.service;

import id.sch.smktanjungpriok2.kesiswaan.dao.AcademicYearDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.AttendanceDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.model.*;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * Aturan bisnis presensi harian (Sprint 3 / US-10, US-11, US-12).
 *
 * Hak akses input presensi harian:
 *  - ADMIN            : TIDAK boleh input presensi harian (hanya rekap bulanan & monitoring).
 *  - GURU_PIKET       : semua kelas, tanggal hari ini maupun lampau (koreksi).
 *  - WALI_KELAS       : hanya kelas binaannya, hari ini maupun lampau (koreksi).
 *  - GURU / GURU_BK   : semua kelas, HANYA tanggal hari ini.
 *  - SISWA            : tidak memiliki akses input.
 * Tanggal masa depan selalu ditolak.
 */
public class AttendanceService {

    public static final String SETTING_ALPA_THRESHOLD = "threshold_alpa_warning";
    public static final int DEFAULT_ALPA_THRESHOLD = 3;
    public static final double MIN_ATTENDANCE_PERCENT = 80.0;

    private final AttendanceDao attendanceDao;
    private final AcademicYearDao academicYearDao;
    private final ClassRoomDao classRoomDao;

    public AttendanceService() {
        this.attendanceDao = new AttendanceDao();
        this.academicYearDao = new AcademicYearDao();
        this.classRoomDao = new ClassRoomDao();
    }

    // ------------------------------------------------------------------ Hak akses

    public boolean canAccessModule(User user) {
        return user != null && user.getRole() != null && user.getRole() != Role.SISWA;
    }

    /** Cek apakah pengguna memiliki hak akses untuk input presensi harian (bukan hanya rekap). */
    public boolean canInputDailyAttendance(User user) {
        if (user == null || user.getRole() == null) return false;
        // ADMIN & KEPALA_SEKOLAH hanya monitoring & rekap bulanan, SISWA tidak memiliki akses
        return user.getRole() != Role.ADMIN && user.getRole() != Role.KEPALA_SEKOLAH && user.getRole() != Role.SISWA;
    }

    /** Daftar kelas yang boleh dibuka pengguna pada modul presensi. */
    public List<ClassRoom> getAccessibleClasses(User user) {
        if (!canAccessModule(user)) return List.of();
        List<ClassRoom> all = classRoomDao.findAll();
        if (user.getRole() == Role.WALI_KELAS) {
            Set<Integer> own = attendanceDao.findHomeroomClassIds(user.getId());
            if (own.isEmpty()) {
                ClassRoom hr = new MasterDataService().getHomeroomClassForUser(user);
                if (hr != null) {
                    return List.of(hr);
                }
            }
            return all.stream().filter(c -> own.contains(c.getId())).collect(Collectors.toList());
        }
        return all;
    }

    /**
     * Memvalidasi apakah pengguna boleh menyimpan presensi kelas pada tanggal tersebut.
     *
     * @throws IllegalArgumentException berisi alasan penolakan yang ramah pengguna
     */
    public void validateEditAccess(User user, int classId, LocalDate date) {
        if (date == null) {
            throw new IllegalArgumentException("Tanggal presensi wajib diisi.");
        }
        LocalDate today = LocalDate.now();
        if (date.isAfter(today)) {
            throw new IllegalArgumentException("Presensi tidak dapat diisi untuk tanggal yang akan datang.");
        }
        if (!canAccessModule(user)) {
            throw new IllegalArgumentException("Akun Anda tidak memiliki hak akses untuk mengisi presensi.");
        }

        // ADMIN & KEPALA_SEKOLAH tidak boleh menyimpan presensi harian — hanya monitoring & rekap
        if (user.getRole() == Role.ADMIN || user.getRole() == Role.KEPALA_SEKOLAH) {
            throw new IllegalArgumentException(
                    "Akun " + user.getRole().getDisplayName() + " tidak memiliki hak akses input presensi harian. "
                    + "Silakan gunakan tab Rekap Bulanan untuk monitoring kehadiran.");
        }

        switch (user.getRole()) {
            case GURU_PIKET -> {
                // akses penuh untuk seluruh kelas, hari ini maupun lampau (koreksi)
            }
            case WALI_KELAS -> {
                Set<Integer> own = attendanceDao.findHomeroomClassIds(user.getId());
                boolean allowed = own.contains(classId);
                if (!allowed) {
                    ClassRoom hr = new MasterDataService().getHomeroomClassForUser(user);
                    if (hr != null && hr.getId() == classId) {
                        allowed = true;
                    }
                }
                if (!allowed) {
                    throw new IllegalArgumentException("Wali Kelas hanya dapat mengisi presensi kelas binaannya.");
                }
            }
            default -> {
                // GURU, GURU_BK: hanya boleh input presensi hari ini
                if (date.isBefore(today)) {
                    throw new IllegalArgumentException(
                            "Koreksi presensi tanggal lampau hanya dapat dilakukan oleh Wali Kelas atau Guru Piket.");
                }
            }
        }
    }

    /** Versi non-exception dari {@link #validateEditAccess} untuk keperluan UI (mengaktifkan tombol simpan). */
    public String getEditDeniedReason(User user, int classId, LocalDate date) {
        try {
            validateEditAccess(user, classId, date);
            return null;
        } catch (IllegalArgumentException e) {
            return e.getMessage();
        }
    }

    // ------------------------------------------------------------------ Lembar presensi

    public List<Attendance> getSheet(int classId, LocalDate date) {
        return attendanceDao.getSheet(classId, requireActiveYear().getId(), date);
    }

    /**
     * Menyimpan lembar presensi satu kelas sekaligus.
     *
     * @return jumlah siswa yang tersimpan
     */
    public int saveSheet(User user, int classId, LocalDate date, List<Attendance> rows) {
        validateEditAccess(user, classId, date);
        if (rows == null || rows.isEmpty()) {
            throw new IllegalArgumentException("Tidak ada siswa pada lembar presensi ini.");
        }
        long uninputCount = rows.stream().filter(r -> r.getStatus() == AttendanceStatus.BELUM_INPUT).count();
        if (uninputCount > 0) {
            throw new IllegalArgumentException("Terdapat " + uninputCount + " siswa yang masih berstatus 'Belum Input'. "
                    + "Silakan tentukan status kehadiran seluruh siswa atau klik 'Setel Semua Hadir' sebelum menyimpan.");
        }
        return attendanceDao.saveBatch(rows, date, user.getId());
    }

    // ------------------------------------------------------------------ Rekapitulasi

    public int getAlpaThreshold() {
        int v = attendanceDao.getIntSetting(SETTING_ALPA_THRESHOLD, DEFAULT_ALPA_THRESHOLD);
        return v > 0 ? v : DEFAULT_ALPA_THRESHOLD;
    }

    /**
     * Rekap bulanan per siswa. Penanda peringatan alpa dihitung dari akumulasi satu semester
     * (tahun ajaran aktif): total alpa >= ambang ATAU alpa beruntun >= ambang.
     */
    public List<AttendanceSummary> getMonthlyRecap(int classId, YearMonth month) {
        int ayId = requireActiveYear().getId();
        List<AttendanceSummary> recap = attendanceDao.getRecapByClass(
                classId, ayId, month.atDay(1), month.atEndOfMonth());

        int threshold = getAlpaThreshold();
        Map<Integer, int[]> alpaStats = attendanceDao.getAlpaStatsByClass(classId, ayId);
        for (AttendanceSummary s : recap) {
            int[] stat = alpaStats.get(s.getStudentId());
            s.setAlpaWarning(stat != null && (stat[0] >= threshold || stat[1] >= threshold));
        }
        return recap;
    }

    private AcademicYear requireActiveYear() {
        AcademicYear ay = academicYearDao.findActive();
        if (ay == null) {
            throw new IllegalStateException("Tahun ajaran aktif belum diatur.");
        }
        return ay;
    }
}
