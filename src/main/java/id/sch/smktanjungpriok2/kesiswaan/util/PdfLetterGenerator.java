package id.sch.smktanjungpriok2.kesiswaan.util;

import com.lowagie.text.*;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;

import java.awt.Color;
import java.io.File;
import java.io.FileOutputStream;
import java.io.OutputStream;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Generator surat dinas resmi format PDF ber-kop SMK Tanjung Priok 2
 * untuk Surat Panggilan Orang Tua dan Surat Peringatan Siswa (SP 1 / SP 2) menggunakan OpenPDF.
 * Didesain secara presisi agar seluruh isi surat dan tanda tangan pas tepat dalam 1 lembar A4.
 */
public class PdfLetterGenerator {

    private static final Font FONT_TITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12f, Color.BLACK);
    private static final Font FONT_SUBTITLE = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 9.5f, Color.BLACK);
    private static final Font FONT_HEADER_SMALL = FontFactory.getFont(FontFactory.HELVETICA, 7.5f, Color.DARK_GRAY);
    private static final Font FONT_BODY = FontFactory.getFont(FontFactory.HELVETICA, 8.5f, Color.BLACK);
    private static final Font FONT_BODY_BOLD = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 8.5f, Color.BLACK);
    private static final Font FONT_PROMISE = FontFactory.getFont(FontFactory.HELVETICA, 8.0f, Color.BLACK);
    private static final Font FONT_TABLE_HEADER = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 7.5f, Color.WHITE);
    private static final Font FONT_TABLE_CELL = FontFactory.getFont(FontFactory.HELVETICA, 7.5f, Color.BLACK);

    // ==========================================
    // 1. SURAT PANGGILAN ORANG TUA / WALI
    // ==========================================

    public static void generateParentNoticeLetter(File outputFile,
                                                  String letterNumber,
                                                  String studentName,
                                                  String studentNis,
                                                  String className,
                                                  int totalPoints,
                                                  String meetingDate,
                                                  String meetingTime,
                                                  String meetingRoom,
                                                  String counselorName,
                                                  String homeroomTeacherName,
                                                  String principalName,
                                                  List<Violation> violations) throws Exception {
        generateParentNoticeLetter(outputFile, letterNumber, "Surat Panggilan Orang Tua / Wali Siswa",
                studentName, studentNis, className, totalPoints, meetingDate, meetingTime, meetingRoom,
                counselorName, homeroomTeacherName, principalName, violations);
    }

    public static void generateParentNoticeLetter(File outputFile,
                                                  String letterNumber,
                                                  String letterSubject,
                                                  String studentName,
                                                  String studentNis,
                                                  String className,
                                                  int totalPoints,
                                                  String meetingDate,
                                                  String meetingTime,
                                                  String meetingRoom,
                                                  String counselorName,
                                                  String homeroomTeacherName,
                                                  String principalName,
                                                  List<Violation> violations) throws Exception {
        try (OutputStream os = new FileOutputStream(outputFile)) {
            Document doc = new Document(PageSize.A4, 32, 32, 16, 16);
            PdfWriter.getInstance(doc, os);
            doc.open();

            // 1. KOP SURAT
            addSchoolHeader(doc);

            // 2. NOMOR SURAT & TANGGAL
            Locale indo = new Locale("id", "ID");
            DateTimeFormatter indoDateFmt = DateTimeFormatter.ofPattern("dd MMMM yyyy", indo);
            String currentDateFormatted = LocalDate.now().format(indoDateFmt);

            PdfPTable metaTable = new PdfPTable(2);
            metaTable.setWidthPercentage(100);
            metaTable.setWidths(new float[]{65, 35});
            metaTable.setSpacingAfter(4f);

            String subjectText = (letterSubject != null && !letterSubject.isBlank())
                    ? letterSubject : "Surat Panggilan Orang Tua / Wali Siswa";

            PdfPCell metaLeft = new PdfPCell();
            metaLeft.setBorder(Rectangle.NO_BORDER);
            metaLeft.setPadding(0f);
            metaLeft.addElement(createParagraph("Nomor     : " + (letterNumber != null ? letterNumber : "421.5/084/SMK-TP2/2026"), FONT_BODY, 11f));
            metaLeft.addElement(createParagraph("Lampiran  : 1 (Satu) Berkas Riwayat Tata Tertib", FONT_BODY, 11f));
            metaLeft.addElement(createParagraph("Perihal   : " + subjectText, FONT_BODY_BOLD, 11f));

            PdfPCell metaRight = new PdfPCell();
            metaRight.setBorder(Rectangle.NO_BORDER);
            metaRight.setPadding(0f);
            metaRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph datePara = new Paragraph("Jakarta, " + currentDateFormatted, FONT_BODY);
            datePara.setAlignment(Element.ALIGN_RIGHT);
            datePara.setLeading(11f);
            metaRight.addElement(datePara);

            metaTable.addCell(metaLeft);
            metaTable.addCell(metaRight);
            doc.add(metaTable);

            // 3. TUJUAN SURAT
            PdfPTable destTable = new PdfPTable(1);
            destTable.setWidthPercentage(100);
            destTable.setSpacingAfter(4f);
            PdfPCell destCell = new PdfPCell();
            destCell.setBorder(Rectangle.NO_BORDER);
            destCell.setPadding(0f);
            destCell.addElement(createParagraph("Kepada Yth. Bapak / Ibu Orang Tua / Wali Siswa:", FONT_BODY, 11f));
            destCell.addElement(createParagraph("Nama: " + studentName + "  |  NIS: " + studentNis + "  |  Kelas: " + className, FONT_BODY_BOLD, 11f));
            destCell.addElement(createParagraph("di Tempat", FONT_BODY, 11f));
            destTable.addCell(destCell);
            doc.add(destTable);

            // 4. PARAGRAF PEMBUKA
            Paragraph introPara = new Paragraph(
                    "Dengan hormat, sehubungan dengan evaluasi penegakan tata tertib dan pembinaan disiplin di SMK Tanjung Priok 2, "
                            + "kami menginformasikan bahwa ananda telah mencapai akumulasi "
                            + totalPoints + " poin pelanggaran tata tertib sekolah (" + subjectText + ").",
                    FONT_BODY
            );
            introPara.setLeading(11f);
            introPara.setSpacingAfter(5f);
            doc.add(introPara);

            // 5. TABEL RINCIAN PELANGGARAN
            if (violations != null && !violations.isEmpty()) {
                addViolationsTable(doc, violations, totalPoints);
            }

            // 6. DETAIL JADWAL PERTEMUAN
            Paragraph invitePara = new Paragraph(
                    "Guna kepentingan pembinaan masa depan dan kelanjutan studi ananda, kami mengharapkan kehadiran Bapak/Ibu pada:",
                    FONT_BODY
            );
            invitePara.setLeading(11f);
            invitePara.setSpacingAfter(3f);
            doc.add(invitePara);

            PdfPTable schedTable = new PdfPTable(2);
            schedTable.setWidthPercentage(95);
            schedTable.setWidths(new float[]{22, 78});
            schedTable.setSpacingAfter(5f);
            addScheduleRow(schedTable, "Hari / Tanggal", meetingDate != null ? meetingDate : currentDateFormatted);
            addScheduleRow(schedTable, "Waktu", (meetingTime != null ? meetingTime : "08:30 WIB") + " s.d. Selesai");
            addScheduleRow(schedTable, "Tempat", meetingRoom != null ? meetingRoom : "Ruang Bimbingan & Konseling (BK) SMK Tanjung Priok 2");
            addScheduleRow(schedTable, "Menemui", "Guru BK (" + (counselorName != null ? counselorName : "Afrita Bachtiar") + ") & Wali Kelas");
            doc.add(schedTable);

            // 7. PARAGRAF PENUTUP
            Paragraph closingPara = new Paragraph(
                    "Mengingat pentingnya pertemuan ini demi masa depan ananda, kehadiran Bapak/Ibu sangat diharapkan tepat pada waktunya. "
                            + "Atas perhatian dan kerja samanya, kami ucapkan terima kasih.",
                    FONT_BODY
            );
            closingPara.setLeading(11f);
            closingPara.setSpacingAfter(8f);
            doc.add(closingPara);

            // 8. TANDA TANGAN RESMI (3 Kolom Sejajar: Wali Kelas, Guru BK, Kepala Sekolah)
            PdfPTable signTable = new PdfPTable(3);
            signTable.setWidthPercentage(100);
            signTable.setWidths(new float[]{34, 33, 33});

            PdfPCell signWali = new PdfPCell();
            signWali.setBorder(Rectangle.NO_BORDER);
            signWali.setPadding(1f);
            signWali.setHorizontalAlignment(Element.ALIGN_CENTER);
            signWali.addElement(createCenteredParagraph("Wali Kelas " + className + ",", FONT_BODY, 11f));
            signWali.addElement(new Paragraph("\n\n", FONT_BODY));
            signWali.addElement(createCenteredParagraph(homeroomTeacherName != null ? homeroomTeacherName : ".............................................", FONT_BODY_BOLD, 11f));

            PdfPCell signBk = new PdfPCell();
            signBk.setBorder(Rectangle.NO_BORDER);
            signBk.setPadding(1f);
            signBk.setHorizontalAlignment(Element.ALIGN_CENTER);
            signBk.addElement(createCenteredParagraph("Guru Bimbingan Konseling,", FONT_BODY, 11f));
            signBk.addElement(new Paragraph("\n\n", FONT_BODY));
            signBk.addElement(createCenteredParagraph(counselorName != null ? counselorName : "Afrita Bachtiar", FONT_BODY_BOLD, 11f));

            PdfPCell signKepsek = new PdfPCell();
            signKepsek.setBorder(Rectangle.NO_BORDER);
            signKepsek.setPadding(1f);
            signKepsek.setHorizontalAlignment(Element.ALIGN_CENTER);
            signKepsek.addElement(createCenteredParagraph("Mengetahui,\nKepala Sekolah SMK Tanjung Priok 2", FONT_BODY, 10f));
            signKepsek.addElement(new Paragraph("\n\n", FONT_BODY));
            signKepsek.addElement(createCenteredParagraph(principalName != null ? principalName : "Drs. H. Supriyanto, M.Pd.", FONT_BODY_BOLD, 11f));

            signTable.addCell(signWali);
            signTable.addCell(signBk);
            signTable.addCell(signKepsek);
            doc.add(signTable);

            doc.close();
        }
    }

    // ==========================================
    // 2. SURAT PERINGATAN (SP) & PERNYATAAN SISWA
    // ==========================================

    public static void generateStudentWarningLetter(File outputFile,
                                                    String letterNumber,
                                                    String warningTitle,
                                                    String studentName,
                                                    String studentNis,
                                                    String className,
                                                    int totalPoints,
                                                    String returnDeadline,
                                                    String counselorName,
                                                    String homeroomTeacherName,
                                                    String principalName,
                                                    List<Violation> violations) throws Exception {
        try (OutputStream os = new FileOutputStream(outputFile)) {
            Document doc = new Document(PageSize.A4, 32, 32, 16, 16);
            PdfWriter.getInstance(doc, os);
            doc.open();

            // 1. KOP SURAT
            addSchoolHeader(doc);

            // 2. NOMOR SURAT & TANGGAL
            Locale indo = new Locale("id", "ID");
            DateTimeFormatter indoDateFmt = DateTimeFormatter.ofPattern("dd MMMM yyyy", indo);
            String currentDateFormatted = LocalDate.now().format(indoDateFmt);

            String title = (warningTitle != null && !warningTitle.isBlank()) ? warningTitle : "SURAT PERINGATAN 1 (SP 1)";

            PdfPTable metaTable = new PdfPTable(2);
            metaTable.setWidthPercentage(100);
            metaTable.setWidths(new float[]{65, 35});
            metaTable.setSpacingAfter(4f);

            PdfPCell metaLeft = new PdfPCell();
            metaLeft.setBorder(Rectangle.NO_BORDER);
            metaLeft.setPadding(0f);
            metaLeft.addElement(createParagraph("Nomor     : " + (letterNumber != null ? letterNumber : "421.5/084/SMK-TP2-SP/2026"), FONT_BODY, 11f));
            metaLeft.addElement(createParagraph("Lampiran  : 1 (Satu) Berkas Riwayat Tata Tertib", FONT_BODY, 11f));
            metaLeft.addElement(createParagraph("Perihal   : " + title + " & PERNYATAAN SISWA", FONT_BODY_BOLD, 11f));

            PdfPCell metaRight = new PdfPCell();
            metaRight.setBorder(Rectangle.NO_BORDER);
            metaRight.setPadding(0f);
            metaRight.setHorizontalAlignment(Element.ALIGN_RIGHT);
            Paragraph datePara = new Paragraph("Jakarta, " + currentDateFormatted, FONT_BODY);
            datePara.setAlignment(Element.ALIGN_RIGHT);
            datePara.setLeading(11f);
            metaRight.addElement(datePara);

            metaTable.addCell(metaLeft);
            metaTable.addCell(metaRight);
            doc.add(metaTable);

            // 3. IDENTITAS SISWA (Compact)
            PdfPTable identTable = new PdfPTable(1);
            identTable.setWidthPercentage(100);
            identTable.setSpacingAfter(4f);
            PdfPCell identCell = new PdfPCell();
            identCell.setBorder(Rectangle.NO_BORDER);
            identCell.setPadding(0f);
            identCell.addElement(createParagraph("Surat pembinaan tertulis ini diberikan kepada:", FONT_BODY, 11f));
            identCell.addElement(createParagraph("Nama: " + studentName + "   |   NIS: " + studentNis + "   |   Kelas: " + className, FONT_BODY_BOLD, 11f));
            identTable.addCell(identCell);
            doc.add(identTable);

            // 4. KONSIDERAN PERINGATAN
            Paragraph introPara = new Paragraph(
                    "Berdasarkan rekapitulasi data penegakan disiplin di SMK Tanjung Priok 2, ananda saat ini telah mencapai akumulasi "
                            + totalPoints + " poin pelanggaran. Pihak sekolah menerbitkan " + title
                            + " sebagai bentuk teguran resmi agar ananda segera memperbaiki sikap dan kedisiplinan belajar di sekolah.",
                    FONT_BODY
            );
            introPara.setLeading(11f);
            introPara.setSpacingAfter(5f);
            doc.add(introPara);

            // 5. TABEL PELANGGARAN TERAKHIR
            if (violations != null && !violations.isEmpty()) {
                addViolationsTable(doc, violations, totalPoints);
            }

            // 6. SURAT PERNYATAAN & JANJI SISWA
            Paragraph promiseTitle = new Paragraph("SURAT PERNYATAAN DAN JANJI SISWA", FONT_SUBTITLE);
            promiseTitle.setAlignment(Element.ALIGN_CENTER);
            promiseTitle.setSpacingBefore(3f);
            promiseTitle.setSpacingAfter(2f);
            doc.add(promiseTitle);

            String deadlineText = (returnDeadline != null && !returnDeadline.isBlank())
                    ? returnDeadline : "3 (tiga) hari kerja sejak surat ini diterbitkan";

            Paragraph promiseBody = new Paragraph(
                    "Saya yang bertanda tangan di bawah ini menyatakan dengan sungguh-sungguh bahwa:\n"
                            + "1. Menyadari, mengakui, dan menyesali pelanggaran tata tertib yang telah saya lakukan di lingkungan sekolah.\n"
                            + "2. Berjanji dengan sepenuh hati tidak akan mengulangi pelanggaran tersebut maupun pelanggaran tata tertib lainnya.\n"
                            + "3. Bersedia menaati seluruh tata tertib SMK Tanjung Priok 2 dan siap menerima sanksi lebih berat (SP berikutnya / Pemanggilan Orang Tua / Skorsing) jika di kemudian hari saya mengulangi pelanggaran.\n"
                            + "Surat pernyataan ini dibuat dengan penuh kesadaran dan wajib diserahkan kembali kepada Wali Kelas / Guru BK paling lambat: " + deadlineText + ".",
                    FONT_PROMISE
            );
            promiseBody.setLeading(10.5f);
            promiseBody.setSpacingAfter(6f);
            doc.add(promiseBody);

            // 7. TANDA TANGAN (2 Baris Terstruktur: Baris 1 Siswa & Orang Tua; Baris 2 Wali Kelas, Guru BK, Kepala Sekolah)
            // Baris 1: Siswa & Orang Tua
            PdfPTable signTable = new PdfPTable(2);
            signTable.setWidthPercentage(100);
            signTable.setWidths(new float[]{50, 50});

            PdfPCell signLeft = new PdfPCell();
            signLeft.setBorder(Rectangle.NO_BORDER);
            signLeft.setPadding(1f);
            signLeft.setHorizontalAlignment(Element.ALIGN_CENTER);
            signLeft.addElement(createCenteredParagraph("Yang Membuat Pernyataan (Siswa),", FONT_BODY, 11f));
            signLeft.addElement(new Paragraph("\n\n", FONT_BODY));
            signLeft.addElement(createCenteredParagraph(studentName, FONT_BODY_BOLD, 11f));

            PdfPCell signRight = new PdfPCell();
            signRight.setBorder(Rectangle.NO_BORDER);
            signRight.setPadding(1f);
            signRight.setHorizontalAlignment(Element.ALIGN_CENTER);
            signRight.addElement(createCenteredParagraph("Mengetahui Orang Tua / Wali Murid,", FONT_BODY, 11f));
            signRight.addElement(new Paragraph("\n\n", FONT_BODY));
            signRight.addElement(createCenteredParagraph("( ............................................................ )", FONT_BODY_BOLD, 11f));

            signTable.addCell(signLeft);
            signTable.addCell(signRight);
            doc.add(signTable);

            // Baris 2: Wali Kelas, Guru BK, Kepala Sekolah
            PdfPTable mentorTable = new PdfPTable(3);
            mentorTable.setWidthPercentage(100);
            mentorTable.setWidths(new float[]{34, 33, 33});
            mentorTable.setSpacingBefore(5f);

            PdfPCell mentorLeft = new PdfPCell();
            mentorLeft.setBorder(Rectangle.NO_BORDER);
            mentorLeft.setPadding(1f);
            mentorLeft.setHorizontalAlignment(Element.ALIGN_CENTER);
            mentorLeft.addElement(createCenteredParagraph("Wali Kelas " + className + ",", FONT_BODY, 11f));
            mentorLeft.addElement(new Paragraph("\n\n", FONT_BODY));
            mentorLeft.addElement(createCenteredParagraph(homeroomTeacherName != null ? homeroomTeacherName : ".............................................", FONT_BODY_BOLD, 11f));

            PdfPCell mentorCenter = new PdfPCell();
            mentorCenter.setBorder(Rectangle.NO_BORDER);
            mentorCenter.setPadding(1f);
            mentorCenter.setHorizontalAlignment(Element.ALIGN_CENTER);
            mentorCenter.addElement(createCenteredParagraph("Guru Bimbingan Konseling (BK),", FONT_BODY, 11f));
            mentorCenter.addElement(new Paragraph("\n\n", FONT_BODY));
            mentorCenter.addElement(createCenteredParagraph(counselorName != null ? counselorName : "Afrita Bachtiar", FONT_BODY_BOLD, 11f));

            PdfPCell mentorRight = new PdfPCell();
            mentorRight.setBorder(Rectangle.NO_BORDER);
            mentorRight.setPadding(1f);
            mentorRight.setHorizontalAlignment(Element.ALIGN_CENTER);
            mentorRight.addElement(createCenteredParagraph("Mengetahui,\nKepala Sekolah SMK Tanjung Priok 2", FONT_BODY, 10f));
            mentorRight.addElement(new Paragraph("\n\n", FONT_BODY));
            mentorRight.addElement(createCenteredParagraph(principalName != null ? principalName : "Drs. H. Supriyanto, M.Pd.", FONT_BODY_BOLD, 11f));

            mentorTable.addCell(mentorLeft);
            mentorTable.addCell(mentorCenter);
            mentorTable.addCell(mentorRight);
            doc.add(mentorTable);

            doc.close();
        }
    }

    // ==========================================
    // HELPER METHODS
    // ==========================================

    private static void addSchoolHeader(Document doc) throws DocumentException {
        Paragraph orgName = new Paragraph("YAYASAN PENDIDIKAN TANJUNG PRIOK", FONT_SUBTITLE);
        orgName.setAlignment(Element.ALIGN_CENTER);
        orgName.setLeading(11f);
        doc.add(orgName);

        Paragraph schoolName = new Paragraph("SMK TANJUNG PRIOK 2 JAKARTA", FONT_TITLE);
        schoolName.setAlignment(Element.ALIGN_CENTER);
        schoolName.setLeading(14f);
        doc.add(schoolName);

        Paragraph accreditation = new Paragraph("Status Akreditasi: Terakreditasi | Program Keahlian: AKL - ML - MP", FONT_HEADER_SMALL);
        accreditation.setAlignment(Element.ALIGN_CENTER);
        accreditation.setLeading(9.5f);
        doc.add(accreditation);

        Paragraph address = new Paragraph("Jl. Danau Agung 2 No. 1, Sunter Agung, Tanjung Priok, Jakarta Utara | Telp: (021) 65834567", FONT_HEADER_SMALL);
        address.setAlignment(Element.ALIGN_CENTER);
        address.setLeading(9.5f);
        doc.add(address);

        PdfPTable lineTable = new PdfPTable(1);
        lineTable.setWidthPercentage(100);
        lineTable.setSpacingBefore(2f);
        lineTable.setSpacingAfter(5f);
        PdfPCell lineCell = new PdfPCell();
        lineCell.setBorder(Rectangle.BOTTOM);
        lineCell.setBorderWidthBottom(1.5f);
        lineCell.setBorderColorBottom(new Color(15, 23, 42));
        lineCell.setFixedHeight(2f);
        lineTable.addCell(lineCell);
        doc.add(lineTable);
    }

    private static void addViolationsTable(Document doc, List<Violation> violations, int totalPoints) throws DocumentException {
        Paragraph tableTitle = new Paragraph("Rincian Kejadian Pelanggaran Terakhir:", FONT_BODY_BOLD);
        tableTitle.setLeading(11f);
        tableTitle.setSpacingAfter(2f);
        doc.add(tableTitle);

        PdfPTable vTable = new PdfPTable(5);
        vTable.setWidthPercentage(100);
        vTable.setWidths(new float[]{6, 22, 44, 12, 16});
        vTable.setSpacingAfter(4f);

        addTableHeaderCell(vTable, "No");
        addTableHeaderCell(vTable, "Tanggal & Waktu");
        addTableHeaderCell(vTable, "Jenis Pelanggaran");
        addTableHeaderCell(vTable, "Poin");
        addTableHeaderCell(vTable, "Tingkat");

        int limit = Math.min(violations.size(), 4);
        boolean hasMore = violations.size() > 4;

        for (int i = 0; i < (hasMore ? 3 : limit); i++) {
            Violation v = violations.get(i);
            addTableCell(vTable, String.valueOf(i + 1), Element.ALIGN_CENTER);
            addTableCell(vTable, v.getIncidentDate() + " " + (v.getIncidentTime() != null ? v.getIncidentTime() : ""), Element.ALIGN_CENTER);
            addTableCell(vTable, v.getViolationName(), Element.ALIGN_LEFT);
            addTableCell(vTable, String.valueOf(v.getPoints()), Element.ALIGN_CENTER);
            addTableCell(vTable, v.getSeverityLevel() != null ? v.getSeverityLevel().getDisplayName() : "-", Element.ALIGN_CENTER);
        }

        if (hasMore) {
            int remaining = violations.size() - 3;
            addTableCell(vTable, "4", Element.ALIGN_CENTER);
            addTableCell(vTable, "-", Element.ALIGN_CENTER);
            addTableCell(vTable, "+ " + remaining + " pelanggaran tercatat lainnya pada sistem BK", Element.ALIGN_LEFT);
            addTableCell(vTable, "-", Element.ALIGN_CENTER);
            addTableCell(vTable, "-", Element.ALIGN_CENTER);
        }

        PdfPCell totalLabelCell = new PdfPCell(new Phrase("Total Akumulasi Poin Pelanggaran:", FONT_BODY_BOLD));
        totalLabelCell.setColspan(3);
        totalLabelCell.setHorizontalAlignment(Element.ALIGN_RIGHT);
        totalLabelCell.setPadding(2.5f);
        vTable.addCell(totalLabelCell);

        PdfPCell totalValCell = new PdfPCell(new Phrase(String.valueOf(totalPoints) + " Poin", FONT_BODY_BOLD));
        totalValCell.setColspan(2);
        totalValCell.setHorizontalAlignment(Element.ALIGN_CENTER);
        totalValCell.setPadding(2.5f);
        totalValCell.setBackgroundColor(new Color(254, 226, 226));
        vTable.addCell(totalValCell);

        doc.add(vTable);
    }

    private static void addTableHeaderCell(PdfPTable table, String text) {
        PdfPCell cell = new PdfPCell(new Phrase(text, FONT_TABLE_HEADER));
        cell.setBackgroundColor(new Color(30, 41, 59));
        cell.setHorizontalAlignment(Element.ALIGN_CENTER);
        cell.setPadding(2.5f);
        table.addCell(cell);
    }

    private static void addTableCell(PdfPTable table, String text, int align) {
        PdfPCell cell = new PdfPCell(new Phrase(text != null ? text : "-", FONT_TABLE_CELL));
        cell.setHorizontalAlignment(align);
        cell.setPadding(2.0f);
        table.addCell(cell);
    }

    private static void addScheduleRow(PdfPTable table, String label, String value) {
        PdfPCell c1 = new PdfPCell(new Phrase(label, FONT_BODY_BOLD));
        c1.setBorder(Rectangle.NO_BORDER);
        c1.setPadding(1.5f);

        PdfPCell c2 = new PdfPCell(new Phrase(": " + value, FONT_BODY));
        c2.setBorder(Rectangle.NO_BORDER);
        c2.setPadding(1.5f);

        table.addCell(c1);
        table.addCell(c2);
    }

    private static Paragraph createParagraph(String text, Font font, float leading) {
        Paragraph p = new Paragraph(text, font);
        p.setLeading(leading);
        return p;
    }

    private static Paragraph createCenteredParagraph(String text, Font font, float leading) {
        Paragraph p = new Paragraph(text, font);
        p.setAlignment(Element.ALIGN_CENTER);
        p.setLeading(leading);
        return p;
    }
}
