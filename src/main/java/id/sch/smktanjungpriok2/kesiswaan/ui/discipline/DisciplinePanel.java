package id.sch.smktanjungpriok2.kesiswaan.ui.discipline;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.model.*;
import id.sch.smktanjungpriok2.kesiswaan.service.CounselingService;
import id.sch.smktanjungpriok2.kesiswaan.service.DisciplineService;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.DatePickerField;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel Modul Tata Tertib, Sistem Poin Kedisiplinan, Ambang Sanksi,
 * Ekspor Surat Panggilan Orang Tua PDF, dan Bimbingan Konseling (BK) Privat.
 */
public class DisciplinePanel extends JPanel {

    private final User currentUser;
    private final DisciplineService disciplineService;
    private final CounselingService counselingService;
    private final ClassRoomDao classRoomDao;
    private final StudentDao studentDao;
    private final TeacherDao teacherDao;
    private ClassRoom homeroomClass;
    private Teacher currentTeacher;

    private JTabbedPane tabbedPane;

    // --- TAB 1: PELANGGARAN ---
    private JTable tableViolations;
    private DefaultTableModel modelViolations;
    private JComboBox<ClassRoom> cbClassFilterTab1;
    private JTextField tfSearchTab1;
    private JCheckBox chkDateFilterTab1;
    private DatePickerField dpStartDateTab1;
    private DatePickerField dpEndDateTab1;
    private List<Violation> currentViolations;

    // --- TAB 2: MONITORING SALDO POIN ---
    private JTable tableMonitoring;
    private DefaultTableModel modelMonitoring;
    private JComboBox<ClassRoom> cbClassFilterTab2;
    private JCheckBox chkOnlyViolating;
    private JLabel lblStatTotalViolations;
    private JLabel lblStatSp1;
    private JLabel lblStatSp2;
    private JLabel lblStatSp3;
    private List<StudentDisciplineSummary> currentSummaries;

    // --- TAB 3: BIMBINGAN KONSELING (BK) ---
    private JTable tableCounseling;
    private DefaultTableModel modelCounseling;
    private JComboBox<String> cbCounselingStatusFilter;
    private List<CounselingSession> currentSessions;

    // --- TAB 4: MASTER JENIS PELANGGARAN ---
    private JTable tableMaster;
    private DefaultTableModel modelMaster;
    private JTextField tfMasterSearch;
    private JButton btnMasterAll;
    private JButton btnMasterRingan;
    private JButton btnMasterSedang;
    private JButton btnMasterBerat;
    private SeverityLevel masterSeverityFilter = null;
    private final java.util.List<ViolationType> allMasterTypes = new java.util.ArrayList<>();
    private final java.util.List<ViolationType> filteredMasterTypes = new java.util.ArrayList<>();
    private JButton btnMasterAdd;
    private JButton btnMasterEdit;
    private JButton btnMasterDelete;

    private boolean suppressFilterEvents = false;
    private final UiTheme.BadgeCellRenderer badgeRenderer = new UiTheme.BadgeCellRenderer();

    public DisciplinePanel(User currentUser) {
        this.currentUser = currentUser;
        this.disciplineService = new DisciplineService();
        this.counselingService = new CounselingService();
        this.classRoomDao = new ClassRoomDao();
        this.studentDao = new StudentDao();
        this.teacherDao = new TeacherDao();
        if (this.currentUser != null) {
            if (this.currentUser.getRole() == Role.WALI_KELAS) {
                this.homeroomClass = new MasterDataService().getHomeroomClassForUser(this.currentUser);
            }
            this.currentTeacher = teacherDao.findByUserId(this.currentUser.getId());
            if (this.currentTeacher == null && this.currentUser.getFullName() != null) {
                for (Teacher t : teacherDao.findAll()) {
                    if (t.getFullName().equalsIgnoreCase(this.currentUser.getFullName().trim())) {
                        this.currentTeacher = t;
                        break;
                    }
                }
            }
        }

        initComponents();
        loadAllData();
    }

    private boolean canHandleSanctions() {
        return currentUser != null && (currentUser.getRole() == Role.ADMIN
                || currentUser.getRole() == Role.GURU_BK
                || currentUser.getRole() == Role.WALI_KELAS);
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        setBackground(UiTheme.CANVAS_BG);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(14, 24, 14, 24)
        ));

        JLabel lblTitle = new JLabel("Modul Tata Tertib, Kedisiplinan & Bimbingan Konseling");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 17f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        String subText = "Pencatatan pelanggaran, akumulasi poin, evaluasi ambang sanksi bertahap, surat panggilan orang tua, dan layanan BK";
        if (currentUser != null) {
            if (currentUser.getRole() == Role.GURU) {
                String teacherName = (currentTeacher != null) ? currentTeacher.getFullName() : currentUser.getDisplayName();
                subText = "Portal Pelaporan Pelanggaran Guru Pengajar • Menampilkan catatan yang dilaporkan oleh " + teacherName;
            } else if (currentUser.getRole() == Role.GURU_PIKET) {
                subText = "Pos Pelaporan Kedisiplinan Guru Piket • Pencatatan cepat insiden siswa dan verifikasi tata tertib";
            } else if (currentUser.getRole() == Role.WALI_KELAS && homeroomClass != null) {
                subText = "Monitoring kedisiplinan dan pembinaan siswa kelas binaan " + homeroomClass.getClassName();
            }
        }
        JLabel lblSubtitle = new JLabel(subText);
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);
        headerPanel.add(titleBox, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Center: Tabbed Pane
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(UiTheme.font(Font.BOLD, 12.5f));
        tabbedPane.setBorder(new EmptyBorder(12, 20, 15, 20));

        tabbedPane.addTab("Catatan Pelanggaran Siswa", createTabViolations());
        tabbedPane.addTab("Monitoring Saldo Poin & Sanksi", createTabMonitoring());

        if (counselingService.canAccess(currentUser)) {
            tabbedPane.addTab("Layanan Bimbingan Konseling (BK)", createTabCounseling());
        } else {
            tabbedPane.addTab("Layanan Bimbingan Konseling (BK) [Privat]", createTabRestrictedCounseling());
        }

        tabbedPane.addTab("Master Aturan & Bobot Poin", createTabMasterViolations());

        add(tabbedPane, BorderLayout.CENTER);
    }

    // ==========================================
    // TAB 1: CATATAN PELANGGARAN SISWA
    // ==========================================

    private JPanel createTabViolations() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UiTheme.CANVAS_BG);

        // Toolbar dengan tata letak 2 baris terstruktur agar tombol tidak tumpang tindih
        JPanel toolbar = new JPanel(new GridLayout(2, 1, 0, 8));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        // Baris 1: Filter & Pencarian
        JPanel rowFilter = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowFilter.setOpaque(false);

        tfSearchTab1 = new JTextField(14);
        tfSearchTab1.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari siswa / nama / NIS / jenis...");
        tfSearchTab1.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        tfSearchTab1.setPreferredSize(new Dimension(190, 34));
        tfSearchTab1.addActionListener(e -> loadViolationsData());

        cbClassFilterTab1 = new JComboBox<>();
        cbClassFilterTab1.setFont(UiTheme.font(Font.PLAIN, 12f));
        cbClassFilterTab1.setPreferredSize(new Dimension(135, 34));
        cbClassFilterTab1.addActionListener(e -> {
            if (!suppressFilterEvents) loadViolationsData();
        });

        chkDateFilterTab1 = new JCheckBox("Filter Tgl:");
        chkDateFilterTab1.setFont(UiTheme.font(Font.PLAIN, 12f));
        chkDateFilterTab1.setOpaque(false);

        dpStartDateTab1 = new DatePickerField(LocalDate.now());
        dpStartDateTab1.setPreferredSize(new Dimension(135, 34));
        dpStartDateTab1.setEnabled(false);
        dpStartDateTab1.setMaxDate(LocalDate.now());

        JLabel lblToDate = new JLabel("s/d");
        lblToDate.setFont(UiTheme.font(Font.PLAIN, 12f));

        dpEndDateTab1 = new DatePickerField(LocalDate.now());
        dpEndDateTab1.setPreferredSize(new Dimension(135, 34));
        dpEndDateTab1.setEnabled(false);
        dpEndDateTab1.setMaxDate(LocalDate.now());

        chkDateFilterTab1.addActionListener(e -> {
            boolean enabled = chkDateFilterTab1.isSelected();
            dpStartDateTab1.setEnabled(enabled);
            dpEndDateTab1.setEnabled(enabled);
            loadViolationsData();
        });

        dpStartDateTab1.setOnDateChanged(d -> {
            if (chkDateFilterTab1.isSelected()) loadViolationsData();
        });
        dpEndDateTab1.setOnDateChanged(d -> {
            if (chkDateFilterTab1.isSelected()) loadViolationsData();
        });

        JButton btnFilter = new JButton("Filter");
        btnFilter.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnFilter.setPreferredSize(new Dimension(75, 34));
        btnFilter.addActionListener(e -> loadViolationsData());

        JButton btnRefreshTab1 = new JButton("Muat Ulang");
        btnRefreshTab1.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnRefreshTab1.setPreferredSize(new Dimension(95, 34));
        btnRefreshTab1.addActionListener(e -> {
            tfSearchTab1.setText("");
            if (cbClassFilterTab1.getItemCount() > 0) cbClassFilterTab1.setSelectedIndex(0);
            chkDateFilterTab1.setSelected(false);
            dpStartDateTab1.setEnabled(false);
            dpEndDateTab1.setEnabled(false);
            loadViolationsData();
        });

        rowFilter.add(new JLabel("Pencarian:"));
        rowFilter.add(tfSearchTab1);
        rowFilter.add(new JLabel("Kelas:"));
        rowFilter.add(cbClassFilterTab1);
        rowFilter.add(chkDateFilterTab1);
        rowFilter.add(dpStartDateTab1);
        rowFilter.add(lblToDate);
        rowFilter.add(dpEndDateTab1);
        rowFilter.add(btnFilter);
        rowFilter.add(btnRefreshTab1);

        // Baris 2: Tombol Aksi Operasional & Sanksi
        JPanel rowActions = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        rowActions.setOpaque(false);

        JButton btnAdd = new JButton("+ Catat Pelanggaran");
        btnAdd.setFont(UiTheme.font(Font.BOLD, 12f));
        btnAdd.setBackground(UiTheme.PRIMARY);
        btnAdd.setForeground(Color.WHITE);
        btnAdd.setPreferredSize(new Dimension(165, 34));
        btnAdd.addActionListener(e -> openAddViolationDialog());

        JButton btnSanction = new JButton("Tindak Lanjut / Sanksi");
        btnSanction.setFont(UiTheme.font(Font.BOLD, 12f));
        btnSanction.setBackground(UiTheme.hex("#D97706"));
        btnSanction.setForeground(Color.WHITE);
        btnSanction.setPreferredSize(new Dimension(175, 34));
        btnSanction.addActionListener(e -> handleSanctionFollowUp());

        JButton btnParentNotice = new JButton("Cetak Surat SP / Panggilan (PDF)");
        btnParentNotice.setFont(UiTheme.font(Font.BOLD, 12f));
        btnParentNotice.setBackground(UiTheme.hex("#DC2626"));
        btnParentNotice.setForeground(Color.WHITE);
        btnParentNotice.setPreferredSize(new Dimension(225, 34));
        btnParentNotice.addActionListener(e -> openParentNoticeDialogFromTab1());

        JButton btnPhoto = new JButton("Lihat Foto Bukti");
        btnPhoto.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnPhoto.setPreferredSize(new Dimension(135, 34));
        btnPhoto.addActionListener(e -> openPhotoViewer());

        JButton btnDelete = new JButton("Hapus");
        btnDelete.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnDelete.setForeground(UiTheme.DANGER);
        btnDelete.setPreferredSize(new Dimension(90, 34));
        btnDelete.addActionListener(e -> deleteSelectedViolation());

        if (currentUser != null && currentUser.getRole() != Role.KEPALA_SEKOLAH) {
            rowActions.add(btnAdd);
        }
        if (canHandleSanctions()) {
            rowActions.add(btnSanction);
        }
        if (canHandleSanctions() || (currentUser != null && currentUser.getRole() == Role.KEPALA_SEKOLAH)) {
            rowActions.add(btnParentNotice);
        }
        rowActions.add(btnPhoto);
        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            rowActions.add(btnDelete);
        }

        toolbar.add(rowFilter);
        toolbar.add(rowActions);
        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"No", "Waktu Kejadian", "NIS", "Nama Siswa", "Kelas", "Pelanggaran", "Tingkat", "Poin", "Guru Pelapor", "Bukti Foto", "Status"};
        modelViolations = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0:
                    case 7:
                        return Integer.class;
                    case 6:
                        return SeverityLevel.class;
                    case 10:
                        return SanctionStatus.class;
                    default:
                        return String.class;
                }
            }
        };

        tableViolations = new JTable(modelViolations);
        UiTheme.styleTable(tableViolations);
        tableViolations.setAutoCreateRowSorter(true);

        // Column widths
        tableViolations.getColumnModel().getColumn(0).setPreferredWidth(35);
        tableViolations.getColumnModel().getColumn(1).setPreferredWidth(110);
        tableViolations.getColumnModel().getColumn(2).setPreferredWidth(60);
        tableViolations.getColumnModel().getColumn(3).setPreferredWidth(140);
        tableViolations.getColumnModel().getColumn(4).setPreferredWidth(65);
        tableViolations.getColumnModel().getColumn(5).setPreferredWidth(210);
        tableViolations.getColumnModel().getColumn(6).setPreferredWidth(75);
        tableViolations.getColumnModel().getColumn(7).setPreferredWidth(50);
        tableViolations.getColumnModel().getColumn(8).setPreferredWidth(120);
        tableViolations.getColumnModel().getColumn(9).setPreferredWidth(80);
        tableViolations.getColumnModel().getColumn(10).setPreferredWidth(85);

        // Custom Flyweight Cell Renderers for Badges
        tableViolations.getColumnModel().getColumn(6).setCellRenderer(badgeRenderer);
        tableViolations.getColumnModel().getColumn(10).setCellRenderer(badgeRenderer);

        JScrollPane scroll = new JScrollPane(tableViolations);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    // ==========================================
    // TAB 2: MONITORING SALDO POIN & AMBANG SANKSI
    // ==========================================

    private JPanel createTabMonitoring() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UiTheme.CANVAS_BG);

        // Stats Cards Row
        JPanel statsRow = new JPanel(new GridLayout(1, 4, 12, 0));
        statsRow.setOpaque(false);

        lblStatTotalViolations = new JLabel("0 Siswa", SwingConstants.CENTER);
        lblStatSp1 = new JLabel("0 Siswa", SwingConstants.CENTER);
        lblStatSp2 = new JLabel("0 Siswa", SwingConstants.CENTER);
        lblStatSp3 = new JLabel("0 Siswa", SwingConstants.CENTER);

        statsRow.add(createStatCard("Total Siswa Melanggar", lblStatTotalViolations, UiTheme.PRIMARY, "#EFF6FF"));
        statsRow.add(createStatCard("Status SP 1 (>=30 Poin)", lblStatSp1, UiTheme.WARNING, "#FFFBEB"));
        statsRow.add(createStatCard("Status SP 2 (>=60 Poin)", lblStatSp2, UiTheme.hex("#EA580C"), "#FFEDD5"));
        statsRow.add(createStatCard("SP 3 / Panggil Ortu (>=100)", lblStatSp3, UiTheme.DANGER, "#FEE2E2"));

        panel.add(statsRow, BorderLayout.NORTH);

        // Center Container
        JPanel centerPanel = new JPanel(new BorderLayout(0, 8));
        centerPanel.setOpaque(false);

        // Toolbar Tab 2
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));

        cbClassFilterTab2 = new JComboBox<>();
        cbClassFilterTab2.setFont(UiTheme.font(Font.PLAIN, 12f));
        cbClassFilterTab2.setPreferredSize(new Dimension(160, 34));
        cbClassFilterTab2.addActionListener(e -> {
            if (!suppressFilterEvents) loadMonitoringData();
        });

        chkOnlyViolating = new JCheckBox("Hanya Siswa Berpoin", false);
        chkOnlyViolating.setFont(UiTheme.font(Font.PLAIN, 12f));
        chkOnlyViolating.setOpaque(false);
        chkOnlyViolating.addActionListener(e -> {
            if (!suppressFilterEvents) loadMonitoringData();
        });

        JButton btnRefresh = new JButton("Muat Ulang");
        btnRefresh.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnRefresh.setPreferredSize(new Dimension(100, 34));
        btnRefresh.addActionListener(e -> loadMonitoringData());

        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBox.setOpaque(false);
        leftBox.add(new JLabel("Filter Kelas:"));
        leftBox.add(cbClassFilterTab2);
        leftBox.add(chkOnlyViolating);
        leftBox.add(btnRefresh);

        JButton btnViewHistory = new JButton("Lihat Riwayat Pelanggaran");
        btnViewHistory.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnViewHistory.setPreferredSize(new Dimension(185, 34));
        btnViewHistory.addActionListener(e -> viewStudentViolationsFromMonitoring());

        JButton btnNotice = new JButton("Cetak Surat SP / Panggilan (PDF)");
        btnNotice.setFont(UiTheme.font(Font.BOLD, 12f));
        btnNotice.setBackground(UiTheme.hex("#DC2626"));
        btnNotice.setForeground(Color.WHITE);
        btnNotice.setPreferredSize(new Dimension(225, 34));
        btnNotice.addActionListener(e -> openParentNoticeDialogFromTab2());

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBox.setOpaque(false);
        rightBox.add(btnViewHistory);
        if (canHandleSanctions() || (currentUser != null && currentUser.getRole() == Role.KEPALA_SEKOLAH)) {
            rightBox.add(btnNotice);
        }

        toolbar.add(leftBox, BorderLayout.WEST);
        toolbar.add(rightBox, BorderLayout.EAST);

        centerPanel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"No", "NIS", "Nama Lengkap Siswa", "Kelas", "Jumlah Kasus", "Saldo Poin", "Tingkat Ambang Sanksi", "Kejadian Terakhir"};
        modelMonitoring = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0:
                    case 4:
                    case 5:
                        return Integer.class;
                    case 6:
                        return Object.class;
                    default:
                        return String.class;
                }
            }
        };

        tableMonitoring = new JTable(modelMonitoring);
        UiTheme.styleTable(tableMonitoring);
        tableMonitoring.setAutoCreateRowSorter(true);

        tableMonitoring.getColumnModel().getColumn(0).setPreferredWidth(40);
        tableMonitoring.getColumnModel().getColumn(1).setPreferredWidth(70);
        tableMonitoring.getColumnModel().getColumn(2).setPreferredWidth(200);
        tableMonitoring.getColumnModel().getColumn(3).setPreferredWidth(80);
        tableMonitoring.getColumnModel().getColumn(4).setPreferredWidth(90);
        tableMonitoring.getColumnModel().getColumn(5).setPreferredWidth(80);
        tableMonitoring.getColumnModel().getColumn(6).setPreferredWidth(160);
        tableMonitoring.getColumnModel().getColumn(7).setPreferredWidth(110);

        DefaultTableCellRenderer centerCount = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                super.getTableCellRendererComponent(table, val, isSel, hasFoc, r, c);
                if (val != null) {
                    setText(val + " Kasus");
                    setHorizontalAlignment(SwingConstants.CENTER);
                }
                return this;
            }
        };

        DefaultTableCellRenderer centerPoints = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                super.getTableCellRendererComponent(table, val, isSel, hasFoc, r, c);
                if (val != null) {
                    setText(val + " Poin");
                    setHorizontalAlignment(SwingConstants.CENTER);
                }
                return this;
            }
        };

        tableMonitoring.getColumnModel().getColumn(4).setCellRenderer(centerCount);
        tableMonitoring.getColumnModel().getColumn(5).setCellRenderer(centerPoints);
        tableMonitoring.getColumnModel().getColumn(6).setCellRenderer(badgeRenderer);

        tableMonitoring.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2) {
                    viewStudentViolationsFromMonitoring();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tableMonitoring);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true));
        centerPanel.add(scroll, BorderLayout.CENTER);

        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createStatCard(String label, JLabel valueLabel, Color accentColor, String bgHex) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.decode(bgHex));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 1, true),
                new EmptyBorder(10, 15, 10, 15)
        ));

        JLabel lbl = new JLabel(label, SwingConstants.CENTER);
        lbl.setFont(UiTheme.font(Font.BOLD, 11f));
        lbl.setForeground(accentColor);

        valueLabel.setFont(UiTheme.font(Font.BOLD, 18f));
        valueLabel.setForeground(accentColor);

        card.add(lbl, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    // ==========================================
    // TAB 3: BIMBINGAN KONSELING (BK)
    // ==========================================

    private JPanel createTabCounseling() {
        JPanel panel = new JPanel(new BorderLayout(0, 10));
        panel.setBackground(UiTheme.CANVAS_BG);

        // Toolbar Tab 3
        JPanel toolbar = new JPanel(new BorderLayout(10, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                new EmptyBorder(6, 12, 6, 12)
        ));

        cbCounselingStatusFilter = new JComboBox<>(new String[]{"SEMUA", "BARU", "PROSES", "SELESAI"});
        cbCounselingStatusFilter.setFont(UiTheme.font(Font.PLAIN, 12f));
        cbCounselingStatusFilter.setPreferredSize(new Dimension(130, 34));
        cbCounselingStatusFilter.addActionListener(e -> loadCounselingData());

        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBox.setOpaque(false);
        leftBox.add(new JLabel("Status Kasus:"));
        leftBox.add(cbCounselingStatusFilter);

        JButton btnAddSession = new JButton("+ Tambah Sesi Konseling");
        btnAddSession.setFont(UiTheme.font(Font.BOLD, 12f));
        btnAddSession.setBackground(UiTheme.PRIMARY);
        btnAddSession.setForeground(Color.WHITE);
        btnAddSession.setPreferredSize(new Dimension(185, 34));
        btnAddSession.addActionListener(e -> openAddCounselingDialog());

        JButton btnComplete = new JButton("Selesaikan Kasus");
        btnComplete.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnComplete.setPreferredSize(new Dimension(140, 34));
        btnComplete.addActionListener(e -> resolveCounselingSession());

        JButton btnDelete = new JButton("Hapus");
        btnDelete.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnDelete.setForeground(UiTheme.DANGER);
        btnDelete.setPreferredSize(new Dimension(90, 34));
        btnDelete.addActionListener(e -> deleteCounselingSession());

        JPanel rightBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightBox.setOpaque(false);
        if (currentUser != null && currentUser.getRole() != Role.KEPALA_SEKOLAH) {
            rightBox.add(btnAddSession);
            rightBox.add(btnComplete);
        } else {
            JLabel lblSupervision = new JLabel("Mode Supervisi BK (Read-Only)");
            lblSupervision.setFont(UiTheme.font(Font.BOLD, 12f));
            lblSupervision.setForeground(UiTheme.hex("#4F46E5"));
            lblSupervision.setIcon(UiTheme.icon("verified_user", 16, UiTheme.hex("#4F46E5")));
            lblSupervision.setIconTextGap(6);
            rightBox.add(lblSupervision);
        }
        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            rightBox.add(btnDelete);
        }

        toolbar.add(leftBox, BorderLayout.WEST);
        toolbar.add(rightBox, BorderLayout.EAST);

        panel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"No", "Tanggal Sesi", "NIS", "Nama Siswa", "Kelas", "Konselor BK", "Kategori Masalah", "Ringkasan Pembahasan", "Status"};
        modelCounseling = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex == 8) return CounselingStatus.class;
                return String.class;
            }
        };

        tableCounseling = new JTable(modelCounseling);
        UiTheme.styleTable(tableCounseling);
        tableCounseling.setAutoCreateRowSorter(true);

        tableCounseling.getColumnModel().getColumn(0).setPreferredWidth(35);
        tableCounseling.getColumnModel().getColumn(1).setPreferredWidth(90);
        tableCounseling.getColumnModel().getColumn(2).setPreferredWidth(65);
        tableCounseling.getColumnModel().getColumn(3).setPreferredWidth(140);
        tableCounseling.getColumnModel().getColumn(4).setPreferredWidth(65);
        tableCounseling.getColumnModel().getColumn(5).setPreferredWidth(110);
        tableCounseling.getColumnModel().getColumn(6).setPreferredWidth(150);
        tableCounseling.getColumnModel().getColumn(7).setPreferredWidth(230);
        tableCounseling.getColumnModel().getColumn(8).setPreferredWidth(85);

        tableCounseling.getColumnModel().getColumn(8).setCellRenderer(badgeRenderer);

        JScrollPane scroll = new JScrollPane(tableCounseling);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createTabRestrictedCounseling() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                new EmptyBorder(30, 30, 30, 30)
        ));

        JPanel box = new JPanel(new GridLayout(3, 1, 0, 8));
        box.setOpaque(false);

        JLabel lblLock = new JLabel("Akses Terbatas: Layanan Bimbingan Konseling (BK)", SwingConstants.CENTER);
        lblLock.setFont(UiTheme.font(Font.BOLD, 15f));
        lblLock.setForeground(UiTheme.DANGER);

        JLabel lblDesc1 = new JLabel("Catatan konseling memuat informasi pribadi dan psikologis siswa yang bersifat rahasia (Confidential).", SwingConstants.CENTER);
        lblDesc1.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        lblDesc1.setForeground(UiTheme.ON_SURFACE);

        JLabel lblDesc2 = new JLabel("Hanya akun dengan peran GURU_BK dan ADMINISTRATOR yang diberikan otoritas mengakses modul ini.", SwingConstants.CENTER);
        lblDesc2.setFont(UiTheme.font(Font.ITALIC, 12f));
        lblDesc2.setForeground(UiTheme.ON_SURFACE_VARIANT);

        box.add(lblLock);
        box.add(lblDesc1);
        box.add(lblDesc2);

        panel.add(box);
        return panel;
    }

    // ==========================================
    // TAB 4: MASTER ATURAN & BOBOT POIN
    // ==========================================

    private JPanel createTabMasterViolations() {
        JPanel panel = new JPanel(new BorderLayout(0, 12));
        panel.setBackground(UiTheme.CANVAS_BG);

        // 1. Ambang Sanksi Banner Cards (SP1, SP2, SP3)
        JPanel bannerPanel = new JPanel(new GridLayout(1, 3, 14, 0));
        bannerPanel.setOpaque(false);

        bannerPanel.add(createThresholdCard("Ambang Peringatan 1 (SP 1)", "30 Poin", "Teguran tertulis & pembinaan wali kelas", UiTheme.hex("#D97706"), "#FEF3C7"));
        bannerPanel.add(createThresholdCard("Ambang Peringatan 2 (SP 2)", "60 Poin", "Panggilan orang tua tahap 1 & bimbingan BK", UiTheme.hex("#EA580C"), "#FFEDD5"));
        bannerPanel.add(createThresholdCard("Ambang SP 3 / Panggil Ortu", "100 Poin", "Panggilan orang tua terakhir & konferensi kasus", UiTheme.hex("#DC2626"), "#FEE2E2"));

        panel.add(bannerPanel, BorderLayout.NORTH);

        // 2. Center Panel: Toolbar with Category Chips & Search + Table
        JPanel centerPanel = new JPanel(new BorderLayout(0, 10));
        centerPanel.setOpaque(false);

        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setBackground(Color.WHITE);
        toolbar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true),
                new EmptyBorder(8, 12, 8, 12)
        ));

        // Category Filter Buttons
        JPanel chipBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipBox.setOpaque(false);

        btnMasterAll = new JButton("Semua (22)");
        btnMasterRingan = new JButton("Ringan (8)");
        btnMasterSedang = new JButton("Sedang (7)");
        btnMasterBerat = new JButton("Berat (7)");

        btnMasterAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMasterRingan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMasterSedang.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMasterBerat.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnMasterAll.addActionListener(e -> setMasterSeverityFilter(null));
        btnMasterRingan.addActionListener(e -> setMasterSeverityFilter(SeverityLevel.RINGAN));
        btnMasterSedang.addActionListener(e -> setMasterSeverityFilter(SeverityLevel.SEDANG));
        btnMasterBerat.addActionListener(e -> setMasterSeverityFilter(SeverityLevel.BERAT));

        chipBox.add(btnMasterAll);
        chipBox.add(btnMasterRingan);
        chipBox.add(btnMasterSedang);
        chipBox.add(btnMasterBerat);
        toolbar.add(chipBox, BorderLayout.WEST);

        // Search Bar & Action Buttons
        JPanel actionsBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionsBox.setOpaque(false);

        tfMasterSearch = new JTextField(16);
        tfMasterSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari tata tertib / kata kunci...");
        tfMasterSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        tfMasterSearch.setPreferredSize(new Dimension(200, 34));
        tfMasterSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyMasterFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyMasterFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyMasterFilter(); }
        });
        actionsBox.add(tfMasterSearch);

        boolean canManageRules = currentUser != null && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.GURU_BK);

        btnMasterAdd = new JButton("+ Tambah Aturan Baru");
        btnMasterAdd.setFont(UiTheme.font(Font.BOLD, 12f));
        btnMasterAdd.setBackground(UiTheme.PRIMARY);
        btnMasterAdd.setForeground(Color.WHITE);
        btnMasterAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMasterAdd.setPreferredSize(new Dimension(165, 34));
        btnMasterAdd.addActionListener(e -> openAddViolationTypeDialog());

        btnMasterEdit = new JButton("Edit Aturan");
        btnMasterEdit.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnMasterEdit.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        btnMasterEdit.setForeground(UiTheme.ON_SURFACE);
        btnMasterEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMasterEdit.setPreferredSize(new Dimension(105, 34));
        btnMasterEdit.addActionListener(e -> openEditViolationTypeDialog());

        btnMasterDelete = new JButton("Hapus");
        btnMasterDelete.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnMasterDelete.setBackground(UiTheme.hex("#FEE2E2"));
        btnMasterDelete.setForeground(UiTheme.hex("#DC2626"));
        btnMasterDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnMasterDelete.setPreferredSize(new Dimension(80, 34));
        btnMasterDelete.addActionListener(e -> deleteSelectedViolationType());

        if (!canManageRules) {
            btnMasterAdd.setEnabled(false);
            btnMasterEdit.setEnabled(false);
            btnMasterDelete.setEnabled(false);
            String tip = "Hanya Administrator dan Guru BK yang berhak mengelola master aturan tata tertib.";
            btnMasterAdd.setToolTipText(tip);
            btnMasterEdit.setToolTipText(tip);
            btnMasterDelete.setToolTipText(tip);
        }

        actionsBox.add(btnMasterAdd);
        actionsBox.add(btnMasterEdit);
        actionsBox.add(btnMasterDelete);

        toolbar.add(actionsBox, BorderLayout.EAST);

        centerPanel.add(toolbar, BorderLayout.NORTH);

        // Table
        String[] cols = {"No", "Nama Jenis Pelanggaran", "Kategori Bidang", "Tingkat Keparahan", "Bobot Poin"};
        modelMaster = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 4) return Integer.class;
                if (columnIndex == 3) return SeverityLevel.class;
                return String.class;
            }
        };

        tableMaster = new JTable(modelMaster);
        UiTheme.styleTable(tableMaster);
        tableMaster.setAutoCreateRowSorter(true);

        tableMaster.getColumnModel().getColumn(0).setPreferredWidth(45);
        tableMaster.getColumnModel().getColumn(1).setPreferredWidth(450);
        tableMaster.getColumnModel().getColumn(2).setPreferredWidth(160);
        tableMaster.getColumnModel().getColumn(3).setPreferredWidth(130);
        tableMaster.getColumnModel().getColumn(4).setPreferredWidth(90);

        DefaultTableCellRenderer centerPointsMaster = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object val, boolean isSel, boolean hasFoc, int r, int c) {
                super.getTableCellRendererComponent(table, val, isSel, hasFoc, r, c);
                if (val != null) {
                    setText(val + " Poin");
                    setHorizontalAlignment(SwingConstants.CENTER);
                }
                return this;
            }
        };

        tableMaster.getColumnModel().getColumn(3).setCellRenderer(badgeRenderer);
        tableMaster.getColumnModel().getColumn(4).setCellRenderer(centerPointsMaster);

        tableMaster.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override
            public void mouseClicked(java.awt.event.MouseEvent e) {
                if (e.getClickCount() == 2 && canManageRules) {
                    openEditViolationTypeDialog();
                }
            }
        });

        JScrollPane scroll = new JScrollPane(tableMaster);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1, true));
        centerPanel.add(scroll, BorderLayout.CENTER);

        panel.add(centerPanel, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createThresholdCard(String title, String pts, String desc, Color accent, String bgHex) {
        JPanel card = new JPanel(new BorderLayout(0, 4));
        card.setBackground(Color.decode(bgHex));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accent, 1, true),
                new EmptyBorder(10, 14, 10, 14)
        ));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiTheme.font(Font.BOLD, 12f));
        lblTitle.setForeground(accent);

        JLabel lblPts = new JLabel(pts);
        lblPts.setFont(UiTheme.font(Font.BOLD, 18f));
        lblPts.setForeground(accent);

        JLabel lblDesc = new JLabel(desc);
        lblDesc.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        lblDesc.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel top = new JPanel(new BorderLayout());
        top.setOpaque(false);
        top.add(lblTitle, BorderLayout.WEST);
        top.add(lblPts, BorderLayout.EAST);

        card.add(top, BorderLayout.NORTH);
        card.add(lblDesc, BorderLayout.CENTER);
        return card;
    }

    // ==========================================
    // LOGIKA PEMUATAN DATA
    // ==========================================

    public void loadAllData() {
        loadClassesFilter();
        loadViolationsData();
        loadMonitoringData();
        loadCounselingData();
        loadMasterData();
    }

    private void loadClassesFilter() {
        suppressFilterEvents = true;
        try {
            cbClassFilterTab1.removeAllItems();
            cbClassFilterTab2.removeAllItems();

            if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS) {
                if (homeroomClass != null) {
                    cbClassFilterTab1.addItem(homeroomClass);
                    cbClassFilterTab2.addItem(homeroomClass);
                    cbClassFilterTab1.setSelectedItem(homeroomClass);
                    cbClassFilterTab2.setSelectedItem(homeroomClass);
                } else {
                    ClassRoom empty = new ClassRoom();
                    empty.setId(-1);
                    empty.setClassName("(Bukan Wali Kelas)");
                    cbClassFilterTab1.addItem(empty);
                    cbClassFilterTab2.addItem(empty);
                }
                cbClassFilterTab1.setEnabled(false);
                cbClassFilterTab2.setEnabled(false);
                cbClassFilterTab1.setToolTipText("Terkunci pada rombel kelas bimbingan wali kelas");
                cbClassFilterTab2.setToolTipText("Terkunci pada rombel kelas bimbingan wali kelas");
                return;
            }

            ClassRoom prev1 = (ClassRoom) cbClassFilterTab1.getSelectedItem();
            ClassRoom prev2 = (ClassRoom) cbClassFilterTab2.getSelectedItem();

            ClassRoom all1 = new ClassRoom();
            all1.setId(0);
            all1.setClassName("-- Semua Kelas --");
            cbClassFilterTab1.addItem(all1);

            ClassRoom all2 = new ClassRoom();
            all2.setId(0);
            all2.setClassName("-- Semua Kelas --");
            cbClassFilterTab2.addItem(all2);

            List<ClassRoom> classes = classRoomDao.findAll();
            for (ClassRoom c : classes) {
                cbClassFilterTab1.addItem(c);
                cbClassFilterTab2.addItem(c);
                if (prev1 != null && prev1.getId() == c.getId()) cbClassFilterTab1.setSelectedItem(c);
                if (prev2 != null && prev2.getId() == c.getId()) cbClassFilterTab2.setSelectedItem(c);
            }
        } finally {
            suppressFilterEvents = false;
        }
    }

    public void loadViolationsData() {
        modelViolations.setRowCount(0);
        ClassRoom c = (ClassRoom) cbClassFilterTab1.getSelectedItem();
        Integer classId = (c != null && c.getId() > 0) ? c.getId() : null;
        if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS) {
            classId = (homeroomClass != null) ? homeroomClass.getId() : -1;
        }
        String search = tfSearchTab1.getText().trim();
        String startDate = (chkDateFilterTab1 != null && chkDateFilterTab1.isSelected()) ? dpStartDateTab1.getDateString() : null;
        String endDate = (chkDateFilterTab1 != null && chkDateFilterTab1.isSelected()) ? dpEndDateTab1.getDateString() : null;

        Integer reporterTeacherId = null;
        if (currentUser != null && currentUser.getRole() == Role.GURU) {
            reporterTeacherId = (currentTeacher != null) ? currentTeacher.getId() : -1;
        }

        currentViolations = disciplineService.findAllViolations(classId, search, startDate, endDate, reporterTeacherId);
        int no = 1;
        for (Violation v : currentViolations) {
            String timeDisplay = v.getIncidentDate() + " " + (v.getIncidentTime() != null ? v.getIncidentTime() : "");
            String photoStatus = v.hasEvidencePhoto() ? "Ada (Foto)" : "-";

            modelViolations.addRow(new Object[]{
                    no++,
                    timeDisplay,
                    v.getStudentNis(),
                    v.getStudentName(),
                    v.getClassName(),
                    v.getViolationName(),
                    v.getSeverityLevel(),
                    v.getPoints(),
                    v.getReporterName(),
                    photoStatus,
                    v.getSanctionStatus()
            });
        }
    }

    public void loadMonitoringData() {
        modelMonitoring.setRowCount(0);
        ClassRoom c = (ClassRoom) cbClassFilterTab2.getSelectedItem();
        Integer classId = (c != null && c.getId() > 0) ? c.getId() : null;
        if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS) {
            classId = (homeroomClass != null) ? homeroomClass.getId() : -1;
        }

        currentSummaries = disciplineService.getDisciplineSummaries(classId, 0);

        int totalViolating = 0;
        int countSp1 = 0;
        int countSp2 = 0;
        int countSp3 = 0;

        boolean onlyViolating = (chkOnlyViolating != null && chkOnlyViolating.isSelected());

        int no = 1;
        for (StudentDisciplineSummary s : currentSummaries) {
            boolean hasViolation = s.getTotalViolations() > 0 || s.getTotalPoints() > 0;
            if (hasViolation) {
                totalViolating++;
                if (s.getUnhandledViolations() > 0) {
                    if (s.getSanctionLevel() == SanctionLevel.PERINGATAN_SP1) countSp1++;
                    else if (s.getSanctionLevel() == SanctionLevel.PERINGATAN_SP2) countSp2++;
                    else if (s.getSanctionLevel() == SanctionLevel.PANGGILAN_ORANG_TUA) countSp3++;
                }
            }

            if (!onlyViolating || hasViolation) {
                Object sanctionDisplay = s.isAllResolved()
                        ? s.getSanctionLevel().getDisplayName() + " (Tuntas)"
                        : s.getSanctionLevel();

                modelMonitoring.addRow(new Object[]{
                        no++,
                        s.getNis(),
                        s.getStudentName(),
                        s.getClassName(),
                        s.getTotalViolations(),
                        s.getTotalPoints(),
                        sanctionDisplay,
                        s.getLastIncidentDate() != null ? s.getLastIncidentDate() : "-"
                });
            }
        }

        lblStatTotalViolations.setText(totalViolating + " Siswa");
        lblStatSp1.setText(countSp1 + " Siswa");
        lblStatSp2.setText(countSp2 + " Siswa");
        lblStatSp3.setText(countSp3 + " Siswa");
    }

    public void loadCounselingData() {
        if (!counselingService.canAccess(currentUser)) return;

        modelCounseling.setRowCount(0);
        String status = (String) cbCounselingStatusFilter.getSelectedItem();

        currentSessions = counselingService.getSessions(null, status, null, null, currentUser);
        int no = 1;
        for (CounselingSession cs : currentSessions) {
            modelCounseling.addRow(new Object[]{
                    no++,
                    cs.getSessionDate(),
                    cs.getStudentNis(),
                    cs.getStudentName(),
                    cs.getClassName(),
                    cs.getCounselorName(),
                    cs.getProblemCategory(),
                    cs.getDiscussionSummary(),
                    cs.getStatus()
            });
        }
    }

    public void loadMasterData() {
        allMasterTypes.clear();
        allMasterTypes.addAll(disciplineService.findAllTypes());
        updateMasterFilterButtonStyles();
        applyMasterFilter();
    }

    private void setMasterSeverityFilter(SeverityLevel severity) {
        this.masterSeverityFilter = severity;
        updateMasterFilterButtonStyles();
        applyMasterFilter();
    }

    private void updateMasterFilterButtonStyles() {
        long countRingan = allMasterTypes.stream().filter(v -> v.getSeverityLevel() == SeverityLevel.RINGAN).count();
        long countSedang = allMasterTypes.stream().filter(v -> v.getSeverityLevel() == SeverityLevel.SEDANG).count();
        long countBerat = allMasterTypes.stream().filter(v -> v.getSeverityLevel() == SeverityLevel.BERAT).count();

        btnMasterAll.setText("Semua (" + allMasterTypes.size() + ")");
        btnMasterRingan.setText("Ringan (" + countRingan + ")");
        btnMasterSedang.setText("Sedang (" + countSedang + ")");
        btnMasterBerat.setText("Berat (" + countBerat + ")");

        styleMasterButton(btnMasterAll, masterSeverityFilter == null, UiTheme.PRIMARY);
        styleMasterButton(btnMasterRingan, masterSeverityFilter == SeverityLevel.RINGAN, UiTheme.hex("#0D9488"));
        styleMasterButton(btnMasterSedang, masterSeverityFilter == SeverityLevel.SEDANG, UiTheme.hex("#D97706"));
        styleMasterButton(btnMasterBerat, masterSeverityFilter == SeverityLevel.BERAT, UiTheme.hex("#DC2626"));
    }

    private void styleMasterButton(JButton btn, boolean active, Color activeColor) {
        if (active) {
            btn.setBackground(activeColor);
            btn.setForeground(Color.WHITE);
            btn.setFont(UiTheme.font(Font.BOLD, 11.5f));
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 0");
        } else {
            btn.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
            btn.setForeground(UiTheme.ON_SURFACE);
            btn.setFont(UiTheme.font(Font.PLAIN, 11.5f));
            btn.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 1; borderColor: #E2E8F0");
        }
    }

    private void applyMasterFilter() {
        modelMaster.setRowCount(0);
        filteredMasterTypes.clear();
        String keyword = tfMasterSearch != null ? tfMasterSearch.getText().trim().toLowerCase() : "";

        int no = 1;
        for (ViolationType vt : allMasterTypes) {
            if (masterSeverityFilter != null && vt.getSeverityLevel() != masterSeverityFilter) {
                continue;
            }
            if (!keyword.isEmpty()) {
                boolean matchName = vt.getName().toLowerCase().contains(keyword);
                boolean matchCat = vt.getCategory() != null && vt.getCategory().toLowerCase().contains(keyword);
                if (!matchName && !matchCat) {
                    continue;
                }
            }
            filteredMasterTypes.add(vt);
            modelMaster.addRow(new Object[]{
                    no++,
                    vt.getName(),
                    vt.getCategory(),
                    vt.getSeverityLevel(),
                    vt.getPoints()
            });
        }
    }

    private void openAddViolationTypeDialog() {
        if (!canManageRules()) return;
        Window win = SwingUtilities.getWindowAncestor(this);
        ViolationTypeFormDialog dlg = new ViolationTypeFormDialog(win, disciplineService, currentUser, null);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            loadMasterData();
        }
    }

    private void openEditViolationTypeDialog() {
        if (!canManageRules()) return;
        int viewRow = tableMaster.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris aturan tata tertib yang ingin diedit.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableMaster.convertRowIndexToModel(viewRow);
        if (row >= filteredMasterTypes.size()) return;
        ViolationType vt = filteredMasterTypes.get(row);
        Window win = SwingUtilities.getWindowAncestor(this);
        ViolationTypeFormDialog dlg = new ViolationTypeFormDialog(win, disciplineService, currentUser, vt);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            loadMasterData();
        }
    }

    private void deleteSelectedViolationType() {
        if (!canManageRules()) return;
        int viewRow = tableMaster.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris aturan tata tertib yang ingin dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableMaster.convertRowIndexToModel(viewRow);
        if (row >= filteredMasterTypes.size()) return;
        ViolationType vt = filteredMasterTypes.get(row);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus aturan tata tertib ini?\n\n" +
                "Nama: " + vt.getName() + "\n" +
                "Kategori: " + vt.getCategory() + "\n" +
                "Tingkat: " + vt.getSeverityLevel().getDisplayName() + " (" + vt.getPoints() + " Poin)\n\n" +
                "Perhatian: Master aturan tidak dapat dihapus jika sudah pernah tercatat pada data pelanggaran siswa.",
                "Konfirmasi Hapus Aturan",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                boolean ok = disciplineService.deleteType(vt.getId(), currentUser);
                if (ok) {
                    JOptionPane.showMessageDialog(this, "Aturan pelanggaran berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                    loadMasterData();
                } else {
                    JOptionPane.showMessageDialog(this, "Gagal menghapus aturan pelanggaran.", "Gagal", JOptionPane.ERROR_MESSAGE);
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Aturan pelanggaran tidak dapat dihapus karena sudah memiliki riwayat catatan pelanggaran siswa di sistem.\n" +
                        "(Keterangan: " + ex.getMessage() + ")",
                        "Gagal Menghapus",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private boolean canManageRules() {
        if (currentUser == null || (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.GURU_BK)) {
            JOptionPane.showMessageDialog(this,
                    "Hanya Administrator dan Guru BK yang berhak mengelola master aturan tata tertib sekolah.",
                    "Akses Ditolak",
                    JOptionPane.WARNING_MESSAGE);
            return false;
        }
        return true;
    }

    private void viewStudentViolationsFromMonitoring() {
        int viewRow = tableMonitoring.getSelectedRow();
        if (viewRow < 0 || modelMonitoring.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris siswa pada tabel monitoring terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableMonitoring.convertRowIndexToModel(viewRow);
        String nis = (String) modelMonitoring.getValueAt(row, 1);
        if (nis != null && !nis.isBlank()) {
            tfSearchTab1.setText(nis);
            loadViolationsData();
            tabbedPane.setSelectedIndex(0);
        }
    }

    // ==========================================
    // AKSI DIALOG
    // ==========================================

    private void openAddViolationDialog() {
        Window win = SwingUtilities.getWindowAncestor(this);
        ViolationEntryDialog dlg = new ViolationEntryDialog(win, disciplineService, currentUser);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            loadViolationsData();
            loadMonitoringData();
        }
    }

    private void openPhotoViewer() {
        int viewRow = tableViolations.getSelectedRow();
        if (viewRow < 0 || currentViolations == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris pelanggaran terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableViolations.convertRowIndexToModel(viewRow);
        if (row >= currentViolations.size()) return;

        Violation v = currentViolations.get(row);
        if (!v.hasEvidencePhoto()) {
            JOptionPane.showMessageDialog(this, "Pelanggaran ini tidak memiliki lampiran foto bukti.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        Window win = SwingUtilities.getWindowAncestor(this);
        PhotoViewerDialog viewer = new PhotoViewerDialog(win, v.getEvidencePhotoPath(), v.getStudentName() + " - " + v.getViolationName());
        viewer.setVisible(true);
    }

    private void handleSanctionFollowUp() {
        int viewRow = tableViolations.getSelectedRow();
        if (viewRow < 0 || currentViolations == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris pelanggaran terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableViolations.convertRowIndexToModel(viewRow);
        if (row >= currentViolations.size()) return;

        Violation v = currentViolations.get(row);
        String currentStatus = (v.getSanctionStatus() != null) ? v.getSanctionStatus().name() : "PROSES";

        String[] options = {"Tandai SELESAI (Tuntas)", "Tetap PROSES", "Batal"};
        int opt = JOptionPane.showOptionDialog(
                this,
                "Siswa: " + v.getStudentName() + " (" + v.getClassName() + ")\n"
                        + "Pelanggaran: " + v.getViolationName() + " (" + v.getPoints() + " Poin)\n"
                        + "Status Saat Ini: " + currentStatus + "\n\n"
                        + "Pilih aksi penanganan tindak lanjut sanksi:",
                "Tindak Lanjut Sanksi Pelanggaran",
                JOptionPane.DEFAULT_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                options,
                options[0]
        );

        if (opt == 0) {
            String note = JOptionPane.showInputDialog(this, "Masukkan catatan pembinaan / penyelesaian sanksi:", "Sanksi Selesai");
            if (note != null) {
                SanctionAction sa = new SanctionAction();
                sa.setViolationId(v.getId());
                sa.setActionType("Pembinaan / Penyelesaian Sanksi");
                sa.setStatus(SanctionStatus.SELESAI);
                sa.setNotes(note);
                sa.setFollowUpDate(java.time.LocalDate.now().toString());
                sa.setHandledByTeacherId(v.getReportedByTeacherId());

                disciplineService.recordSanctionFollowUp(sa, currentUser);
                JOptionPane.showMessageDialog(this, "Status sanksi pelanggaran telah diperbarui menjadi SELESAI.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadViolationsData();
            }
        }
    }

    private void openParentNoticeDialogFromTab1() {
        int viewRow = tableViolations.getSelectedRow();
        if (viewRow < 0 || currentViolations == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris pelanggaran siswa terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableViolations.convertRowIndexToModel(viewRow);
        if (row >= currentViolations.size()) return;

        Violation v = currentViolations.get(row);
        Student s = studentDao.findById(v.getStudentId());
        if (s == null) {
            s = new Student();
            s.setId(v.getStudentId());
            s.setFullName(v.getStudentName());
            s.setNis(v.getStudentNis());
        }

        String teacherName = null;
        if (s.getCurrentClassId() != null && s.getCurrentClassId() > 0) {
            ClassRoom cr = classRoomDao.findById(s.getCurrentClassId());
            if (cr != null) teacherName = cr.getHomeroomTeacherName();
        }
        if (teacherName == null && v.getClassName() != null) {
            ClassRoom cr = classRoomDao.findByClassName(v.getClassName());
            if (cr != null) teacherName = cr.getHomeroomTeacherName();
        }

        int totalPoints = disciplineService.getStudentTotalPoints(v.getStudentId(), 0);
        Window win = SwingUtilities.getWindowAncestor(this);
        ParentNoticeDialog dlg = new ParentNoticeDialog(win, disciplineService, s, v.getClassName(), teacherName, totalPoints);
        dlg.setVisible(true);
    }

    private void openParentNoticeDialogFromTab2() {
        int viewRow = tableMonitoring.getSelectedRow();
        if (viewRow < 0 || currentSummaries == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih siswa dari tabel monitoring terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableMonitoring.convertRowIndexToModel(viewRow);
        if (row >= currentSummaries.size()) return;

        StudentDisciplineSummary sum = currentSummaries.get(row);
        Student s = studentDao.findById(sum.getStudentId());
        if (s == null) {
            s = new Student();
            s.setId(sum.getStudentId());
            s.setFullName(sum.getStudentName());
            s.setNis(sum.getNis());
        }

        String teacherName = null;
        if (s.getCurrentClassId() != null && s.getCurrentClassId() > 0) {
            ClassRoom cr = classRoomDao.findById(s.getCurrentClassId());
            if (cr != null) teacherName = cr.getHomeroomTeacherName();
        }
        if (teacherName == null && sum.getClassName() != null) {
            ClassRoom cr = classRoomDao.findByClassName(sum.getClassName());
            if (cr != null) teacherName = cr.getHomeroomTeacherName();
        }

        Window win = SwingUtilities.getWindowAncestor(this);
        ParentNoticeDialog dlg = new ParentNoticeDialog(win, disciplineService, s, sum.getClassName(), teacherName, sum.getTotalPoints());
        dlg.setVisible(true);
    }

    private void deleteSelectedViolation() {
        int viewRow = tableViolations.getSelectedRow();
        if (viewRow < 0 || currentViolations == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris pelanggaran yang akan dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableViolations.convertRowIndexToModel(viewRow);
        if (row >= currentViolations.size()) return;

        Violation v = currentViolations.get(row);
        int opt = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus data pelanggaran berikut?\n"
                        + "Siswa: " + v.getStudentName() + "\n"
                        + "Pelanggaran: " + v.getViolationName() + " (" + v.getPoints() + " Poin)\n"
                        + "Tanggal: " + v.getIncidentDate(),
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opt == JOptionPane.YES_OPTION) {
            try {
                disciplineService.deleteViolation(v.getId(), currentUser);
                JOptionPane.showMessageDialog(this, "Data pelanggaran berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadViolationsData();
                loadMonitoringData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openAddCounselingDialog() {
        Window win = SwingUtilities.getWindowAncestor(this);
        CounselingEntryDialog dlg = new CounselingEntryDialog(win, counselingService, currentUser);
        dlg.setVisible(true);
        if (dlg.isSaved()) {
            loadCounselingData();
        }
    }

    private void resolveCounselingSession() {
        int viewRow = tableCounseling.getSelectedRow();
        if (viewRow < 0 || currentSessions == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih sesi konseling terlebih dahulu.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableCounseling.convertRowIndexToModel(viewRow);
        if (row >= currentSessions.size()) return;

        CounselingSession cs = currentSessions.get(row);
        if (cs.getStatus() == CounselingStatus.SELESAI) {
            JOptionPane.showMessageDialog(this, "Kasus konseling ini sudah berstatus SELESAI.", "Informasi", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        String plan = JOptionPane.showInputDialog(this, "Tambahkan catatan pemulihan / hasil tindak lanjut akhir:", cs.getActionPlan());
        if (plan != null) {
            cs.setActionPlan(plan);
            cs.setStatus(CounselingStatus.SELESAI);
            try {
                counselingService.updateSession(cs, currentUser);
                JOptionPane.showMessageDialog(this, "Kasus konseling berhasil ditandai SELESAI.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadCounselingData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal memperbarui: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void deleteCounselingSession() {
        int viewRow = tableCounseling.getSelectedRow();
        if (viewRow < 0 || currentSessions == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih sesi konseling yang akan dihapus.", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int row = tableCounseling.convertRowIndexToModel(viewRow);
        if (row >= currentSessions.size()) return;

        CounselingSession cs = currentSessions.get(row);
        int opt = JOptionPane.showConfirmDialog(
                this,
                "Hapus rekaman konseling siswa: " + cs.getStudentName() + " (" + cs.getSessionDate() + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (opt == JOptionPane.YES_OPTION) {
            try {
                counselingService.deleteSession(cs.getId(), currentUser);
                JOptionPane.showMessageDialog(this, "Sesi konseling berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadCounselingData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
