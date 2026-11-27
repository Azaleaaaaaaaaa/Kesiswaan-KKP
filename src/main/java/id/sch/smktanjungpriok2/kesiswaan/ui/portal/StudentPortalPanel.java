package id.sch.smktanjungpriok2.kesiswaan.ui.portal;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.dao.AcademicYearDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.AttendanceDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.ViolationDao;
import id.sch.smktanjungpriok2.kesiswaan.model.AcademicYear;
import id.sch.smktanjungpriok2.kesiswaan.model.Attendance;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.SeverityLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.service.DisciplineService;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.FeedbackDetailDialog;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.FeedbackSubmissionDialog;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

/**
 * Portal Dashboard Mandiri Siswa (Read-Only Presensi & Poin + Pengajuan Aspirasi) (PTL-01 s/d PTL-04).
 */
public class StudentPortalPanel extends JPanel {

    private final User currentUser;
    private final FeedbackService feedbackService;
    private final DisciplineService disciplineService;
    private final StudentDao studentDao;
    private final AttendanceDao attendanceDao;
    private final ViolationDao violationDao;
    private final AcademicYearDao academicYearDao;

    private Student activeStudent;
    private JLabel lblStudentHeader;
    private JLabel lblStudentMeta;
    private JLabel lblKpiPoints;
    private JLabel lblKpiSanction;
    private JLabel lblKpiAttendance;
    private JLabel lblKpiFeedback;

    private JTabbedPane tabbedPane;
    private DefaultTableModel modelFeedback;
    private JTable tableFeedback;
    private List<Feedback> studentFeedbacks = new ArrayList<>();

    private DefaultTableModel modelAttendance;
    private DefaultTableModel modelViolations;

    public StudentPortalPanel(User currentUser) {
        this.currentUser = currentUser;
        this.feedbackService = new FeedbackService();
        this.disciplineService = new DisciplineService();
        this.studentDao = new StudentDao();
        this.attendanceDao = new AttendanceDao();
        this.violationDao = new ViolationDao();
        this.academicYearDao = new AcademicYearDao();

        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 18, 22));

        initComponents();
        refreshData();
    }

    private void initComponents() {
        JPanel topContainer = new JPanel(new BorderLayout(0, 12));
        topContainer.setOpaque(false);

        // 1. Hero Profile Banner (PTL-01)
        RoundedPanel hero = new RoundedPanel(new BorderLayout(16, 0), 18, UiTheme.SIDEBAR_BG, null);
        hero.setBorder(new EmptyBorder(18, 24, 18, 24));

        JPanel heroLeft = new JPanel(new GridLayout(2, 1, 0, 4));
        heroLeft.setOpaque(false);

        lblStudentHeader = new JLabel("Portal Mandiri Siswa");
        lblStudentHeader.setFont(UiTheme.font(Font.BOLD, 19f));
        lblStudentHeader.setForeground(Color.WHITE);

        lblStudentMeta = new JLabel("Memuat profil siswa...");
        lblStudentMeta.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        lblStudentMeta.setForeground(UiTheme.SIDEBAR_TEXT_MUTED);

        heroLeft.add(lblStudentHeader);
        heroLeft.add(lblStudentMeta);
        hero.add(heroLeft, BorderLayout.CENTER);

        JPanel heroRight = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        heroRight.setOpaque(false);

        JButton btnNewFeedback = new JButton("+ Kirim Aspirasi Baru");
        btnNewFeedback.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnNewFeedback.setForeground(Color.WHITE);
        btnNewFeedback.setBackground(UiTheme.PRIMARY);
        btnNewFeedback.setIcon(UiTheme.icon("support_agent", 16, Color.WHITE));
        btnNewFeedback.setIconTextGap(8);
        btnNewFeedback.setPreferredSize(new Dimension(195, 38));
        btnNewFeedback.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnNewFeedback.addActionListener(e -> openSubmitFeedbackDialog());

        JButton btnReload = new JButton("Muat Ulang");
        btnReload.setFont(UiTheme.font(Font.BOLD, 12f));
        btnReload.setPreferredSize(new Dimension(115, 38));
        btnReload.addActionListener(e -> refreshData());

        heroRight.add(btnNewFeedback);
        heroRight.add(btnReload);
        hero.add(heroRight, BorderLayout.EAST);

        topContainer.add(hero, BorderLayout.NORTH);

        // 2. 4 Kartu Indikator Kinerja Siswa (PTL-02)
        JPanel kpiGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        kpiGrid.setOpaque(false);
        kpiGrid.setPreferredSize(new Dimension(0, 88));

        lblKpiPoints = new JLabel("0 Poin");
        lblKpiSanction = new JLabel("Aman");
        lblKpiAttendance = new JLabel("100%");
        lblKpiFeedback = new JLabel("0 Aspirasi");

        kpiGrid.add(createKpiCard("Saldo Poin Pelanggaran", lblKpiPoints, "gavel", UiTheme.DANGER));
        kpiGrid.add(createKpiCard("Status Sanksi Saat Ini", lblKpiSanction, "verified_user", UiTheme.WARNING));
        kpiGrid.add(createKpiCard("Kehadiran Semester Ini", lblKpiAttendance, "calendar_today", UiTheme.SUCCESS));
        lblKpiAttendance.setFont(UiTheme.font(Font.BOLD, 12.5f));
        kpiGrid.add(createKpiCard("Kotak Aspirasi Saya", lblKpiFeedback, "support_agent", UiTheme.PRIMARY));

        topContainer.add(kpiGrid, BorderLayout.CENTER);
        add(topContainer, BorderLayout.NORTH);

        // 3. Tabbed Content (PTL-03 & PTL-04)
        RoundedPanel tabCard = new RoundedPanel(new BorderLayout(), 16, Color.WHITE, UiTheme.CARD_BORDER);
        tabCard.setBorder(new EmptyBorder(10, 14, 14, 14));

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UiTheme.font(Font.BOLD, 12.5f));

        tabbedPane.addTab("Aspirasi & Masukan Saya", createFeedbackTab());
        tabbedPane.addTab("Riwayat Kehadiran Saya (Baca-Saja)", createAttendanceTab());
        tabbedPane.addTab("Riwayat Poin & Pelanggaran Saya (Baca-Saja)", createViolationsTab());

        tabCard.add(tabbedPane, BorderLayout.CENTER);
        add(tabCard, BorderLayout.CENTER);
    }

    private JPanel createKpiCard(String title, JLabel valueLabel, String icon, Color color) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(12, 0), 14, Color.WHITE, UiTheme.CARD_BORDER);
        card.setBorder(new EmptyBorder(12, 16, 12, 16));

        RoundedPanel iconBox = new RoundedPanel(new GridBagLayout(), 12, UiTheme.alpha(color, 0.12), null);
        iconBox.setPreferredSize(new Dimension(40, 40));
        iconBox.add(new JLabel(UiTheme.icon(icon, 20, color)));
        card.add(iconBox, BorderLayout.WEST);

        JPanel text = new JPanel(new GridLayout(2, 1, 0, 2));
        text.setOpaque(false);
        JLabel t = new JLabel(title);
        t.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        t.setForeground(UiTheme.ON_SURFACE_VARIANT);

        valueLabel.setFont(UiTheme.font(Font.BOLD, 15.5f));
        valueLabel.setForeground(UiTheme.ON_SURFACE);

        text.add(t);
        text.add(valueLabel);
        card.add(text, BorderLayout.CENTER);
        return card;
    }

    private JPanel createFeedbackTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 4, 4, 4));

        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bar.setOpaque(false);

        JButton btnCreate = new JButton("+ Buat Aspirasi / Masukan Baru");
        btnCreate.setFont(UiTheme.font(Font.BOLD, 12f));
        btnCreate.setForeground(Color.WHITE);
        btnCreate.setBackground(UiTheme.PRIMARY);
        btnCreate.setPreferredSize(new Dimension(230, 36));
        btnCreate.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnCreate.addActionListener(e -> openSubmitFeedbackDialog());

        JButton btnView = new JButton("Lihat Rincian & Balasan Sekolah");
        btnView.setFont(UiTheme.font(Font.BOLD, 12f));
        btnView.setPreferredSize(new Dimension(230, 36));
        btnView.addActionListener(e -> openSelectedFeedbackDetail());

        bar.add(btnCreate);
        bar.add(btnView);
        p.add(bar, BorderLayout.NORTH);

        String[] cols = {"No", "Waktu Kirim", "Kategori Aspirasi", "Subjek Aspirasi", "Status", "Balasan", "Tanggapan Terakhir Sekolah"};
        modelFeedback = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0, 5 -> Integer.class;
                    case 4 -> FeedbackStatus.class;
                    default -> String.class;
                };
            }
        };

        tableFeedback = new JTable(modelFeedback);
        tableFeedback.setAutoCreateRowSorter(true);
        UiTheme.styleTable(tableFeedback);
        tableFeedback.getColumnModel().getColumn(4).setCellRenderer(new UiTheme.BadgeCellRenderer());

        tableFeedback.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tableFeedback.getSelectedRow() >= 0) {
                    openSelectedFeedbackDetail();
                }
            }
        });

        p.add(new JScrollPane(tableFeedback), BorderLayout.CENTER);
        return p;
    }

    private JPanel createAttendanceTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 4, 4, 4));

        String[] cols = {"No", "Tanggal Presensi", "Status Kehadiran", "Catatan / Keterangan", "Dicatat / Diverifikasi Oleh"};
        modelAttendance = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return columnIndex == 0 ? Integer.class : String.class;
            }
        };

        JTable table = new JTable(modelAttendance);
        table.setAutoCreateRowSorter(true);
        UiTheme.styleTable(table);
        table.getColumnModel().getColumn(2).setCellRenderer(new UiTheme.BadgeCellRenderer());

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    private JPanel createViolationsTab() {
        JPanel p = new JPanel(new BorderLayout(0, 10));
        p.setOpaque(false);
        p.setBorder(new EmptyBorder(10, 4, 4, 4));

        String[] cols = {"No", "Tanggal & Jam", "Jenis Pelanggaran", "Tingkat", "Poin", "Guru Pelapor", "Status Sanksi"};
        modelViolations = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0, 4 -> Integer.class;
                    case 3 -> SeverityLevel.class;
                    case 6 -> SanctionStatus.class;
                    default -> String.class;
                };
            }
        };

        JTable table = new JTable(modelViolations);
        table.setAutoCreateRowSorter(true);
        UiTheme.styleTable(table);
        table.getColumnModel().getColumn(3).setCellRenderer(new UiTheme.BadgeCellRenderer());
        table.getColumnModel().getColumn(6).setCellRenderer(new UiTheme.BadgeCellRenderer());

        p.add(new JScrollPane(table), BorderLayout.CENTER);
        return p;
    }

    public void showTab(int index) {
        if (tabbedPane != null && index >= 0 && index < tabbedPane.getTabCount()) {
            tabbedPane.setSelectedIndex(index);
        }
    }

    public void refreshData() {
        activeStudent = feedbackService.resolveStudentForUser(currentUser);

        if (activeStudent == null) {
            String displayName = currentUser != null ? currentUser.getDisplayName() : "Portal Mandiri Siswa";
            lblStudentHeader.setText(displayName);
            lblStudentMeta.setText("Akun belum terhubung dengan Data Pokok Siswa (NIS/NISN). Hubungi Bagian Kesiswaan/Admin.");
            lblKpiPoints.setText("0 Poin");
            lblKpiSanction.setText("Belum Terhubung");
            lblKpiAttendance.setText("-");
            lblKpiAttendance.setToolTipText(null);
            lblKpiFeedback.setText("0 Aspirasi");
            if (modelFeedback != null) modelFeedback.setRowCount(0);
            if (modelAttendance != null) modelAttendance.setRowCount(0);
            if (modelViolations != null) modelViolations.setRowCount(0);
            return;
        }

        lblStudentHeader.setText(activeStudent.getFullName() + " (" + activeStudent.getNis() + ")");
        lblStudentMeta.setText(String.format("NISN: %s  •  Rombel Kelas: %s  •  Status: %s",
                activeStudent.getNisn() != null ? activeStudent.getNisn() : "-",
                activeStudent.getCurrentClassName() != null ? activeStudent.getCurrentClassName() : "-",
                activeStudent.getStatus()));

        AcademicYear ay = academicYearDao.findActive();
        int ayId = ay != null ? ay.getId() : 1;

        // 1. Poin & Sanksi
        int totalPoints = violationDao.calculateStudentPoints(activeStudent.getId(), ayId);
        SanctionLevel sanction = disciplineService.determineSanctionLevel(totalPoints);
        lblKpiPoints.setText(totalPoints + " Poin");
        lblKpiSanction.setText(sanction.getDisplayName());

        // 2. Ringkasan Presensi (H/S/I/A lengkap + Tooltip)
        AttendanceSummary attSum = attendanceDao.getSummaryByStudent(activeStudent.getId(), ayId);
        double pct = attSum.getTotalRecorded() == 0 ? 100.0 : attSum.getAttendancePercentage();
        lblKpiAttendance.setText(String.format("%.1f%% (H:%d S:%d I:%d A:%d)",
                pct, attSum.getHadir(), attSum.getSakit(), attSum.getIzin(), attSum.getAlpa()));
        lblKpiAttendance.setFont(UiTheme.font(Font.BOLD, 12.5f));
        lblKpiAttendance.setToolTipText(String.format(
                "Kehadiran Semester Ini: Hadir %d hari, Sakit %d hari, Izin %d hari, Alpa %d hari (Total %d hari)",
                attSum.getHadir(), attSum.getSakit(), attSum.getIzin(), attSum.getAlpa(), attSum.getTotalRecorded()));

        // 3. Riwayat Aspirasi Siswa
        studentFeedbacks = feedbackService.getFeedbackHistoryForStudent(activeStudent.getId(), currentUser);
        lblKpiFeedback.setText(studentFeedbacks.size() + " Aspirasi");

        modelFeedback.setRowCount(0);
        int fNo = 1;
        for (Feedback f : studentFeedbacks) {
            String latest = f.getLatestResponseText() != null
                    ? (f.getLatestResponderName() + ": " + f.getLatestResponseText())
                    : "Belum ada balasan";
            modelFeedback.addRow(new Object[]{
                    fNo++,
                    f.getCreatedAt(),
                    f.getCategoryName(),
                    f.getSubject(),
                    f.getStatus(),
                    f.getResponseCount(),
                    latest
            });
        }

        // 4. Tabel Riwayat Presensi
        modelAttendance.setRowCount(0);
        List<Attendance> attRows = attendanceDao.findByStudent(activeStudent.getId(), ayId);
        int aNo = 1;
        for (Attendance a : attRows) {
            modelAttendance.addRow(new Object[]{
                    aNo++,
                    a.getAttendanceDate() != null ? a.getAttendanceDate().toString() : "-",
                    a.getStatus() != null ? a.getStatus().name() : "-",
                    a.getNotes() != null ? a.getNotes() : "-",
                    a.getUpdatedByName() != null ? a.getUpdatedByName() : "Sistem"
            });
        }

        // 5. Tabel Riwayat Pelanggaran
        modelViolations.setRowCount(0);
        List<Violation> vRows = violationDao.findViolationsByStudent(activeStudent.getId(), ayId);
        int vNo = 1;
        for (Violation v : vRows) {
            modelViolations.addRow(new Object[]{
                    vNo++,
                    v.getIncidentDate() + " " + (v.getIncidentTime() != null ? v.getIncidentTime() : ""),
                    v.getViolationName(),
                    v.getSeverityLevel(),
                    v.getPoints(),
                    v.getReporterName(),
                    v.getSanctionStatus()
            });
        }
    }

    private void openSubmitFeedbackDialog() {
        if (activeStudent == null) {
            JOptionPane.showMessageDialog(this,
                    "Akun Anda belum terhubung dengan Data Pokok Siswa.\n"
                    + "Pengajuan aspirasi hanya dapat dilakukan setelah akun Anda ditautkan dengan profil data siswa.",
                    "Profil Siswa Belum Terhubung", JOptionPane.WARNING_MESSAGE);
            return;
        }
        Window owner = SwingUtilities.getWindowAncestor(this);
        FeedbackSubmissionDialog dlg = new FeedbackSubmissionDialog(owner, currentUser, activeStudent);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            refreshData();
        }
    }

    private void openSelectedFeedbackDetail() {
        int viewRow = tableFeedback.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris aspirasi terlebih dahulu.",
                    "Pilih Aspirasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tableFeedback.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= studentFeedbacks.size()) return;
        Feedback selected = studentFeedbacks.get(modelRow);

        Window owner = SwingUtilities.getWindowAncestor(this);
        FeedbackDetailDialog dlg = new FeedbackDetailDialog(owner, selected.getId(), currentUser);
        dlg.setVisible(true);
    }
}
