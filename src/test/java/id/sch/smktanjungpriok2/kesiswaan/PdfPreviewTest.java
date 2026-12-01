package id.sch.smktanjungpriok2.kesiswaan;

import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.dao.UserDao;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.StudentDisciplineSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.service.ReportService;
import id.sch.smktanjungpriok2.kesiswaan.ui.report.PdfPreviewDialog;
import id.sch.smktanjungpriok2.kesiswaan.util.PdfLetterGenerator;
import id.sch.smktanjungpriok2.kesiswaan.util.PdfReportGenerator;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import java.awt.GraphicsEnvironment;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

public class PdfPreviewTest {

    private static ReportService reportService;
    private static User adminUser;

    @BeforeAll
    public static void setup() {
        DatabaseConfig.ensureDatabaseInitialized();
        reportService = new ReportService();
        adminUser = new UserDao().findByUsername("admin")
                .orElseGet(() -> new User(1, "admin", "Administrator TU", "", Role.ADMIN, false, true));
    }

    @Test
    public void testRenderPortraitLandscapeAndOfficialLetterPdfs() throws Exception {
        // 1. A4 Landscape Report (Master Students)
        List<Student> students = reportService.getMasterStudentReport(null, "AKTIF");
        File landscapePdf = Files.createTempFile("test_landscape_", ".pdf").toFile();
        try {
            PdfReportGenerator.exportMasterStudentsPdf(landscapePdf, "Semua Kelas", students);
            List<BufferedImage> pages = PdfPreviewDialog.renderPdfPages(landscapePdf, 110f);
            assertFalse(pages.isEmpty(), "Harus menghasilkan minimal 1 halaman gambar PDF.");
            BufferedImage first = pages.get(0);
            assertTrue(first.getWidth() > first.getHeight(),
                    "Laporan Master Siswa berorientasi A4 Landscape (lebar > tinggi).");
        } finally {
            Files.deleteIfExists(landscapePdf.toPath());
        }

        // 2. A4 Portrait Report (Attendance Recap)
        List<AttendanceSummary> att = reportService.getAttendanceRecapReport(
                null, LocalDate.now().getYear(), LocalDate.now().getMonthValue());
        File portraitPdf = Files.createTempFile("test_portrait_", ".pdf").toFile();
        try {
            PdfReportGenerator.exportAttendanceRecapPdf(portraitPdf, "Semua Kelas", "Desember 2026", att);
            List<BufferedImage> pages = PdfPreviewDialog.renderPdfPages(portraitPdf, 110f);
            assertFalse(pages.isEmpty());
            BufferedImage first = pages.get(0);
            assertTrue(first.getHeight() > first.getWidth(),
                    "Laporan Presensi berorientasi A4 Portrait (tinggi > lebar).");
        } finally {
            Files.deleteIfExists(portraitPdf.toPath());
        }

        // 3. Discipline Report + Dialog Instantiation & Temp File Auto-Cleanup
        List<Violation> violations = reportService.getViolationReport(adminUser, null, null, null, null);
        List<StudentDisciplineSummary> summaries = reportService.getDisciplineSummaryReport(adminUser, null, null);
        File tempDialogPdf = Files.createTempFile("test_dialog_cleanup_", ".pdf").toFile();
        PdfReportGenerator.exportViolationReportPdf(tempDialogPdf, "Semua Kelas", violations, summaries);
        assertTrue(tempDialogPdf.exists() && tempDialogPdf.length() > 0);

        if (!GraphicsEnvironment.isHeadless()) {
            PdfPreviewDialog dialog = new PdfPreviewDialog(
                    null,
                    "Laporan Kedisiplinan",
                    "Laporan_Kedisiplinan",
                    tempDialogPdf,
                    f -> {},
                    true,
                    true
            );
            assertTrue(dialog.getTotalPages() >= 1);
            dialog.dispose();
            assertFalse(tempDialogPdf.exists(),
                    "Berkas PDF sementara harus otomatis dihapus saat PdfPreviewDialog ditutup.");
        } else {
            Files.deleteIfExists(tempDialogPdf.toPath());
        }

        // 4. Official Student Warning Letter (SP 1)
        File letterPdf = Files.createTempFile("test_sp1_letter_", ".pdf").toFile();
        try {
            PdfLetterGenerator.generateStudentWarningLetter(
                    letterPdf,
                    "001/BK/SMK-TP2/XII/2026",
                    "SURAT PERINGATAN 1 (SP 1)",
                    "Ahmad Siswa Uji",
                    "2026001",
                    "X RPL 1",
                    35,
                    "Senin, 7 Desember 2026",
                    "Guru BK",
                    "Wali Kelas",
                    "Kepala Sekolah",
                    violations
            );
            List<BufferedImage> letterPages = PdfPreviewDialog.renderPdfPages(letterPdf, 110f);
            assertFalse(letterPages.isEmpty());
        } finally {
            Files.deleteIfExists(letterPdf.toPath());
        }
    }
}
