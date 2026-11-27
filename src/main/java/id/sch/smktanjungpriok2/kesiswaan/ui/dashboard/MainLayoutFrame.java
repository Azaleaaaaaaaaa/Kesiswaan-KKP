package id.sch.smktanjungpriok2.kesiswaan.ui.dashboard;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.Timer;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import com.formdev.flatlaf.FlatClientProperties;

import id.sch.smktanjungpriok2.kesiswaan.config.AppSession;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.AuthService;
import id.sch.smktanjungpriok2.kesiswaan.ui.attendance.AttendancePanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.auth.LoginForm;
import id.sch.smktanjungpriok2.kesiswaan.ui.classroom.ClassRoomPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.discipline.DisciplinePanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.feedback.FeedbackPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.portal.StudentPortalPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.report.ReportPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;
import id.sch.smktanjungpriok2.kesiswaan.ui.student.StudentPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.teacher.TeacherPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.user.UserPanel;

public class MainLayoutFrame extends JFrame {

    private final User currentUser;
    private final AuthService authService;

    private CardLayout cardLayout;
    private JPanel mainContentArea;
    private JLabel lblBreadcrumb;
    private JLabel lblFooterTime;

    private String activeMenu = "DASHBOARD";
    private final Map<String, JButton> sidebarButtons = new HashMap<>();

    private DashboardPanel dashboardPanel;
    private StudentPanel studentPanel;
    private TeacherPanel teacherPanel;
    private ClassRoomPanel classRoomPanel;
    private UserPanel userPanel;
    private AttendancePanel attendancePanel;
    private DisciplinePanel disciplinePanel;
    private FeedbackPanel feedbackPanel;
    private ReportPanel reportPanel;
    private StudentPortalPanel studentPortalPanel;

    public MainLayoutFrame(User user) {
        this.currentUser = user;
        this.authService = new AuthService();
        AppSession.setSession(user);

        initComponents();
    }

    private void initComponents() {
        setTitle("SMK Tanjung Priok 2 - Sistem Manajemen Kesiswaan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setMinimumSize(new Dimension(1150, 720));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiTheme.CANVAS_BG);

        // 1. Sidebar Navigasi Kiri (Lebar 240px, Deep Midnight Navy #0F174A)
        JPanel sidebar = createSidebar();
        root.add(sidebar, BorderLayout.WEST);

        // 2. Kontainer Utama Kanan (Top Utility Bar + Dynamic Card Workspace)
        JPanel rightContainer = new JPanel(new BorderLayout());
        rightContainer.setOpaque(false);

        JPanel topBar = createTopUtilityBar();
        rightContainer.add(topBar, BorderLayout.NORTH);

        cardLayout = new CardLayout();
        mainContentArea = new JPanel(cardLayout);
        mainContentArea.setOpaque(false);

        // Registrasi Panel Modul
        if (currentUser.getRole() == Role.SISWA) {
            studentPortalPanel = new StudentPortalPanel(currentUser);
            mainContentArea.add(studentPortalPanel, "STUDENT_PORTAL");
        } else {
            dashboardPanel = new DashboardPanel(currentUser, this::navigateTo, this::openAttendanceForClass);
            studentPanel = new StudentPanel(currentUser);
            teacherPanel = new TeacherPanel(currentUser);
            classRoomPanel = new ClassRoomPanel(currentUser);
            attendancePanel = new AttendancePanel();
            disciplinePanel = new DisciplinePanel(currentUser);
            reportPanel = new ReportPanel(currentUser);

            mainContentArea.add(dashboardPanel, "DASHBOARD");
            mainContentArea.add(studentPanel, "STUDENT");
            mainContentArea.add(teacherPanel, "TEACHER");
            mainContentArea.add(classRoomPanel, "CLASS");
            mainContentArea.add(attendancePanel, "ATTENDANCE");
            mainContentArea.add(disciplinePanel, "DISCIPLINE");
            mainContentArea.add(reportPanel, "REPORT");

            // Inisialisasi modul dengan restriksi hak akses khusus
            if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH) {
                userPanel = new UserPanel();
                mainContentArea.add(userPanel, "USER");
            }
            feedbackPanel = new FeedbackPanel(currentUser);
            mainContentArea.add(feedbackPanel, "FEEDBACK");
        }

        rightContainer.add(mainContentArea, BorderLayout.CENTER);
        root.add(rightContainer, BorderLayout.CENTER);

        // 3. Status Bar Bawah
        JPanel statusBar = createStatusBar();
        root.add(statusBar, BorderLayout.SOUTH);

        setContentPane(root);
        navigateTo("DASHBOARD");
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 10));
        sidebar.setBackground(UiTheme.SIDEBAR_BG);
        sidebar.setBorder(new EmptyBorder(16, 14, 16, 14));

        // Header Brand Sekolah
        JPanel brand = new JPanel(new BorderLayout(12, 0));
        brand.setOpaque(false);
        brand.setBorder(new EmptyBorder(8, 6, 20, 6));

        RoundedPanel logoBox = new RoundedPanel(new GridBagLayout(), 12, UiTheme.PRIMARY, null);
        logoBox.setPreferredSize(new Dimension(38, 38));
        logoBox.add(new JLabel(UiTheme.icon("school", 22, Color.WHITE)));
        brand.add(logoBox, BorderLayout.WEST);

        JPanel brandText = new JPanel(new GridLayout(2, 1, 0, 2));
        brandText.setOpaque(false);
        JLabel lblSchool = new JLabel("SMK TANJUNG PRIOK 2");
        lblSchool.setFont(UiTheme.font(Font.BOLD, 12.5f));
        lblSchool.setForeground(Color.WHITE);

        JLabel lblSub = new JLabel("Manajemen Kesiswaan");
        lblSub.setFont(UiTheme.font(Font.PLAIN, 11f));
        lblSub.setForeground(UiTheme.SIDEBAR_TEXT_MUTED);

        brandText.add(lblSchool);
        brandText.add(lblSub);
        brand.add(brandText, BorderLayout.CENTER);

        sidebar.add(brand, BorderLayout.NORTH);

        // Menu Navigasi
        JPanel menuContainer = new JPanel();
        menuContainer.setLayout(new BoxLayout(menuContainer, BoxLayout.Y_AXIS));
        menuContainer.setOpaque(false);

        if (currentUser.getRole() == Role.SISWA) {
            menuContainer.add(createSidebarCategory("PORTAL MANDIRI SISWA"));
            menuContainer.add(createNavButton("DASHBOARD", "Profil & Aspirasi Saya", "dashboard"));
            menuContainer.add(createNavButton("ATTENDANCE", "Kehadiran Saya", "calendar_today"));
            menuContainer.add(createNavButton("DISCIPLINE", "Poin & Tata Tertib Saya", "gavel"));
            menuContainer.add(createNavButton("FEEDBACK", "Kirim Aspirasi", "support_agent"));
        } else {
            menuContainer.add(createSidebarCategory("NAVIGASI UTAMA"));
            menuContainer.add(createNavButton("DASHBOARD", "Dashboard Ringkasan", "dashboard"));

            menuContainer.add(Box.createRigidArea(new Dimension(0, 12)));
            menuContainer.add(createSidebarCategory("DATA INDUK (MASTER)"));
            menuContainer.add(createNavButton("STUDENT", "Data Siswa", "school"));
            menuContainer.add(createNavButton("TEACHER", "Data Guru & Staf", "badge"));
            menuContainer.add(createNavButton("CLASS", "Rombel Kelas", "meeting_room"));
            if (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH) {
                menuContainer.add(createNavButton("USER", "Akun Pengguna", "account_circle"));
            }

            menuContainer.add(Box.createRigidArea(new Dimension(0, 12)));
            menuContainer.add(createSidebarCategory("LAYANAN KESISWAAN"));
            menuContainer.add(createNavButton("ATTENDANCE", "Presensi Siswa", "calendar_today"));
            menuContainer.add(createNavButton("DISCIPLINE", "Kedisiplinan & BK", "gavel"));
            menuContainer.add(createNavButton("FEEDBACK", "Kotak Aspirasi", "support_agent"));
            menuContainer.add(createNavButton("REPORT", "Pusat Laporan", "filter_list"));
        }

        sidebar.add(menuContainer, BorderLayout.CENTER);

        // Footer Sidebar (User Info & Logout)
        JPanel footer = new JPanel(new BorderLayout(0, 10));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(12, 6, 0, 6));

        JPanel userCard = new JPanel(new BorderLayout(10, 0));
        userCard.setOpaque(false);

        JLabel avatar = new JLabel(UiTheme.icon("account_circle", 32, UiTheme.SECONDARY_FIXED));
        userCard.add(avatar, BorderLayout.WEST);

        JPanel userText = new JPanel(new GridLayout(2, 1, 0, 2));
        userText.setOpaque(false);

        JLabel lblName = new JLabel(currentUser.getDisplayName());
        lblName.setFont(UiTheme.font(Font.BOLD, 12.5f));
        lblName.setForeground(Color.WHITE);

        String subText = currentUser.getRole().getDisplayName();
        if (currentUser.getFullName() != null && !currentUser.getFullName().isBlank()
                && !currentUser.getFullName().equals(currentUser.getUsername())) {
            subText += " (" + currentUser.getUsername() + ")";
        }
        JLabel lblRole = new JLabel(subText);
        lblRole.setFont(UiTheme.font(Font.PLAIN, 11f));
        lblRole.setForeground(UiTheme.SIDEBAR_TEXT_MUTED);

        userText.add(lblName);
        userText.add(lblRole);
        userCard.add(userText, BorderLayout.CENTER);

        JButton btnLogout = new JButton("Keluar Sesi");
        btnLogout.setFont(UiTheme.font(Font.BOLD, 12f));
        btnLogout.setForeground(UiTheme.alpha(Color.WHITE, 0.85));
        btnLogout.setIcon(UiTheme.icon("logout", 16, UiTheme.SIDEBAR_TEXT_MUTED));
        btnLogout.setIconTextGap(8);
        btnLogout.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogout.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; background: #18235C; hoverBackground: #BA1A1A; hoverForeground: #FFFFFF");
        btnLogout.setPreferredSize(new Dimension(10, 36));
        btnLogout.addActionListener(e -> performLogout());

        footer.add(userCard, BorderLayout.NORTH);
        footer.add(btnLogout, BorderLayout.SOUTH);

        sidebar.add(footer, BorderLayout.SOUTH);
        return sidebar;
    }

    private JLabel createSidebarCategory(String title) {
        JLabel l = new JLabel(title);
        l.setFont(UiTheme.font(Font.BOLD, 10f));
        l.setForeground(UiTheme.alpha(UiTheme.SIDEBAR_TEXT_MUTED, 0.65));
        l.setBorder(new EmptyBorder(4, 12, 6, 0));
        l.setAlignmentX(Component.LEFT_ALIGNMENT);
        return l;
    }

    private JButton createNavButton(String key, String text, String iconName) {
        JButton b = new JButton(text);
        b.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        b.setIcon(UiTheme.icon(iconName, 18, UiTheme.SIDEBAR_TEXT_MUTED));
        b.setIconTextGap(10);
        b.setHorizontalAlignment(SwingConstants.LEFT);
        b.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));
        b.setPreferredSize(new Dimension(212, 40));
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setFocusable(false);
        b.setAlignmentX(Component.LEFT_ALIGNMENT);

        b.addActionListener(e -> navigateTo(key));
        sidebarButtons.put(key, b);
        return b;
    }

    private JPanel createTopUtilityBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setPreferredSize(new Dimension(10, 60));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(0, 24, 0, 24)));

        // Breadcrumb Title Kiri
        lblBreadcrumb = new JLabel("Dashboard Ringkasan");
        lblBreadcrumb.setFont(UiTheme.font(Font.BOLD, 16f));
        lblBreadcrumb.setForeground(UiTheme.ON_SURFACE);
        bar.add(lblBreadcrumb, BorderLayout.WEST);

        // Kanan: Chips Info (Tahun Ajaran & Badge Peran berdampingan rapi di kanan)
        JPanel right = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 14));
        right.setOpaque(false);

        JLabel taChip = new JLabel("T.A. 2026/2027 Ganjil");
        taChip.setFont(UiTheme.font(Font.BOLD, 11.5f));
        taChip.setForeground(UiTheme.PRIMARY);
        taChip.setBackground(UiTheme.alpha(UiTheme.PRIMARY, 0.1));
        taChip.setIcon(UiTheme.icon("calendar_today", 14, UiTheme.PRIMARY));
        taChip.setIconTextGap(6);
        taChip.setOpaque(true);
        taChip.setBorder(new EmptyBorder(4, 10, 4, 10));
        taChip.putClientProperty(FlatClientProperties.STYLE, "arc: 999");
        right.add(taChip);

        Color roleColor = getRoleColor(currentUser.getRole());
        JLabel roleBadge = UiTheme.createBadge(currentUser.getRole().getDisplayName(), Color.WHITE, roleColor);
        roleBadge.setIcon(UiTheme.icon("verified_user", 14, Color.WHITE));
        roleBadge.setIconTextGap(6);
        right.add(roleBadge);

        bar.add(right, BorderLayout.EAST);
        return bar;
    }

    private Color getRoleColor(Role role) {
        if (role == null)
            return Color.GRAY;
        return switch (role) {
            case ADMIN -> UiTheme.PRIMARY;
            case KEPALA_SEKOLAH -> UiTheme.hex("#4F46E5");
            case GURU -> UiTheme.INDIGO;
            case GURU_PIKET -> UiTheme.hex("#0D9488");
            case WALI_KELAS -> UiTheme.SUCCESS;
            case GURU_BK -> UiTheme.WARNING;
            case SISWA -> UiTheme.INFO;
        };
    }

    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setPreferredSize(new Dimension(10, 32));
        bar.setBackground(UiTheme.SURFACE_CONTAINER_HIGH);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(0, 20, 0, 20)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
        left.setOpaque(false);

        JLabel status = new JLabel("Status: Siap");
        status.setFont(UiTheme.font(Font.BOLD, 11f));
        status.setForeground(UiTheme.ON_SURFACE);
        status.setIcon(UiTheme.icon("check_circle", 14, UiTheme.SUCCESS));
        status.setIconTextGap(6);
        left.add(status);

        left.add(new JLabel("|"));
        JLabel db = new JLabel("Database: Terhubung (SQLite)");
        db.setFont(UiTheme.font(Font.PLAIN, 11f));
        db.setForeground(UiTheme.ON_SURFACE_VARIANT);
        left.add(db);

        lblFooterTime = new JLabel("");
        lblFooterTime.setFont(UiTheme.font(Font.PLAIN, 11f));
        lblFooterTime.setForeground(UiTheme.ON_SURFACE_VARIANT);
        lblFooterTime.setIcon(UiTheme.icon("schedule", 14, UiTheme.ON_SURFACE_VARIANT));
        lblFooterTime.setIconTextGap(6);
        updateClock();
        new Timer(1000, e -> updateClock()).start();

        bar.add(left, BorderLayout.WEST);
        bar.add(lblFooterTime, BorderLayout.EAST);
        return bar;
    }

    private void updateClock() {
        lblFooterTime.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss 'WIB'")));
    }

    public void navigateTo(String key) {
        this.activeMenu = key;

        // Update styling tombol sidebar
        sidebarButtons.forEach((k, btn) -> {
            boolean active = k.equals(key);
            btn.setFont(UiTheme.font(active ? Font.BOLD : Font.PLAIN, 12.5f));
            btn.setForeground(active ? Color.WHITE : UiTheme.SIDEBAR_TEXT_MUTED);
            btn.setIcon(UiTheme.icon(getIconNameForMenu(k), 18, active ? Color.WHITE : UiTheme.SIDEBAR_TEXT_MUTED));
            if (active) {
                btn.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 10; background: #4353FF; hoverBackground: #3444F2");
            } else {
                btn.putClientProperty(FlatClientProperties.STYLE,
                        "arc: 10; background: #00000000; hoverBackground: #FFFFFF14");
            }
            btn.repaint();
        });

        if (currentUser.getRole() == Role.SISWA && studentPortalPanel != null) {
            cardLayout.show(mainContentArea, "STUDENT_PORTAL");
            studentPortalPanel.refreshData();
            switch (key) {
                case "ATTENDANCE" -> {
                    lblBreadcrumb.setText("Portal Siswa • Riwayat Kehadiran Saya");
                    studentPortalPanel.showTab(1);
                }
                case "DISCIPLINE" -> {
                    lblBreadcrumb.setText("Portal Siswa • Riwayat Poin & Pelanggaran Saya");
                    studentPortalPanel.showTab(2);
                }
                default -> {
                    lblBreadcrumb.setText("Portal Mandiri Siswa • Profil & Aspirasi Saya");
                    studentPortalPanel.showTab(0);
                }
            }
            return;
        }

        // Switch panel langsung agar UI responsif dan berpindah instan
        switch (key) {
            case "DASHBOARD" -> {
                lblBreadcrumb.setText("Dashboard Ringkasan");
                cardLayout.show(mainContentArea, "DASHBOARD");
                dashboardPanel.loadStats();
            }
            case "STUDENT" -> {
                lblBreadcrumb.setText("Manajemen Data Siswa");
                cardLayout.show(mainContentArea, "STUDENT");
                studentPanel.refreshData();
            }
            case "TEACHER" -> {
                lblBreadcrumb.setText("Manajemen Data Guru & Staf");
                cardLayout.show(mainContentArea, "TEACHER");
                teacherPanel.refreshData();
            }
            case "CLASS" -> {
                lblBreadcrumb.setText("Manajemen Rombongan Belajar & Kelas");
                cardLayout.show(mainContentArea, "CLASS");
                classRoomPanel.refreshData();
            }
            case "USER" -> {
                if (currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.KEPALA_SEKOLAH) {
                    JOptionPane.showMessageDialog(this,
                            "Akses ditolak: Menu Akun Pengguna hanya dapat diakses oleh Administrator dan Kepala Sekolah.",
                            "Akses Ditolak", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                lblBreadcrumb.setText("Manajemen Akun Pengguna");
                cardLayout.show(mainContentArea, "USER");
                if (userPanel != null) {
                    userPanel.refreshData();
                }
            }
            case "ATTENDANCE" -> {
                lblBreadcrumb.setText("Presensi Harian & Rekapitulasi");
                cardLayout.show(mainContentArea, "ATTENDANCE");
                attendancePanel.refreshData();
            }
            case "DISCIPLINE" -> {
                lblBreadcrumb.setText("Kedisiplinan, Poin Tata Tertib & Bimbingan Konseling");
                cardLayout.show(mainContentArea, "DISCIPLINE");
                disciplinePanel.loadAllData();
            }
            case "FEEDBACK" -> {
                lblBreadcrumb.setText("Kotak Aspirasi Sekolah & Layanan Masukan");
                cardLayout.show(mainContentArea, "FEEDBACK");
                if (feedbackPanel != null) {
                    feedbackPanel.refreshData();
                }
            }
            case "REPORT" -> {
                lblBreadcrumb.setText("Pusat Pelaporan Eksekutif & Ekspor Dokumen Resmi");
                cardLayout.show(mainContentArea, "REPORT");
                reportPanel.refreshData();
            }
        }
    }

    public void openAttendanceForClass(int classId) {
        navigateTo("ATTENDANCE");
        if (attendancePanel != null) {
            attendancePanel.selectClassAndLoad(classId);
        }
    }

    private String getIconNameForMenu(String key) {
        return switch (key) {
            case "DASHBOARD" -> "dashboard";
            case "STUDENT" -> "school";
            case "TEACHER" -> "badge";
            case "CLASS" -> "meeting_room";
            case "USER" -> "account_circle";
            case "ATTENDANCE" -> "calendar_today";
            case "DISCIPLINE" -> "gavel";
            case "FEEDBACK" -> "support_agent";
            case "REPORT" -> "filter_list";
            default -> "info";
        };
    }

    private void performLogout() {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin keluar dari sistem?",
                "Konfirmasi Keluar", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            authService.logout();
            new LoginForm().setVisible(true);
            dispose();
        }
    }
}
