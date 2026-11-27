package id.sch.smktanjungpriok2.kesiswaan.ui.dashboard;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.formdev.flatlaf.FlatClientProperties;

import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.SanctionLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.StudentDisciplineSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.service.DashboardService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

/**
 * Panel Dashboard Dinamis yang menyesuaikan antarmuka, metrik KPI, dan aksi operasional
 * secara kontekstual berdasarkan peran pengguna (Role-Tailored Dashboard).
 */
public class DashboardPanel extends JPanel {

    private final User user;
    private final DashboardService dashboardService;
    private final Consumer<String> navigationHandler;
    private final Consumer<Integer> attendanceClassHandler;

    private final JPanel contentContainer;

    public DashboardPanel(User user, Consumer<String> navigationHandler) {
        this(user, navigationHandler, null);
    }

    public DashboardPanel(User user, Consumer<String> navigationHandler, Consumer<Integer> attendanceClassHandler) {
        this.user = user;
        this.dashboardService = new DashboardService();
        this.navigationHandler = navigationHandler;
        this.attendanceClassHandler = attendanceClassHandler;

        setLayout(new BorderLayout(0, 0));
        setOpaque(false);

        contentContainer = new JPanel();
        contentContainer.setLayout(new BoxLayout(contentContainer, BoxLayout.Y_AXIS));
        contentContainer.setOpaque(false);
        contentContainer.setBorder(new EmptyBorder(20, 24, 20, 24));

        JScrollPane scroll = new JScrollPane(contentContainer);
        scroll.setBorder(null);
        scroll.setOpaque(false);
        scroll.getViewport().setOpaque(false);
        scroll.getVerticalScrollBar().setUnitIncrement(16);

        add(scroll, BorderLayout.CENTER);

        loadStats();
    }

    public void loadStats() {
        contentContainer.removeAll();

        if (user.getRole() == Role.GURU_PIKET) {
            buildPiketView(contentContainer);
        } else if (user.getRole() == Role.GURU || user.getRole() == Role.WALI_KELAS) {
            buildTeacherView(contentContainer);
        } else if (user.getRole() == Role.GURU_BK) {
            buildBkView(contentContainer);
        } else if (user.getRole() == Role.KEPALA_SEKOLAH) {
            buildKepalaSekolahView(contentContainer);
        } else {
            buildAdminView(contentContainer);
        }

        contentContainer.revalidate();
        contentContainer.repaint();
    }

    // =========================================================================
    // 1. TAMPILAN DASHBOARD WALI KELAS / GURU (Teacher View)
    // =========================================================================

    private void buildTeacherView(JPanel container) {
        DashboardService.TeacherDashboardData data = dashboardService.getTeacherDashboardData(user);
        ClassRoom homeroom = data.getHomeroomClass();
        boolean isWaliKelas = homeroom != null;

        // 1. Hero Welcome Card
        String subTitle;
        if (isWaliKelas) {
            subTitle = "Wali Kelas: " + homeroom.getClassName() + " (" + (homeroom.getDepartmentName() != null ? homeroom.getDepartmentName() : "") + ")"
                    + " • Tahun Ajaran " + (data.getActiveAcademicYear() != null ? data.getActiveAcademicYear().getDisplayName() : "2026/2027 Ganjil");
        } else {
            subTitle = "Tenaga Pendidik / Guru Mata Pelajaran • Tahun Ajaran "
                    + (data.getActiveAcademicYear() != null ? data.getActiveAcademicYear().getDisplayName() : "2026/2027 Ganjil");
        }

        container.add(createHeroCard(
                "SMK TANJUNG PRIOK 2 • DASHBOARD WALI KELAS & GURU",
                "Halo, " + user.getDisplayName(),
                subTitle
        ));
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 2. Stat Cards Grid (4 Kolom)
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 96));

        if (isWaliKelas) {
            statsGrid.add(createStatCard(
                    "Siswa Kelas Binaan",
                    data.getTotalStudents() + " Siswa",
                    data.getMaleCount() + " Laki-laki • " + data.getFemaleCount() + " Perempuan",
                    "school",
                    UiTheme.PRIMARY,
                    "STUDENT"
            ));

            String pctText = String.format(Locale.US, "%.1f%%", data.getAttendancePercentage());
            statsGrid.add(createStatCard(
                    "Kehadiran Hari Ini",
                    pctText,
                    data.getTodayHadir() + " Hadir dari " + data.getTotalStudents() + " Siswa",
                    "check_circle",
                    UiTheme.SUCCESS,
                    "ATTENDANCE"
            ));

            int nonHadir = data.getTodaySakit() + data.getTodayIzin() + data.getTodayAlpa();
            Color nonHadirColor = data.getTodayAlpa() > 0 ? UiTheme.hex("#BA1A1A") : UiTheme.WARNING;
            statsGrid.add(createStatCard(
                    "Tidak Hadir Hari Ini",
                    nonHadir + " Siswa",
                    data.getTodaySakit() + " S • " + data.getTodayIzin() + " I • " + data.getTodayAlpa() + " A",
                    "schedule",
                    nonHadirColor,
                    "ATTENDANCE"
            ));

            statsGrid.add(createStatCard(
                    "Catatan Disiplin Kelas",
                    data.getCountStudentsWithPoints() + " Siswa Berpoin",
                    data.getCountStudentsWithPoints() > 0 ? "Perlu Pembinaan" : "Kedisiplinan Tertib",
                    "gavel",
                    data.getCountStudentsWithPoints() > 0 ? UiTheme.WARNING : UiTheme.INDIGO,
                    "DISCIPLINE"
            ));
        } else {
            // Guru Pengajar Non-Wali Kelas
            statsGrid.add(createStatCard("Status Mengajar", "Guru Aktif", "Tenaga Pendidik", "badge", UiTheme.PRIMARY, null));
            statsGrid.add(createStatCard("Layanan Presensi", "Buka Presensi", "Catat Kehadiran", "calendar_today", UiTheme.SUCCESS, "ATTENDANCE"));
            statsGrid.add(createStatCard("Kedisiplinan", "Tata Tertib", "Lapor Pelanggaran", "gavel", UiTheme.WARNING, "DISCIPLINE"));
            statsGrid.add(createStatCard("Aturan Tata Tertib", "Pedoman Poin", "Katalog Pelanggaran", "verified_user", UiTheme.INDIGO, "DISCIPLINE"));
        }

        container.add(statsGrid);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 3. Pintasan Operasional Wali Kelas / Guru
        RoundedPanel actionsCard = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        actionsCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel titleActions = new JLabel(isWaliKelas ? "Pintasan Operasional & Administrasi Kelas" : "Pintasan Pengajaran & Kesiswaan");
        titleActions.setFont(UiTheme.font(Font.BOLD, 15f));
        titleActions.setForeground(UiTheme.ON_SURFACE);
        actionsCard.add(titleActions, BorderLayout.NORTH);

        JPanel btnGrid = new JPanel(new GridLayout(0, 4, 14, 12));
        btnGrid.setOpaque(false);

        if (isWaliKelas) {
            JButton btnPresensi = createQuickButton("+ Isi Presensi (" + homeroom.getClassName() + ")", "calendar_today");
            btnPresensi.addActionListener(e -> {
                if (attendanceClassHandler != null) {
                    attendanceClassHandler.accept(homeroom.getId());
                } else if (navigationHandler != null) {
                    navigationHandler.accept("ATTENDANCE");
                }
            });
            btnGrid.add(btnPresensi);

            JButton btnSiswa = createQuickButton("Data Siswa Kelas Saya", "school");
            btnSiswa.addActionListener(e -> {
                if (navigationHandler != null) navigationHandler.accept("STUDENT");
            });
            btnGrid.add(btnSiswa);

            JButton btnDisiplin = createQuickButton("Catat Pelanggaran Siswa", "gavel");
            btnDisiplin.addActionListener(e -> {
                if (navigationHandler != null) navigationHandler.accept("DISCIPLINE");
            });
            btnGrid.add(btnDisiplin);

            JButton btnLaporan = createQuickButton("Laporan Rekap Kelas", "filter_list");
            btnLaporan.addActionListener(e -> {
                if (navigationHandler != null) navigationHandler.accept("REPORT");
            });
            btnGrid.add(btnLaporan);
        } else {
            JButton btnPresensi = createQuickButton("Buka Lembar Presensi", "calendar_today");
            btnPresensi.addActionListener(e -> {
                if (navigationHandler != null) navigationHandler.accept("ATTENDANCE");
            });
            btnGrid.add(btnPresensi);

            JButton btnDisiplin = createQuickButton("Catat Pelanggaran Siswa", "gavel");
            btnDisiplin.addActionListener(e -> {
                if (navigationHandler != null) navigationHandler.accept("DISCIPLINE");
            });
            btnGrid.add(btnDisiplin);

            JButton btnTataTertib = createQuickButton("Buku Aturan Tata Tertib", "verified_user");
            btnTataTertib.addActionListener(e -> {
                if (navigationHandler != null) navigationHandler.accept("DISCIPLINE");
            });
            btnGrid.add(btnTataTertib);

            JButton btnLaporan = createQuickButton("Pusat Laporan", "filter_list");
            btnLaporan.addActionListener(e -> {
                if (navigationHandler != null) navigationHandler.accept("REPORT");
            });
            btnGrid.add(btnLaporan);
        }

        actionsCard.add(btnGrid, BorderLayout.CENTER);
        container.add(actionsCard);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 4. Tabel Daftar Siswa Kelas Binaan yang Memerlukan Perhatian
        if (isWaliKelas) {
            RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 12), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
            tableCard.setBorder(new EmptyBorder(18, 22, 18, 22));

            JPanel headerTable = new JPanel(new GridLayout(2, 1, 0, 2));
            headerTable.setOpaque(false);
            JLabel lblTableTitle = new JLabel("Daftar Siswa Kelas Binaan yang Memerlukan Perhatian Khusus (" + homeroom.getClassName() + ")");
            lblTableTitle.setFont(UiTheme.font(Font.BOLD, 15f));
            lblTableTitle.setForeground(UiTheme.ON_SURFACE);

            JLabel lblTableSub = new JLabel("Siswa dengan catatan pelanggaran aktif atau akumulasi poin tata tertib pada semester ini (Klik 2x untuk lihat detail)");
            lblTableSub.setFont(UiTheme.font(Font.PLAIN, 12f));
            lblTableSub.setForeground(UiTheme.ON_SURFACE_VARIANT);

            headerTable.add(lblTableTitle);
            headerTable.add(lblTableSub);
            tableCard.add(headerTable, BorderLayout.NORTH);

            List<StudentDisciplineSummary> attentionList = data.getAttentionStudents();
            if (attentionList.isEmpty()) {
                JPanel emptyBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
                emptyBox.setOpaque(false);
                JLabel lblEmpty = new JLabel("Seluruh siswa kelas " + homeroom.getClassName() + " tertib dan belum memiliki catatan pelanggaran aktif.");
                lblEmpty.setFont(UiTheme.font(Font.BOLD, 13f));
                lblEmpty.setForeground(UiTheme.SUCCESS);
                lblEmpty.setIcon(UiTheme.icon("check_circle", 18, UiTheme.SUCCESS));
                emptyBox.add(lblEmpty);
                tableCard.add(emptyBox, BorderLayout.CENTER);
            } else {
                String[] columns = {"No", "NIS", "Nama Lengkap Siswa", "Total Kasus", "Total Poin", "Tingkat Sanksi", "Insiden Terakhir"};
                DefaultTableModel model = new DefaultTableModel(columns, 0) {
                    @Override
                    public boolean isCellEditable(int r, int c) { return false; }
                };

                int no = 1;
                for (StudentDisciplineSummary s : attentionList) {
                    model.addRow(new Object[]{
                            no++,
                            s.getNis(),
                            s.getStudentName(),
                            s.getTotalViolations() + " Kali",
                            s.getTotalPoints() + " Poin",
                            s.getSanctionLevel() != null ? s.getSanctionLevel().getDisplayName() : "AMAN",
                            s.getLastIncidentDate() != null ? s.getLastIncidentDate() : "-"
                    });
                }

                JTable table = createStyledTable(model);
                table.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseClicked(MouseEvent e) {
                        if (e.getClickCount() == 2 && navigationHandler != null) {
                            navigationHandler.accept("DISCIPLINE");
                        }
                    }
                });

                JScrollPane tableScroll = new JScrollPane(table);
                tableScroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true));
                tableScroll.setPreferredSize(new Dimension(0, Math.min(220, 42 + attentionList.size() * 34)));
                tableCard.add(tableScroll, BorderLayout.CENTER);
            }

            container.add(tableCard);
        }
    }

    // =========================================================================
    // 2. TAMPILAN DASHBOARD GURU PIKET (Piket View)
    // =========================================================================

    private void buildPiketView(JPanel container) {
        DashboardService.PiketDashboardData data = dashboardService.getPiketDashboardData();

        // 1. Hero Card
        container.add(createHeroCard(
                "SMK TANJUNG PRIOK 2 • POS KETERTIBAN & PIKET KESISWAAN",
                "Halo, " + user.getDisplayName(),
                "Guru Piket Harian • " + LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID")))
        ));
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 2. Stat Cards Grid (4 Kolom)
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 96));

        statsGrid.add(createStatCard(
                "Kehadiran Hari Ini",
                data.getTodayHadir() + " Siswa Hadir",
                "Sakit: " + data.getTodaySakit() + " • Izin: " + data.getTodayIzin() + " • Alpa: " + data.getTodayAlpa(),
                "calendar_today",
                UiTheme.SUCCESS,
                "ATTENDANCE"
        ));

        Color lateColor = data.getTodayLateCount() > 0 ? UiTheme.WARNING : UiTheme.PRIMARY;
        statsGrid.add(createStatCard(
                "Terlambat Masuk",
                data.getTodayLateCount() + " Siswa",
                "Penjaringan Gerbang Pagi",
                "schedule",
                lateColor,
                "DISCIPLINE"
        ));

        Color violColor = data.getTodayViolationsCount() > 0 ? UiTheme.DANGER : UiTheme.INDIGO;
        statsGrid.add(createStatCard(
                "Catatan Pelanggaran",
                data.getTodayViolationsCount() + " Insiden",
                "Laporan Tertib Hari Ini",
                "gavel",
                violColor,
                "DISCIPLINE"
        ));

        statsGrid.add(createStatCard(
                "Status Tugas Piket",
                "Shift Aktif",
                "Ketertiban & Presensi Gerbang",
                "verified_user",
                UiTheme.PRIMARY,
                null
        ));

        container.add(statsGrid);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 3. Pintasan Operasional Pos Piket
        RoundedPanel actionsCard = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        actionsCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel titleActions = new JLabel("Pintasan Operasional Penjagaan & Ketertiban");
        titleActions.setFont(UiTheme.font(Font.BOLD, 15f));
        titleActions.setForeground(UiTheme.ON_SURFACE);
        actionsCard.add(titleActions, BorderLayout.NORTH);

        JPanel btnGrid = new JPanel(new GridLayout(0, 4, 14, 12));
        btnGrid.setOpaque(false);

        JButton btnPresensi = createQuickButton("+ Input Presensi Siswa", "calendar_today");
        btnPresensi.addActionListener(e -> {
            if (navigationHandler != null) navigationHandler.accept("ATTENDANCE");
        });
        btnGrid.add(btnPresensi);

        JButton btnDisiplin = createQuickButton("+ Catat Pelanggaran Siswa", "gavel");
        btnDisiplin.addActionListener(e -> {
            if (navigationHandler != null) navigationHandler.accept("DISCIPLINE");
        });
        btnGrid.add(btnDisiplin);

        JButton btnTataTertib = createQuickButton("Buku Aturan Tata Tertib", "verified_user");
        btnTataTertib.addActionListener(e -> {
            if (navigationHandler != null) navigationHandler.accept("DISCIPLINE");
        });
        btnGrid.add(btnTataTertib);

        JButton btnLaporan = createQuickButton("Pusat Laporan", "filter_list");
        btnLaporan.addActionListener(e -> {
            if (navigationHandler != null) navigationHandler.accept("REPORT");
        });
        btnGrid.add(btnLaporan);

        actionsCard.add(btnGrid, BorderLayout.CENTER);
        container.add(actionsCard);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 4. Tabel Kejadian Pelanggaran Hari Ini
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 12), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        tableCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel headerTable = new JPanel(new GridLayout(2, 1, 0, 2));
        headerTable.setOpaque(false);
        JLabel lblTableTitle = new JLabel("Daftar Kejadian Pelanggaran Tata Tertib Hari Ini");
        lblTableTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblTableTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblTableSub = new JLabel("Rekap seluruh insiden pelanggaran gerbang dan kelas yang tercatat pada hari ini (Klik 2x untuk lihat detail)");
        lblTableSub.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblTableSub.setForeground(UiTheme.ON_SURFACE_VARIANT);

        headerTable.add(lblTableTitle);
        headerTable.add(lblTableSub);
        tableCard.add(headerTable, BorderLayout.NORTH);

        List<Violation> todayViolations = data.getTodayViolationsList();
        if (todayViolations.isEmpty()) {
            JPanel emptyBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
            emptyBox.setOpaque(false);
            JLabel lblEmpty = new JLabel("Belum ada catatan pelanggaran yang dilaporkan pada hari ini. Kondisi sekolah tertib.");
            lblEmpty.setFont(UiTheme.font(Font.BOLD, 13f));
            lblEmpty.setForeground(UiTheme.SUCCESS);
            lblEmpty.setIcon(UiTheme.icon("check_circle", 18, UiTheme.SUCCESS));
            emptyBox.add(lblEmpty);
            tableCard.add(emptyBox, BorderLayout.CENTER);
        } else {
            String[] columns = {"No", "Waktu", "NIS", "Nama Lengkap Siswa", "Kelas", "Pelanggaran", "Poin", "Pelapor"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };

            int no = 1;
            for (Violation v : todayViolations) {
                model.addRow(new Object[]{
                        no++,
                        v.getIncidentTime() != null ? v.getIncidentTime() : "-",
                        v.getStudentNis(),
                        v.getStudentName(),
                        v.getClassName(),
                        v.getViolationName(),
                        "+" + v.getPoints() + " Poin",
                        v.getReporterName() != null ? v.getReporterName() : "-"
                });
            }

            JTable table = createStyledTable(model);
            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && navigationHandler != null) {
                        navigationHandler.accept("DISCIPLINE");
                    }
                }
            });

            JScrollPane tableScroll = new JScrollPane(table);
            tableScroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true));
            tableScroll.setPreferredSize(new Dimension(0, Math.min(240, 42 + todayViolations.size() * 34)));
            tableCard.add(tableScroll, BorderLayout.CENTER);
        }

        container.add(tableCard);
    }

    // =========================================================================
    // 2. TAMPILAN DASHBOARD GURU BK (Bimbingan Konseling View)
    // =========================================================================

    private void buildBkView(JPanel container) {
        DashboardService.BkDashboardData data = dashboardService.getBkDashboardData();

        // 1. Hero Card
        container.add(createHeroCard(
                "SMK TANJUNG PRIOK 2 • LAYANAN BIMBINGAN KONSELING & KEDISIPLINAN",
                "Halo, " + user.getDisplayName(),
                "Guru Bimbingan Konseling (BK) • Tahun Ajaran "
                        + (data.getActiveAcademicYear() != null ? data.getActiveAcademicYear().getDisplayName() : "2026/2027 Ganjil")
        ));
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 2. Stat Cards Grid (4 Kolom)
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 96));

        Color spColor = data.getTotalSpActive() > 0 ? UiTheme.hex("#BA1A1A") : UiTheme.SUCCESS;
        statsGrid.add(createStatCard(
                "Siswa Status SP",
                data.getTotalSpActive() + " Siswa",
                "SP1: " + data.getCountSp1() + " • SP2: " + data.getCountSp2() + " • SP3: " + data.getCountSp3(),
                "gavel",
                spColor,
                "DISCIPLINE"
        ));

        statsGrid.add(createStatCard(
                "Konseling Dalam Proses",
                data.getActiveCounselings() + " Kasus",
                "Perlu Pendampingan Aktif",
                "support_agent",
                UiTheme.PRIMARY,
                "DISCIPLINE"
        ));

        statsGrid.add(createStatCard(
                "Kasus Selesai Bulan Ini",
                data.getResolvedCounselingsThisMonth() + " Kasus",
                "Terselesaikan (Resolved)",
                "check_circle",
                UiTheme.SUCCESS,
                "DISCIPLINE"
        ));

        statsGrid.add(createStatCard(
                "Pelanggaran Minggu Ini",
                data.getTotalViolationsThisWeek() + " Insiden Baru",
                "7 Hari Terakhir",
                "warning",
                UiTheme.WARNING,
                "DISCIPLINE"
        ));

        container.add(statsGrid);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 3. Pintasan Khusus Guru BK
        RoundedPanel actionsCard = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        actionsCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JLabel titleActions = new JLabel("Pintasan Layanan Bimbingan & Penanganan Siswa");
        titleActions.setFont(UiTheme.font(Font.BOLD, 15f));
        titleActions.setForeground(UiTheme.ON_SURFACE);
        actionsCard.add(titleActions, BorderLayout.NORTH);

        JPanel btnGrid = new JPanel(new GridLayout(0, 4, 14, 12));
        btnGrid.setOpaque(false);

        JButton btnKonseling = createQuickButton("+ Catat Sesi Konseling Baru", "support_agent");
        btnKonseling.addActionListener(e -> {
            if (navigationHandler != null) navigationHandler.accept("DISCIPLINE");
        });
        btnGrid.add(btnKonseling);

        JButton btnMonitoring = createQuickButton("Monitoring Poin & Status SP", "gavel");
        btnMonitoring.addActionListener(e -> {
            if (navigationHandler != null) navigationHandler.accept("DISCIPLINE");
        });
        btnGrid.add(btnMonitoring);

        JButton btnSurat = createQuickButton("Cetak Surat Panggilan Ortu", "print");
        btnSurat.addActionListener(e -> {
            if (navigationHandler != null) navigationHandler.accept("DISCIPLINE");
        });
        btnGrid.add(btnSurat);

        JButton btnLaporan = createQuickButton("Pusat Laporan Kasus BK", "filter_list");
        btnLaporan.addActionListener(e -> {
            if (navigationHandler != null) navigationHandler.accept("REPORT");
        });
        btnGrid.add(btnLaporan);

        actionsCard.add(btnGrid, BorderLayout.CENTER);
        container.add(actionsCard);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 4. Tabel Top 5 Siswa Berisiko Tinggi
        RoundedPanel tableCard = new RoundedPanel(new BorderLayout(0, 12), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        tableCard.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel headerTable = new JPanel(new GridLayout(2, 1, 0, 2));
        headerTable.setOpaque(false);
        JLabel lblTableTitle = new JLabel("Top Siswa dengan Akumulasi Poin Tertinggi (Prioritas Pendampingan)");
        lblTableTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblTableTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblTableSub = new JLabel("Daftar siswa dengan akumulasi poin tertinggi yang memerlukan tindak lanjut atau bimbingan konseling (Klik 2x untuk lihat detail)");
        lblTableSub.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblTableSub.setForeground(UiTheme.ON_SURFACE_VARIANT);

        headerTable.add(lblTableTitle);
        headerTable.add(lblTableSub);
        tableCard.add(headerTable, BorderLayout.NORTH);

        List<StudentDisciplineSummary> topRisky = data.getTopRiskyStudents();
        if (topRisky.isEmpty()) {
            JPanel emptyBox = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 20));
            emptyBox.setOpaque(false);
            JLabel lblEmpty = new JLabel("Tidak ada siswa dengan catatan poin pelanggaran aktif di sekolah saat ini.");
            lblEmpty.setFont(UiTheme.font(Font.BOLD, 13f));
            lblEmpty.setForeground(UiTheme.SUCCESS);
            lblEmpty.setIcon(UiTheme.icon("check_circle", 18, UiTheme.SUCCESS));
            emptyBox.add(lblEmpty);
            tableCard.add(emptyBox, BorderLayout.CENTER);
        } else {
            String[] columns = {"No", "NIS", "Nama Lengkap Siswa", "Rombel Kelas", "Total Poin", "Tingkat Sanksi", "Insiden Terakhir"};
            DefaultTableModel model = new DefaultTableModel(columns, 0) {
                @Override
                public boolean isCellEditable(int r, int c) { return false; }
            };

            int no = 1;
            for (StudentDisciplineSummary s : topRisky) {
                model.addRow(new Object[]{
                        no++,
                        s.getNis(),
                        s.getStudentName(),
                        s.getClassName(),
                        s.getTotalPoints() + " Poin",
                        s.getSanctionLevel() != null ? s.getSanctionLevel().getDisplayName() : "AMAN",
                        s.getLastIncidentDate() != null ? s.getLastIncidentDate() : "-"
                });
            }

            JTable table = createStyledTable(model);
            table.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (e.getClickCount() == 2 && navigationHandler != null) {
                        navigationHandler.accept("DISCIPLINE");
                    }
                }
            });

            JScrollPane tableScroll = new JScrollPane(table);
            tableScroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true));
            tableScroll.setPreferredSize(new Dimension(0, Math.min(220, 42 + topRisky.size() * 34)));
            tableCard.add(tableScroll, BorderLayout.CENTER);
        }

        container.add(tableCard);
    }

    // =========================================================================
    // 3. TAMPILAN DASHBOARD ADMIN KESISWAAN (Admin View)
    // =========================================================================

    private void buildAdminView(JPanel container) {
        DashboardService.AdminDashboardData data = dashboardService.getAdminDashboardData();

        // 1. Hero Card
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID")));
        container.add(createHeroCard(
                "SMK TANJUNG PRIOK 2 • SISTEM INFORMASI MANAJEMEN KESISWAAN",
                "Selamat Datang, " + user.getDisplayName(),
                today + " • Sesi Peran: " + user.getRole().getDisplayName()
        ));
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 2. Stat Cards Grid (4 Kolom Utama - Selalu Stabil di Posisi Atas)
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 96));

        statsGrid.add(createStatCard("Total Siswa", data.getTotalStudents() + " Siswa", data.getActiveStudents() + " Siswa Aktif", "school", UiTheme.PRIMARY, "STUDENT"));
        statsGrid.add(createStatCard("Tenaga Pendidik", data.getTotalTeachers() + " Guru", "Lihat Data Guru", "badge", UiTheme.INDIGO, "TEACHER"));
        statsGrid.add(createStatCard("Rombongan Belajar", data.getTotalClasses() + " Rombel", "Lihat Data Kelas", "meeting_room", UiTheme.SUCCESS, "CLASS"));
        statsGrid.add(createStatCard("Program Keahlian", "3 Jurusan", "AKL • ML • MP", "verified_user", UiTheme.WARNING, null));

        container.add(statsGrid);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 3. Widget "Agenda & Tindak Lanjut Segera Hari Ini" (Action Cards Hub - Opsi 1)
        RoundedPanel agendaSection = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        agendaSection.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel headerAgenda = new JPanel(new GridLayout(2, 1, 0, 2));
        headerAgenda.setOpaque(false);

        JLabel lblAgendaTitle = new JLabel("Agenda & Tindak Lanjut Segera Hari Ini");
        lblAgendaTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblAgendaTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblAgendaSub = new JLabel("Pemantauan aspirasi masuk dan kepatuhan tindak lanjut sanksi tata tertib siswa secara berkala");
        lblAgendaSub.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblAgendaSub.setForeground(UiTheme.ON_SURFACE_VARIANT);

        headerAgenda.add(lblAgendaTitle);
        headerAgenda.add(lblAgendaSub);
        agendaSection.add(headerAgenda, BorderLayout.NORTH);

        JPanel hubGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        hubGrid.setOpaque(false);

        // Card 1: Aspirasi Siswa
        if (data.getPendingFeedbacks() > 0) {
            hubGrid.add(createActionHubCard(
                    "Kotak Aspirasi Siswa",
                    data.getPendingFeedbacks() + " Baru",
                    Color.WHITE,
                    UiTheme.PRIMARY,
                    "Aspirasi siswa menunggu tanggapan resmi sekolah",
                    "support_agent",
                    UiTheme.PRIMARY,
                    "Buka Kotak Aspirasi",
                    UiTheme.PRIMARY,
                    Color.WHITE,
                    () -> { if (navigationHandler != null) navigationHandler.accept("FEEDBACK"); }
            ));
        } else {
            hubGrid.add(createActionHubCard(
                    "Kotak Aspirasi Siswa",
                    "✓ Semua Tuntas",
                    Color.WHITE,
                    UiTheme.SUCCESS,
                    "Seluruh aspirasi siswa telah ditanggapi dan diproses",
                    "support_agent",
                    UiTheme.SUCCESS,
                    "Lihat Riwayat Aspirasi",
                    UiTheme.SURFACE_CONTAINER_LOW,
                    UiTheme.PRIMARY,
                    () -> { if (navigationHandler != null) navigationHandler.accept("FEEDBACK"); }
            ));
        }

        // Card 2: Penanganan Kedisiplinan & SP
        if (data.getTotalActiveSp() > 0) {
            hubGrid.add(createActionHubCard(
                    "Penanganan Disiplin & SP",
                    data.getTotalActiveSp() + " Kasus Aktif",
                    Color.WHITE,
                    UiTheme.hex("#BA1A1A"),
                    "Siswa mencapai batas poin SP dan butuh tindak lanjut",
                    "gavel",
                    UiTheme.hex("#BA1A1A"),
                    "Tangani Sanksi Sekarang",
                    UiTheme.hex("#BA1A1A"),
                    Color.WHITE,
                    () -> { if (navigationHandler != null) navigationHandler.accept("DISCIPLINE"); }
            ));
        } else {
            hubGrid.add(createActionHubCard(
                    "Penanganan Disiplin & SP",
                    "✓ Semua Tuntas",
                    Color.WHITE,
                    UiTheme.SUCCESS,
                    "Seluruh sanksi pelanggaran telah diselesaikan (Tuntas)",
                    "gavel",
                    UiTheme.SUCCESS,
                    "Buku Kedisiplinan",
                    UiTheme.SURFACE_CONTAINER_LOW,
                    UiTheme.PRIMARY,
                    () -> { if (navigationHandler != null) navigationHandler.accept("DISCIPLINE"); }
            ));
        }

        agendaSection.add(hubGrid, BorderLayout.CENTER);
        container.add(agendaSection);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 4. Quick Shortcuts
        RoundedPanel actionsCard = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        actionsCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JLabel titleActions = new JLabel("Pintasan Akses Cepat Operasional");
        titleActions.setFont(UiTheme.font(Font.BOLD, 15f));
        titleActions.setForeground(UiTheme.ON_SURFACE);
        actionsCard.add(titleActions, BorderLayout.NORTH);

        JPanel btnGrid = new JPanel(new GridLayout(0, 4, 14, 12));
        btnGrid.setOpaque(false);

        btnGrid.add(createQuickButton("+ Tambah Siswa Baru", "school", "STUDENT"));
        btnGrid.add(createQuickButton("+ Tambah Guru / Staf", "badge", "TEACHER"));
        btnGrid.add(createQuickButton("Pengaturan Rombel / Kelas", "meeting_room", "CLASS"));
        btnGrid.add(createQuickButton("Presensi Siswa Harian", "calendar_today", "ATTENDANCE"));
        btnGrid.add(createQuickButton("Kedisiplinan & BK", "gavel", "DISCIPLINE"));
        btnGrid.add(createQuickButton("Kotak Aspirasi Siswa", "support_agent", "FEEDBACK"));
        btnGrid.add(createQuickButton("Pusat Laporan (PDF/Excel)", "filter_list", "REPORT"));
        btnGrid.add(createQuickButton("Kelola Akun Pengguna", "account_circle", "USER"));

        actionsCard.add(btnGrid, BorderLayout.CENTER);
        container.add(actionsCard);
    }

    // =========================================================================
    // 4. TAMPILAN DASHBOARD KEPALA SEKOLAH (Executive View)
    // =========================================================================

    private void buildKepalaSekolahView(JPanel container) {
        DashboardService.AdminDashboardData data = dashboardService.getAdminDashboardData();

        // 1. Hero Card Eksekutif
        String today = LocalDate.now().format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID")));
        container.add(createHeroCard(
                "SMK TANJUNG PRIOK 2 • PORTAL EKSEKUTIF KEPALA SEKOLAH",
                "Selamat Datang, " + user.getDisplayName(),
                today + " • Pengawasan & Evaluasi Kesiswaan Menyeluruh"
        ));
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 2. Stat Cards Grid (4 Kolom Utama)
        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 16, 0));
        statsGrid.setOpaque(false);
        statsGrid.setPreferredSize(new Dimension(0, 96));

        statsGrid.add(createStatCard("Total Siswa", data.getTotalStudents() + " Siswa", data.getActiveStudents() + " Siswa Aktif", "school", UiTheme.PRIMARY, "STUDENT"));
        statsGrid.add(createStatCard("Tenaga Pendidik", data.getTotalTeachers() + " Guru", "Lihat Data Guru", "badge", UiTheme.INDIGO, "TEACHER"));
        statsGrid.add(createStatCard("Rombongan Belajar", data.getTotalClasses() + " Rombel", "Lihat Data Kelas", "meeting_room", UiTheme.SUCCESS, "CLASS"));
        statsGrid.add(createStatCard("Program Keahlian", "3 Jurusan", "AKL • ML • MP", "verified_user", UiTheme.WARNING, null));

        container.add(statsGrid);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 3. Widget Pengawasan Mutu & Kedisiplinan
        RoundedPanel agendaSection = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        agendaSection.setBorder(new EmptyBorder(18, 22, 18, 22));

        JPanel headerAgenda = new JPanel(new GridLayout(2, 1, 0, 2));
        headerAgenda.setOpaque(false);

        JLabel lblAgendaTitle = new JLabel("Pemantauan Mutu, Aspirasi & Ketertiban Sekolah");
        lblAgendaTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblAgendaTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblAgendaSub = new JLabel("Supervisi berkala terhadap masukan aspirasi siswa dan penanganan kasus kedisiplinan");
        lblAgendaSub.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblAgendaSub.setForeground(UiTheme.ON_SURFACE_VARIANT);

        headerAgenda.add(lblAgendaTitle);
        headerAgenda.add(lblAgendaSub);
        agendaSection.add(headerAgenda, BorderLayout.NORTH);

        JPanel hubGrid = new JPanel(new GridLayout(1, 2, 16, 0));
        hubGrid.setOpaque(false);

        // Card 1: Aspirasi Siswa
        if (data.getPendingFeedbacks() > 0) {
            hubGrid.add(createActionHubCard(
                    "Kotak Aspirasi Siswa",
                    data.getPendingFeedbacks() + " Baru",
                    Color.WHITE,
                    UiTheme.PRIMARY,
                    "Aspirasi peserta didik menunggu tanggapan pihak sekolah",
                    "support_agent",
                    UiTheme.PRIMARY,
                    "Pantau Kotak Aspirasi",
                    UiTheme.PRIMARY,
                    Color.WHITE,
                    () -> { if (navigationHandler != null) navigationHandler.accept("FEEDBACK"); }
            ));
        } else {
            hubGrid.add(createActionHubCard(
                    "Kotak Aspirasi Siswa",
                    "✓ Terpantau Tuntas",
                    Color.WHITE,
                    UiTheme.SUCCESS,
                    "Seluruh aspirasi siswa telah ditanggapi dan diproses tuntas",
                    "support_agent",
                    UiTheme.SUCCESS,
                    "Lihat Riwayat Aspirasi",
                    UiTheme.SURFACE_CONTAINER_LOW,
                    UiTheme.PRIMARY,
                    () -> { if (navigationHandler != null) navigationHandler.accept("FEEDBACK"); }
            ));
        }

        // Card 2: Penanganan Kedisiplinan & SP
        if (data.getTotalActiveSp() > 0) {
            hubGrid.add(createActionHubCard(
                    "Penanganan Disiplin & SP",
                    data.getTotalActiveSp() + " Kasus Aktif",
                    Color.WHITE,
                    UiTheme.hex("#BA1A1A"),
                    "Peserta didik dalam masa pembinaan atau batas sanksi SP",
                    "gavel",
                    UiTheme.hex("#BA1A1A"),
                    "Pantau Status Sanksi",
                    UiTheme.hex("#BA1A1A"),
                    Color.WHITE,
                    () -> { if (navigationHandler != null) navigationHandler.accept("DISCIPLINE"); }
            ));
        } else {
            hubGrid.add(createActionHubCard(
                    "Penanganan Disiplin & SP",
                    "✓ Kondisi Tertib",
                    Color.WHITE,
                    UiTheme.SUCCESS,
                    "Tidak ada kasus pelanggaran berstatus sanksi aktif",
                    "gavel",
                    UiTheme.SUCCESS,
                    "Buku Kedisiplinan",
                    UiTheme.SURFACE_CONTAINER_LOW,
                    UiTheme.PRIMARY,
                    () -> { if (navigationHandler != null) navigationHandler.accept("DISCIPLINE"); }
            ));
        }

        agendaSection.add(hubGrid, BorderLayout.CENTER);
        container.add(agendaSection);
        container.add(Box.createRigidArea(new Dimension(0, 18)));

        // 4. Quick Shortcuts (Supervisi & Laporan Eksekutif - Tanpa Tombol Input Data)
        RoundedPanel actionsCard = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        actionsCard.setBorder(new EmptyBorder(20, 22, 22, 22));

        JLabel titleActions = new JLabel("Pintasan Supervisi & Pelaporan Eksekutif");
        titleActions.setFont(UiTheme.font(Font.BOLD, 15f));
        titleActions.setForeground(UiTheme.ON_SURFACE);
        actionsCard.add(titleActions, BorderLayout.NORTH);

        JPanel btnGrid = new JPanel(new GridLayout(0, 4, 14, 12));
        btnGrid.setOpaque(false);

        btnGrid.add(createQuickButton("Direktori Data Siswa", "school", "STUDENT"));
        btnGrid.add(createQuickButton("Direktori Guru & Staf", "badge", "TEACHER"));
        btnGrid.add(createQuickButton("Daftar Rombel / Kelas", "meeting_room", "CLASS"));
        btnGrid.add(createQuickButton("Rekapitulasi Presensi", "calendar_today", "ATTENDANCE"));
        btnGrid.add(createQuickButton("Monitoring Kedisiplinan", "gavel", "DISCIPLINE"));
        btnGrid.add(createQuickButton("Pemantauan Aspirasi", "support_agent", "FEEDBACK"));
        btnGrid.add(createQuickButton("Pusat Laporan Eksekutif", "filter_list", "REPORT"));
        btnGrid.add(createQuickButton("Supervisi Akun Pengguna", "account_circle", "USER"));

        actionsCard.add(btnGrid, BorderLayout.CENTER);
        container.add(actionsCard);
    }

    // =========================================================================
    // HELPER KOMPONEN UI MODERN & AESTHETICS
    // =========================================================================

    private JPanel createHeroCard(String tagText, String titleText, String subText) {
        RoundedPanel hero = new RoundedPanel(new BorderLayout(24, 0), 20, UiTheme.SIDEBAR_BG, null)
                .withShadow(12);
        hero.setBorder(new EmptyBorder(22, 28, 22, 28));

        JPanel heroLeft = new JPanel(new GridLayout(3, 1, 0, 4));
        heroLeft.setOpaque(false);

        JLabel lblTag = new JLabel(tagText);
        lblTag.setFont(UiTheme.font(Font.BOLD, 11f));
        lblTag.setForeground(UiTheme.SECONDARY_FIXED);

        JLabel lblWelcome = new JLabel(titleText);
        lblWelcome.setFont(UiTheme.font(Font.BOLD, 22f));
        lblWelcome.setForeground(Color.WHITE);

        JLabel lblDate = new JLabel(subText);
        lblDate.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        lblDate.setForeground(UiTheme.SIDEBAR_TEXT_MUTED);

        heroLeft.add(lblTag);
        heroLeft.add(lblWelcome);
        heroLeft.add(lblDate);
        hero.add(heroLeft, BorderLayout.CENTER);

        return hero;
    }

    private JPanel createActionHubCard(
            String title,
            String badgeText,
            Color badgeFg,
            Color badgeBg,
            String description,
            String iconName,
            Color iconColor,
            String buttonText,
            Color buttonBg,
            Color buttonFg,
            Runnable action
    ) {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 10), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER)
                .withShadow(4);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Top Row: Icon + Title on left, Badge on right
        JPanel topPanel = new JPanel(new BorderLayout(10, 0));
        topPanel.setOpaque(false);

        JPanel leftTop = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftTop.setOpaque(false);

        RoundedPanel iconBox = new RoundedPanel(new GridBagLayout(), 12, UiTheme.alpha(iconColor, 0.12), null);
        iconBox.setPreferredSize(new Dimension(36, 36));
        iconBox.add(new JLabel(UiTheme.icon(iconName, 20, iconColor)));
        leftTop.add(iconBox);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiTheme.font(Font.BOLD, 13.5f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);
        leftTop.add(lblTitle);

        topPanel.add(leftTop, BorderLayout.WEST);

        // Badge Pill
        RoundedPanel badge = new RoundedPanel(new GridBagLayout(), 10, badgeBg, null);
        badge.setBorder(new EmptyBorder(3, 10, 3, 10));
        JLabel lblBadge = new JLabel(badgeText);
        lblBadge.setFont(UiTheme.font(Font.BOLD, 11f));
        lblBadge.setForeground(badgeFg);
        badge.add(lblBadge);
        topPanel.add(badge, BorderLayout.EAST);

        card.add(topPanel, BorderLayout.NORTH);

        // Middle: Description
        JLabel lblDesc = new JLabel(description);
        lblDesc.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblDesc.setForeground(UiTheme.ON_SURFACE_VARIANT);
        lblDesc.setBorder(new EmptyBorder(2, 4, 2, 4));
        card.add(lblDesc, BorderLayout.CENTER);

        // Bottom: Action Button
        JButton btn = new JButton(buttonText);
        btn.setFont(UiTheme.font(Font.BOLD, 12f));
        btn.setForeground(buttonFg);
        btn.setBackground(buttonBg);
        btn.setPreferredSize(new Dimension(0, 36));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0; focusWidth: 0");
        if (action != null) {
            btn.addActionListener(e -> action.run());
            card.setCursor(new Cursor(Cursor.HAND_CURSOR));
            card.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    action.run();
                }
            });
        }

        card.add(btn, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createStatCard(String title, String valText, String subText, String iconName, Color themeColor, String targetMenu) {
        RoundedPanel p = new RoundedPanel(new BorderLayout(12, 0), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER)
                .withShadow(6);
        p.setBorder(new EmptyBorder(14, 16, 14, 16));

        // Icon Box
        RoundedPanel iconBox = new RoundedPanel(new GridBagLayout(), 14, UiTheme.alpha(themeColor, 0.12), null);
        iconBox.setPreferredSize(new Dimension(42, 42));
        iconBox.add(new JLabel(UiTheme.icon(iconName, 22, themeColor)));
        p.add(iconBox, BorderLayout.WEST);

        // Content
        JPanel body = new JPanel(new GridLayout(3, 1, 0, 2));
        body.setOpaque(false);

        JLabel t = new JLabel(title);
        t.setFont(UiTheme.font(Font.PLAIN, 12f));
        t.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JLabel valLabel = new JLabel(valText);
        valLabel.setFont(UiTheme.font(Font.BOLD, 17f));
        valLabel.setForeground(UiTheme.ON_SURFACE);

        JLabel sub = new JLabel(subText);
        sub.setFont(UiTheme.font(Font.BOLD, 11f));
        sub.setForeground(themeColor);

        if (targetMenu != null) {
            p.setCursor(new Cursor(Cursor.HAND_CURSOR));
            p.addMouseListener(new MouseAdapter() {
                @Override
                public void mouseClicked(MouseEvent e) {
                    if (navigationHandler != null) navigationHandler.accept(targetMenu);
                }
            });
        }

        body.add(t);
        body.add(valLabel);
        body.add(sub);
        p.add(body, BorderLayout.CENTER);

        return p;
    }

    private JButton createQuickButton(String text, String iconName) {
        JButton b = new JButton(text);
        b.setFont(UiTheme.font(Font.BOLD, 12.5f));
        b.setPreferredSize(new Dimension(0, 44));
        b.setIcon(UiTheme.icon(iconName, 18, UiTheme.PRIMARY));
        b.setIconTextGap(10);
        b.setForeground(UiTheme.PRIMARY);
        b.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 12; background: #F0F3FC; hoverBackground: #E0E7FF");
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return b;
    }

    private JButton createQuickButton(String text, String iconName, String targetMenu) {
        JButton b = createQuickButton(text, iconName);
        b.addActionListener(e -> {
            if (navigationHandler != null && targetMenu != null)
                navigationHandler.accept(targetMenu);
        });
        return b;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setFont(UiTheme.font(Font.PLAIN, 12f));
        table.setRowHeight(32);
        table.getTableHeader().setFont(UiTheme.font(Font.BOLD, 12f));
        table.getTableHeader().setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        table.getTableHeader().setForeground(UiTheme.ON_SURFACE);
        table.setShowGrid(false);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setCursor(new Cursor(Cursor.HAND_CURSOR));

        // Center No, NIS, Poin
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(0).setPreferredWidth(45);
        table.getColumnModel().getColumn(0).setMaxWidth(55);
        table.getColumnModel().getColumn(0).setCellRenderer(center);
        table.getColumnModel().getColumn(1).setPreferredWidth(100);
        table.getColumnModel().getColumn(1).setCellRenderer(center);

        // Badge renderer untuk status sanksi
        table.getColumnModel().getColumn(5).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected, boolean hasFocus, int r, int c) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, r, c);
                lbl.setHorizontalAlignment(SwingConstants.CENTER);
                String val = String.valueOf(value);
                if (val.contains("SP 3") || val.contains("Panggilan") || val.contains("SP3")) {
                    lbl.setForeground(UiTheme.hex("#BA1A1A"));
                    lbl.setFont(UiTheme.font(Font.BOLD, 11.5f));
                } else if (val.contains("SP 2") || val.contains("SP2")) {
                    lbl.setForeground(UiTheme.hex("#EA580C"));
                    lbl.setFont(UiTheme.font(Font.BOLD, 11.5f));
                } else if (val.contains("SP 1") || val.contains("SP1")) {
                    lbl.setForeground(UiTheme.hex("#D97706"));
                    lbl.setFont(UiTheme.font(Font.BOLD, 11.5f));
                } else {
                    lbl.setForeground(UiTheme.hex("#16A34A"));
                    lbl.setFont(UiTheme.font(Font.PLAIN, 11.5f));
                }
                return lbl;
            }
        });

        return table;
    }
}
