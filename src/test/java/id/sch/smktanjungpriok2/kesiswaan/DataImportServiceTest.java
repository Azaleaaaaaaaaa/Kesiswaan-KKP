package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.UserDao;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportExecutionSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportPreviewResult;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.ImportStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.StudentImportRow;
import id.sch.smktanjungpriok2.kesiswaan.model.importdata.TeacherImportRow;
import id.sch.smktanjungpriok2.kesiswaan.service.DataImportService;
import id.sch.smktanjungpriok2.kesiswaan.util.ExcelTemplateGenerator;
import org.apache.poi.ss.usermodel.Row;
import org.apache.poi.ss.usermodel.Sheet;
import org.apache.poi.ss.usermodel.Workbook;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.io.File;
import java.io.FileOutputStream;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class DataImportServiceTest {

    private DataImportService importService;
    private StudentDao studentDao;
    private TeacherDao teacherDao;
    private UserDao userDao;
    private ClassRoomDao classRoomDao;

    @BeforeEach
    public void setUp() {
        importService = new DataImportService();
        studentDao = new StudentDao();
        teacherDao = new TeacherDao();
        userDao = new UserDao();
        classRoomDao = new ClassRoomDao();
        cleanupTestData();
    }

    @AfterEach
    public void tearDown() {
        cleanupTestData();
    }

    private void cleanupTestData() {
        try (Connection conn = DatabaseConfig.getConnection()) {
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM class_enrollments WHERE student_id IN (SELECT id FROM students WHERE nis LIKE 'TEST_NIS_%')")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM students WHERE nis LIKE 'TEST_NIS_%'")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM teachers WHERE nip LIKE 'TEST_NIP_%'")) {
                ps.executeUpdate();
            }
            try (PreparedStatement ps = conn.prepareStatement("DELETE FROM users WHERE username LIKE 'TEST_NIS_%' OR username LIKE 'TEST_NIP_%'")) {
                ps.executeUpdate();
            }
        } catch (Exception ignored) {
        }
    }

    @Test
    public void testGenerateStudentAndTeacherTemplates() throws Exception {
        List<ClassRoom> classes = classRoomDao.findAll();
        File studentFile = File.createTempFile("test_student_template_", ".xlsx");
        studentFile.deleteOnExit();

        ExcelTemplateGenerator.generateStudentTemplate(studentFile, classes);
        assertTrue(studentFile.exists());
        assertTrue(studentFile.length() > 0);

        File teacherFile = File.createTempFile("test_teacher_template_", ".xlsx");
        teacherFile.deleteOnExit();

        ExcelTemplateGenerator.generateTeacherTemplate(teacherFile);
        assertTrue(teacherFile.exists());
        assertTrue(teacherFile.length() > 0);

        // Preview berkas template: baris contoh bertanda "(CONTOH" otomatis ditandai error
        ImportPreviewResult<StudentImportRow> studentPreview = importService.previewStudentImport(studentFile);
        assertEquals(2, studentPreview.getTotalRows());
        assertEquals(2, studentPreview.getErrorCount());
        assertTrue(studentPreview.getRows().get(0).getValidationMessage().contains("contoh"));

        ImportPreviewResult<TeacherImportRow> teacherPreview = importService.previewTeacherImport(teacherFile);
        assertEquals(3, teacherPreview.getTotalRows());
        assertEquals(3, teacherPreview.getErrorCount());
        assertTrue(teacherPreview.getRows().get(0).getValidationMessage().contains("contoh"));
    }

    @Test
    public void testStudentImportExecutionAndAutoAccountCreation() throws Exception {
        List<ClassRoom> classes = classRoomDao.findAll();
        assertFalse(classes.isEmpty(), "Harus ada minimal satu kelas terdaftar");
        String testClassName = classes.get(0).getClassName();

        File excelFile = File.createTempFile("test_student_data_", ".xlsx");
        excelFile.deleteOnExit();

        try (Workbook wb = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(excelFile)) {
            Sheet sheet = wb.createSheet("Siswa");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("NIS *");
            header.createCell(1).setCellValue("NISN");
            header.createCell(2).setCellValue("Nama Lengkap *");
            header.createCell(3).setCellValue("L/P *");
            header.createCell(4).setCellValue("Nama Kelas *");
            header.createCell(5).setCellValue("Tempat Lahir");
            header.createCell(6).setCellValue("Tanggal Lahir");
            header.createCell(7).setCellValue("Agama");
            header.createCell(8).setCellValue("Alamat");
            header.createCell(9).setCellValue("No. HP Siswa");
            header.createCell(10).setCellValue("Nama Orang Tua");
            header.createCell(11).setCellValue("No. HP Ortu");

            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue("TEST_NIS_01");
            r1.createCell(1).setCellValue("0081234567");
            r1.createCell(2).setCellValue("Budi Santoso Uji");
            r1.createCell(3).setCellValue("L");
            r1.createCell(4).setCellValue(testClassName);
            r1.createCell(5).setCellValue("Jakarta");
            r1.createCell(6).setCellValue("2008-01-15");
            r1.createCell(7).setCellValue("Islam");
            r1.createCell(8).setCellValue("Jl. Marunda No. 10");
            r1.createCell(9).setCellValue("081234567801");
            r1.createCell(10).setCellValue("Santoso");
            r1.createCell(11).setCellValue("081234567802");

            Row r2 = sheet.createRow(2);
            r2.createCell(0).setCellValue("TEST_NIS_02");
            r2.createCell(1).setCellValue("0081234568");
            r2.createCell(2).setCellValue("Dewi Lestari Uji");
            r2.createCell(3).setCellValue("P");
            r2.createCell(4).setCellValue(testClassName);
            r2.createCell(5).setCellValue("Jakarta");
            r2.createCell(6).setCellValue("2008-02-20");
            r2.createCell(7).setCellValue("Islam");
            r2.createCell(8).setCellValue("Jl. Cilincing No. 15");
            r2.createCell(9).setCellValue("081234567803");
            r2.createCell(10).setCellValue("Lestari");
            r2.createCell(11).setCellValue("081234567804");

            wb.write(fos);
        }

        // 1. Preview
        ImportPreviewResult<StudentImportRow> preview = importService.previewStudentImport(excelFile);
        assertEquals(2, preview.getTotalRows());
        assertEquals(2, preview.getValidCount());
        assertEquals(0, preview.getDuplicateCount());
        assertEquals(0, preview.getErrorCount());

        // 2. Eksekusi import dengan auto-create accounts
        ImportExecutionSummary summary = importService.executeStudentImport(preview.getRows(), false, true);
        assertTrue(summary.isSuccess());
        assertEquals(2, summary.getInsertedCount());
        assertEquals(0, summary.getUpdatedCount());
        assertEquals(2, summary.getUserAccountsCreated());

        // 3. Verifikasi data di database
        Student s1 = studentDao.findByNis("TEST_NIS_01");
        assertNotNull(s1);
        assertEquals("Budi Santoso Uji", s1.getFullName());
        assertEquals("L", s1.getGender());
        assertEquals("081234567801", s1.getPhoneNumber(), "Nomor HP siswa harus ter-import");
        assertEquals("Santoso", s1.getParentName(), "Nama orang tua harus ter-import");
        assertEquals("081234567802", s1.getParentPhone(), "Nomor HP orang tua harus ter-import");
        assertNotNull(s1.getUserId(), "Student user_id harus terisi oleh auto-generate");

        Student s2 = studentDao.findByNis("TEST_NIS_02");
        assertNotNull(s2);
        assertEquals("Dewi Lestari Uji", s2.getFullName());
        assertEquals("081234567803", s2.getPhoneNumber(), "Nomor HP siswa 2 harus ter-import");
        assertEquals("Lestari", s2.getParentName(), "Nama orang tua siswa 2 harus ter-import");
        assertEquals("081234567804", s2.getParentPhone(), "Nomor HP orang tua siswa 2 harus ter-import");

        User u1 = userDao.findById(s1.getUserId()).orElse(null);
        assertNotNull(u1);
        assertEquals("TEST_NIS_01", u1.getUsername());
        assertEquals(Role.SISWA, u1.getRole());
        assertTrue(BCrypt.checkpw("TEST_NIS_01", u1.getPasswordHash()), "Password default harus sesuai NIS");

        // 4. Verifikasi deteksi duplikat saat import ulang
        ImportPreviewResult<StudentImportRow> preview2 = importService.previewStudentImport(excelFile);
        assertEquals(2, preview2.getTotalRows());
        assertEquals(0, preview2.getValidCount());
        assertEquals(2, preview2.getDuplicateCount());

        // Eksekusi lewati (skip) duplikat
        ImportExecutionSummary summarySkip = importService.executeStudentImport(preview2.getRows(), false, true);
        assertEquals(0, summarySkip.getInsertedCount());
        assertEquals(0, summarySkip.getUpdatedCount());
        assertEquals(2, summarySkip.getSkippedCount());

        // Eksekusi update duplikat
        ImportExecutionSummary summaryUpdate = importService.executeStudentImport(preview2.getRows(), true, true);
        assertEquals(0, summaryUpdate.getInsertedCount());
        assertEquals(2, summaryUpdate.getUpdatedCount());
        assertEquals(0, summaryUpdate.getSkippedCount());
    }

    @Test
    public void testTeacherImportExecutionAndAutoAccountCreation() throws Exception {
        File excelFile = File.createTempFile("test_teacher_data_", ".xlsx");
        excelFile.deleteOnExit();

        try (Workbook wb = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(excelFile)) {
            Sheet sheet = wb.createSheet("Guru");
            Row header = sheet.createRow(0);
            header.createCell(0).setCellValue("NIP *");
            header.createCell(1).setCellValue("Nama Lengkap *");
            header.createCell(2).setCellValue("L/P *");
            header.createCell(3).setCellValue("No. Telepon / HP");
            header.createCell(4).setCellValue("Guru BK? (Ya / Tidak) *");

            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue("TEST_NIP_01");
            r1.createCell(1).setCellValue("Hendra Pratama, S.Kom");
            r1.createCell(2).setCellValue("L");
            r1.createCell(3).setCellValue("081234567899");
            r1.createCell(4).setCellValue("Tidak");

            Row r2 = sheet.createRow(2);
            r2.createCell(0).setCellValue("TEST_NIP_02");
            r2.createCell(1).setCellValue("Siti Aminah, S.Pd");
            r2.createCell(2).setCellValue("P");
            r2.createCell(3).setCellValue("081234567888");
            r2.createCell(4).setCellValue("Ya");

            Row r3 = sheet.createRow(3);
            r3.createCell(0).setCellValue("TEST_NIP_03");
            r3.createCell(1).setCellValue("Ahmad Fauzi Piket, S.Pd");
            r3.createCell(2).setCellValue("L");
            r3.createCell(3).setCellValue("081234567777");
            r3.createCell(4).setCellValue("Guru Piket");

            wb.write(fos);
        }

        ImportPreviewResult<TeacherImportRow> preview = importService.previewTeacherImport(excelFile);
        assertEquals(3, preview.getTotalRows());
        assertEquals(3, preview.getValidCount());

        ImportExecutionSummary summary = importService.executeTeacherImport(preview.getRows(), false, true);
        assertTrue(summary.isSuccess());
        assertEquals(3, summary.getInsertedCount());
        assertEquals(3, summary.getUserAccountsCreated());

        // Verifikasi Guru Pengajar
        Teacher t1 = teacherDao.findByNip("TEST_NIP_01");
        assertNotNull(t1);
        assertEquals("Hendra Pratama, S.Kom", t1.getFullName());
        assertFalse(t1.isCounselor());
        assertNotNull(t1.getUserId());

        User u1 = userDao.findById(t1.getUserId()).orElse(null);
        assertNotNull(u1);
        assertEquals(Role.GURU, u1.getRole());
        assertEquals("Hendra Pratama, S.Kom", u1.getFullName());

        // Verifikasi Guru BK
        Teacher t2 = teacherDao.findByNip("TEST_NIP_02");
        assertNotNull(t2);
        assertEquals("Siti Aminah, S.Pd", t2.getFullName());
        assertTrue(t2.isCounselor());
        assertNotNull(t2.getUserId());

        User u2 = userDao.findById(t2.getUserId()).orElse(null);
        assertNotNull(u2);
        assertEquals(Role.GURU_BK, u2.getRole());
        assertEquals("Siti Aminah, S.Pd", u2.getFullName());

        // Verifikasi Guru Piket
        Teacher t3 = teacherDao.findByNip("TEST_NIP_03");
        assertNotNull(t3);
        assertEquals("Ahmad Fauzi Piket, S.Pd", t3.getFullName());
        assertFalse(t3.isCounselor());
        assertNotNull(t3.getUserId());

        User u3 = userDao.findById(t3.getUserId()).orElse(null);
        assertNotNull(u3);
        assertEquals(Role.GURU_PIKET, u3.getRole());
        assertEquals("Ahmad Fauzi Piket, S.Pd", u3.getFullName());
    }

    @Test
    public void testStudentImportHeaderVariations() throws Exception {
        List<ClassRoom> classes = classRoomDao.findAll();
        String testClassName = classes.get(0).getClassName();

        File excelFile = File.createTempFile("test_student_headers_", ".xlsx");
        excelFile.deleteOnExit();

        try (Workbook wb = new XSSFWorkbook();
             FileOutputStream fos = new FileOutputStream(excelFile)) {
            Sheet sheet = wb.createSheet("Siswa");
            Row header = sheet.createRow(0);
            // Menggunakan variasi nama header seperti "No. HP", "Nama Ortu", "HP Ortu"
            header.createCell(0).setCellValue("NIS");
            header.createCell(1).setCellValue("Nama Siswa");
            header.createCell(2).setCellValue("Jenis Kelamin");
            header.createCell(3).setCellValue("Kelas");
            header.createCell(4).setCellValue("No. HP");
            header.createCell(5).setCellValue("Nama Ortu");
            header.createCell(6).setCellValue("HP Ortu");

            Row r1 = sheet.createRow(1);
            r1.createCell(0).setCellValue("TEST_NIS_03");
            r1.createCell(1).setCellValue("Rizki Pratama Uji");
            r1.createCell(2).setCellValue("Laki-Laki");
            r1.createCell(3).setCellValue(testClassName);
            r1.createCell(4).setCellValue("087711223344");
            r1.createCell(5).setCellValue("Ayah Rizki");
            r1.createCell(6).setCellValue("087799887766");

            wb.write(fos);
        }

        ImportPreviewResult<StudentImportRow> preview = importService.previewStudentImport(excelFile);
        assertEquals(1, preview.getTotalRows());
        assertEquals(1, preview.getValidCount());
        StudentImportRow row = preview.getRows().get(0);
        assertEquals("087711223344", row.getPhoneNumber());
        assertEquals("Ayah Rizki", row.getParentName());
        assertEquals("087799887766", row.getParentPhone());

        ImportExecutionSummary summary = importService.executeStudentImport(preview.getRows(), false, false);
        assertTrue(summary.isSuccess());

        Student s3 = studentDao.findByNis("TEST_NIS_03");
        assertNotNull(s3);
        assertEquals("087711223344", s3.getPhoneNumber());
        assertEquals("Ayah Rizki", s3.getParentName());
        assertEquals("087799887766", s3.getParentPhone());
    }
}
