package id.sch.smktanjungpriok2.kesiswaan.util;

import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.CounselingDetailItem;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.StudentDisciplineSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.service.ReportService.CounselingCategoryStat;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.util.List;

/**
 * Generator laporan eksekutif format Microsoft Excel (.xlsx) menggunakan Apache POI.
 */
public class ExcelReportGenerator {

    private ExcelReportGenerator() {
    }

    /**
     * 1. Ekspor Excel Laporan Induk Data Siswa (LAP-02).
     */
    public static void exportMasterStudents(File outputFile, String filterSummary, List<Student> students) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             OutputStream os = new FileOutputStream(outputFile)) {

            Sheet sheet = wb.createSheet("Data Induk Siswa");
            Styles styles = new Styles(wb);

            String[] headers = {"No", "NIS", "NISN", "Nama Lengkap Siswa", "L/P", "Kelas", "Tempat, Tgl Lahir", "Agama", "Nama Orang Tua", "No. HP Ortu", "Status"};
            int startRow = writeBanner(sheet, styles, "LAPORAN INDUK DATA KESISWAAN SMK TANJUNG PRIOK 2", filterSummary, headers.length);
            writeTableHeader(sheet, styles, startRow, headers);

            int rowIdx = startRow + 1;
            int no = 1;
            for (Student s : students) {
                Row r = sheet.createRow(rowIdx);
                r.setHeightInPoints(20f);
                CellStyle base = (no % 2 == 0) ? styles.zebraCell : styles.normalCell;
                CellStyle center = (no % 2 == 0) ? styles.zebraCenterCell : styles.centerCell;

                String ttl = (s.getBirthPlace() != null ? s.getBirthPlace() : "-")
                        + (s.getBirthDate() != null && !s.getBirthDate().isBlank() ? ", " + s.getBirthDate() : "");

                setCell(r, 0, no++, center);
                setCell(r, 1, s.getNis(), center);
                setCell(r, 2, s.getNisn() != null ? s.getNisn() : "-", center);
                setCell(r, 3, s.getFullName(), base);
                setCell(r, 4, s.getGender(), center);
                setCell(r, 5, s.getCurrentClassName() != null ? s.getCurrentClassName() : "-", center);
                setCell(r, 6, ttl, base);
                setCell(r, 7, s.getReligion() != null ? s.getReligion() : "-", center);
                setCell(r, 8, s.getParentName() != null ? s.getParentName() : "-", base);
                setCell(r, 9, s.getParentPhone() != null ? s.getParentPhone() : "-", center);
                setCell(r, 10, s.getStatus() != null ? s.getStatus() : "AKTIF", center);
                rowIdx++;
            }

            autoFitColumns(sheet, headers.length);
            wb.write(os);
        }
    }

    /**
     * 2. Ekspor Excel Laporan Rekapitulasi Presensi (LAP-03).
     */
    public static void exportAttendanceRecap(File outputFile, String className, String periodLabel, List<AttendanceSummary> summaries) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             OutputStream os = new FileOutputStream(outputFile)) {

            Sheet sheet = wb.createSheet("Rekap Presensi");
            Styles styles = new Styles(wb);

            String[] headers = {"No", "NIS", "Nama Siswa", "Hadir (H)", "Sakit (S)", "Izin (I)", "Alpa (A)", "Total Hari", "% Kehadiran", "Keterangan"};
            String sub = "Rombel Kelas: " + (className != null ? className : "Semua Kelas") + "  |  Periode: " + periodLabel;
            int startRow = writeBanner(sheet, styles, "LAPORAN REKAPITULASI PRESENSI SISWA SMK TANJUNG PRIOK 2", sub, headers.length);
            writeTableHeader(sheet, styles, startRow, headers);

            int rowIdx = startRow + 1;
            int no = 1;
            for (AttendanceSummary s : summaries) {
                Row r = sheet.createRow(rowIdx);
                r.setHeightInPoints(20f);
                CellStyle base = (no % 2 == 0) ? styles.zebraCell : styles.normalCell;
                CellStyle center = (no % 2 == 0) ? styles.zebraCenterCell : styles.centerCell;

                String pct = String.format("%.1f%%", s.getAttendancePercentage());
                String note = s.isAlpaWarning() ? "PERHATIAN (Alpa/Kehadiran Kritis)" : "Normal";

                setCell(r, 0, no++, center);
                setCell(r, 1, s.getStudentNis(), center);
                setCell(r, 2, s.getStudentName(), base);
                setCell(r, 3, s.getHadir(), center);
                setCell(r, 4, s.getSakit(), center);
                setCell(r, 5, s.getIzin(), center);
                setCell(r, 6, s.getAlpa(), center);
                setCell(r, 7, s.getTotalRecorded(), center);
                setCell(r, 8, pct, center);
                setCell(r, 9, note, base);
                rowIdx++;
            }

            autoFitColumns(sheet, headers.length);
            wb.write(os);
        }
    }

    /**
     * 3. Ekspor Excel Laporan Kedisiplinan, Poin & Sanksi (LAP-04).
     */
    public static void exportViolationReport(File outputFile,
                                             String filterSummary,
                                             List<Violation> violations,
                                             List<StudentDisciplineSummary> summaries) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             OutputStream os = new FileOutputStream(outputFile)) {

            Styles styles = new Styles(wb);

            // Sheet 1: Riwayat Pelanggaran
            Sheet sheet1 = wb.createSheet("Riwayat Pelanggaran");
            String[] headers1 = {"No", "Tanggal", "Waktu", "NIS", "Nama Siswa", "Kelas", "Jenis Pelanggaran", "Tingkat", "Poin", "Guru Pelapor", "Status Sanksi"};
            int startRow1 = writeBanner(sheet1, styles, "LAPORAN BUKU KENDALI PELANGGARAN SISWA SMK TANJUNG PRIOK 2", filterSummary, headers1.length);
            writeTableHeader(sheet1, styles, startRow1, headers1);

            int rIdx1 = startRow1 + 1;
            int no1 = 1;
            for (Violation v : violations) {
                Row r = sheet1.createRow(rIdx1++);
                r.setHeightInPoints(20f);
                CellStyle base = (no1 % 2 == 0) ? styles.zebraCell : styles.normalCell;
                CellStyle center = (no1 % 2 == 0) ? styles.zebraCenterCell : styles.centerCell;

                setCell(r, 0, no1++, center);
                setCell(r, 1, v.getIncidentDate(), center);
                setCell(r, 2, v.getIncidentTime(), center);
                setCell(r, 3, v.getStudentNis(), center);
                setCell(r, 4, v.getStudentName(), base);
                setCell(r, 5, v.getClassName(), center);
                setCell(r, 6, v.getViolationName(), base);
                setCell(r, 7, v.getSeverityLevel() != null ? v.getSeverityLevel().getDisplayName() : "-", center);
                setCell(r, 8, v.getPoints(), center);
                setCell(r, 9, v.getReporterName(), base);
                setCell(r, 10, v.getSanctionStatus() != null ? v.getSanctionStatus().getDisplayName() : "-", center);
            }
            autoFitColumns(sheet1, headers1.length);

            // Sheet 2: Rekap Saldo Poin & Ambang Sanksi
            if (summaries != null) {
                Sheet sheet2 = wb.createSheet("Saldo Poin & Sanksi");
                String[] headers2 = {"No", "NIS", "Nama Siswa", "Kelas", "Jumlah Pelanggaran", "Total Akumulasi Poin", "Status Ambang Sanksi", "Kejadian Terakhir"};
                int startRow2 = writeBanner(sheet2, styles, "REKAPITULASI SALDO POIN & AMBANG SANKSI SISWA", filterSummary, headers2.length);
                writeTableHeader(sheet2, styles, startRow2, headers2);

                int rIdx2 = startRow2 + 1;
                int no2 = 1;
                for (StudentDisciplineSummary s : summaries) {
                    Row r = sheet2.createRow(rIdx2++);
                    r.setHeightInPoints(20f);
                    CellStyle base = (no2 % 2 == 0) ? styles.zebraCell : styles.normalCell;
                    CellStyle center = (no2 % 2 == 0) ? styles.zebraCenterCell : styles.centerCell;

                    setCell(r, 0, no2++, center);
                    setCell(r, 1, s.getNis(), center);
                    setCell(r, 2, s.getStudentName(), base);
                    setCell(r, 3, s.getClassName(), center);
                    setCell(r, 4, s.getTotalViolations(), center);
                    setCell(r, 5, s.getTotalPoints(), center);
                    setCell(r, 6, s.getSanctionLevel() != null ? s.getSanctionLevel().getDisplayName() : "Aman", center);
                    setCell(r, 7, s.getLastIncidentDate() != null ? s.getLastIncidentDate() : "-", center);
                }
                autoFitColumns(sheet2, headers2.length);
            }

            wb.write(os);
        }
    }

    /**
     * 4. Ekspor Excel Laporan Statistik Kasus Bimbingan Konseling (LAP-05).
     */
    public static void exportCounselingStats(File outputFile, String periodLabel, List<CounselingCategoryStat> stats) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             OutputStream os = new FileOutputStream(outputFile)) {

            Sheet sheet = wb.createSheet("Statistik BK");
            Styles styles = new Styles(wb);

            String[] headers = {"No", "Kategori Permasalahan Konseling", "Total Kasus", "Kasus Baru", "Dalam Pendampingan", "Terselesaikan"};
            int startRow = writeBanner(sheet, styles, "LAPORAN STATISTIK LAYANAN BIMBINGAN KONSELING (BK)", "Periode: " + periodLabel + " (Ringkasan Non-Rahasia)", headers.length);
            writeTableHeader(sheet, styles, startRow, headers);

            int rowIdx = startRow + 1;
            int no = 1;
            for (CounselingCategoryStat st : stats) {
                Row r = sheet.createRow(rowIdx++);
                r.setHeightInPoints(20f);
                CellStyle base = (no % 2 == 0) ? styles.zebraCell : styles.normalCell;
                CellStyle center = (no % 2 == 0) ? styles.zebraCenterCell : styles.centerCell;

                setCell(r, 0, no++, center);
                setCell(r, 1, st.getCategory(), base);
                setCell(r, 2, st.getTotalCases(), center);
                setCell(r, 3, st.getNewCount(), center);
                setCell(r, 4, st.getInProgressCount(), center);
                setCell(r, 5, st.getResolvedCount(), center);
            }

            autoFitColumns(sheet, headers.length);
            wb.write(os);
        }
    }

    /**
     * 4b. Laporan Spreadsheet Excel Detail Kasus Bimbingan Konseling & Pelanggaran Siswa (LAP-05B).
     */
    public static void exportCounselingDetailExcel(File outputFile, String filterSummary, List<CounselingDetailItem> items) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             OutputStream os = new FileOutputStream(outputFile)) {

            Sheet sheet = wb.createSheet("Detail Kasus BK");
            Styles styles = new Styles(wb);

            String[] headers = {
                    "No", "Tanggal Kasus/Sesi", "NIS", "Nama Siswa", "Kelas",
                    "Kategori Pelanggaran", "Pelanggaran / Masalah Konseling", "Poin", "Konselor / Penangan", "Status Penanganan"
            };
            int startRow = writeBanner(sheet, styles, "LAPORAN DETAIL KASUS KEDISIPLINAN & BIMBINGAN KONSELING SISWA", filterSummary, headers.length);
            writeTableHeader(sheet, styles, startRow, headers);

            int rowIdx = startRow + 1;
            int no = 1;
            for (CounselingDetailItem it : items) {
                Row r = sheet.createRow(rowIdx++);
                r.setHeightInPoints(20f);
                CellStyle base = (no % 2 == 0) ? styles.zebraCell : styles.normalCell;
                CellStyle center = (no % 2 == 0) ? styles.zebraCenterCell : styles.centerCell;

                setCell(r, 0, no++, center);
                setCell(r, 1, it.getEventDate(), center);
                setCell(r, 2, it.getStudentNis(), center);
                setCell(r, 3, it.getStudentName(), base);
                setCell(r, 4, it.getClassName(), center);
                setCell(r, 5, it.getViolationCategory(), base);
                setCell(r, 6, it.getViolationName(), base);
                setCell(r, 7, it.getPoints(), center);
                setCell(r, 8, it.getCounselorOrReporter(), base);
                setCell(r, 9, it.getStatus(), center);
            }

            autoFitColumns(sheet, headers.length);
            wb.write(os);
        }
    }

    /**
     * 5. Ekspor Excel Laporan Rekapitulasi Aspirasi dan Usulan Sekolah (LAP-06).
     * Khusus Administrator dan Kepala Sekolah.
     */
    public static void exportFeedbackReport(File outputFile, String filterSummary, List<Feedback> feedbacks) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             OutputStream os = new FileOutputStream(outputFile)) {

            Sheet sheet = wb.createSheet("Rekapitulasi Aspirasi");
            Styles styles = new Styles(wb);

            String[] headers = {
                    "No", "Waktu Kirim", "Tipe Pengirim", "NIS/NIP", "Nama Pengirim", "Kelas / Peran",
                    "Kategori Usulan", "Subjek Usulan", "Uraian Aspirasi", "Status",
                    "Jumlah Balasan", "Balasan Terakhir", "Nama Penanggap"
            };
            int startRow = writeBanner(sheet, styles, "LAPORAN REKAPITULASI ASPIRASI & USULAN SEKOLAH SMK TANJUNG PRIOK 2", filterSummary, headers.length);
            writeTableHeader(sheet, styles, startRow, headers);

            int rowIdx = startRow + 1;
            int no = 1;
            for (Feedback f : feedbacks) {
                Row r = sheet.createRow(rowIdx++);
                r.setHeightInPoints(20f);
                CellStyle base = (no % 2 == 0) ? styles.zebraCell : styles.normalCell;
                CellStyle center = (no % 2 == 0) ? styles.zebraCenterCell : styles.centerCell;

                String typeStr = f.isStudentSender() ? "SISWA" : "GURU / STAF";
                String idNumber = f.isStudentSender()
                        ? (f.getStudentNis() != null ? f.getStudentNis() : "-")
                        : (f.getSenderIdentityNumber() != null ? f.getSenderIdentityNumber() : "-");
                String displayName = f.isStudentSender()
                        ? (f.getStudentName() != null ? f.getStudentName() : "-")
                        : (f.getSenderDisplayName() != null ? f.getSenderDisplayName() : "-");
                String classOrRole = f.isStudentSender()
                        ? (f.getClassName() != null ? f.getClassName() : "-")
                        : (f.getSenderRole() != null ? f.getSenderRole() : "GURU");

                setCell(r, 0, no++, center);
                setCell(r, 1, f.getCreatedAt() != null ? f.getCreatedAt() : "-", center);
                setCell(r, 2, typeStr, center);
                setCell(r, 3, idNumber, center);
                setCell(r, 4, displayName, base);
                setCell(r, 5, classOrRole, center);
                setCell(r, 6, f.getCategoryName() != null ? f.getCategoryName() : "-", base);
                setCell(r, 7, f.getSubject() != null ? f.getSubject() : "-", base);
                setCell(r, 8, f.getContent() != null ? f.getContent() : "-", base);
                setCell(r, 9, f.getStatus() != null ? f.getStatus().name() : "-", center);
                setCell(r, 10, f.getResponseCount(), center);
                setCell(r, 11, f.getLatestResponseText() != null ? f.getLatestResponseText() : "-", base);
                setCell(r, 12, f.getLatestResponderName() != null ? f.getLatestResponderName() : "-", base);
            }

            autoFitColumns(sheet, headers.length);
            wb.write(os);
        }
    }

    private static int writeBanner(Sheet sheet, Styles styles, String title, String subtitle, int colSpan) {
        Row r0 = sheet.createRow(0);
        r0.setHeightInPoints(24f);
        Cell c0 = r0.createCell(0);
        c0.setCellValue(title);
        c0.setCellStyle(styles.titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, colSpan - 1));

        Row r1 = sheet.createRow(1);
        r1.setHeightInPoints(18f);
        Cell c1 = r1.createCell(0);
        c1.setCellValue((subtitle != null ? subtitle : "") + "  |  Dicetak: " + LocalDate.now());
        c1.setCellStyle(styles.subtitleStyle);
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, colSpan - 1));

        return 3;
    }

    private static void writeTableHeader(Sheet sheet, Styles styles, int rowIdx, String[] headers) {
        Row headerRow = sheet.createRow(rowIdx);
        headerRow.setHeightInPoints(25f);
        for (int i = 0; i < headers.length; i++) {
            Cell cell = headerRow.createCell(i);
            cell.setCellValue(headers[i]);
            cell.setCellStyle(styles.headerStyle);
        }
    }

    private static void setCell(Row row, int col, String val, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(val != null ? val : "-");
        cell.setCellStyle(style);
    }

    private static void setCell(Row row, int col, int val, CellStyle style) {
        Cell cell = row.createCell(col);
        cell.setCellValue(val);
        cell.setCellStyle(style);
    }

    private static void autoFitColumns(Sheet sheet, int colCount) {
        for (int i = 0; i < colCount; i++) {
            sheet.autoSizeColumn(i);
            int width = sheet.getColumnWidth(i);
            sheet.setColumnWidth(i, Math.min(255 * 256, width + 1024));
        }
    }

    private static class Styles {
        final XSSFCellStyle titleStyle;
        final XSSFCellStyle subtitleStyle;
        final XSSFCellStyle headerStyle;
        final XSSFCellStyle normalCell;
        final XSSFCellStyle zebraCell;
        final XSSFCellStyle centerCell;
        final XSSFCellStyle zebraCenterCell;

        Styles(XSSFWorkbook wb) {
            XSSFFont titleFont = wb.createFont();
            titleFont.setBold(true);
            titleFont.setFontHeightInPoints((short) 13);

            titleStyle = wb.createCellStyle();
            titleStyle.setFont(titleFont);

            XSSFFont subFont = wb.createFont();
            subFont.setFontHeightInPoints((short) 10);
            subtitleStyle = wb.createCellStyle();
            subtitleStyle.setFont(subFont);

            XSSFFont headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            headerStyle = wb.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 15, (byte) 23, (byte) 74}, null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            applyBorders(headerStyle);

            normalCell = wb.createCellStyle();
            normalCell.setVerticalAlignment(VerticalAlignment.CENTER);
            applyBorders(normalCell);

            zebraCell = wb.createCellStyle();
            zebraCell.setVerticalAlignment(VerticalAlignment.CENTER);
            zebraCell.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 248, (byte) 250, (byte) 252}, null));
            zebraCell.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            applyBorders(zebraCell);

            centerCell = wb.createCellStyle();
            centerCell.cloneStyleFrom(normalCell);
            centerCell.setAlignment(HorizontalAlignment.CENTER);

            zebraCenterCell = wb.createCellStyle();
            zebraCenterCell.cloneStyleFrom(zebraCell);
            zebraCenterCell.setAlignment(HorizontalAlignment.CENTER);
        }

        private static void applyBorders(CellStyle style) {
            style.setBorderTop(BorderStyle.THIN);
            style.setBorderBottom(BorderStyle.THIN);
            style.setBorderLeft(BorderStyle.THIN);
            style.setBorderRight(BorderStyle.THIN);
            style.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            style.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        }
    }
}
