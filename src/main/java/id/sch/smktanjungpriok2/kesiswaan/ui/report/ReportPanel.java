package id.sch.smktanjungpriok2.kesiswaan.ui.report;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.CounselingDetailItem;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackCategory;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.SeverityLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.StudentDisciplineSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.service.ReportService;
import id.sch.smktanjungpriok2.kesiswaan.service.ReportService.CounselingCategoryStat;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.DatePickerField;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;
import id.sch.smktanjungpriok2.kesiswaan.util.ExcelReportGenerator;
import id.sch.smktanjungpriok2.kesiswaan.util.PdfReportGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel Pusat Pelaporan Eksekutif Terpadu (Excel .xlsx & PDF Resmi Ber-Kop Surat) (LAP-01 s/d LAP-05).
 */
public class ReportPanel extends JPanel {

    private static final String[] MONTH_NAMES = {
            "Januari", "Februari", "Maret", "April", "Mei", "Juni",
            "Juli", "Agustus", "September", "Oktober", "November", "Desember"
    };

    private final User currentUser;
    private final ReportService reportService;
    private final ClassRoomDao classRoomDao;
    private ClassRoom homeroomClass;

    // Filter Kartu 1: Master Siswa
    private JComboBox<ClassOption> cbMasterClass;
    private JComboBox<String> cbMasterStatus;

    // Filter Kartu 2: Presensi
    private JComboBox<ClassOption> cbAttClass;
    private JComboBox<String> cbAttMonth;
    private JSpinner spAttYear;

    // Filter Kartu 3: Kedisiplinan
    private JComboBox<ClassOption> cbDiscClass;
    private JComboBox<String> cbDiscSeverity;
    private JComboBox<String> cbDiscSanction;

    // Filter Kartu 4: Bimbingan Konseling & Kasus Siswa
    private JComboBox<ClassOption> cbBkClass;
    private JComboBox<String> cbBkStatus;
    private JCheckBox chkBkDate;
    private DatePickerField dpBkStart;
    private DatePickerField dpBkEnd;

    // Filter Kartu 5: Aspirasi & Usulan Sekolah (LAP-06)
    private JComboBox<String> cbFeedbackSenderType;
    private JComboBox<CategoryOption> cbFeedbackCategory;
    private JComboBox<String> cbFeedbackStatus;
    private JCheckBox chkFeedbackDate;
    private DatePickerField dpFeedbackStart;
    private DatePickerField dpFeedbackEnd;

    public ReportPanel() {
        this(null);
    }

    public ReportPanel(User currentUser) {
        this.currentUser = currentUser;
        this.reportService = new ReportService();
        this.classRoomDao = new ClassRoomDao();

        if (this.currentUser != null) {
            this.homeroomClass = new MasterDataService().getHomeroomClassForUser(this.currentUser);
        }

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 18, 22));

        initComponents();
        refreshData();
    }

    /**
     * Memeriksa apakah pengguna memiliki hak akses penuh melihat seluruh laporan kedisiplinan sekolah.
     */
    public boolean canAccessFullDisciplineReport() {
        return currentUser == null
                || currentUser.getRole() == Role.ADMIN
                || currentUser.getRole() == Role.GURU_BK
                || currentUser.getRole() == Role.KEPALA_SEKOLAH;
    }

    /**
     * Memeriksa apakah pengguna adalah Wali Kelas yang berhak atas laporan rombel binaannya.
     * Mendukung pengenalan de jure (Role.WALI_KELAS) maupun de facto (memiliki homeroomClass aktif).
     */
    public boolean canAccessHomeroomDisciplineReport() {
        return currentUser != null && (currentUser.getRole() == Role.WALI_KELAS || homeroomClass != null);
    }

    /**
     * Menentukan apakah Kartu Laporan Kedisiplinan aktif (#3) ditampilkan atau diganti Kartu Akses Terbatas (Lock).
     */
    public boolean canViewDisciplineReportCard() {
        return canAccessFullDisciplineReport() || canAccessHomeroomDisciplineReport();
    }

    /**
     * Menentukan apakah pengguna berhak mengakses dan mengekspor Laporan Aspirasi Sekolah (#5).
     * Khusus Administrator dan Kepala Sekolah.
     */
    public boolean canAccessFeedbackReport() {
        return currentUser == null
                || currentUser.getRole() == Role.ADMIN
                || currentUser.getRole() == Role.KEPALA_SEKOLAH;
    }

    private void initComponents() {
        // Header Card
        RoundedPanel headerCard = new RoundedPanel(new BorderLayout(16, 0), 16, Color.WHITE, UiTheme.CARD_BORDER);
        headerCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Pusat Pelaporan Eksekutif & Ekspor Dokumen Resmi");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 16.5f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSub = new JLabel("Cetak laporan PDF ber-kop resmi SMK Tanjung Priok 2 atau ekspor spreadsheet Microsoft Excel (.xlsx).");
        lblSub.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSub.setForeground(UiTheme.ON_SURFACE_VARIANT);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        headerCard.add(titleBox, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Muat Ulang Filter");
        btnRefresh.setFont(UiTheme.font(Font.BOLD, 12f));
        btnRefresh.setIcon(UiTheme.icon("refresh", 15, UiTheme.ON_SURFACE));
        btnRefresh.setPreferredSize(new Dimension(160, 36));
        btnRefresh.addActionListener(e -> refreshData());
        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 4));
        rightBox.setOpaque(false);
        rightBox.add(btnRefresh);
        headerCard.add(rightBox, BorderLayout.EAST);

        add(headerCard, BorderLayout.NORTH);

        // Grid Kartu Laporan (2 Kolom Dinamis)
        JPanel cardsGrid = new JPanel(new GridLayout(0, 2, 16, 16));
        cardsGrid.setOpaque(false);

        cardsGrid.add(createMasterStudentCard());
        cardsGrid.add(createAttendanceReportCard());
        if (canViewDisciplineReportCard()) {
            cardsGrid.add(createDisciplineReportCard());
        } else {
            cardsGrid.add(createRestrictedDisciplineCard());
        }
        cardsGrid.add(createCounselingReportCard());

        if (canAccessFeedbackReport()) {
            cardsGrid.add(createFeedbackReportCard());
        } else {
            cardsGrid.add(createRestrictedFeedbackCard());
        }

        JScrollPane spGrid = new JScrollPane(cardsGrid);
        spGrid.setBorder(null);
        spGrid.setOpaque(false);
        spGrid.getViewport().setOpaque(false);
        spGrid.getVerticalScrollBar().setUnitIncrement(16);

        add(spGrid, BorderLayout.CENTER);
    }

    private JPanel createMasterStudentCard() {
        RoundedPanel card = createBaseReportCard(
                "1. Laporan Master Data Kesiswaan",
                "Rekapitulasi biodata induk siswa per rombel kelas dan status akademik (LAP-02).",
                "school",
                UiTheme.PRIMARY
        );

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = createFormGbc();

        cbMasterClass = new JComboBox<>();
        cbMasterStatus = new JComboBox<>(new String[]{"SEMUA", "AKTIF", "LULUS", "PINDAH", "DROPOUT"});
        cbMasterStatus.setSelectedItem("AKTIF");

        addFormRow(form, gbc, 0, "Rombel Kelas:", cbMasterClass);
        addFormRow(form, gbc, 1, "Status Siswa:", cbMasterStatus);

        card.add(form, BorderLayout.CENTER);
        card.add(createExportButtonRow(
                "Cetak PDF Data Siswa",
                "Ekspor Excel (.xlsx)",
                () -> exportMasterStudent(true),
                () -> exportMasterStudent(false)
        ), BorderLayout.SOUTH);
        return card;
    }

    private JPanel createAttendanceReportCard() {
        RoundedPanel card = createBaseReportCard(
                "2. Laporan Rekapitulasi Presensi",
                "Rekapitulasi bulanan H, S, I, A, persentase kehadiran, dan deteksi alpa kritis (LAP-03).",
                "calendar_today",
                UiTheme.SUCCESS
        );

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = createFormGbc();

        cbAttClass = new JComboBox<>();
        cbAttMonth = new JComboBox<>(MONTH_NAMES);
        cbAttMonth.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        spAttYear = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2020, 2035, 1));
        JSpinner.NumberEditor editor = new JSpinner.NumberEditor(spAttYear, "#");
        spAttYear.setEditor(editor);

        JPanel periodPanel = new JPanel(new GridLayout(1, 2, 8, 0));
        periodPanel.setOpaque(false);
        periodPanel.add(cbAttMonth);
        periodPanel.add(spAttYear);

        addFormRow(form, gbc, 0, "Rombel Kelas:", cbAttClass);
        addFormRow(form, gbc, 1, "Periode Bulan:", periodPanel);

        card.add(form, BorderLayout.CENTER);
        card.add(createExportButtonRow(
                "Cetak PDF Rekap",
                "Ekspor Excel Rekap",
                () -> exportAttendance(true),
                () -> exportAttendance(false)
        ), BorderLayout.SOUTH);
        return card;
    }

    private JPanel createDisciplineReportCard() {
        String subDesc = "Buku kendali riwayat pelanggaran siswa beserta rekap saldo poin dan status SP (LAP-04).";
        if (canAccessHomeroomDisciplineReport()) {
            String cName = (homeroomClass != null) ? homeroomClass.getClassName() : "Belum Ditugaskan";
            subDesc = "Laporan kedisiplinan dan poin khusus siswa rombel binaan " + cName + " (LAP-04).";
        }

        RoundedPanel card = createBaseReportCard(
                "3. Laporan Kedisiplinan, Poin & Sanksi",
                subDesc,
                "gavel",
                UiTheme.DANGER
        );

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = createFormGbc();

        cbDiscClass = new JComboBox<>();
        cbDiscSeverity = new JComboBox<>(new String[]{"SEMUA TINGKAT", "RINGAN", "SEDANG", "BERAT"});
        cbDiscSanction = new JComboBox<>(new String[]{
                "SEMUA STATUS SANKSI",
                "AMAN (< 30 Poin)",
                "SP 1 (30 - 59 Poin)",
                "SP 2 (60 - 99 Poin)",
                "SP 3 / PANGGILAN ORTU (>= 100 Poin)"
        });

        String classLabel = canAccessHomeroomDisciplineReport()
                ? "Rombel Binaan:"
                : "Rombel Kelas:";

        addFormRow(form, gbc, 0, classLabel, cbDiscClass);
        addFormRow(form, gbc, 1, "Tingkat Pelanggaran:", cbDiscSeverity);
        addFormRow(form, gbc, 2, "Ambang Sanksi:", cbDiscSanction);

        card.add(form, BorderLayout.CENTER);
        card.add(createExportButtonRow(
                "Cetak PDF Pelanggaran",
                "Ekspor Excel Pelanggaran",
                () -> exportDiscipline(true),
                () -> exportDiscipline(false)
        ), BorderLayout.SOUTH);
        return card;
    }

    private JPanel createRestrictedDisciplineCard() {
        RoundedPanel card = createBaseReportCard(
                "3. Laporan Kedisiplinan, Poin & Sanksi",
                "Buku kendali riwayat pelanggaran siswa beserta rekap saldo poin dan status SP (LAP-04).",
                "lock",
                UiTheme.OUTLINE
        );

        RoundedPanel infoBox = new RoundedPanel(new BorderLayout(0, 10), 12, UiTheme.SURFACE_CONTAINER_LOW, UiTheme.CARD_BORDER);
        infoBox.setBorder(new EmptyBorder(14, 16, 14, 16));

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        JLabel badge = new JLabel("  AKSES TERBATAS: KHUSUS PIMPINAN, BK & WALI KELAS  ");
        badge.setFont(UiTheme.font(Font.BOLD, 10.5f));
        badge.setForeground(new Color(180, 83, 9));
        badge.setBackground(new Color(254, 243, 199));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(251, 191, 36), 1, true),
                new EmptyBorder(3, 6, 3, 6)
        ));
        badgeRow.add(badge);
        infoBox.add(badgeRow, BorderLayout.NORTH);

        JLabel lblDesc = new JLabel("<html><body style='width: 250px; font-size: 11px; color: #475569; line-height: 1.4;'>"
                + "Buku kendali riwayat pelanggaran dan rekapitulasi akumulasi poin sanksi siswa bersifat <b>konfidensial sekolah</b>.<br><br>"
                + "Hak ekspor berkas resmi (PDF & Excel) hanya dapat diakses oleh <b>Kepala Sekolah</b>, <b>Guru BK</b>, <b>Admin TU</b>, dan <b>Wali Kelas</b> (khusus rombel binaannya).<br><br>"
                + "Bagi Guru Pengajar / Piket yang memerlukan arsip laporan insiden, silakan berkoordinasi langsung dengan Tim Bimbingan Konseling (BK)."
                + "</body></html>");
        infoBox.add(lblDesc, BorderLayout.CENTER);

        card.add(infoBox, BorderLayout.CENTER);

        JButton btnLocked = new JButton("Otorisasi Terbatas (Terkunci)");
        btnLocked.setFont(UiTheme.font(Font.BOLD, 12f));
        btnLocked.setIcon(UiTheme.icon("lock", 15, UiTheme.ON_SURFACE_VARIANT));
        btnLocked.setForeground(UiTheme.ON_SURFACE_VARIANT);
        btnLocked.setBackground(UiTheme.SURFACE_CONTAINER_HIGH);
        btnLocked.setPreferredSize(new Dimension(100, 38));
        btnLocked.setEnabled(false);
        btnLocked.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

        JPanel bottomRow = new JPanel(new GridLayout(1, 1));
        bottomRow.setOpaque(false);
        bottomRow.add(btnLocked);
        card.add(bottomRow, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createCounselingReportCard() {
        String subDesc = "Buku kendali penanganan kasus siswa, rincian pelanggaran, dan evaluasi BK (LAP-05).";
        if (canAccessHomeroomDisciplineReport()) {
            String cName = (homeroomClass != null) ? homeroomClass.getClassName() : "Belum Ditugaskan";
            subDesc = "Laporan kasus konseling dan catatan pelanggaran siswa rombel binaan " + cName + " (LAP-05).";
        }

        RoundedPanel card = createBaseReportCard(
                "4. Laporan Bimbingan Konseling & Kasus Siswa",
                subDesc,
                "support_agent",
                UiTheme.WARNING
        );

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = createFormGbc();

        cbBkClass = new JComboBox<>();
        cbBkStatus = new JComboBox<>(new String[]{"SEMUA STATUS", "BARU", "PROSES", "SELESAI"});

        chkBkDate = new JCheckBox("Saring Rentang Tanggal");
        chkBkDate.setOpaque(false);
        chkBkDate.setFont(UiTheme.font(Font.BOLD, 12f));

        dpBkStart = new DatePickerField(LocalDate.now().minusMonths(3));
        dpBkStart.setEnabled(false);
        dpBkEnd = new DatePickerField(LocalDate.now());
        dpBkEnd.setEnabled(false);

        chkBkDate.addActionListener(e -> {
            boolean en = chkBkDate.isSelected();
            dpBkStart.setEnabled(en);
            dpBkEnd.setEnabled(en);
        });

        String classLabel = canAccessHomeroomDisciplineReport()
                ? "Rombel Binaan:"
                : "Rombel Kelas:";

        addFormRow(form, gbc, 0, classLabel, cbBkClass);
        addFormRow(form, gbc, 1, "Status Kasus:", cbBkStatus);
        addFormRow(form, gbc, 2, "Filter Periode:", chkBkDate);
        addFormRow(form, gbc, 3, "Tanggal Mulai:", dpBkStart);
        addFormRow(form, gbc, 4, "Tanggal Selesai:", dpBkEnd);

        card.add(form, BorderLayout.CENTER);

        // Opsi A: Susunan 2 Baris Tombol (2x2)
        JPanel buttonBox = new JPanel(new GridLayout(2, 1, 0, 6));
        buttonBox.setOpaque(false);

        // Baris 1: Tombol Utama Detail Kasus Siswa
        JPanel rowDetail = new JPanel(new GridLayout(1, 2, 8, 0));
        rowDetail.setOpaque(false);

        JButton btnPdfDetail = new JButton("Cetak PDF Detail");
        btnPdfDetail.setFont(UiTheme.font(Font.BOLD, 12f));
        btnPdfDetail.setForeground(Color.WHITE);
        btnPdfDetail.setBackground(UiTheme.PRIMARY);
        btnPdfDetail.setPreferredSize(new Dimension(100, 36));
        btnPdfDetail.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnPdfDetail.addActionListener(e -> exportCounselingDetail(true));

        JButton btnExcelDetail = new JButton("Ekspor Excel Detail");
        btnExcelDetail.setFont(UiTheme.font(Font.BOLD, 12f));
        btnExcelDetail.setForeground(Color.WHITE);
        btnExcelDetail.setBackground(UiTheme.SUCCESS);
        btnExcelDetail.setPreferredSize(new Dimension(100, 36));
        btnExcelDetail.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #10B981; hoverBackground: #059669");
        btnExcelDetail.addActionListener(e -> exportCounselingDetail(false));

        rowDetail.add(btnPdfDetail);
        rowDetail.add(btnExcelDetail);

        // Baris 2: Tombol Rekapitulasi Statistik Agregat
        JPanel rowStat = new JPanel(new GridLayout(1, 2, 8, 0));
        rowStat.setOpaque(false);

        JButton btnPdfStat = new JButton("Cetak PDF Statistik");
        btnPdfStat.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        btnPdfStat.setForeground(UiTheme.ON_SURFACE);
        btnPdfStat.setBackground(UiTheme.SURFACE_CONTAINER_HIGH);
        btnPdfStat.setPreferredSize(new Dimension(100, 32));
        btnPdfStat.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
        btnPdfStat.addActionListener(e -> exportCounseling(true));

        JButton btnExcelStat = new JButton("Ekspor Excel Statistik");
        btnExcelStat.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        btnExcelStat.setForeground(UiTheme.ON_SURFACE);
        btnExcelStat.setBackground(UiTheme.SURFACE_CONTAINER_HIGH);
        btnExcelStat.setPreferredSize(new Dimension(100, 32));
        btnExcelStat.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
        btnExcelStat.addActionListener(e -> exportCounseling(false));

        rowStat.add(btnPdfStat);
        rowStat.add(btnExcelStat);

        buttonBox.add(rowDetail);
        buttonBox.add(rowStat);

        card.add(buttonBox, BorderLayout.SOUTH);
        return card;
    }

    private JPanel createFeedbackReportCard() {
        RoundedPanel card = createBaseReportCard(
                "5. Laporan Rekapitulasi Aspirasi Sekolah",
                "Rekapitulasi masukan siswa dan usulan kedinasan guru/staf beserta status penanganan (LAP-06).",
                "support_agent",
                UiTheme.PRIMARY
        );

        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        GridBagConstraints gbc = createFormGbc();

        cbFeedbackSenderType = new JComboBox<>(new String[]{"SEMUA", "SISWA", "GURU / STAF"});
        cbFeedbackCategory = new JComboBox<>();
        cbFeedbackStatus = new JComboBox<>(new String[]{"SEMUA STATUS", "BARU", "DIBACA", "DIPROSES", "SELESAI"});

        chkFeedbackDate = new JCheckBox("Tgl:");
        chkFeedbackDate.setFont(UiTheme.font(Font.BOLD, 12f));
        chkFeedbackDate.setOpaque(false);
        dpFeedbackStart = new DatePickerField(LocalDate.now().minusMonths(1));
        dpFeedbackStart.setEnabled(false);
        dpFeedbackEnd = new DatePickerField(LocalDate.now());
        dpFeedbackEnd.setEnabled(false);

        chkFeedbackDate.addActionListener(e -> {
            boolean en = chkFeedbackDate.isSelected();
            dpFeedbackStart.setEnabled(en);
            dpFeedbackEnd.setEnabled(en);
        });

        JPanel dateRange = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        dateRange.setOpaque(false);
        dateRange.add(chkFeedbackDate);
        dateRange.add(dpFeedbackStart);
        dateRange.add(new JLabel("s/d"));
        dateRange.add(dpFeedbackEnd);

        addFormRow(form, gbc, 0, "Tipe Pengirim:", cbFeedbackSenderType);
        addFormRow(form, gbc, 1, "Kategori Usulan:", cbFeedbackCategory);
        addFormRow(form, gbc, 2, "Status Aspirasi:", cbFeedbackStatus);
        addFormRow(form, gbc, 3, "Periode Waktu:", dateRange);

        card.add(form, BorderLayout.CENTER);
        card.add(createExportButtonRow(
                "Cetak PDF Aspirasi",
                "Ekspor Excel (.xlsx)",
                () -> exportFeedback(true),
                () -> exportFeedback(false)
        ), BorderLayout.SOUTH);

        return card;
    }

    private JPanel createRestrictedFeedbackCard() {
        RoundedPanel card = createBaseReportCard(
                "5. Laporan Rekapitulasi Aspirasi Sekolah",
                "Khusus Administrator & Kepala Sekolah (LAP-06).",
                "support_agent",
                UiTheme.ON_SURFACE_VARIANT
        );

        JPanel infoBox = new JPanel(new BorderLayout(0, 8));
        infoBox.setOpaque(false);
        infoBox.setBorder(new EmptyBorder(12, 10, 12, 10));

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        badgeRow.setOpaque(false);
        JLabel badge = new JLabel(" Akses Dibatasi: Khusus Admin & Kepala Sekolah ");
        badge.setFont(UiTheme.font(Font.BOLD, 10.5f));
        badge.setForeground(new Color(180, 83, 9));
        badge.setBackground(new Color(254, 243, 199));
        badge.setOpaque(true);
        badge.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(251, 191, 36), 1, true),
                new EmptyBorder(3, 6, 3, 6)
        ));
        badgeRow.add(badge);
        infoBox.add(badgeRow, BorderLayout.NORTH);

        JLabel lblDesc = new JLabel("<html><body style='width: 250px; font-size: 11px; color: #475569; line-height: 1.4;'>"
                + "Laporan rekapitulasi aspirasi dan usulan sekolah merupakan dokumen manajerial internal yang hanya dapat diakses dan diekspor oleh <b>Administrator TU</b> dan <b>Kepala Sekolah</b>.<br><br>"
                + "Bagi Dewan Guru atau Staf yang memerlukan koordinasi tindak lanjut, silakan pantau status penanganan langsung melalui menu <b>Kotak Aspirasi</b>."
                + "</body></html>");
        infoBox.add(lblDesc, BorderLayout.CENTER);

        card.add(infoBox, BorderLayout.CENTER);

        JButton btnLocked = new JButton("Otorisasi Terbatas (Terkunci)");
        btnLocked.setFont(UiTheme.font(Font.BOLD, 12f));
        btnLocked.setIcon(UiTheme.icon("lock", 15, UiTheme.ON_SURFACE_VARIANT));
        btnLocked.setForeground(UiTheme.ON_SURFACE_VARIANT);
        btnLocked.setBackground(UiTheme.SURFACE_CONTAINER_HIGH);
        btnLocked.setPreferredSize(new Dimension(100, 38));
        btnLocked.setEnabled(false);
        btnLocked.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");

        JPanel bottomRow = new JPanel(new GridLayout(1, 1));
        bottomRow.setOpaque(false);
        bottomRow.add(btnLocked);
        card.add(bottomRow, BorderLayout.SOUTH);

        return card;
    }

    private RoundedPanel createBaseReportCard(String title, String desc, String iconName, Color accent) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), 16, Color.WHITE, UiTheme.CARD_BORDER);
        card.setBorder(new EmptyBorder(18, 20, 18, 20));

        JPanel header = new JPanel(new BorderLayout(12, 0));
        header.setOpaque(false);

        RoundedPanel iconBox = new RoundedPanel(new GridBagLayout(), 12, UiTheme.alpha(accent, 0.12), null);
        iconBox.setPreferredSize(new Dimension(42, 42));
        iconBox.add(new JLabel(UiTheme.icon(iconName, 22, accent)));
        header.add(iconBox, BorderLayout.WEST);

        JPanel textGroup = new JPanel(new GridLayout(2, 1, 0, 2));
        textGroup.setOpaque(false);
        JLabel lblT = new JLabel(title);
        lblT.setFont(UiTheme.font(Font.BOLD, 14.5f));
        lblT.setForeground(UiTheme.ON_SURFACE);
        JLabel lblD = new JLabel(desc);
        lblD.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        lblD.setForeground(UiTheme.ON_SURFACE_VARIANT);
        textGroup.add(lblT);
        textGroup.add(lblD);
        header.add(textGroup, BorderLayout.CENTER);

        card.add(header, BorderLayout.NORTH);
        return card;
    }

    private GridBagConstraints createFormGbc() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, JComponent comp) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.32;
        JLabel l = new JLabel(label);
        l.setFont(UiTheme.font(Font.BOLD, 12f));
        l.setForeground(UiTheme.ON_SURFACE);
        panel.add(l, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.68;
        comp.setFont(UiTheme.font(Font.PLAIN, 12f));
        panel.add(comp, gbc);
    }

    private JPanel createExportButtonRow(String pdfText, String excelText, Runnable onPdf, Runnable onExcel) {
        JPanel row = new JPanel(new GridLayout(1, 2, 10, 0));
        row.setOpaque(false);

        JButton btnPdf = new JButton(pdfText);
        btnPdf.setFont(UiTheme.font(Font.BOLD, 12f));
        btnPdf.setForeground(Color.WHITE);
        btnPdf.setBackground(UiTheme.PRIMARY);
        btnPdf.setPreferredSize(new Dimension(100, 38));
        btnPdf.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnPdf.addActionListener(e -> onPdf.run());

        JButton btnExcel = new JButton(excelText);
        btnExcel.setFont(UiTheme.font(Font.BOLD, 12f));
        btnExcel.setForeground(Color.WHITE);
        btnExcel.setBackground(UiTheme.SUCCESS);
        btnExcel.setPreferredSize(new Dimension(100, 38));
        btnExcel.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #10B981; hoverBackground: #059669");
        btnExcel.addActionListener(e -> onExcel.run());

        row.add(btnPdf);
        row.add(btnExcel);
        return row;
    }

    public void refreshData() {
        List<ClassRoom> classes = classRoomDao.findAll();
        populateClassCombo(cbMasterClass, classes);
        populateClassCombo(cbAttClass, classes);
        if (cbDiscClass != null) {
            if (canAccessHomeroomDisciplineReport()) {
                cbDiscClass.removeAllItems();
                if (homeroomClass != null) {
                    cbDiscClass.addItem(new ClassOption(homeroomClass.getId(), homeroomClass.getClassName() + " (Rombel Binaan)"));
                    cbDiscClass.setSelectedIndex(0);
                } else {
                    cbDiscClass.addItem(new ClassOption(null, "Belum Ditugaskan Rombel Binaan"));
                }
                cbDiscClass.setEnabled(false);
            } else {
                populateClassCombo(cbDiscClass, classes);
            }
        }
        if (cbBkClass != null) {
            if (canAccessHomeroomDisciplineReport()) {
                cbBkClass.removeAllItems();
                if (homeroomClass != null) {
                    cbBkClass.addItem(new ClassOption(homeroomClass.getId(), homeroomClass.getClassName() + " (Rombel Binaan)"));
                    cbBkClass.setSelectedIndex(0);
                } else {
                    cbBkClass.addItem(new ClassOption(null, "Belum Ditugaskan Rombel Binaan"));
                }
                cbBkClass.setEnabled(false);
            } else {
                populateClassCombo(cbBkClass, classes);
            }
        }
        if (cbFeedbackCategory != null) {
            cbFeedbackCategory.removeAllItems();
            cbFeedbackCategory.addItem(new CategoryOption(null, "Semua Kategori"));
            for (FeedbackCategory fc : new FeedbackService().getAllCategories()) {
                cbFeedbackCategory.addItem(new CategoryOption(fc.getId(), fc.getName()));
            }
        }
    }

    private void populateClassCombo(JComboBox<ClassOption> combo, List<ClassRoom> classes) {
        if (combo == null) return;
        combo.removeAllItems();
        combo.addItem(new ClassOption(null, "Semua Rombel Kelas"));
        for (ClassRoom cr : classes) {
            combo.addItem(new ClassOption(cr.getId(), cr.getClassName()));
        }
    }

    private File chooseOutputFile(String defaultName, boolean pdf) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(pdf ? "Simpan Laporan Resmi PDF" : "Simpan Laporan Excel (.xlsx)");
        String ext = pdf ? "pdf" : "xlsx";
        chooser.setFileFilter(new FileNameExtensionFilter(
                pdf ? "Dokumen PDF (*.pdf)" : "Microsoft Excel (*.xlsx)", ext));
        chooser.setSelectedFile(new File(defaultName + "." + ext));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = chooser.getSelectedFile();
            if (!f.getName().toLowerCase().endsWith("." + ext)) {
                f = new File(f.getParentFile(), f.getName() + "." + ext);
            }
            return f;
        }
        return null;
    }

    private void notifyExportSuccess(File file) {
        int res = JOptionPane.showConfirmDialog(this,
                "Berkas laporan berhasil dibuat:\n" + file.getAbsolutePath() + "\n\nBuka berkas sekarang?",
                "Ekspor Laporan Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
        if (res == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().open(file);
            } catch (Exception ignored) {
            }
        }
    }

    private void exportMasterStudent(boolean pdf) {
        ClassOption cls = (ClassOption) cbMasterClass.getSelectedItem();
        String status = (String) cbMasterStatus.getSelectedItem();
        File out = chooseOutputFile("Laporan_Data_Siswa_" + LocalDate.now(), pdf);
        if (out == null) return;

        try {
            List<Student> data = reportService.getMasterStudentReport(cls != null ? cls.id : null, status);
            String summary = "Kelas: " + (cls != null ? cls.label : "Semua") + "  |  Status: " + status + "  |  Total: " + data.size() + " Siswa";
            if (pdf) {
                PdfReportGenerator.exportMasterStudentsPdf(out, summary, data);
            } else {
                ExcelReportGenerator.exportMasterStudents(out, summary, data);
            }
            notifyExportSuccess(out);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportAttendance(boolean pdf) {
        ClassOption cls = (ClassOption) cbAttClass.getSelectedItem();
        int month = cbAttMonth.getSelectedIndex() + 1;
        int year = (Integer) spAttYear.getValue();
        String period = MONTH_NAMES[month - 1] + " " + year;

        File out = chooseOutputFile("Laporan_Rekap_Presensi_" + year + "_" + month, pdf);
        if (out == null) return;

        try {
            List<AttendanceSummary> data = reportService.getAttendanceRecapReport(cls != null ? cls.id : null, year, month);
            String className = cls != null ? cls.label : "Semua Rombel Kelas";
            if (pdf) {
                PdfReportGenerator.exportAttendanceRecapPdf(out, className, period, data);
            } else {
                ExcelReportGenerator.exportAttendanceRecap(out, className, period, data);
            }
            notifyExportSuccess(out);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan presensi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportDiscipline(boolean pdf) {
        if (canAccessHomeroomDisciplineReport() && homeroomClass == null) {
            JOptionPane.showMessageDialog(this,
                    "Akun Anda berstatus Wali Kelas namun belum ditugaskan pada rombel kelas aktif.\nSilakan hubungi Administrator TU.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ClassOption cls = (cbDiscClass != null) ? (ClassOption) cbDiscClass.getSelectedItem() : null;
        String sevStr = (cbDiscSeverity != null) ? (String) cbDiscSeverity.getSelectedItem() : null;
        SeverityLevel sev = (sevStr != null && !sevStr.startsWith("SEMUA")) ? SeverityLevel.fromString(sevStr) : null;

        int sancIdx = (cbDiscSanction != null) ? cbDiscSanction.getSelectedIndex() : 0;
        SanctionLevel sanc = switch (sancIdx) {
            case 1 -> SanctionLevel.AMAN;
            case 2 -> SanctionLevel.PERINGATAN_SP1;
            case 3 -> SanctionLevel.PERINGATAN_SP2;
            case 4 -> SanctionLevel.PANGGILAN_ORANG_TUA;
            default -> null;
        };

        File out = chooseOutputFile("Laporan_Kedisiplinan_Poin_" + LocalDate.now(), pdf);
        if (out == null) return;

        try {
            Integer classId = cls != null ? cls.id : null;
            if (canAccessHomeroomDisciplineReport() && homeroomClass != null) {
                classId = homeroomClass.getId();
            }

            List<Violation> violations = reportService.getViolationReport(currentUser, classId, sev, null, null);
            List<StudentDisciplineSummary> summaries = reportService.getDisciplineSummaryReport(currentUser, classId, sanc);

            String classDisplay = (cls != null ? cls.label : "Semua");
            if (canAccessHomeroomDisciplineReport() && homeroomClass != null) {
                classDisplay = homeroomClass.getClassName() + " (Kelas Binaan)";
            }

            String filterSummary = "Kelas: " + classDisplay
                    + "  |  Tingkat: " + (sev != null ? sev.getDisplayName() : "Semua")
                    + "  |  Ambang: " + (sanc != null ? sanc.getDisplayName() : "Semua");

            if (pdf) {
                PdfReportGenerator.exportViolationReportPdf(out, filterSummary, violations, summaries);
            } else {
                ExcelReportGenerator.exportViolationReport(out, filterSummary, violations, summaries);
            }
            notifyExportSuccess(out);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan kedisiplinan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCounseling(boolean pdf) {
        String start = chkBkDate.isSelected() ? dpBkStart.getDate().toString() : null;
        String end = chkBkDate.isSelected() ? dpBkEnd.getDate().toString() : null;
        String period = (start != null && end != null) ? (start + " s/d " + end) : "Seluruh Periode Tahun Ajaran";

        File out = chooseOutputFile("Laporan_Statistik_BK_" + LocalDate.now(), pdf);
        if (out == null) return;

        try {
            List<CounselingCategoryStat> stats = reportService.getCounselingStatistics(start, end);
            if (pdf) {
                PdfReportGenerator.exportCounselingStatsPdf(out, period, stats);
            } else {
                ExcelReportGenerator.exportCounselingStats(out, period, stats);
            }
            notifyExportSuccess(out);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor statistik BK: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportCounselingDetail(boolean pdf) {
        if (canAccessHomeroomDisciplineReport() && homeroomClass == null) {
            JOptionPane.showMessageDialog(this,
                    "Akun Anda berstatus Wali Kelas namun belum ditugaskan pada rombel kelas aktif.\nSilakan hubungi Administrator TU.",
                    "Akses Dibatasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ClassOption cls = (cbBkClass != null) ? (ClassOption) cbBkClass.getSelectedItem() : null;
        String statStr = (cbBkStatus != null) ? (String) cbBkStatus.getSelectedItem() : "SEMUA STATUS";
        String status = (statStr != null && !statStr.startsWith("SEMUA")) ? statStr : null;

        String start = chkBkDate.isSelected() ? dpBkStart.getDate().toString() : null;
        String end = chkBkDate.isSelected() ? dpBkEnd.getDate().toString() : null;

        File out = chooseOutputFile("Laporan_Detail_Kasus_BK_" + LocalDate.now(), pdf);
        if (out == null) return;

        try {
            Integer classId = cls != null ? cls.id : null;
            if (canAccessHomeroomDisciplineReport() && homeroomClass != null) {
                classId = homeroomClass.getId();
            }

            List<CounselingDetailItem> items = reportService.getCounselingDetailReport(currentUser, classId, status, start, end);

            String classDisplay = (cls != null ? cls.label : "Semua");
            if (canAccessHomeroomDisciplineReport() && homeroomClass != null) {
                classDisplay = homeroomClass.getClassName() + " (Kelas Binaan)";
            }

            String periodDisplay = (start != null && end != null) ? (start + " s/d " + end) : "Seluruh Periode";
            String filterSummary = "Kelas: " + classDisplay
                    + "  |  Status: " + (status != null ? status : "Semua")
                    + "  |  Periode: " + periodDisplay;

            if (pdf) {
                PdfReportGenerator.exportCounselingDetailPdf(out, filterSummary, items);
            } else {
                ExcelReportGenerator.exportCounselingDetailExcel(out, filterSummary, items);
            }
            notifyExportSuccess(out);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan detail BK: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void exportFeedback(boolean pdf) {
        if (!canAccessFeedbackReport()) {
            JOptionPane.showMessageDialog(this, "Akses ditolak: Hanya Administrator dan Kepala Sekolah yang berhak mengekspor laporan aspirasi.",
                    "Akses Terbatas", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String senderTypeRaw = (cbFeedbackSenderType != null) ? (String) cbFeedbackSenderType.getSelectedItem() : "SEMUA";
        String senderType;
        if ("SISWA".equalsIgnoreCase(senderTypeRaw)) {
            senderType = "SISWA";
        } else if ("GURU / STAF".equalsIgnoreCase(senderTypeRaw) || "GURU".equalsIgnoreCase(senderTypeRaw)) {
            senderType = "TEACHER";
        } else {
            senderType = null;
        }

        CategoryOption catOpt = (cbFeedbackCategory != null) ? (CategoryOption) cbFeedbackCategory.getSelectedItem() : null;
        Integer categoryId = (catOpt != null) ? catOpt.id : null;

        String statusRaw = (cbFeedbackStatus != null) ? (String) cbFeedbackStatus.getSelectedItem() : "SEMUA STATUS";
        String status = ("SEMUA STATUS".equalsIgnoreCase(statusRaw) || "SEMUA".equalsIgnoreCase(statusRaw)) ? null : statusRaw;

        String startDate = null;
        String endDate = null;
        if (chkFeedbackDate != null && chkFeedbackDate.isSelected()) {
            if (dpFeedbackStart != null && dpFeedbackStart.getDate() != null) {
                startDate = dpFeedbackStart.getDate().toString() + " 00:00:00";
            }
            if (dpFeedbackEnd != null && dpFeedbackEnd.getDate() != null) {
                endDate = dpFeedbackEnd.getDate().toString() + " 23:59:59";
            }
        }

        File out = chooseOutputFile("Laporan_Aspirasi_Sekolah_" + LocalDate.now(), pdf);
        if (out == null) return;

        try {
            List<Feedback> data = reportService.getFeedbackReport(currentUser, senderType, categoryId, status, startDate, endDate);
            String periodDisplay = (startDate != null && endDate != null)
                    ? (startDate.substring(0, 10) + " s/d " + endDate.substring(0, 10))
                    : "Seluruh Periode";
            String summary = "Tipe: " + senderTypeRaw
                    + "  |  Kategori: " + (catOpt != null ? catOpt.label : "Semua")
                    + "  |  Status: " + statusRaw
                    + "  |  Periode: " + periodDisplay
                    + "  |  Total: " + data.size() + " Aspirasi";

            if (pdf) {
                PdfReportGenerator.exportFeedbackReportPdf(out, summary, data);
            } else {
                ExcelReportGenerator.exportFeedbackReport(out, summary, data);
            }
            notifyExportSuccess(out);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan aspirasi: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private static class CategoryOption {
        final Integer id;
        final String label;

        CategoryOption(Integer id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class ClassOption {
        final Integer id;
        final String label;

        ClassOption(Integer id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
