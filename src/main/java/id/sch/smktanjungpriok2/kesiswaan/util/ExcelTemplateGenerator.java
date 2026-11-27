package id.sch.smktanjungpriok2.kesiswaan.util;

import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import org.apache.poi.ss.usermodel.*;
import org.apache.poi.ss.util.CellRangeAddress;
import org.apache.poi.xssf.usermodel.XSSFCellStyle;
import org.apache.poi.xssf.usermodel.XSSFColor;
import org.apache.poi.xssf.usermodel.XSSFFont;
import org.apache.poi.xssf.usermodel.XSSFWorkbook;

import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.util.List;

/**
 * Generator berkas template Microsoft Excel (.xlsx) untuk import massal Data Siswa dan Guru.
 */
public class ExcelTemplateGenerator {

    private ExcelTemplateGenerator() {
    }

    /**
     * Menghasilkan template Excel untuk import data siswa.
     */
    public static void generateStudentTemplate(File outputFile, List<ClassRoom> classes) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             OutputStream os = new FileOutputStream(outputFile)) {

            Sheet sheet = wb.createSheet("Template Data Siswa");
            Styles styles = new Styles(wb);

            String[] headers = {
                    "NIS *", "NISN", "Nama Lengkap *", "L/P *", "Nama Kelas *",
                    "Tempat Lahir", "Tanggal Lahir (YYYY-MM-DD)", "Agama", "Alamat",
                    "No. HP Siswa", "Nama Orang Tua", "No. HP Orang Tua"
            };

            // Banner & Petunjuk
            writeBanner(sheet, styles, "TEMPLATE IMPORT DATA SISWA SMK TANJUNG PRIOK 2",
                    "Petunjuk: Isi data mulai baris ke-5. Kolom bertanda (*) Wajib diisi. Kolom 'Nama Kelas' harus sesuai sheet 'Daftar Kelas'.",
                    headers.length);

            // Table Header
            writeTableHeader(sheet, styles, 3, headers);

            // Contoh Data 1 & 2
            String sampleClass1 = (classes != null && !classes.isEmpty()) ? classes.get(0).getClassName() : "X AKL 1";
            String sampleClass2 = (classes != null && classes.size() > 1) ? classes.get(1).getClassName() : sampleClass1;

            Row r4 = sheet.createRow(4);
            r4.setHeightInPoints(20f);
            setCell(r4, 0, "202401001", styles.centerCell);
            setCell(r4, 1, "0071234567", styles.centerCell);
            setCell(r4, 2, "Ahmad Fauzi (CONTOH - HAPUS JIKA TIDAK DIPERLUKAN)", styles.normalCell);
            setCell(r4, 3, "L", styles.centerCell);
            setCell(r4, 4, sampleClass1, styles.centerCell);
            setCell(r4, 5, "Jakarta", styles.normalCell);
            setCell(r4, 6, "2008-05-14", styles.centerCell);
            setCell(r4, 7, "Islam", styles.normalCell);
            setCell(r4, 8, "Jl. Warakas IV No. 12, Tanjung Priok", styles.normalCell);
            setCell(r4, 9, "081234567890", styles.normalCell);
            setCell(r4, 10, "Budi Santoso", styles.normalCell);
            setCell(r4, 11, "081298765432", styles.normalCell);

            Row r5 = sheet.createRow(5);
            r5.setHeightInPoints(20f);
            setCell(r5, 0, "202401002", styles.centerCell);
            setCell(r5, 1, "0079876543", styles.centerCell);
            setCell(r5, 2, "Siti Rahmawati (CONTOH - HAPUS JIKA TIDAK DIPERLUKAN)", styles.normalCell);
            setCell(r5, 3, "P", styles.centerCell);
            setCell(r5, 4, sampleClass2, styles.centerCell);
            setCell(r5, 5, "Jakarta", styles.normalCell);
            setCell(r5, 6, "2008-08-20", styles.centerCell);
            setCell(r5, 7, "Islam", styles.normalCell);
            setCell(r5, 8, "Jl. Kebon Bawang No. 5, Tanjung Priok", styles.normalCell);
            setCell(r5, 9, "085678901234", styles.normalCell);
            setCell(r5, 10, "Hendra Wijaya", styles.normalCell);
            setCell(r5, 11, "085612345678", styles.normalCell);

            autoFitColumns(sheet, headers.length);

            // Sheet 2: Daftar Kelas Referensi
            if (classes != null && !classes.isEmpty()) {
                Sheet refSheet = wb.createSheet("Daftar Kelas");
                String[] refHeaders = {"No", "Tingkat", "Nama Jurusan", "Nama Rombel / Kelas (Gunakan Teks Ini)"};
                writeBanner(refSheet, styles, "DAFTAR ROMBONGAN BELAJAR RESMI",
                        "Silakan copy-paste teks di kolom 'Nama Rombel / Kelas' ke sheet 'Template Data Siswa'",
                        refHeaders.length);
                writeTableHeader(refSheet, styles, 3, refHeaders);

                int refRowIdx = 4;
                int no = 1;
                for (ClassRoom c : classes) {
                    Row refRow = refSheet.createRow(refRowIdx++);
                    refRow.setHeightInPoints(20f);
                    CellStyle base = (no % 2 == 0) ? styles.zebraCell : styles.normalCell;
                    CellStyle center = (no % 2 == 0) ? styles.zebraCenterCell : styles.centerCell;

                    setCell(refRow, 0, no++, center);
                    setCell(refRow, 1, "Kelas " + c.getGradeLevel(), center);
                    setCell(refRow, 2, c.getDepartmentName() != null ? c.getDepartmentName() : "-", base);
                    setCell(refRow, 3, c.getClassName(), center);
                }
                autoFitColumns(refSheet, refHeaders.length);
            }

            wb.write(os);
        }
    }

    /**
     * Menghasilkan template Excel untuk import data guru & staf.
     */
    public static void generateTeacherTemplate(File outputFile) throws Exception {
        try (XSSFWorkbook wb = new XSSFWorkbook();
             OutputStream os = new FileOutputStream(outputFile)) {

            Sheet sheet = wb.createSheet("Template Data Guru");
            Styles styles = new Styles(wb);

            String[] headers = {
                    "NIP *", "Nama Lengkap *", "L/P *", "No. Telepon / HP", "Peran / Tugas Guru * (Guru Pengajar / Guru Piket / Guru BK)"
            };

            writeBanner(sheet, styles, "TEMPLATE IMPORT DATA GURU & STAF SMK TANJUNG PRIOK 2",
                    "Petunjuk: Isi data mulai baris ke-5. Kolom bertanda (*) Wajib diisi. Kolom 'Peran / Tugas Guru' diisi 'Guru Pengajar', 'Guru Piket', atau 'Guru BK'.",
                    headers.length);

            writeTableHeader(sheet, styles, 3, headers);

            Row r4 = sheet.createRow(4);
            r4.setHeightInPoints(20f);
            setCell(r4, 0, "198501152010011002", styles.centerCell);
            setCell(r4, 1, "Drs. Muhammad Rizky, M.Pd (CONTOH)", styles.normalCell);
            setCell(r4, 2, "L", styles.centerCell);
            setCell(r4, 3, "081234567891", styles.normalCell);
            setCell(r4, 4, "Guru Pengajar", styles.centerCell);

            Row r5 = sheet.createRow(5);
            r5.setHeightInPoints(20f);
            setCell(r5, 0, "199008222015022003", styles.centerCell);
            setCell(r5, 1, "Nurul Hidayah, S.Psi (CONTOH)", styles.normalCell);
            setCell(r5, 2, "P", styles.centerCell);
            setCell(r5, 3, "081398765432", styles.normalCell);
            setCell(r5, 4, "Guru BK", styles.centerCell);

            Row r6 = sheet.createRow(6);
            r6.setHeightInPoints(20f);
            setCell(r6, 0, "199203102018011004", styles.centerCell);
            setCell(r6, 1, "Ahmad Fauzi, S.Pd (CONTOH)", styles.normalCell);
            setCell(r6, 2, "L", styles.centerCell);
            setCell(r6, 3, "081299887766", styles.normalCell);
            setCell(r6, 4, "Guru Piket", styles.centerCell);

            autoFitColumns(sheet, headers.length);
            wb.write(os);
        }
    }

    private static void writeBanner(Sheet sheet, Styles styles, String title, String subtitle, int colSpan) {
        Row r0 = sheet.createRow(0);
        r0.setHeightInPoints(26f);
        Cell c0 = r0.createCell(0);
        c0.setCellValue(title);
        c0.setCellStyle(styles.titleStyle);
        sheet.addMergedRegion(new CellRangeAddress(0, 0, 0, colSpan - 1));

        Row r1 = sheet.createRow(1);
        r1.setHeightInPoints(18f);
        Cell c1 = r1.createCell(0);
        c1.setCellValue(subtitle);
        c1.setCellStyle(styles.subtitleStyle);
        sheet.addMergedRegion(new CellRangeAddress(1, 1, 0, colSpan - 1));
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
        cell.setCellValue(val != null ? val : "");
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
            sheet.setColumnWidth(i, Math.min(255 * 256, Math.max(width + 1200, 3500)));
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
            titleFont.setColor(new XSSFColor(new byte[]{(byte) 15, (byte) 23, (byte) 74}, null));

            titleStyle = wb.createCellStyle();
            titleStyle.setFont(titleFont);
            titleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            XSSFFont subFont = wb.createFont();
            subFont.setFontHeightInPoints((short) 9);
            subFont.setItalic(true);
            subFont.setColor(new XSSFColor(new byte[]{(byte) 100, (byte) 116, (byte) 139}, null));

            subtitleStyle = wb.createCellStyle();
            subtitleStyle.setFont(subFont);
            subtitleStyle.setVerticalAlignment(VerticalAlignment.CENTER);

            XSSFFont headerFont = wb.createFont();
            headerFont.setBold(true);
            headerFont.setFontHeightInPoints((short) 10);
            headerFont.setColor(IndexedColors.WHITE.getIndex());

            headerStyle = wb.createCellStyle();
            headerStyle.setFont(headerFont);
            headerStyle.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 30, (byte) 41, (byte) 89}, null));
            headerStyle.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            headerStyle.setAlignment(HorizontalAlignment.CENTER);
            headerStyle.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorder(headerStyle);

            XSSFFont cellFont = wb.createFont();
            cellFont.setFontHeightInPoints((short) 10);

            normalCell = wb.createCellStyle();
            normalCell.setFont(cellFont);
            normalCell.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorder(normalCell);

            zebraCell = wb.createCellStyle();
            zebraCell.setFont(cellFont);
            zebraCell.setVerticalAlignment(VerticalAlignment.CENTER);
            zebraCell.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 248, (byte) 249, (byte) 250}, null));
            zebraCell.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorder(zebraCell);

            centerCell = wb.createCellStyle();
            centerCell.setFont(cellFont);
            centerCell.setAlignment(HorizontalAlignment.CENTER);
            centerCell.setVerticalAlignment(VerticalAlignment.CENTER);
            setBorder(centerCell);

            zebraCenterCell = wb.createCellStyle();
            zebraCenterCell.setFont(cellFont);
            zebraCenterCell.setAlignment(HorizontalAlignment.CENTER);
            zebraCenterCell.setVerticalAlignment(VerticalAlignment.CENTER);
            zebraCenterCell.setFillForegroundColor(new XSSFColor(new byte[]{(byte) 248, (byte) 249, (byte) 250}, null));
            zebraCenterCell.setFillPattern(FillPatternType.SOLID_FOREGROUND);
            setBorder(zebraCenterCell);
        }

        private void setBorder(CellStyle cs) {
            cs.setBorderBottom(BorderStyle.THIN);
            cs.setBorderTop(BorderStyle.THIN);
            cs.setBorderLeft(BorderStyle.THIN);
            cs.setBorderRight(BorderStyle.THIN);
            cs.setBottomBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            cs.setTopBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            cs.setLeftBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
            cs.setRightBorderColor(IndexedColors.GREY_25_PERCENT.getIndex());
        }
    }
}
