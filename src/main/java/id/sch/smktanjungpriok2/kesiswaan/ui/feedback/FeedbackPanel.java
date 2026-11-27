package id.sch.smktanjungpriok2.kesiswaan.ui.feedback;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.Feedback;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackCategory;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.DatePickerField;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;
import id.sch.smktanjungpriok2.kesiswaan.util.ExcelReportGenerator;
import id.sch.smktanjungpriok2.kesiswaan.util.PdfReportGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Panel Kotak Aspirasi & Layanan Masukan Sekolah untuk seluruh peran Pendidik dan Tenaga Kependidikan.
 * Menerapkan Opsi A: Dual-Tab terpisah untuk Wali Kelas, Guru BK, Admin, dan Kepala Sekolah,
 * serta tampilan personal single-table untuk Guru Pengajar dan Guru Piket.
 */
public class FeedbackPanel extends JPanel {

    private final User currentUser;
    private final FeedbackService feedbackService;
    private final boolean isTeacherOnlyRole;

    private JLabel lblUnreadBadge;
    private JTabbedPane tabbedPane;

    // Komponen Tab 1: Aspirasi Siswa
    private JTextField tfSearchStudent;
    private JComboBox<CategoryFilterItem> cbCategoryStudent;
    private JComboBox<String> cbStatusStudent;
    private JCheckBox chkDateFilterStudent;
    private DatePickerField dpStartDateStudent;
    private DatePickerField dpEndDateStudent;
    private JCheckBox chkShowHiddenStudent;
    private JTable tableStudent;
    private DefaultTableModel tableModelStudent;
    private List<Feedback> studentRows = new ArrayList<>();

    // Komponen Tab 2: Aspirasi Guru / Staf
    private JTextField tfSearchTeacher;
    private JComboBox<CategoryFilterItem> cbCategoryTeacher;
    private JComboBox<String> cbStatusTeacher;
    private JCheckBox chkDateFilterTeacher;
    private DatePickerField dpStartDateTeacher;
    private DatePickerField dpEndDateTeacher;
    private JTable tableTeacher;
    private DefaultTableModel tableModelTeacher;
    private List<Feedback> teacherRows = new ArrayList<>();

    private boolean suppressEvents = false;

    public FeedbackPanel(User currentUser) {
        this.currentUser = currentUser;
        this.feedbackService = new FeedbackService();
        this.isTeacherOnlyRole = currentUser != null && (currentUser.getRole() == Role.GURU || currentUser.getRole() == Role.GURU_PIKET);

        setLayout(new BorderLayout(0, 14));
        setOpaque(false);
        setBorder(new EmptyBorder(18, 22, 18, 22));

        initComponents();
        refreshData();
    }

    private void initComponents() {
        // 1. Header Card
        RoundedPanel headerCard = new RoundedPanel(new BorderLayout(16, 0), 16, Color.WHITE, UiTheme.CARD_BORDER);
        headerCard.setBorder(new EmptyBorder(16, 20, 16, 20));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);

        String titleText = isTeacherOnlyRole
                ? "Kotak Aspirasi Guru & Staf"
                : "Kotak Aspirasi & Layanan Masukan Sekolah";
        JLabel lblTitle = new JLabel(titleText);
        lblTitle.setFont(UiTheme.font(Font.BOLD, 16.5f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        String subText = isTeacherOnlyRole
                ? "Sampaikan usulan sarana pembelajaran, masukan operasional piket, dan aspirasi dinas kepada pihak sekolah."
                : "Kelola aspirasi peserta didik dan usulan kedinasan pendidik/staf secara transparan, tepat sasaran, dan akuntabel.";
        JLabel lblSub = new JLabel(subText);
        lblSub.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSub.setForeground(UiTheme.ON_SURFACE_VARIANT);

        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        headerCard.add(titleBox, BorderLayout.WEST);

        JPanel badgePanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 6));
        badgePanel.setOpaque(false);
        lblUnreadBadge = UiTheme.createBadge("0 Aspirasi Baru", UiTheme.INFO, UiTheme.INFO_BG);
        badgePanel.add(lblUnreadBadge);
        headerCard.add(badgePanel, BorderLayout.EAST);

        add(headerCard, BorderLayout.NORTH);

        // 2. Main Content
        if (currentUser == null || currentUser.getRole() == Role.SISWA) {
            JPanel empty = new JPanel();
            empty.setOpaque(false);
            add(empty, BorderLayout.CENTER);
            return;
        }

        if (isTeacherOnlyRole) {
            // Tampilan tabel tunggal langsung untuk Guru Pengajar & Guru Piket
            JPanel teacherPanel = createTeacherTabPanel();
            add(teacherPanel, BorderLayout.CENTER);
        } else {
            // Tampilan Dual-Tab untuk Wali Kelas, Guru BK, Admin, dan Kepala Sekolah
            tabbedPane = new JTabbedPane();
            tabbedPane.setFont(UiTheme.font(Font.BOLD, 12.5f));
            tabbedPane.putClientProperty(FlatClientProperties.TABBED_PANE_TAB_TYPE, "underlined");

            String tab1Title;
            if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS) {
                tab1Title = "Kotak Masuk Siswa Rombel Binaan";
            } else if (currentUser != null && currentUser.getRole() == Role.GURU_BK) {
                tab1Title = "Kotak Masuk Konseling Siswa";
            } else {
                tab1Title = "Aspirasi Peserta Didik";
            }

            String tab2Title;
            if (currentUser != null && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH)) {
                tab2Title = "Aspirasi Guru & Staf";
            } else {
                tab2Title = "Aspirasi Saya ke Sekolah";
            }

            JPanel tab1 = createStudentTabPanel();
            JPanel tab2 = createTeacherTabPanel();

            tabbedPane.addTab(tab1Title, UiTheme.icon("school", 16, UiTheme.PRIMARY), tab1);
            tabbedPane.addTab(tab2Title, UiTheme.icon("badge", 16, UiTheme.PRIMARY), tab2);

            tabbedPane.addChangeListener(e -> {
                if (!suppressEvents) {
                    if (tabbedPane.getSelectedIndex() == 0) {
                        loadStudentTableData();
                    } else {
                        loadTeacherTableData();
                    }
                }
            });

            add(tabbedPane, BorderLayout.CENTER);
        }
    }

    private JPanel createStudentTabPanel() {
        RoundedPanel mainCard = new RoundedPanel(new BorderLayout(0, 12), 16, Color.WHITE, UiTheme.CARD_BORDER);
        mainCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel toolbarContainer = new JPanel(new GridLayout(2, 1, 0, 8));
        toolbarContainer.setOpaque(false);

        // Baris 1: Filter
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);

        tfSearchStudent = new JTextField(15);
        tfSearchStudent.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfSearchStudent.setPreferredSize(new Dimension(190, 36));
        tfSearchStudent.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari siswa / NIS / subjek...");
        tfSearchStudent.addActionListener(e -> loadStudentTableData());

        cbCategoryStudent = new JComboBox<>();
        cbCategoryStudent.setFont(UiTheme.font(Font.PLAIN, 12f));
        cbCategoryStudent.setPreferredSize(new Dimension(200, 36));
        cbCategoryStudent.addActionListener(e -> {
            if (!suppressEvents) loadStudentTableData();
        });

        cbStatusStudent = new JComboBox<>(new String[] { "SEMUA STATUS", "BARU", "DIBACA", "DIPROSES", "SELESAI" });
        cbStatusStudent.setFont(UiTheme.font(Font.PLAIN, 12f));
        cbStatusStudent.setPreferredSize(new Dimension(135, 36));
        cbStatusStudent.addActionListener(e -> {
            if (!suppressEvents) loadStudentTableData();
        });

        chkDateFilterStudent = new JCheckBox("Tgl:");
        chkDateFilterStudent.setFont(UiTheme.font(Font.BOLD, 12f));
        chkDateFilterStudent.setOpaque(false);
        chkDateFilterStudent.addActionListener(e -> {
            boolean en = chkDateFilterStudent.isSelected();
            dpStartDateStudent.setEnabled(en);
            dpEndDateStudent.setEnabled(en);
            loadStudentTableData();
        });

        dpStartDateStudent = new DatePickerField(LocalDate.now().minusMonths(1));
        dpStartDateStudent.setEnabled(false);
        dpEndDateStudent = new DatePickerField(LocalDate.now());
        dpEndDateStudent.setEnabled(false);

        JButton btnFilter = new JButton("Cari");
        btnFilter.setFont(UiTheme.font(Font.BOLD, 12f));
        btnFilter.setIcon(UiTheme.icon("search", 15, UiTheme.ON_SURFACE));
        btnFilter.setPreferredSize(new Dimension(80, 36));
        btnFilter.addActionListener(e -> loadStudentTableData());

        JButton btnRefresh = new JButton("Muat Ulang");
        btnRefresh.setFont(UiTheme.font(Font.BOLD, 12f));
        btnRefresh.setIcon(UiTheme.icon("refresh", 15, UiTheme.ON_SURFACE));
        btnRefresh.setPreferredSize(new Dimension(115, 36));
        btnRefresh.addActionListener(e -> refreshData());

        filterRow.add(tfSearchStudent);
        filterRow.add(cbCategoryStudent);
        filterRow.add(cbStatusStudent);
        filterRow.add(chkDateFilterStudent);
        filterRow.add(dpStartDateStudent);
        filterRow.add(new JLabel("s/d"));
        filterRow.add(dpEndDateStudent);
        filterRow.add(btnFilter);
        filterRow.add(btnRefresh);

        if (currentUser != null && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH)) {
            chkShowHiddenStudent = new JCheckBox("Tampilkan Moderasi");
            chkShowHiddenStudent.setFont(UiTheme.font(Font.PLAIN, 11.5f));
            chkShowHiddenStudent.setOpaque(false);
            chkShowHiddenStudent.addActionListener(e -> loadStudentTableData());
            filterRow.add(chkShowHiddenStudent);
        }

        // Baris 2: Aksi Operasional
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionRow.setOpaque(false);

        String replyText = (currentUser != null && currentUser.getRole() == Role.KEPALA_SEKOLAH)
                ? "Buka & Baca Aspirasi" : "Buka & Tanggapi Aspirasi";
        JButton btnReply = new JButton(replyText);
        btnReply.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnReply.setForeground(Color.WHITE);
        btnReply.setBackground(UiTheme.PRIMARY);
        btnReply.setIcon(UiTheme.icon("support_agent", 16, Color.WHITE));
        btnReply.setIconTextGap(8);
        btnReply.setPreferredSize(new Dimension(215, 36));
        btnReply.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnReply.addActionListener(e -> openSelectedStudentDetail());
        actionRow.add(btnReply);

        if (currentUser != null && currentUser.getRole() != Role.KEPALA_SEKOLAH) {
            JButton btnMarkDone = new JButton("Tandai Selesai");
            btnMarkDone.setFont(UiTheme.font(Font.BOLD, 12f));
            btnMarkDone.setForeground(Color.WHITE);
            btnMarkDone.setBackground(UiTheme.SUCCESS);
            btnMarkDone.setIcon(UiTheme.icon("check_circle", 16, Color.WHITE));
            btnMarkDone.setIconTextGap(6);
            btnMarkDone.setPreferredSize(new Dimension(145, 36));
            btnMarkDone.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #10B981; hoverBackground: #059669");
            btnMarkDone.addActionListener(e -> markSelectedStudentAsDone());
            actionRow.add(btnMarkDone);
        }

        if (currentUser != null && currentUser.getRole() == Role.GURU_BK) {
            JButton btnAddFeedback = new JButton("+ Input Aspirasi Siswa");
            btnAddFeedback.setFont(UiTheme.font(Font.BOLD, 12f));
            btnAddFeedback.setIcon(UiTheme.icon("add", 15, UiTheme.PRIMARY));
            btnAddFeedback.setForeground(UiTheme.PRIMARY);
            btnAddFeedback.setPreferredSize(new Dimension(180, 36));
            btnAddFeedback.addActionListener(e -> openStudentSubmissionDialog());
            actionRow.add(btnAddFeedback);
        }

        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            JButton btnModerate = new JButton("Sembunyikan / Moderasi");
            btnModerate.setFont(UiTheme.font(Font.BOLD, 12f));
            btnModerate.setForeground(UiTheme.DANGER);
            btnModerate.setIcon(UiTheme.icon("delete", 15, UiTheme.DANGER));
            btnModerate.setPreferredSize(new Dimension(195, 36));
            btnModerate.addActionListener(e -> toggleModerateStudentSelected());
            actionRow.add(btnModerate);

            JButton btnManageCat = new JButton("Kategori Aspirasi");
            btnManageCat.setFont(UiTheme.font(Font.BOLD, 12f));
            btnManageCat.setIcon(UiTheme.icon("add", 15, UiTheme.PRIMARY));
            btnManageCat.setForeground(UiTheme.PRIMARY);
            btnManageCat.setPreferredSize(new Dimension(160, 36));
            btnManageCat.addActionListener(e -> addCategoryDialog());
            actionRow.add(btnManageCat);
        }

        if (currentUser != null && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH)) {
            JButton btnExportPdf = new JButton("Cetak PDF");
            btnExportPdf.setFont(UiTheme.font(Font.BOLD, 12f));
            btnExportPdf.setIcon(UiTheme.icon("picture_as_pdf", 15, UiTheme.PRIMARY));
            btnExportPdf.setForeground(UiTheme.PRIMARY);
            btnExportPdf.setPreferredSize(new Dimension(130, 36));
            btnExportPdf.addActionListener(e -> exportStudentFeedbackReport(true));
            actionRow.add(btnExportPdf);

            JButton btnExportXls = new JButton("Ekspor Excel");
            btnExportXls.setFont(UiTheme.font(Font.BOLD, 12f));
            btnExportXls.setIcon(UiTheme.icon("table_chart", 15, UiTheme.SUCCESS));
            btnExportXls.setForeground(UiTheme.SUCCESS);
            btnExportXls.setPreferredSize(new Dimension(135, 36));
            btnExportXls.addActionListener(e -> exportStudentFeedbackReport(false));
            actionRow.add(btnExportXls);
        }

        toolbarContainer.add(filterRow);
        toolbarContainer.add(actionRow);
        mainCard.add(toolbarContainer, BorderLayout.NORTH);

        // Tabel Aspirasi Siswa
        String[] cols = { "No", "Waktu Kirim", "NIS", "Nama Siswa", "Kelas", "Kategori", "Subjek Aspirasi", "Status", "Balasan" };
        tableModelStudent = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                return switch (columnIndex) {
                    case 0, 8 -> Integer.class;
                    case 7 -> FeedbackStatus.class;
                    default -> String.class;
                };
            }
        };

        tableStudent = new JTable(tableModelStudent);
        tableStudent.setAutoCreateRowSorter(true);
        UiTheme.styleTable(tableStudent);
        tableStudent.getColumnModel().getColumn(7).setCellRenderer(new UiTheme.BadgeCellRenderer());

        tableStudent.getColumnModel().getColumn(0).setPreferredWidth(45);
        tableStudent.getColumnModel().getColumn(0).setMaxWidth(55);
        tableStudent.getColumnModel().getColumn(1).setPreferredWidth(135);
        tableStudent.getColumnModel().getColumn(2).setPreferredWidth(90);
        tableStudent.getColumnModel().getColumn(3).setPreferredWidth(165);
        tableStudent.getColumnModel().getColumn(4).setPreferredWidth(80);
        tableStudent.getColumnModel().getColumn(5).setPreferredWidth(180);
        tableStudent.getColumnModel().getColumn(6).setPreferredWidth(240);
        tableStudent.getColumnModel().getColumn(7).setPreferredWidth(145);
        tableStudent.getColumnModel().getColumn(8).setPreferredWidth(75);

        tableStudent.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tableStudent.getSelectedRow() >= 0) {
                    openSelectedStudentDetail();
                }
            }
        });

        JScrollPane spTable = new JScrollPane(tableStudent);
        spTable.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER));
        mainCard.add(spTable, BorderLayout.CENTER);

        return mainCard;
    }

    private JPanel createTeacherTabPanel() {
        RoundedPanel mainCard = new RoundedPanel(new BorderLayout(0, 12), 16, Color.WHITE, UiTheme.CARD_BORDER);
        mainCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel toolbarContainer = new JPanel(new GridLayout(2, 1, 0, 8));
        toolbarContainer.setOpaque(false);

        // Baris 1: Filter
        JPanel filterRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        filterRow.setOpaque(false);

        tfSearchTeacher = new JTextField(15);
        tfSearchTeacher.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfSearchTeacher.setPreferredSize(new Dimension(190, 36));
        tfSearchTeacher.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari subjek / pengirim...");
        tfSearchTeacher.addActionListener(e -> loadTeacherTableData());

        cbCategoryTeacher = new JComboBox<>();
        cbCategoryTeacher.setFont(UiTheme.font(Font.PLAIN, 12f));
        cbCategoryTeacher.setPreferredSize(new Dimension(200, 36));
        cbCategoryTeacher.addActionListener(e -> {
            if (!suppressEvents) loadTeacherTableData();
        });

        cbStatusTeacher = new JComboBox<>(new String[] { "SEMUA STATUS", "BARU", "DIBACA", "DIPROSES", "SELESAI" });
        cbStatusTeacher.setFont(UiTheme.font(Font.PLAIN, 12f));
        cbStatusTeacher.setPreferredSize(new Dimension(135, 36));
        cbStatusTeacher.addActionListener(e -> {
            if (!suppressEvents) loadTeacherTableData();
        });

        chkDateFilterTeacher = new JCheckBox("Tgl:");
        chkDateFilterTeacher.setFont(UiTheme.font(Font.BOLD, 12f));
        chkDateFilterTeacher.setOpaque(false);
        chkDateFilterTeacher.addActionListener(e -> {
            boolean en = chkDateFilterTeacher.isSelected();
            dpStartDateTeacher.setEnabled(en);
            dpEndDateTeacher.setEnabled(en);
            loadTeacherTableData();
        });

        dpStartDateTeacher = new DatePickerField(LocalDate.now().minusMonths(1));
        dpStartDateTeacher.setEnabled(false);
        dpEndDateTeacher = new DatePickerField(LocalDate.now());
        dpEndDateTeacher.setEnabled(false);

        JButton btnFilter = new JButton("Cari");
        btnFilter.setFont(UiTheme.font(Font.BOLD, 12f));
        btnFilter.setIcon(UiTheme.icon("search", 15, UiTheme.ON_SURFACE));
        btnFilter.setPreferredSize(new Dimension(80, 36));
        btnFilter.addActionListener(e -> loadTeacherTableData());

        JButton btnRefresh = new JButton("Muat Ulang");
        btnRefresh.setFont(UiTheme.font(Font.BOLD, 12f));
        btnRefresh.setIcon(UiTheme.icon("refresh", 15, UiTheme.ON_SURFACE));
        btnRefresh.setPreferredSize(new Dimension(115, 36));
        btnRefresh.addActionListener(e -> refreshData());

        filterRow.add(tfSearchTeacher);
        filterRow.add(cbCategoryTeacher);
        filterRow.add(cbStatusTeacher);
        filterRow.add(chkDateFilterTeacher);
        filterRow.add(dpStartDateTeacher);
        filterRow.add(new JLabel("s/d"));
        filterRow.add(dpEndDateTeacher);
        filterRow.add(btnFilter);
        filterRow.add(btnRefresh);

        // Baris 2: Aksi Operasional
        JPanel actionRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        actionRow.setOpaque(false);

        // Tombol Buat Aspirasi Guru
        JButton btnCreateTeacherFb = new JButton("+ Buat Aspirasi Guru");
        btnCreateTeacherFb.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnCreateTeacherFb.setForeground(Color.WHITE);
        btnCreateTeacherFb.setBackground(UiTheme.PRIMARY);
        btnCreateTeacherFb.setIcon(UiTheme.icon("add", 16, Color.WHITE));
        btnCreateTeacherFb.setIconTextGap(8);
        btnCreateTeacherFb.setPreferredSize(new Dimension(190, 36));
        btnCreateTeacherFb.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnCreateTeacherFb.addActionListener(e -> openTeacherSubmissionDialog());
        actionRow.add(btnCreateTeacherFb);

        boolean isAdminOrKepsek = currentUser != null && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH);
        String detailText;
        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            detailText = "Buka & Tanggapi Usulan";
        } else if (currentUser != null && currentUser.getRole() == Role.KEPALA_SEKOLAH) {
            detailText = "Buka & Baca Usulan";
        } else {
            detailText = "Buka Detail & Balasan";
        }

        JButton btnOpenDetail = new JButton(detailText);
        btnOpenDetail.setFont(UiTheme.font(Font.BOLD, 12f));
        btnOpenDetail.setIcon(UiTheme.icon("visibility", 15, UiTheme.ON_SURFACE));
        btnOpenDetail.setPreferredSize(new Dimension(190, 36));
        btnOpenDetail.addActionListener(e -> openSelectedTeacherDetail());
        actionRow.add(btnOpenDetail);

        if (currentUser != null && currentUser.getRole() == Role.ADMIN) {
            JButton btnMarkDone = new JButton("Tandai Selesai");
            btnMarkDone.setFont(UiTheme.font(Font.BOLD, 12f));
            btnMarkDone.setForeground(Color.WHITE);
            btnMarkDone.setBackground(UiTheme.SUCCESS);
            btnMarkDone.setIcon(UiTheme.icon("check_circle", 16, Color.WHITE));
            btnMarkDone.setIconTextGap(6);
            btnMarkDone.setPreferredSize(new Dimension(145, 36));
            btnMarkDone.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #10B981; hoverBackground: #059669");
            btnMarkDone.addActionListener(e -> markSelectedTeacherAsDone());
            actionRow.add(btnMarkDone);
        }

        if (isAdminOrKepsek) {
            JButton btnExportPdf = new JButton("Cetak PDF");
            btnExportPdf.setFont(UiTheme.font(Font.BOLD, 12f));
            btnExportPdf.setIcon(UiTheme.icon("picture_as_pdf", 15, UiTheme.PRIMARY));
            btnExportPdf.setForeground(UiTheme.PRIMARY);
            btnExportPdf.setPreferredSize(new Dimension(130, 36));
            btnExportPdf.addActionListener(e -> exportTeacherFeedbackReport(true));
            actionRow.add(btnExportPdf);

            JButton btnExportXls = new JButton("Ekspor Excel");
            btnExportXls.setFont(UiTheme.font(Font.BOLD, 12f));
            btnExportXls.setIcon(UiTheme.icon("table_chart", 15, UiTheme.SUCCESS));
            btnExportXls.setForeground(UiTheme.SUCCESS);
            btnExportXls.setPreferredSize(new Dimension(135, 36));
            btnExportXls.addActionListener(e -> exportTeacherFeedbackReport(false));
            actionRow.add(btnExportXls);
        }

        toolbarContainer.add(filterRow);
        toolbarContainer.add(actionRow);
        mainCard.add(toolbarContainer, BorderLayout.NORTH);

        // Kolom tabel guru disesuaikan: Admin & Kepsek melihat NIP & Nama Pengirim, Guru melihat usulan pribadi
        String[] cols;
        if (isAdminOrKepsek) {
            cols = new String[] { "No", "Waktu Kirim", "NIP Pengirim", "Nama Guru / Staf", "Peran", "Kategori", "Subjek Usulan", "Status", "Balasan" };
        } else {
            cols = new String[] { "No", "Waktu Kirim", "Kategori Usulan", "Subjek Usulan Guru", "Status Penanganan", "Balasan Sekolah" };
        }

        tableModelTeacher = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                int statusCol = isAdminOrKepsek ? 7 : 4;
                int respCol = isAdminOrKepsek ? 8 : 5;
                if (columnIndex == 0 || columnIndex == respCol) return Integer.class;
                if (columnIndex == statusCol) return FeedbackStatus.class;
                return String.class;
            }
        };

        tableTeacher = new JTable(tableModelTeacher);
        tableTeacher.setAutoCreateRowSorter(true);
        UiTheme.styleTable(tableTeacher);

        int statusColIdx = isAdminOrKepsek ? 7 : 4;
        tableTeacher.getColumnModel().getColumn(statusColIdx).setCellRenderer(new UiTheme.BadgeCellRenderer());

        tableTeacher.getColumnModel().getColumn(0).setPreferredWidth(45);
        tableTeacher.getColumnModel().getColumn(0).setMaxWidth(55);
        tableTeacher.getColumnModel().getColumn(1).setPreferredWidth(135);

        tableTeacher.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && tableTeacher.getSelectedRow() >= 0) {
                    openSelectedTeacherDetail();
                }
            }
        });

        JScrollPane spTable = new JScrollPane(tableTeacher);
        spTable.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER));
        mainCard.add(spTable, BorderLayout.CENTER);

        return mainCard;
    }

    public void refreshData() {
        if (currentUser == null || currentUser.getRole() == Role.SISWA) {
            return;
        }
        suppressEvents = true;
        try {
            List<FeedbackCategory> categories = feedbackService.getAllCategories();

            if (cbCategoryStudent != null) {
                cbCategoryStudent.removeAllItems();
                cbCategoryStudent.addItem(new CategoryFilterItem(null, "Semua Kategori"));
                for (FeedbackCategory fc : categories) {
                    cbCategoryStudent.addItem(new CategoryFilterItem(fc.getId(), fc.getName()));
                }
            }

            if (cbCategoryTeacher != null) {
                cbCategoryTeacher.removeAllItems();
                cbCategoryTeacher.addItem(new CategoryFilterItem(null, "Semua Kategori"));
                List<FeedbackCategory> teacherCategories = feedbackService.getTeacherCategories();
                for (FeedbackCategory fc : teacherCategories) {
                    cbCategoryTeacher.addItem(new CategoryFilterItem(fc.getId(), fc.getName()));
                }
            }
        } finally {
            suppressEvents = false;
        }

        if (isTeacherOnlyRole) {
            loadTeacherTableData();
        } else {
            if (tabbedPane != null && tabbedPane.getSelectedIndex() == 1) {
                loadTeacherTableData();
            } else {
                loadStudentTableData();
            }
        }
        updateBadge();
    }

    public void loadTableData() {
        refreshData();
    }

    private void updateBadge() {
        int unread = feedbackService.countUnreadFeedbackForRole(currentUser);
        lblUnreadBadge.setText(unread + " Aspirasi Baru");
        if (unread > 0) {
            lblUnreadBadge.setForeground(UiTheme.DANGER);
            lblUnreadBadge.setBackground(UiTheme.DANGER_BG);
        } else {
            lblUnreadBadge.setForeground(UiTheme.SUCCESS);
            lblUnreadBadge.setBackground(UiTheme.SUCCESS_BG);
        }
    }

    private void loadStudentTableData() {
        if (currentUser == null || currentUser.getRole() == Role.SISWA || tableModelStudent == null) return;

        CategoryFilterItem catItem = (CategoryFilterItem) cbCategoryStudent.getSelectedItem();
        Integer categoryId = catItem != null ? catItem.id : null;

        String statusSel = (String) cbStatusStudent.getSelectedItem();
        String statusFilter = (statusSel == null || statusSel.startsWith("SEMUA")) ? null : statusSel;

        String keyword = tfSearchStudent.getText();
        String startDate = chkDateFilterStudent.isSelected() ? dpStartDateStudent.getDate().toString() : null;
        String endDate = chkDateFilterStudent.isSelected() ? dpEndDateStudent.getDate().toString() : null;
        boolean includeHidden = chkShowHiddenStudent != null && chkShowHiddenStudent.isSelected();

        studentRows = feedbackService.getStudentFeedbacksForStaff(
                categoryId, statusFilter, keyword, startDate, endDate, includeHidden, currentUser);

        tableModelStudent.setRowCount(0);
        int no = 1;
        for (Feedback f : studentRows) {
            String subjectText = f.isHidden() ? "[DISEMBUNYIKAN] " + f.getSubject() : f.getSubject();
            tableModelStudent.addRow(new Object[] {
                    no++,
                    f.getCreatedAt(),
                    f.getStudentNis(),
                    f.getStudentName(),
                    f.getClassName(),
                    f.getCategoryName(),
                    subjectText,
                    f.getStatus(),
                    f.getResponseCount()
            });
        }
    }

    private void loadTeacherTableData() {
        if (currentUser == null || currentUser.getRole() == Role.SISWA || tableModelTeacher == null) return;

        CategoryFilterItem catItem = (CategoryFilterItem) cbCategoryTeacher.getSelectedItem();
        Integer categoryId = catItem != null ? catItem.id : null;

        String statusSel = (String) cbStatusTeacher.getSelectedItem();
        String statusFilter = (statusSel == null || statusSel.startsWith("SEMUA")) ? null : statusSel;

        String keyword = tfSearchTeacher.getText();
        String startDate = chkDateFilterTeacher.isSelected() ? dpStartDateTeacher.getDate().toString() : null;
        String endDate = chkDateFilterTeacher.isSelected() ? dpEndDateTeacher.getDate().toString() : null;

        teacherRows = feedbackService.getTeacherFeedbacksForStaff(
                categoryId, statusFilter, keyword, startDate, endDate, false, currentUser);

        tableModelTeacher.setRowCount(0);
        int no = 1;
        boolean isAdminOrKepsek = currentUser != null && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH);

        for (Feedback f : teacherRows) {
            String subjectText = f.isHidden() ? "[DISEMBUNYIKAN] " + f.getSubject() : f.getSubject();
            if (isAdminOrKepsek) {
                String roleDisp = f.getSenderRole() != null ? f.getSenderRole() : "GURU";
                try {
                    roleDisp = Role.fromString(f.getSenderRole()).getDisplayName();
                } catch (Exception ignored) {}
                tableModelTeacher.addRow(new Object[] {
                        no++,
                        f.getCreatedAt(),
                        f.getSenderIdentityNumber() != null ? f.getSenderIdentityNumber() : "-",
                        f.getSenderDisplayName(),
                        roleDisp,
                        f.getCategoryName(),
                        subjectText,
                        f.getStatus(),
                        f.getResponseCount()
                });
            } else {
                tableModelTeacher.addRow(new Object[] {
                        no++,
                        f.getCreatedAt(),
                        f.getCategoryName(),
                        subjectText,
                        f.getStatus(),
                        f.getResponseCount()
                });
            }
        }
    }

    private Feedback getSelectedStudentFeedback() {
        if (tableStudent == null) return null;
        int viewRow = tableStudent.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris aspirasi siswa terlebih dahulu.",
                    "Pilih Baris", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = tableStudent.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= studentRows.size()) {
            return null;
        }
        return studentRows.get(modelRow);
    }

    private Feedback getSelectedTeacherFeedback() {
        if (tableTeacher == null) return null;
        int viewRow = tableTeacher.getSelectedRow();
        if (viewRow < 0) {
            JOptionPane.showMessageDialog(this, "Pilih salah satu baris aspirasi guru terlebih dahulu.",
                    "Pilih Baris", JOptionPane.WARNING_MESSAGE);
            return null;
        }
        int modelRow = tableTeacher.convertRowIndexToModel(viewRow);
        if (modelRow < 0 || modelRow >= teacherRows.size()) {
            return null;
        }
        return teacherRows.get(modelRow);
    }

    private void openSelectedStudentDetail() {
        Feedback selected = getSelectedStudentFeedback();
        if (selected == null) return;

        Window owner = SwingUtilities.getWindowAncestor(this);
        FeedbackDetailDialog dialog = new FeedbackDetailDialog(owner, selected.getId(), currentUser);
        dialog.setVisible(true);
        if (dialog.isUpdated()) {
            loadStudentTableData();
            updateBadge();
        }
    }

    private void openSelectedTeacherDetail() {
        Feedback selected = getSelectedTeacherFeedback();
        if (selected == null) return;

        Window owner = SwingUtilities.getWindowAncestor(this);
        FeedbackDetailDialog dialog = new FeedbackDetailDialog(owner, selected.getId(), currentUser);
        dialog.setVisible(true);
        if (dialog.isUpdated()) {
            loadTeacherTableData();
            updateBadge();
        }
    }

    private void openStudentSubmissionDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        FeedbackSubmissionDialog dialog = new FeedbackSubmissionDialog(owner, currentUser, null);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadStudentTableData();
            updateBadge();
        }
    }

    private void openTeacherSubmissionDialog() {
        Window owner = SwingUtilities.getWindowAncestor(this);
        TeacherFeedbackSubmissionDialog dialog = new TeacherFeedbackSubmissionDialog(owner, currentUser);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            loadTeacherTableData();
            updateBadge();
        }
    }

    private void markSelectedStudentAsDone() {
        Feedback selected = getSelectedStudentFeedback();
        if (selected == null) return;
        try {
            feedbackService.updateStatus(selected.getId(), FeedbackStatus.SELESAI, currentUser);
            loadStudentTableData();
            updateBadge();
            JOptionPane.showMessageDialog(this, "Aspirasi siswa berhasil ditandai Selesai.", "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void markSelectedTeacherAsDone() {
        Feedback selected = getSelectedTeacherFeedback();
        if (selected == null) return;
        try {
            feedbackService.updateStatus(selected.getId(), FeedbackStatus.SELESAI, currentUser);
            loadTeacherTableData();
            updateBadge();
            JOptionPane.showMessageDialog(this, "Aspirasi guru/staf berhasil ditandai Selesai.", "Berhasil",
                    JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void toggleModerateStudentSelected() {
        Feedback selected = getSelectedStudentFeedback();
        if (selected == null) return;

        boolean targetHidden = !selected.isHidden();
        String actionLabel = targetHidden ? "menyembunyikan" : "menampilkan kembali";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin " + actionLabel + " aspirasi dengan subjek:\n\"" + selected.getSubject() + "\"?",
                "Konfirmasi Moderasi Admin", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            try {
                feedbackService.setHiddenModeration(selected.getId(), targetHidden, currentUser);
                loadStudentTableData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Moderasi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportStudentFeedbackReport(boolean pdf) {
        if (currentUser == null || (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.KEPALA_SEKOLAH)) {
            JOptionPane.showMessageDialog(this, "Akses ditolak: Hanya Administrator dan Kepala Sekolah yang berhak mengekspor laporan.",
                    "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        String ext = pdf ? "pdf" : "xlsx";
        chooser.setDialogTitle(pdf ? "Simpan Laporan Aspirasi Siswa (PDF)" : "Simpan Laporan Aspirasi Siswa (Excel)");
        chooser.setSelectedFile(new File("Laporan_Aspirasi_Siswa_" + LocalDate.now() + "." + ext));
        chooser.setFileFilter(new FileNameExtensionFilter(pdf ? "Dokumen PDF (*.pdf)" : "Microsoft Excel (*.xlsx)", ext));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File out = chooser.getSelectedFile();
            if (!out.getName().toLowerCase().endsWith("." + ext)) {
                out = new File(out.getParentFile(), out.getName() + "." + ext);
            }

            try {
                CategoryFilterItem catItem = (cbCategoryStudent != null) ? (CategoryFilterItem) cbCategoryStudent.getSelectedItem() : null;
                Integer catId = (catItem != null) ? catItem.id : null;
                String status = (cbStatusStudent != null) ? (String) cbStatusStudent.getSelectedItem() : null;
                if ("SEMUA STATUS".equalsIgnoreCase(status)) status = null;

                String keyword = (tfSearchStudent != null) ? tfSearchStudent.getText() : null;
                if (keyword != null && keyword.trim().isEmpty()) keyword = null;

                String startDate = null;
                String endDate = null;
                if (chkDateFilterStudent != null && chkDateFilterStudent.isSelected()) {
                    if (dpStartDateStudent != null && dpStartDateStudent.getDate() != null) startDate = dpStartDateStudent.getDate().toString() + " 00:00:00";
                    if (dpEndDateStudent != null && dpEndDateStudent.getDate() != null) endDate = dpEndDateStudent.getDate().toString() + " 23:59:59";
                }

                List<Feedback> data = feedbackService.getFeedbackReportData("SISWA", catId, status, keyword, startDate, endDate, currentUser);
                String summary = "Kategori: " + (catItem != null ? catItem.label : "Semua")
                        + "  |  Status: " + (status != null ? status : "Semua")
                        + "  |  Total: " + data.size() + " Aspirasi Siswa";

                if (pdf) {
                    PdfReportGenerator.exportFeedbackReportPdf(out, summary, data);
                } else {
                    ExcelReportGenerator.exportFeedbackReport(out, summary, data);
                }

                int res = JOptionPane.showConfirmDialog(this,
                        "Laporan berhasil dibuat:\n" + out.getAbsolutePath() + "\n\nBuka berkas sekarang?",
                        "Ekspor Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                if (res == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                    try { Desktop.getDesktop().open(out); } catch (Exception ignored) {}
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void exportTeacherFeedbackReport(boolean pdf) {
        if (currentUser == null || (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.KEPALA_SEKOLAH)) {
            JOptionPane.showMessageDialog(this, "Akses ditolak: Hanya Administrator dan Kepala Sekolah yang berhak mengekspor laporan.",
                    "Akses Ditolak", JOptionPane.ERROR_MESSAGE);
            return;
        }

        JFileChooser chooser = new JFileChooser();
        String ext = pdf ? "pdf" : "xlsx";
        chooser.setDialogTitle(pdf ? "Simpan Laporan Aspirasi Guru (PDF)" : "Simpan Laporan Aspirasi Guru (Excel)");
        chooser.setSelectedFile(new File("Laporan_Aspirasi_Guru_" + LocalDate.now() + "." + ext));
        chooser.setFileFilter(new FileNameExtensionFilter(pdf ? "Dokumen PDF (*.pdf)" : "Microsoft Excel (*.xlsx)", ext));

        if (chooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File out = chooser.getSelectedFile();
            if (!out.getName().toLowerCase().endsWith("." + ext)) {
                out = new File(out.getParentFile(), out.getName() + "." + ext);
            }

            try {
                CategoryFilterItem catItem = (cbCategoryTeacher != null) ? (CategoryFilterItem) cbCategoryTeacher.getSelectedItem() : null;
                Integer catId = (catItem != null) ? catItem.id : null;
                String status = (cbStatusTeacher != null) ? (String) cbStatusTeacher.getSelectedItem() : null;
                if ("SEMUA STATUS".equalsIgnoreCase(status)) status = null;

                String keyword = (tfSearchTeacher != null) ? tfSearchTeacher.getText() : null;
                if (keyword != null && keyword.trim().isEmpty()) keyword = null;

                String startDate = null;
                String endDate = null;
                if (chkDateFilterTeacher != null && chkDateFilterTeacher.isSelected()) {
                    if (dpStartDateTeacher != null && dpStartDateTeacher.getDate() != null) startDate = dpStartDateTeacher.getDate().toString() + " 00:00:00";
                    if (dpEndDateTeacher != null && dpEndDateTeacher.getDate() != null) endDate = dpEndDateTeacher.getDate().toString() + " 23:59:59";
                }

                List<Feedback> data = feedbackService.getFeedbackReportData("TEACHER", catId, status, keyword, startDate, endDate, currentUser);
                String summary = "Kategori: " + (catItem != null ? catItem.label : "Semua")
                        + "  |  Status: " + (status != null ? status : "Semua")
                        + "  |  Total: " + data.size() + " Aspirasi Guru/Staf";

                if (pdf) {
                    PdfReportGenerator.exportFeedbackReportPdf(out, summary, data);
                } else {
                    ExcelReportGenerator.exportFeedbackReport(out, summary, data);
                }

                int res = JOptionPane.showConfirmDialog(this,
                        "Laporan berhasil dibuat:\n" + out.getAbsolutePath() + "\n\nBuka berkas sekarang?",
                        "Ekspor Berhasil", JOptionPane.YES_NO_OPTION, JOptionPane.INFORMATION_MESSAGE);
                if (res == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
                    try { Desktop.getDesktop().open(out); } catch (Exception ignored) {}
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengekspor laporan: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void addCategoryDialog() {
        JTextField tfName = new JTextField();
        JComboBox<Role> cbRole = new JComboBox<>(new Role[] { Role.ADMIN, Role.GURU_BK, Role.WALI_KELAS });
        JPanel p = new JPanel(new GridLayout(2, 2, 8, 8));
        p.add(new JLabel("Nama Kategori Baru:"));
        p.add(tfName);
        p.add(new JLabel("Rute Tujuan Bawaan:"));
        p.add(cbRole);

        int res = JOptionPane.showConfirmDialog(this, p, "Tambah Kategori Aspirasi (FDB-02)",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res == JOptionPane.OK_OPTION) {
            try {
                FeedbackCategory cat = new FeedbackCategory(0, tfName.getText(), (Role) cbRole.getSelectedItem());
                feedbackService.saveCategory(cat, currentUser);
                refreshData();
                JOptionPane.showMessageDialog(this, "Kategori aspirasi baru berhasil ditambahkan.", "Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private static class CategoryFilterItem {
        final Integer id;
        final String label;

        CategoryFilterItem(Integer id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }
}
