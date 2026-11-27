package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.model.*;
import id.sch.smktanjungpriok2.kesiswaan.service.CounselingService;
import id.sch.smktanjungpriok2.kesiswaan.service.DisciplineService;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.util.PdfLetterGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.io.File;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DisciplineServiceTest {

    private static DisciplineService disciplineService;
    private static CounselingService counselingService;
    private static MasterDataService masterDataService;
    private static StudentDao studentDao;
    private static ClassRoomDao classRoomDao;
    private static AcademicYear activeYear;

    private static User adminUser;
    private static User guruUser;
    private static User bkUser;
    private static User siswaUser;

    @BeforeAll
    public static void setup() {
        DatabaseConfig.ensureDatabaseInitialized();
        disciplineService = new DisciplineService();
        counselingService = new CounselingService();
        masterDataService = new MasterDataService();
        studentDao = new StudentDao();
        classRoomDao = new ClassRoomDao();

        activeYear = masterDataService.getActiveAcademicYear();
        assertNotNull(activeYear, "Tahun ajaran aktif harus ada di basis data.");

        adminUser = new User(1, "admin", "Administrator TU", "hash", Role.ADMIN, false, true);
        guruUser = new User(2, "guru1", "Guru Mapel Test", "hash", Role.GURU, false, true);
        bkUser = new User(3, "bk1", "Afrita Bachtiar", "hash", Role.GURU_BK, false, true);
        siswaUser = new User(4, "siswa1", "Siswa Test", "hash", Role.SISWA, false, true);
    }

    private Student createTestStudent(String nis, String name, int classId) {
        Student s = new Student();
        s.setNis(nis);
        s.setNisn("00" + (System.currentTimeMillis() % 100000000));
        s.setFullName(name);
        s.setGender("L");
        s.setStatus("AKTIF");
        studentDao.create(s, classId);
        return s;
    }

    @Test
    public void testRecordViolationAndPointsAccumulation() {
        long ts = System.currentTimeMillis();
        Student student = createTestStudent("NIS_D1_" + ts, "Siswa Uji Disiplin 1", 1);
        int studentId = student.getId();

        // 1. Ambil jenis pelanggaran Ringan (misal ID 1: Terlambat, 5 poin)
        ViolationType vtRingan = disciplineService.findTypeById(1);
        assertNotNull(vtRingan, "Jenis pelanggaran ID 1 harus tersedia.");
        assertEquals(5, vtRingan.getPoints());

        // 2. Ambil jenis pelanggaran Sedang (misal ID 12: Merokok / Vape, 25 poin)
        ViolationType vtSedang = disciplineService.findTypeById(12);
        assertNotNull(vtSedang, "Jenis pelanggaran ID 12 harus tersedia.");
        assertEquals(25, vtSedang.getPoints());

        // 3. Catat pelanggaran pertama (5 poin)
        Violation v1 = new Violation();
        v1.setStudentId(studentId);
        v1.setViolationTypeId(vtRingan.getId());
        v1.setIncidentDate(LocalDate.now().toString());
        v1.setIncidentTime("07:15");
        v1.setDescription("Terlambat apel pagi 20 menit");

        DisciplineService.RecordResult res1 = disciplineService.recordViolation(v1, adminUser);
        assertNotNull(res1);
        assertEquals(5, res1.getNewTotalPoints());
        assertEquals(SanctionLevel.AMAN, res1.getNewSanctionLevel());
        assertFalse(res1.isThresholdTriggered());

        // 4. Catat pelanggaran kedua (25 poin) -> Akumulasi jadi 30 poin (Ambang SP 1!)
        Violation v2 = new Violation();
        v2.setStudentId(studentId);
        v2.setViolationTypeId(vtSedang.getId());
        v2.setIncidentDate(LocalDate.now().toString());
        v2.setIncidentTime("10:00");
        v2.setDescription("Membawa rokok elektrik ke dalam kelas");

        DisciplineService.RecordResult res2 = disciplineService.recordViolation(v2, adminUser);
        assertNotNull(res2);
        assertEquals(30, res2.getNewTotalPoints());
        assertEquals(SanctionLevel.PERINGATAN_SP1, res2.getNewSanctionLevel());
        assertTrue(res2.isThresholdTriggered(), "Harus memicu ambang sanksi SP 1 saat mencapai 30 poin.");
        assertNotNull(res2.getAlertMessage());

        // 5. Cek kalkulasi poin langsung dari service
        int totalPts = disciplineService.getStudentTotalPoints(studentId, activeYear.getId());
        assertEquals(30, totalPts);
    }

    @Test
    public void testSanctionThresholdProgression() {
        assertEquals(SanctionLevel.AMAN, disciplineService.determineSanctionLevel(0));
        assertEquals(SanctionLevel.AMAN, disciplineService.determineSanctionLevel(25));
        assertEquals(SanctionLevel.PERINGATAN_SP1, disciplineService.determineSanctionLevel(30));
        assertEquals(SanctionLevel.PERINGATAN_SP1, disciplineService.determineSanctionLevel(55));
        assertEquals(SanctionLevel.PERINGATAN_SP2, disciplineService.determineSanctionLevel(60));
        assertEquals(SanctionLevel.PERINGATAN_SP2, disciplineService.determineSanctionLevel(95));
        assertEquals(SanctionLevel.PANGGILAN_ORANG_TUA, disciplineService.determineSanctionLevel(100));
        assertEquals(SanctionLevel.PANGGILAN_ORANG_TUA, disciplineService.determineSanctionLevel(150));
    }

    @Test
    public void testRejectFutureIncidentDate() {
        Student student = createTestStudent("NIS_FUT_" + System.currentTimeMillis(), "Siswa Future Date", 1);

        Violation v = new Violation();
        v.setStudentId(student.getId());
        v.setViolationTypeId(1);
        v.setIncidentDate(LocalDate.now().plusDays(1).toString()); // Tanggal Besok!
        v.setIncidentTime("08:00");

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class, () -> {
            disciplineService.recordViolation(v, adminUser);
        });
        assertTrue(ex.getMessage().contains("masa depan"));
    }

    @Test
    public void testCounselingRbacSecurityIsolation() {
        Student student = createTestStudent("NIS_CS_" + System.currentTimeMillis(), "Siswa Konseling Test", 1);

        CounselingSession cs = new CounselingSession();
        cs.setStudentId(student.getId());
        cs.setCounselorTeacherId(1);
        cs.setSessionDate(LocalDate.now().toString());
        cs.setProblemCategory("Kedisiplinan & Perilaku Sekolah");
        cs.setDiscussionSummary("Konseling penguatan komitmen tata tertib");
        cs.setActionPlan("Pendampingan harian oleh Guru BK");
        cs.setStatus(CounselingStatus.BARU);

        // 1. Eksekusi oleh SISWA -> Harus Ditolak!
        assertThrows(SecurityException.class, () -> {
            counselingService.recordSession(cs, siswaUser);
        });

        // 2. Eksekusi oleh GURU biasa -> Harus Ditolak!
        assertThrows(SecurityException.class, () -> {
            counselingService.recordSession(cs, guruUser);
        });

        // 3. Eksekusi oleh GURU_BK -> Harus Berhasil!
        int csId = counselingService.recordSession(cs, bkUser);
        assertTrue(csId > 0, "Guru BK harus berhasil menyimpan sesi konseling.");

        // 4. Pengambilan data oleh Guru BK -> Berhasil
        List<CounselingSession> list = counselingService.getSessions(student.getId(), null, null, null, bkUser);
        assertFalse(list.isEmpty());

        // 5. Pengambilan data oleh Siswa atau Guru biasa -> Ditolak!
        assertThrows(SecurityException.class, () -> {
            counselingService.getSessions(student.getId(), null, null, null, guruUser);
        });
    }

    @Test
    public void testPdfParentNoticeGeneration() throws Exception {
        Student student = createTestStudent("NIS_PDF_" + System.currentTimeMillis(), "Budi Santoso Uji PDF", 1);

        Violation v1 = new Violation();
        v1.setIncidentDate("2026-10-15");
        v1.setIncidentTime("07:15");
        v1.setViolationName("Terlambat masuk sekolah (> 15 menit)");
        v1.setPoints(5);
        v1.setSeverityLevel(SeverityLevel.RINGAN);

        Violation v2 = new Violation();
        v2.setIncidentDate("2026-10-18");
        v2.setIncidentTime("09:30");
        v2.setViolationName("Merokok atau membawa rokok konvensional / vape di lingkungan sekolah");
        v2.setPoints(25);
        v2.setSeverityLevel(SeverityLevel.SEDANG);

        File pdfOutput = new File("target/Test_Surat_Panggilan_Ortu.pdf");
        if (pdfOutput.exists()) {
            pdfOutput.delete();
        }

        PdfLetterGenerator.generateParentNoticeLetter(
                pdfOutput,
                "421.5/099/SMK-TP2/2026",
                student.getFullName(),
                student.getNis(),
                "X AKL",
                30,
                "Rabu, 21 Oktober 2026",
                "08:30 WIB",
                "Ruang Bimbingan & Konseling (BK) SMK Tanjung Priok 2",
                "Afrita Bachtiar",
                "Dina Putri Angreani",
                "Drs. H. Supriyanto, M.Pd.",
                List.of(v1, v2)
        );

        assertTrue(pdfOutput.exists(), "Berkas PDF harus berhasil dibuat.");
        assertTrue(pdfOutput.length() > 1000, "Ukuran berkas PDF harus lebih dari 1KB (memuat kop, rincian, tabel).");
        com.lowagie.text.pdf.PdfReader reader = new com.lowagie.text.pdf.PdfReader(pdfOutput.getAbsolutePath());
        assertEquals(1, reader.getNumberOfPages(), "Surat panggilan ortu PDF harus pas tepat 1 lembar.");
        reader.close();
    }

    @Test
    public void testPdfStudentWarningLetterGeneration() throws Exception {
        Student student = createTestStudent("NIS_SP_" + System.currentTimeMillis(), "Ahmad Fauzi Uji SP", 1);

        Violation v = new Violation();
        v.setIncidentDate("2026-10-18");
        v.setIncidentTime("07:20");
        v.setViolationName("Terlambat apel pagi dan seragam tidak rapi");
        v.setPoints(10);
        v.setSeverityLevel(SeverityLevel.RINGAN);

        File pdfOutput = new File("target/Test_Surat_Peringatan_1_Siswa.pdf");
        if (pdfOutput.exists()) {
            pdfOutput.delete();
        }

        PdfLetterGenerator.generateStudentWarningLetter(
                pdfOutput,
                "421.5/112/SMK-TP2-SP/2026",
                "SURAT PERINGATAN 1 (SP 1)",
                student.getFullName(),
                student.getNis(),
                "X AKL",
                30,
                "Jumat, 23 Oktober 2026",
                "Afrita Bachtiar",
                "Dina Putri Angreani",
                "Drs. H. Supriyanto, M.Pd.",
                List.of(v)
        );

        assertTrue(pdfOutput.exists(), "Berkas PDF Surat Peringatan Siswa harus berhasil dibuat.");
        assertTrue(pdfOutput.length() > 1000, "Ukuran berkas PDF harus lebih dari 1KB (memuat kop, rincian, butir janji siswa, tabel).");
        com.lowagie.text.pdf.PdfReader reader = new com.lowagie.text.pdf.PdfReader(pdfOutput.getAbsolutePath());
        assertEquals(1, reader.getNumberOfPages(), "Surat SP 1 Siswa PDF harus pas tepat 1 lembar (semua tanda tangan dalam 1 lembar).");
        reader.close();
    }

    @Test
    public void testPdfStudentWarningLetterGenerationWithManyViolationsFitsOnePage() throws Exception {
        Student student = createTestStudent("NIS_SP_MANY_" + System.currentTimeMillis(), "Rian Setiawan SP 2", 1);

        List<Violation> list = new java.util.ArrayList<>();
        for (int i = 1; i <= 6; i++) {
            Violation v = new Violation();
            v.setIncidentDate("2026-10-1" + i);
            v.setIncidentTime("07:3" + i);
            v.setViolationName("Pelanggaran tata tertib butir ke-" + i);
            v.setPoints(10);
            v.setSeverityLevel(SeverityLevel.SEDANG);
            list.add(v);
        }

        File pdfOutput = new File("target/Test_Surat_Peringatan_2_Many.pdf");
        if (pdfOutput.exists()) {
            pdfOutput.delete();
        }

        PdfLetterGenerator.generateStudentWarningLetter(
                pdfOutput,
                "421.5/125/SMK-TP2-SP/2026",
                "SURAT PERINGATAN 2 (SP 2)",
                student.getFullName(),
                student.getNis(),
                "XI RPL 1",
                60,
                "Senin, 26 Oktober 2026",
                "Afrita Bachtiar",
                "Budi Hartono, M.Kom.",
                "Drs. H. Supriyanto, M.Pd.",
                list
        );

        assertTrue(pdfOutput.exists());
        com.lowagie.text.pdf.PdfReader reader = new com.lowagie.text.pdf.PdfReader(pdfOutput.getAbsolutePath());
        assertEquals(1, reader.getNumberOfPages(), "Surat SP dengan 6 pelanggaran harus tetap pas tepat 1 lembar.");
        reader.close();
    }

    @Test
    public void testGetDisciplineSummariesReturnsActiveStudentsAndCalculatesSanctionLevel() {
        List<StudentDisciplineSummary> list = disciplineService.getDisciplineSummaries(null, 0);
        assertNotNull(list);
        assertFalse(list.isEmpty(), "Daftar ringkasan kedisiplinan siswa tidak boleh kosong.");
        for (StudentDisciplineSummary s : list) {
            assertNotNull(s.getStudentName());
            assertNotNull(s.getSanctionLevel());
            assertTrue(s.getTotalPoints() >= 0);
            assertTrue(s.getTotalViolations() >= 0);
        }
    }

    @Test
    public void testDynamicViolationTypeLifecycleAndRbac() {
        // 1. Eksekusi oleh SISWA atau GURU biasa -> Harus ditolak (SecurityException)
        ViolationType newVt = new ViolationType();
        newVt.setName("Membawa knalpot brong ke sekolah");
        newVt.setCategory("Ketertiban & Lingkungan");
        newVt.setSeverityLevel(SeverityLevel.SEDANG);
        newVt.setPoints(25);

        assertThrows(SecurityException.class, () -> disciplineService.saveType(newVt, siswaUser));
        assertThrows(SecurityException.class, () -> disciplineService.saveType(newVt, guruUser));

        // 2. Eksekusi oleh GURU_BK -> Berhasil
        int bkSavedId = disciplineService.saveType(newVt, bkUser);
        assertTrue(bkSavedId > 0, "Guru BK harus bisa menyimpan jenis pelanggaran baru.");

        // 3. Ambil dan verifikasi
        ViolationType loaded = disciplineService.findTypeById(bkSavedId);
        assertNotNull(loaded);
        assertEquals("Membawa knalpot brong ke sekolah", loaded.getName());
        assertEquals("Ketertiban & Lingkungan", loaded.getCategory());
        assertEquals(SeverityLevel.SEDANG, loaded.getSeverityLevel());
        assertEquals(25, loaded.getPoints());

        // 4. Update oleh ADMIN
        loaded.setName("Membawa kendaraan dengan knalpot brong / bising");
        loaded.setPoints(30);
        int adminUpdatedId = disciplineService.saveType(loaded, adminUser);
        assertEquals(bkSavedId, adminUpdatedId);

        ViolationType updated = disciplineService.findTypeById(bkSavedId);
        assertEquals("Membawa kendaraan dengan knalpot brong / bising", updated.getName());
        assertEquals(30, updated.getPoints());

        // 5. Validasi: Nama kosong & Poin <= 0
        ViolationType invalidVt = new ViolationType();
        invalidVt.setName("");
        invalidVt.setPoints(10);
        assertThrows(IllegalArgumentException.class, () -> disciplineService.saveType(invalidVt, adminUser));

        invalidVt.setName("Nama valid");
        invalidVt.setPoints(0);
        assertThrows(IllegalArgumentException.class, () -> disciplineService.saveType(invalidVt, adminUser));

        // 6. Hapus oleh SISWA/GURU -> Ditolak
        assertThrows(SecurityException.class, () -> disciplineService.deleteType(bkSavedId, siswaUser));
        assertThrows(SecurityException.class, () -> disciplineService.deleteType(bkSavedId, guruUser));

        // 7. Hapus oleh GURU_BK -> Berhasil
        boolean deleted = disciplineService.deleteType(bkSavedId, bkUser);
        assertTrue(deleted, "Guru BK harus berhasil menghapus master pelanggaran.");
        assertNull(disciplineService.findTypeById(bkSavedId), "Jenis pelanggaran yang dihapus tidak boleh ditemukan lagi.");
    }

    @Test
    public void testFindAllViolationsWithReporterTeacherIdIsolation() {
        Student testStudent = createTestStudent("9999" + (System.currentTimeMillis() % 10000), "Siswa Uji Isolasi Guru", 1);
        List<ViolationType> types = disciplineService.findAllTypes();
        assertFalse(types.isEmpty());
        ViolationType vt = types.get(0);

        // Catat pelanggaran dari Guru 1 (ID 1)
        Violation v1 = new Violation();
        v1.setStudentId(testStudent.getId());
        v1.setViolationTypeId(vt.getId());
        v1.setReportedByTeacherId(1);
        v1.setIncidentDate(LocalDate.now().toString());
        v1.setIncidentTime("08:00");
        v1.setDescription("Pelanggaran dicatat Guru 1");
        DisciplineService.RecordResult res1 = disciplineService.recordViolation(v1, adminUser);
        assertNotNull(res1);

        // Catat pelanggaran dari Guru 2 (ID 2)
        Violation v2 = new Violation();
        v2.setStudentId(testStudent.getId());
        v2.setViolationTypeId(vt.getId());
        v2.setReportedByTeacherId(2);
        v2.setIncidentDate(LocalDate.now().toString());
        v2.setIncidentTime("08:30");
        v2.setDescription("Pelanggaran dicatat Guru 2");
        DisciplineService.RecordResult res2 = disciplineService.recordViolation(v2, adminUser);
        assertNotNull(res2);

        // Uji query dengan filter reporterTeacherId = 1
        List<Violation> listTeacher1 = disciplineService.findAllViolations(null, testStudent.getNis(), null, null, 1);
        assertEquals(1, listTeacher1.size(), "Hanya boleh 1 pelanggaran dari Guru 1 yang muncul.");
        assertEquals("Pelanggaran dicatat Guru 1", listTeacher1.get(0).getDescription());

        // Uji query dengan filter reporterTeacherId = 2
        List<Violation> listTeacher2 = disciplineService.findAllViolations(null, testStudent.getNis(), null, null, 2);
        assertEquals(1, listTeacher2.size(), "Hanya boleh 1 pelanggaran dari Guru 2 yang muncul.");
        assertEquals("Pelanggaran dicatat Guru 2", listTeacher2.get(0).getDescription());

        // Uji query tanpa filter reporter (admin/BK/piket)
        List<Violation> listAll = disciplineService.findAllViolations(null, testStudent.getNis(), null, null, null);
        assertEquals(2, listAll.size(), "Seluruh pelanggaran harus muncul jika tanpa filter reporter.");

        // Uji query dengan teacher ID tidak valid (-1) -> harus kosong
        List<Violation> listEmpty = disciplineService.findAllViolations(null, testStudent.getNis(), null, null, -1);
        assertTrue(listEmpty.isEmpty(), "Query dengan ID guru tidak valid harus menghasilkan daftar kosong.");
    }

    @Test
    public void testRecordViolationAutomaticallyLinksCurrentUserAsReporter() {
        Student testStudent = createTestStudent("8888" + (System.currentTimeMillis() % 10000), "Siswa Uji Auto Pelapor", 1);
        List<ViolationType> types = disciplineService.findAllTypes();
        assertFalse(types.isEmpty());
        ViolationType vt = types.get(0);

        // 1. Catat pelanggaran menggunakan akun adminUser tanpa menyetel reportedByTeacherId secara manual
        Violation vAdmin = new Violation();
        vAdmin.setStudentId(testStudent.getId());
        vAdmin.setViolationTypeId(vt.getId());
        vAdmin.setIncidentDate(LocalDate.now().toString());
        vAdmin.setIncidentTime("07:45");
        vAdmin.setDescription("Pelanggaran dicatat langsung oleh akun Admin");

        DisciplineService.RecordResult resAdmin = disciplineService.recordViolation(vAdmin, adminUser);
        assertNotNull(resAdmin);
        assertEquals(adminUser.getId(), resAdmin.getViolation().getReportedByUserId());
        assertEquals("Administrator TU", resAdmin.getViolation().getReporterName());

        // 2. Catat pelanggaran menggunakan akun guru yang memiliki nama sesuai data guru di database
        List<Teacher> existingTeachers = new id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao().findAll();
        assertFalse(existingTeachers.isEmpty(), "Harus ada minimal 1 data guru di database.");
        Teacher targetTeacher = existingTeachers.get(0);
        int userIdForTeacher = (targetTeacher.getUserId() != null && targetTeacher.getUserId() > 0)
                ? targetTeacher.getUserId() : 0;

        User teacherAccount = new User(userIdForTeacher, "guru_piket_test", targetTeacher.getFullName(), "hash", Role.GURU_PIKET, false, true);
        Violation vTeacher = new Violation();
        vTeacher.setStudentId(testStudent.getId());
        vTeacher.setViolationTypeId(vt.getId());
        vTeacher.setIncidentDate(LocalDate.now().toString());
        vTeacher.setIncidentTime("08:15");
        vTeacher.setDescription("Pelanggaran dicatat langsung oleh akun Guru Piket");

        DisciplineService.RecordResult resTeacher = disciplineService.recordViolation(vTeacher, teacherAccount);
        assertNotNull(resTeacher);
        assertEquals(Integer.valueOf(targetTeacher.getId()), resTeacher.getViolation().getReportedByTeacherId(),
                "Harus otomatis terhubung ke ID guru yang sesuai dengan akun login.");
        assertEquals(targetTeacher.getFullName(), resTeacher.getViolation().getReporterName());

        // 3. Verifikasi hasil pembacaan dari database melalui DAO
        List<Violation> history = disciplineService.findViolationsByStudent(testStudent.getId(), activeYear.getId());
        assertEquals(2, history.size());
        Violation loadedTeacherViolation = history.stream()
                .filter(v -> "Pelanggaran dicatat langsung oleh akun Guru Piket".equals(v.getDescription()))
                .findFirst()
                .orElse(null);
        assertNotNull(loadedTeacherViolation);
        assertEquals(Integer.valueOf(targetTeacher.getId()), loadedTeacherViolation.getReportedByTeacherId());
        assertEquals(targetTeacher.getFullName(), loadedTeacherViolation.getReporterName());
    }
}

