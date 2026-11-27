package id.sch.smktanjungpriok2.kesiswaan.ui.auth;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.AuthService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.dashboard.MainLayoutFrame;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;
import java.awt.*;
import java.awt.event.KeyAdapter;
import java.awt.event.KeyEvent;
import java.awt.geom.Area;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import static id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme.*;

/**
 * Form Login (UC-01 / AUT-01).
 * Tata letak, warna, ukuran huruf, dan jarak mengikuti referensi "Login CSS.css":
 * kartu terbelah (panel brand navy 5/12 + form 7/12), segmented switch peran,
 * input berikon, callout peran akses, dan status bar di bagian bawah.
 */
public class LoginForm extends JFrame {

    private static final int CARD_ARC = 24;                 // rounded-3xl
    private static final Color CANVAS_BG = hex("#f5f7fd");  // surface-container-low/70 di atas putih

    private static final String STYLE_INPUT =
            "arc:12; background:#f0f3fc; borderColor:#dfe2eb; focusedBorderColor:#2333e7;"
            + " focusWidth:2; focusColor:#2333e733; margin:2,8,2,10";
    private static final String STYLE_SEGMENT_ACTIVE =
            "arc:8; background:#4353ff; foreground:#ffffff; hoverBackground:#4353ff;"
            + " pressedBackground:#3341c6; borderWidth:0; focusWidth:0; innerFocusWidth:0";
    private static final String STYLE_SEGMENT_INACTIVE =
            "arc:8; background:#ebeef7; foreground:#454556; hoverBackground:#e5e8f1;"
            + " pressedBackground:#dfe2eb; borderWidth:0; focusWidth:0; innerFocusWidth:0";
    private static final String STYLE_PRIMARY_BUTTON =
            "arc:12; background:#4353ff; foreground:#ffffff; hoverBackground:#3341c6;"
            + " pressedBackground:#2333e7; borderWidth:0; focusWidth:0; innerFocusWidth:0";

    private final AuthService authService;
    private boolean studentMode = false;

    private JButton btnRoleStaff;
    private JButton btnRoleStudent;
    private JLabel lblUsername;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnSubmit;
    private JLabel lblError;
    private JLabel lblClock;

    public LoginForm() {
        this.authService = new AuthService();
        initComponents();
    }

    private void initComponents() {
        setTitle("SMK Tanjung Priok 2 - Sistem Manajemen Kesiswaan");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1160, 780);
        setMinimumSize(new Dimension(1060, 740));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(CANVAS_BG);

        // Area kerja: kartu login di tengah (header abu-abu sengaja tidak ditampilkan)
        JPanel workspace = new JPanel(new GridBagLayout());
        workspace.setOpaque(false);
        workspace.setBorder(new EmptyBorder(16, 24, 16, 24));
        workspace.add(createAuthCard());

        root.add(workspace, BorderLayout.CENTER);
        root.add(createStatusBar(), BorderLayout.SOUTH);
        setContentPane(root);

        KeyAdapter enter = new KeyAdapter() {
            @Override
            public void keyPressed(KeyEvent e) {
                if (e.getKeyCode() == KeyEvent.VK_ENTER) handleLogin();
            }
        };
        txtUsername.addKeyListener(enter);
        txtPassword.addKeyListener(enter);
    }

    // ------------------------------------------------------------------
    // Kartu autentikasi (max-w-4xl, rounded-3xl, shadow-xl)
    // ------------------------------------------------------------------
    private JComponent createAuthCard() {
        RoundedPanel card = new RoundedPanel(new GridBagLayout(), CARD_ARC,
                SURFACE_CONTAINER_LOWEST, alpha(SURFACE_CONTAINER_HIGHEST, 0.4)).withShadow(18);
        card.setPreferredSize(new Dimension(1020 + 36, 600 + 45));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.BOTH;
        c.weighty = 1;

        c.gridx = 0;
        c.weightx = 5;   // md:col-span-5
        JPanel left = createBrandPanel();
        left.setPreferredSize(new Dimension(420, 600));
        card.add(left, c);

        c.gridx = 1;
        c.weightx = 7;   // md:col-span-7
        JPanel right = createFormPanel();
        right.setPreferredSize(new Dimension(600, 600));
        card.add(right, c);

        return card;
    }

    // ------------------------------------------------------------------
    // Panel kiri: identitas sekolah (bg-on-tertiary-fixed, p-8)
    // ------------------------------------------------------------------
    private JPanel createBrandPanel() {
        JPanel panel = new BrandBackgroundPanel();
        panel.setLayout(new BorderLayout());
        panel.setBorder(new EmptyBorder(32, 32, 32, 32));

        VStack top = new VStack();

        // Pill identitas
        RoundedPanel pill = new RoundedPanel(new FlowLayout(FlowLayout.LEFT, 12, 0), 16,
                alpha(Color.WHITE, 0.10), alpha(Color.WHITE, 0.15));
        pill.setBorder(new EmptyBorder(8, 2, 8, 14));
        pill.add(iconBox("school", 32, 20, 12, PRIMARY_CONTAINER));
        JPanel pillText = new JPanel(new GridLayout(2, 1, 0, 0));
        pillText.setOpaque(false);
        pillText.add(label("SMK TANJUNG PRIOK 2", Font.BOLD, 13, SECONDARY_FIXED));
        pillText.add(label("Jakarta Utara", Font.PLAIN, 11, OUTLINE_VARIANT));
        pill.add(pillText);
        JPanel pillRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        pillRow.setOpaque(false);
        pillRow.add(pill);
        top.add(pillRow, 0);

        top.add(wrapLabel("Aplikasi Manajemen Kesiswaan", Font.BOLD, 18, Color.WHITE, 345), 24);
        top.add(wrapLabel("Platform terpadu digitalisasi management peserta didik.", Font.PLAIN, 13, OUTLINE_VARIANT, 345), 8);

        top.add(featureItem("calendar_today", "Presensi Harian Terintegrasi"), 24);
        top.add(featureItem("gavel", "Monitoring Poin Pelanggaran"), 10);
        top.add(featureItem("support_agent", "Layanan Konseling Siswa (BK)"), 10);
        top.addFiller();

        // Info bawah: tahun ajaran aktif
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        bottom.setOpaque(false);
        bottom.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, alpha(Color.WHITE, 0.15)),
                new EmptyBorder(20, 0, 0, 0)));
        JLabel ta = label("T.A. 2026/2027 Ganjil", Font.PLAIN, 11, Color.WHITE);
        ta.setIcon(new DotIcon(8, EMERALD_400));
        ta.setIconTextGap(8);
        bottom.add(ta);

        panel.add(top, BorderLayout.CENTER);
        panel.add(bottom, BorderLayout.SOUTH);
        return panel;
    }

    private JComponent featureItem(String icon, String text) {
        RoundedPanel item = new RoundedPanel(new BorderLayout(12, 0), 12,
                alpha(Color.WHITE, 0.05), alpha(Color.WHITE, 0.10));
        item.setBorder(new EmptyBorder(10, 10, 10, 10));
        item.add(iconBox(icon, 28, 16, 8, alpha(PRIMARY_CONTAINER, 0.4)), BorderLayout.WEST);
        item.add(label(text, Font.BOLD, 12, Color.WHITE), BorderLayout.CENTER);
        return item;
    }

    // ------------------------------------------------------------------
    // Panel kanan: form login (p-10)
    // ------------------------------------------------------------------
    private JPanel createFormPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.setBorder(new EmptyBorder(40, 40, 40, 40));

        VStack form = new VStack();
        form.addFiller();

        form.add(label("Selamat Datang", Font.BOLD, 28, ON_SURFACE), 0);
        form.add(label("Silakan login menggunakan akun yang Anda miliki", Font.PLAIN, 13, ON_SURFACE_VARIANT), 4);

        form.add(createSegmentedSwitch(), 24);

        // Username / NIS
        lblUsername = label("Username (Staff) atau NIP", Font.BOLD, 12, ON_SURFACE);
        form.add(lblUsername, 24);
        txtUsername = new JTextField();
        styleInput(txtUsername, "account_circle", "Masukkan username atau NIP Anda");
        form.add(txtUsername, 6);

        // Kata sandi
        JPanel passHeader = new JPanel(new BorderLayout());
        passHeader.setOpaque(false);
        passHeader.add(label("Kata Sandi", Font.BOLD, 12, ON_SURFACE), BorderLayout.WEST);
        passHeader.add(label("Min. 6 Karakter", Font.PLAIN, 11, OUTLINE), BorderLayout.EAST);
        form.add(passHeader, 16);

        txtPassword = new JPasswordField();
        styleInput(txtPassword, "lock", "Masukkan kata sandi akun");
        txtPassword.putClientProperty(FlatClientProperties.STYLE, STYLE_INPUT + "; showRevealButton:true");
        form.add(txtPassword, 6);

        JLabel hint = label("Akun baru wajib memperbarui kata sandi saat pertama kali berhasil login.",
                Font.PLAIN, 12, OUTLINE);
        hint.setIcon(icon("info", 14, OUTLINE));
        hint.setIconTextGap(6);
        form.add(hint, 6);

        // Tombol masuk
        btnSubmit = new JButton("Masuk ke Sistem");
        btnSubmit.setIcon(icon("arrow_forward", 20, Color.WHITE));
        btnSubmit.setHorizontalTextPosition(SwingConstants.LEFT);
        btnSubmit.setIconTextGap(8);
        btnSubmit.setFont(font(Font.BOLD, 14));
        btnSubmit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSubmit.putClientProperty(FlatClientProperties.STYLE, STYLE_PRIMARY_BUTTON);
        btnSubmit.setPreferredSize(new Dimension(10, 44));
        btnSubmit.addActionListener(e -> handleLogin());
        form.add(btnSubmit, 28);

        lblError = label(" ", Font.PLAIN, 12, COLOR_ERROR);
        form.add(lblError, 8);

        form.add(createRoleCallout(), 12);
        form.addFiller();

        panel.add(form, BorderLayout.CENTER);
        setRoleMode(false);
        return panel;
    }

    private void styleInput(JTextField field, String iconName, String placeholder) {
        field.setFont(font(Font.PLAIN, 13));
        field.setForeground(ON_SURFACE);
        field.setPreferredSize(new Dimension(10, 44));
        field.putClientProperty(FlatClientProperties.STYLE, STYLE_INPUT);
        field.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        field.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, icon(iconName, 20, OUTLINE));
    }

    private JComponent createSegmentedSwitch() {
        RoundedPanel segment = new RoundedPanel(new GridLayout(1, 2, 4, 0), 12, SURFACE_CONTAINER, null);
        segment.setBorder(new EmptyBorder(4, 4, 4, 4));

        btnRoleStaff = segmentButton("Staff / Guru / Admin");
        btnRoleStudent = segmentButton("Siswa (NIS)");
        btnRoleStaff.addActionListener(e -> setRoleMode(false));
        btnRoleStudent.addActionListener(e -> setRoleMode(true));

        segment.add(btnRoleStaff);
        segment.add(btnRoleStudent);
        return segment;
    }

    private JButton segmentButton(String text) {
        JButton b = new JButton(text);
        b.setIconTextGap(8);
        b.setFocusable(false);
        b.setPreferredSize(new Dimension(10, 36));
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }

    private void setRoleMode(boolean student) {
        this.studentMode = student;
        applySegmentStyle(btnRoleStaff, "badge", !student);
        applySegmentStyle(btnRoleStudent, "person", student);

        if (student) {
            lblUsername.setText("Nomor Induk Siswa (NIS)");
            txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: 212210045");
            txtUsername.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, icon("badge", 20, OUTLINE));
        } else {
            lblUsername.setText("Username (Staff) atau NIP");
            txtUsername.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Masukkan username atau NIP Anda");
            txtUsername.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, icon("account_circle", 20, OUTLINE));
        }
        txtUsername.repaint();
        lblError.setText(" ");
    }

    private void applySegmentStyle(JButton b, String iconName, boolean active) {
        b.putClientProperty(FlatClientProperties.STYLE, active ? STYLE_SEGMENT_ACTIVE : STYLE_SEGMENT_INACTIVE);
        b.setFont(font(active ? Font.BOLD : Font.PLAIN, 12));
        b.setIcon(icon(iconName, 18, active ? Color.WHITE : ON_SURFACE_VARIANT));
    }

    private JComponent createRoleCallout() {
        RoundedPanel callout = new RoundedPanel(new BorderLayout(12, 0), 12,
                SURFACE_CONTAINER_LOW, alpha(SURFACE_CONTAINER_HIGHEST, 0.6));
        callout.setBorder(new EmptyBorder(14, 14, 14, 14));

        JLabel shield = new JLabel(icon("verified_user", 20, PRIMARY));
        shield.setVerticalAlignment(SwingConstants.TOP);
        callout.add(shield, BorderLayout.WEST);

        JLabel text = new JLabel("<html><div style='width:440px'>"
                + "<b style='color:#181c22'>Staff:</b> Admin TU, Wali Kelas, Guru BK, dan Pengajar.<br>"
                + "<b style='color:#181c22'>Siswa:</b> Gunakan NIS resmi </div></html>");
        text.setFont(font(Font.PLAIN, 12));
        text.setForeground(ON_SURFACE_VARIANT);
        callout.add(text, BorderLayout.CENTER);
        return callout;
    }

    // ------------------------------------------------------------------
    // Status bar bawah (footer h-8 bg-surface-container-high)
    // ------------------------------------------------------------------
    private JPanel createStatusBar() {
        JPanel bar = new JPanel(new BorderLayout());
        bar.setPreferredSize(new Dimension(10, 32));
        bar.setBackground(SURFACE_CONTAINER_HIGH);
        bar.setBorder(BorderFactory.createCompoundBorder(
                new MatteBorder(1, 0, 0, 0, alpha(SURFACE_CONTAINER_HIGHEST, 0.6)),
                new EmptyBorder(0, 16, 0, 16)));

        JPanel left = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 7));
        left.setOpaque(false);
        JLabel status = label("Status: Siap", Font.BOLD, 11, ON_SURFACE);
        status.setIcon(new DotIcon(8, EMERALD_500));
        status.setIconTextGap(8);
        left.add(status);
        left.add(label("|", Font.PLAIN, 11, OUTLINE_VARIANT));
        left.add(label("Database: Terhubung (SQLite)", Font.PLAIN, 11, ON_SURFACE_VARIANT));
        left.add(label("|", Font.PLAIN, 11, OUTLINE_VARIANT));
        left.add(label("Driver: org.sqlite.JDBC", Font.PLAIN, 11, ON_SURFACE_VARIANT));

        lblClock = label("", Font.PLAIN, 11, ON_SURFACE_VARIANT);
        lblClock.setIcon(icon("schedule", 14, ON_SURFACE_VARIANT));
        lblClock.setIconTextGap(4);
        updateClock();
        new Timer(1000, e -> updateClock()).start();

        bar.add(left, BorderLayout.WEST);
        bar.add(lblClock, BorderLayout.EAST);
        return bar;
    }

    private void updateClock() {
        lblClock.setText(LocalDateTime.now().format(DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm:ss 'WIB'")));
    }

    // ------------------------------------------------------------------
    // Logika login
    // ------------------------------------------------------------------
    private void handleLogin() {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            lblError.setText(studentMode ? "NIS dan kata sandi wajib diisi." : "Username dan kata sandi wajib diisi.");
            return;
        }

        lblError.setText("Memverifikasi kredensial...");
        btnSubmit.setEnabled(false);

        SwingUtilities.invokeLater(() -> {
            try {
                User user = authService.login(username, password);
                boolean isStudentAccount = user.getRole() == Role.SISWA;

                if (studentMode != isStudentAccount) {
                    authService.logout();
                    lblError.setText(isStudentAccount
                            ? "Akun siswa, silakan pilih tab \"Siswa (NIS)\"."
                            : "Akun " + user.getRole().getDisplayName() + ", silakan pilih tab \"Staf / Guru / Admin\".");
                    btnSubmit.setEnabled(true);
                    return;
                }

                MainLayoutFrame mainFrame = new MainLayoutFrame(user);
                mainFrame.setVisible(true);
                if (user.isFirstLogin()) {
                    JOptionPane.showMessageDialog(mainFrame,
                            "Selamat datang! Ini adalah sesi login pertama Anda.\n"
                            + "Untuk keamanan, silakan ubah kata sandi bawaan pada menu Akun Saya.",
                            "Pemberitahuan Keamanan Akun", JOptionPane.INFORMATION_MESSAGE);
                }
                dispose();
            } catch (Exception ex) {
                lblError.setText(ex.getMessage());
                btnSubmit.setEnabled(true);
            }
        });
    }

    // ------------------------------------------------------------------
    // Helper komponen
    // ------------------------------------------------------------------
    private static JLabel label(String text, int style, float size, Color color) {
        JLabel l = new JLabel(text);
        l.setFont(font(style, size));
        l.setForeground(color);
        return l;
    }

    private static JLabel wrapLabel(String text, int style, float size, Color color, int width) {
        return label("<html><div style='width:" + width + "px'>" + text + "</div></html>", style, size, color);
    }

    private static JComponent iconBox(String iconName, int box, int iconSize, int arc, Color bg) {
        RoundedPanel p = new RoundedPanel(new GridBagLayout(), arc, bg, null);
        p.setPreferredSize(new Dimension(box, box));
        p.setMinimumSize(new Dimension(box, box));
        p.add(new JLabel(icon(iconName, iconSize, Color.WHITE)));
        return p;
    }

    /** Tumpukan vertikal sederhana: tiap komponen melebar penuh dengan jarak atas tertentu. */
    private static class VStack extends JPanel {
        private int row = 0;

        VStack() {
            super(new GridBagLayout());
            setOpaque(false);
        }

        void add(JComponent comp, int gapTop) {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = row++;
            c.weightx = 1;
            c.fill = GridBagConstraints.HORIZONTAL;
            c.anchor = GridBagConstraints.WEST;
            c.insets = new Insets(gapTop, 0, 0, 0);
            super.add(comp, c);
        }

        void addFiller() {
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = row++;
            c.weighty = 1;
            super.add(Box.createGlue(), c);
        }
    }

    /** Latar panel kiri: navy dengan sudut kiri melengkung dan dua lingkaran dekoratif (blur). */
    private static class BrandBackgroundPanel extends JPanel {
        BrandBackgroundPanel() {
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth();
            int h = getHeight();

            Area shape = new Area(new RoundRectangle2D.Float(0, 0, w + CARD_ARC, h, CARD_ARC, CARD_ARC));
            shape.intersect(new Area(new Rectangle2D.Float(0, 0, w, h)));
            g2.setClip(shape);

            g2.setColor(ON_TERTIARY_FIXED);
            g2.fillRect(0, 0, w, h);

            // -top-16 -right-16 w-56 h-56 bg-primary-container/20 blur-2xl
            paintGlow(g2, w + 64 - 112, -64 + 112, 150, alpha(PRIMARY_CONTAINER, 0.22));
            // -bottom-20 -left-12 w-64 h-64 bg-primary/30 blur-3xl
            paintGlow(g2, -48 + 128, h + 80 - 128, 180, alpha(PRIMARY, 0.32));

            g2.dispose();
        }

        private void paintGlow(Graphics2D g2, int cx, int cy, int radius, Color color) {
            Color transparent = new Color(color.getRed(), color.getGreen(), color.getBlue(), 0);
            g2.setPaint(new RadialGradientPaint(new Point(cx, cy), radius,
                    new float[]{0f, 1f}, new Color[]{color, transparent}));
            g2.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);
        }
    }

    /** Titik status bulat (pengganti span rounded-full). */
    private static class DotIcon implements Icon {
        private final int size;
        private final Color color;

        DotIcon(int size, Color color) {
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.fillOval(x, y, size, size);
            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }
}
