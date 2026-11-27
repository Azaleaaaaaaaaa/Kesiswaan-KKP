package id.sch.smktanjungpriok2.kesiswaan.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.CounselingDetailItem;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.StudentDisciplineSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.service.ReportService.CounselingCategoryStat;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Generator laporan eksekutif resmi format PDF ber-kop SMK Tanjung Priok 2 menggunakan OpenPDF (LAP-01 s/d LAP-06).
 */
public class PdfReportGenerator {

    private static final Font FONT_ORG = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 10f, Color.BLACK);
    private static final Font FONT_SCHOOL = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 13f, Color.BLACK);
    private static final Font FONT_ADDRESS = FontFactory.getFont(FontFactory.HELVETICA, 8f, Color.DARK_GRAY);
    private static final Font FONT_DOC_TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 11f, Color.BLACK);
    private static final Font FONT_META = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, Color.BLACK);
    private static final Font FONT_META_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.BLACK);
    private static final Font FONT_TH = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8f, Color.WHITE);
    private static final Font FONT_TD = FontFactory.getFont(FontFactory.HELVETICA, 8f, Color.BLACK);

    private PdfReportGenerator() {
    }

    /**
     * 1. Laporan PDF Induk Data Kesiswaan (LAP-02).
     */
    public static void exportMasterStudentsPdf(File outputFile, String filterSummary, List<Student> students) throws Exception {
        try (OutputStream os = new FileOutputStream(outputFile)) {
            Document doc = new Document(PageSize.A4.rotate(), 32, 32, 24, 24);
            PdfWriter.getInstance(doc, os);
            doc.open();

            addOfficialHeader(doc);
            addReportTitle(doc, "LAPORAN INDUK DATA KESISWAAN", filterSummary);

            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{5, 11, 12, 24, 6, 11, 20, 11});
            table.setSpacingBefore(6f);
            table.setSpacingAfter(12f);

            String[] headers = {"No", "NIS", "NISN", "Nama Lengkap Siswa", "L/P", "Kelas", "Orang Tua / Kontak", "Status"};
            for (String h : headers) addHeaderCell(table, h);

            int no = 1;
            for (Student s : students) {
                Color bg = (no % 2 == 0) ? new Color(248, 250, 252) : Color.WHITE;
                String parentInfo = (s.getParentName() != null ? s.getParentName() : "-")
                        + (s.getParentPhone() != null && !s.getParentPhone().isBlank() ? " (" + s.getParentPhone() + ")" : "");
                addCell(table, String.valueOf(no++), Element.ALIGN_CENTER, bg);
                addCell(table, s.getNis(), Element.ALIGN_CENTER, bg);
                addCell(table, s.getNisn() != null ? s.getNisn() : "-", Element.ALIGN_CENTER, bg);
                addCell(table, s.getFullName(), Element.ALIGN_LEFT, bg);
                addCell(table, s.getGender(), Element.ALIGN_CENTER, bg);
                addCell(table, s.getCurrentClassName() != null ? s.getCurrentClassName() : "-", Element.ALIGN_CENTER, bg);
                addCell(table, parentInfo, Element.ALIGN_LEFT, bg);
                addCell(table, s.getStatus() != null ? s.getStatus() : "AKTIF", Element.ALIGN_CENTER, bg);
            }

            doc.add(table);
            addOfficialSignatureBlock(doc, "Kepala Tata Usaha / Kesiswaan");
            doc.close();
        }
    }

    /**
     * 2. Laporan PDF Rekapitulasi Presensi Bulanan (LAP-03).
     */
    public static void exportAttendanceRecapPdf(File outputFile, String className, String periodLabel, List<AttendanceSummary> summaries) throws Exception {
        try (OutputStream os = new FileOutputStream(outputFile)) {
            Document doc = new Document(PageSize.A4, 32, 32, 24, 24);
            PdfWriter.getInstance(doc, os);
            doc.open();

            addOfficialHeader(doc);
            String sub = "Rombel Kelas: " + (className != null ? className : "Semua Kelas") + "  |  Periode: " + periodLabel;
            addReportTitle(doc, "LAPORAN REKAPITULASI PRESENSI KEHADIRAN SISWA", sub);

            PdfPTable table = new PdfPTable(9);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{6, 14, 28, 7, 7, 7, 7, 10, 14});
            table.setSpacingBefore(6f);
            table.setSpacingAfter(12f);

            String[] headers = {"No", "NIS", "Nama Siswa", "H", "S", "I", "A", "% Hadir", "Keterangan"};
            for (String h : headers) addHeaderCell(table, h);

            int no = 1;
            for (AttendanceSummary s : summaries) {
                Color bg = (no % 2 == 0) ? new Color(248, 250, 252) : Color.WHITE;
                addCell(table, String.valueOf(no++), Element.ALIGN_CENTER, bg);
                addCell(table, s.getStudentNis(), Element.ALIGN_CENTER, bg);
                addCell(table, s.getStudentName(), Element.ALIGN_LEFT, bg);
                addCell(table, String.valueOf(s.getHadir()), Element.ALIGN_CENTER, bg);
                addCell(table, String.valueOf(s.getSakit()), Element.ALIGN_CENTER, bg);
                addCell(table, String.valueOf(s.getIzin()), Element.ALIGN_CENTER, bg);
                addCell(table, String.valueOf(s.getAlpa()), Element.ALIGN_CENTER, bg);
                addCell(table, String.format("%.1f%%", s.getAttendancePercentage()), Element.ALIGN_CENTER, bg);
                addCell(table, s.isAlpaWarning() ? "Perlu Pembinaan" : "Normal", Element.ALIGN_CENTER, bg);
            }

            doc.add(table);
            addOfficialSignatureBlock(doc, "Wali Kelas / Koordinator Piket");
            doc.close();
        }
    }

    /**
     * 3. Laporan PDF Kedisiplinan, Poin & Sanksi (LAP-04).
     */
    public static void exportViolationReportPdf(File outputFile,
                                                String filterSummary,
                                                List<Violation> violations,
                                                List<StudentDisciplineSummary> summaries) throws Exception {
        try (OutputStream os = new FileOutputStream(outputFile)) {
            Document doc = new Document(PageSize.A4.rotate(), 32, 32, 24, 24);
            PdfWriter.getInstance(doc, os);
            doc.open();

            addOfficialHeader(doc);
            addReportTitle(doc, "LAPORAN BUKU KENDALI PELANGGARAN & AKUMULASI POIN SISWA", filterSummary);

            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{5, 13, 11, 20, 9, 24, 8, 10});
            table.setSpacingBefore(6f);
            table.setSpacingAfter(12f);

            String[] headers = {"No", "Tgl & Jam", "NIS", "Nama Siswa", "Kelas", "Jenis Pelanggaran", "Poin", "Tingkat"};
            for (String h : headers) addHeaderCell(table, h);

            int no = 1;
            for (Violation v : violations) {
                Color bg = (no % 2 == 0) ? new Color(248, 250, 252) : Color.WHITE;
                addCell(table, String.valueOf(no++), Element.ALIGN_CENTER, bg);
                addCell(table, v.getIncidentDate() + " " + (v.getIncidentTime() != null ? v.getIncidentTime() : ""), Element.ALIGN_CENTER, bg);
                addCell(table, v.getStudentNis(), Element.ALIGN_CENTER, bg);
                addCell(table, v.getStudentName(), Element.ALIGN_LEFT, bg);
                addCell(table, v.getClassName(), Element.ALIGN_CENTER, bg);
                addCell(table, v.getViolationName(), Element.ALIGN_LEFT, bg);
                addCell(table, String.valueOf(v.getPoints()), Element.ALIGN_CENTER, bg);
                addCell(table, v.getSeverityLevel() != null ? v.getSeverityLevel().getDisplayName() : "-", Element.ALIGN_CENTER, bg);
            }
            doc.add(table);

            if (summaries != null && !summaries.isEmpty()) {
                Paragraph subTitle = new Paragraph("Ringkasan Akumulasi Saldo Poin & Status Sanksi Siswa:", FONT_META_BOLD);
                subTitle.setSpacingBefore(4f);
                subTitle.setSpacingAfter(4f);
                doc.add(subTitle);

                PdfPTable sumTable = new PdfPTable(6);
                sumTable.setWidthPercentage(100);
                sumTable.setWidths(new float[]{6, 14, 28, 12, 14, 26});
                sumTable.setSpacingAfter(12f);

                String[] sumHeaders = {"No", "NIS", "Nama Siswa", "Kelas", "Total Poin", "Status Ambang Sanksi"};
                for (String h : sumHeaders) addHeaderCell(sumTable, h);

                int sNo = 1;
                for (StudentDisciplineSummary s : summaries) {
                    Color bg = (sNo % 2 == 0) ? new Color(248, 250, 252) : Color.WHITE;
                    addCell(sumTable, String.valueOf(sNo++), Element.ALIGN_CENTER, bg);
                    addCell(sumTable, s.getNis(), Element.ALIGN_CENTER, bg);
                    addCell(sumTable, s.getStudentName(), Element.ALIGN_LEFT, bg);
                    addCell(sumTable, s.getClassName(), Element.ALIGN_CENTER, bg);
                    addCell(sumTable, s.getTotalPoints() + " Poin", Element.ALIGN_CENTER, bg);
                    addCell(sumTable, s.getSanctionLevel() != null ? s.getSanctionLevel().getDisplayName() : "Aman", Element.ALIGN_CENTER, bg);
                }
                doc.add(sumTable);
            }

            addOfficialSignatureBlock(doc, "Koordinator Tata Tertib & BK");
            doc.close();
        }
    }

    /**
     * 4. Laporan PDF Statistik Kasus Bimbingan Konseling Non-Rahasia (LAP-05).
     */
    public static void exportCounselingStatsPdf(File outputFile, String periodLabel, List<CounselingCategoryStat> stats) throws Exception {
        try (OutputStream os = new FileOutputStream(outputFile)) {
            Document doc = new Document(PageSize.A4, 32, 32, 24, 24);
            PdfWriter.getInstance(doc, os);
            doc.open();

            addOfficialHeader(doc);
            addReportTitle(doc, "LAPORAN STATISTIK LAYANAN BIMBINGAN KONSELING (BK)",
                    "Periode: " + periodLabel + "  |  Ringkasan Eksekutif Non-Konfidensial");

            PdfPTable table = new PdfPTable(6);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{7, 37, 14, 14, 14, 14});
            table.setSpacingBefore(6f);
            table.setSpacingAfter(12f);

            String[] headers = {"No", "Kategori Masalah Konseling", "Total Kasus", "Kasus Baru", "Proses", "Selesai"};
            for (String h : headers) addHeaderCell(table, h);

            int no = 1;
            for (CounselingCategoryStat st : stats) {
                Color bg = (no % 2 == 0) ? new Color(248, 250, 252) : Color.WHITE;
                addCell(table, String.valueOf(no++), Element.ALIGN_CENTER, bg);
                addCell(table, st.getCategory(), Element.ALIGN_LEFT, bg);
                addCell(table, String.valueOf(st.getTotalCases()), Element.ALIGN_CENTER, bg);
                addCell(table, String.valueOf(st.getNewCount()), Element.ALIGN_CENTER, bg);
                addCell(table, String.valueOf(st.getInProgressCount()), Element.ALIGN_CENTER, bg);
                addCell(table, String.valueOf(st.getResolvedCount()), Element.ALIGN_CENTER, bg);
            }

            doc.add(table);
            addOfficialSignatureBlock(doc, "Koordinator Guru Bimbingan Konseling (BK)");
            doc.close();
        }
    }

    /**
     * 4b. Laporan PDF Detail Kasus Kedisiplinan & Bimbingan Konseling Siswa (LAP-05B).
     */
    public static void exportCounselingDetailPdf(File outputFile, String filterSummary, List<CounselingDetailItem> items) throws Exception {
        try (OutputStream os = new FileOutputStream(outputFile)) {
            Document doc = new Document(PageSize.A4.rotate(), 28, 28, 24, 24);
            PdfWriter.getInstance(doc, os);
            doc.open();

            addOfficialHeader(doc);
            addReportTitle(doc, "LAPORAN DETAIL KASUS KEDISIPLINAN & BIMBINGAN KONSELING SISWA", filterSummary);

            PdfPTable table = new PdfPTable(10);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4.5f, 10f, 8f, 15f, 7.5f, 14f, 16f, 6f, 12f, 7f});
            table.setSpacingBefore(6f);
            table.setSpacingAfter(12f);

            String[] headers = {
                    "No", "Tgl Kasus/Sesi", "NIS", "Nama Siswa", "Kelas",
                    "Kategori Pelanggaran", "Pelanggaran / Masalah", "Poin", "Konselor / Penangan", "Status"
            };
            for (String h : headers) addHeaderCell(table, h);

            int no = 1;
            for (CounselingDetailItem it : items) {
                Color bg = (no % 2 == 0) ? new Color(248, 250, 252) : Color.WHITE;
                addCell(table, String.valueOf(no++), Element.ALIGN_CENTER, bg);
                addCell(table, it.getEventDate(), Element.ALIGN_CENTER, bg);
                addCell(table, it.getStudentNis(), Element.ALIGN_CENTER, bg);
                addCell(table, it.getStudentName(), Element.ALIGN_LEFT, bg);
                addCell(table, it.getClassName(), Element.ALIGN_CENTER, bg);
                addCell(table, it.getViolationCategory(), Element.ALIGN_LEFT, bg);
                addCell(table, it.getViolationName(), Element.ALIGN_LEFT, bg);
                addCell(table, String.valueOf(it.getPoints()), Element.ALIGN_CENTER, bg);
                addCell(table, it.getCounselorOrReporter(), Element.ALIGN_LEFT, bg);
                addCell(table, it.getStatus(), Element.ALIGN_CENTER, bg);
            }

            doc.add(table);
            addOfficialSignatureBlock(doc, "Koordinator Bimbingan Konseling (BK)");
            doc.close();
        }
    }

    /**
     * 5. Laporan PDF Rekapitulasi Aspirasi dan Usulan Sekolah (LAP-06).
     * Khusus Administrator dan Kepala Sekolah.
     */
    public static void exportFeedbackReportPdf(File outputFile, String filterSummary, List<Feedback> feedbacks) throws Exception {
        try (OutputStream os = new FileOutputStream(outputFile)) {
            Document doc = new Document(PageSize.A4.rotate(), 32, 32, 24, 24);
            PdfWriter.getInstance(doc, os);
            doc.open();

            addOfficialHeader(doc);
            addReportTitle(doc, "LAPORAN REKAPITULASI ASPIRASI & USULAN SEKOLAH", filterSummary);

            PdfPTable table = new PdfPTable(8);
            table.setWidthPercentage(100);
            table.setWidths(new float[]{4f, 10f, 7f, 18f, 13f, 19f, 9f, 20f});
            table.setSpacingBefore(6f);
            table.setSpacingAfter(12f);

            String[] headers = {
                    "No", "Waktu Kirim", "Tipe", "Nama / Identitas Pengirim",
                    "Kategori Usulan", "Subjek Usulan", "Status", "Tanggapan Sekolah"
            };
            for (String h : headers) addHeaderCell(table, h);

            int no = 1;
            for (Feedback f : feedbacks) {
                Color bg = (no % 2 == 0) ? new Color(248, 250, 252) : Color.WHITE;
                String typeStr = f.isStudentSender() ? "Siswa" : "Guru/Staf";
                String senderInfo;
                if (f.isStudentSender()) {
                    String sName = f.getStudentName() != null ? f.getStudentName() : "-";
                    String sNis = f.getStudentNis() != null ? f.getStudentNis() : "-";
                    String sClass = f.getClassName() != null ? f.getClassName() : "-";
                    senderInfo = sName + " (" + sNis + " • " + sClass + ")";
                } else {
                    String tName = f.getSenderDisplayName() != null ? f.getSenderDisplayName() : "-";
                    String tId = f.getSenderIdentityNumber() != null ? f.getSenderIdentityNumber() : "-";
                    String tRole = f.getSenderRole() != null ? f.getSenderRole() : "GURU";
                    senderInfo = tName + " (" + tId + " • " + tRole + ")";
                }

                String respInfo;
                if (f.getResponseCount() > 0) {
                    respInfo = f.getResponseCount() + " balasan" + (f.getLatestResponseText() != null ? ": " + f.getLatestResponseText() : "");
                } else {
                    respInfo = "Belum ada balasan";
                }

                addCell(table, String.valueOf(no++), Element.ALIGN_CENTER, bg);
                addCell(table, f.getCreatedAt() != null ? f.getCreatedAt() : "-", Element.ALIGN_CENTER, bg);
                addCell(table, typeStr, Element.ALIGN_CENTER, bg);
                addCell(table, senderInfo, Element.ALIGN_LEFT, bg);
                addCell(table, f.getCategoryName() != null ? f.getCategoryName() : "-", Element.ALIGN_LEFT, bg);
                addCell(table, f.getSubject() != null ? f.getSubject() : "-", Element.ALIGN_LEFT, bg);
                addCell(table, f.getStatus() != null ? f.getStatus().name() : "-", Element.ALIGN_CENTER, bg);
                addCell(table, respInfo, Element.ALIGN_LEFT, bg);
            }

            doc.add(table);
            addOfficialSignatureBlock(doc, "Kepala Tata Usaha / Kesiswaan");
            doc.close();
        }
    }

    private static void addOfficialHeader(Document doc) throws DocumentException {
        Paragraph org = new Paragraph("YAYASAN PENDIDIKAN TANJUNG PRIOK", FONT_ORG);
        org.setAlignment(Element.ALIGN_CENTER);
        org.setLeading(12f);
        doc.add(org);

        Paragraph school = new Paragraph("SMK TANJUNG PRIOK 2 JAKARTA", FONT_SCHOOL);
        school.setAlignment(Element.ALIGN_CENTER);
        school.setLeading(15f);
        doc.add(school);

        Paragraph accred = new Paragraph("Status Akreditasi: Terakreditasi  |  Program Keahlian: AKL • ML • MP", FONT_ADDRESS);
        accred.setAlignment(Element.ALIGN_CENTER);
        accred.setLeading(10.5f);
        doc.add(accred);

        Paragraph addr = new Paragraph("Jl. Danau Agung 2 No. 1, Sunter Agung, Tanjung Priok, Jakarta Utara  |  Telp: (021) 65834567", FONT_ADDRESS);
        addr.setAlignment(Element.ALIGN_CENTER);
        addr.setLeading(10.5f);
        doc.add(addr);

        PdfPTable line = new PdfPTable(1);
        line.setWidthPercentage(100);
        line.setSpacingBefore(3f);
        line.setSpacingAfter(8f);
        PdfPCell cell = new PdfPCell();
        cell.setBorder(Rectangle.BOTTOM);
        cell.setBorderWidthBottom(1.5f);
        cell.setBorderColorBottom(new Color(15, 23, 74));
        cell.setFixedHeight(2f);
        line.addCell(cell);
        doc.add(line);
    }

    private static void addReportTitle(Document doc, String title, String subtitle) throws DocumentException {
        Paragraph pTitle = new Paragraph(title, FONT_DOC_TITLE);
        pTitle.setAlignment(Element.ALIGN_CENTER);
        pTitle.setLeading(14f);
        doc.add(pTitle);

        if (subtitle != null && !subtitle.isBlank()) {
            Paragraph pSub = new Paragraph(subtitle, FONT_META);
            pSub.setAlignment(Element.ALIGN_CENTER);
            pSub.setLeading(12f);
            pSub.setSpacingAfter(4f);
            doc.add(pSub);
        }
    }

    private static void addOfficialSignatureBlock(Document doc, String leftTitle) throws DocumentException {
        Locale indo = new Locale("id", "ID");
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("dd MMMM yyyy", indo));

        PdfPTable sig = new PdfPTable(2);
        sig.setWidthPercentage(100);
        sig.setWidths(new float[]{50, 50});
        sig.setSpacingBefore(14f);

        PdfPCell left = new PdfPCell();
        left.setBorder(Rectangle.NO_BORDER);
        left.setHorizontalAlignment(Element.ALIGN_CENTER);
        Paragraph pLeft1 = new Paragraph("Mengetahui,\nKepala SMK Tanjung Priok 2\n\n\n\n( ___________________________ )", FONT_META);
        pLeft1.setAlignment(Element.ALIGN_CENTER);
        left.addElement(pLeft1);

        PdfPCell right = new PdfPCell();
        right.setBorder(Rectangle.NO_BORDER);
        right.setHorizontalAlignment(Element.ALIGN_CENTER);
        Paragraph pRight1 = new Paragraph("Jakarta, " + dateStr + "\n" + leftTitle + "\n\n\n\n( ___________________________ )", FONT_META);
        pRight1.setAlignment(Element.ALIGN_CENTER);
        right.addElement(pRight1);

        sig.addCell(left);
        sig.addCell(right);
        doc.add(sig);
    }

    private static void addHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_TH));
        cell.setBackgroundColor(new Color(15, 23, 74));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(4f);
        table.addCell(cell);
    }

    private static void addCell(PdfPTable table, String text, int align, Color bg) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", FONT_TD));
        cell.setBackgroundColor(bg);
        cell.setHorizontalAlignment(align);
        cell.setVerticalAlignment(Element.ALIGN_MIDDLE);
        cell.setPadding(3.5f);
        table.addCell(cell);
    }
}
