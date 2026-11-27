package id.sch.smktanjungpriok2.kesiswaan.ui.attendance;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.config.AppSession;
import id.sch.smktanjungpriok2.kesiswaan.model.Attendance;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceStatus;
import id.sch.smktanjungpriok2.kesiswaan.model.AttendanceSummary;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.AttendanceService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.DatePickerField;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.AbstractTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.time.Month;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/**
 * Modul Presensi Harian (Sprint 3): tab input lembar presensi per kelas/tanggal
 * dan tab rekapitulasi bulanan dengan penanda peringatan alpa.
 */
public class AttendancePanel extends JPanel {

    private static final Locale ID = new Locale("id", "ID");
    private static final DateTimeFormatter DATE_LONG = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", ID);

    private final AttendanceService attendanceService;

    // --- Tab Input
    private JComboBox<ClassRoom> cbClass;
    private DatePickerField datePicker;
    private boolean suppressClassChange = false;
    private JLabel lblSheetInfo;
    private JLabel lblSummary;
    private JButton btnMarkAll;
    private JButton btnSave;
    private JTable tblSheet;
    private SheetTableModel sheetModel;
    private int loadedClassId = -1;
    private LocalDate loadedDate;
    private boolean dirty = false;

    // --- Tab Rekap
    private JComboBox<ClassRoom> cbRecapClass;
    private JComboBox<String> cbRecapMonth;
    private JSpinner spRecapYear;
    private JLabel lblRecapInfo;
    private DefaultTableModel recapModel;
    private List<AttendanceSummary> currentRecap = new ArrayList<>();

    public AttendancePanel() {
        this.attendanceService = new AttendanceService();

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        initComponents();
    }

    private void initComponents() {
        User currentUser = AppSession.getCurrentUser();
        boolean isRecapOnly = currentUser != null && (currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.KEPALA_SEKOLAH);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);

        JLabel lblTitle = new JLabel("Presensi Harian Siswa");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 22f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSubtitle = new JLabel(isRecapOnly
                ? "Pantau rekapitulasi bulanan kehadiran siswa per rombel kelas beserta peringatan alpa."
                : "Catat kehadiran per rombel kelas dan pantau rekapitulasi bulanan beserta peringatan alpa.");
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 13f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        titleBlock.add(lblTitle);
        titleBlock.add(lblSubtitle);
        add(titleBlock, BorderLayout.NORTH);

        if (isRecapOnly) {
            // ADMIN & KEPALA SEKOLAH hanya melihat tab Rekap Bulanan (tanpa tab input)
            add(createRecapTab(), BorderLayout.CENTER);
        } else {
            JTabbedPane tabs = new JTabbedPane();
            tabs.setFont(UiTheme.font(Font.BOLD, 13f));
            tabs.putClientProperty(FlatClientProperties.STYLE,
                    "tabHeight: 40; tabSelectionHeight: 3; underlineColor: #4353FF; tabInsets: 4,16,4,16");
            tabs.addTab("Input Presensi Harian", UiTheme.icon("edit", 16, UiTheme.PRIMARY), createInputTab());
            tabs.addTab("Rekap Bulanan", UiTheme.icon("groups", 16, UiTheme.PRIMARY), createRecapTab());
            tabs.addChangeListener(e -> {
                if (tabs.getSelectedIndex() == 1) loadRecap();
            });
            add(tabs, BorderLayout.CENTER);
        }
    }

    // =================================================================== TAB INPUT

    private JPanel createInputTab() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Toolbar baris 1: pemilih kelas & tanggal | aksi cepat
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);

        cbClass = new JComboBox<>();
        cbClass.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbClass.setPreferredSize(new Dimension(190, 36));
        cbClass.addActionListener(e -> {
            if (!suppressClassChange) {
                loadSheet();
            }
        });

        datePicker = new DatePickerField(LocalDate.now());
        datePicker.setPreferredSize(new Dimension(220, 36));
        datePicker.setOnDateChanged(date -> loadSheet());

        JButton btnRefresh = secondaryButton("Muat Ulang", "refresh");
        btnRefresh.addActionListener(e -> loadSheet());

        filters.add(fieldLabel("Kelas"));
        filters.add(cbClass);
        filters.add(fieldLabel("Tanggal"));
        filters.add(datePicker);
        filters.add(btnRefresh);
        toolbar.add(filters, BorderLayout.WEST);

        btnMarkAll = secondaryButton("Setel Semua Hadir", "check_circle");
        btnMarkAll.addActionListener(e -> markAllPresent());
        JPanel quick = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        quick.setOpaque(false);
        quick.add(btnMarkAll);
        toolbar.add(quick, BorderLayout.EAST);

        // Baris 2: info lembar
        lblSheetInfo = new JLabel(" ");
        lblSheetInfo.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSheetInfo.setForeground(UiTheme.ON_SURFACE_VARIANT);
        lblSheetInfo.setIcon(UiTheme.icon("info", 16, UiTheme.INFO));
        lblSheetInfo.setIconTextGap(8);
        lblSheetInfo.setOpaque(true);
        lblSheetInfo.setBackground(UiTheme.INFO_BG);
        lblSheetInfo.setBorder(new EmptyBorder(8, 12, 8, 12));
        lblSheetInfo.putClientProperty(FlatClientProperties.STYLE, "arc: 10");

        JPanel north = new JPanel(new BorderLayout(0, 12));
        north.setOpaque(false);
        north.add(toolbar, BorderLayout.NORTH);
        north.add(lblSheetInfo, BorderLayout.SOUTH);
        card.add(north, BorderLayout.NORTH);

        // Tabel lembar presensi
        sheetModel = new SheetTableModel();
        sheetModel.addTableModelListener(e -> updateSummary());
        tblSheet = new JTable(sheetModel);
        UiTheme.styleTable(tblSheet);
        tblSheet.setSurrendersFocusOnKeystroke(true);
        tblSheet.putClientProperty("terminateEditOnFocusLost", Boolean.TRUE);

        int[] widths = {45, 110, 260, 50, 140, 280};
        for (int i = 0; i < widths.length; i++) {
            tblSheet.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        tblSheet.getColumnModel().getColumn(0).setCellRenderer(center);
        tblSheet.getColumnModel().getColumn(3).setCellRenderer(center);

        JComboBox<AttendanceStatus> statusEditor = new JComboBox<>(AttendanceStatus.values());
        statusEditor.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tblSheet.getColumnModel().getColumn(4).setCellEditor(new DefaultCellEditor(statusEditor));
        tblSheet.getColumnModel().getColumn(4).setCellRenderer(new StatusBadgeRenderer());

        JTextField notesEditor = new JTextField();
        notesEditor.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tblSheet.getColumnModel().getColumn(5).setCellEditor(new DefaultCellEditor(notesEditor));

        JScrollPane scroll = new JScrollPane(tblSheet);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1));
        card.add(scroll, BorderLayout.CENTER);

        // Footer: ringkasan | simpan
        JPanel footer = new JPanel(new BorderLayout(12, 0));
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(6, 2, 0, 2));

        JPanel footerLeft = new JPanel(new GridLayout(2, 1, 0, 2));
        footerLeft.setOpaque(false);
        lblSummary = new JLabel(" ");
        lblSummary.setFont(UiTheme.font(Font.BOLD, 12.5f));
        lblSummary.setForeground(UiTheme.ON_SURFACE);
        JLabel hint = new JLabel("Klik kolom Status untuk mengubah kehadiran, kolom Keterangan untuk menambah catatan (mis. surat dokter).");
        hint.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        hint.setForeground(UiTheme.OUTLINE);
        footerLeft.add(lblSummary);
        footerLeft.add(hint);
        footer.add(footerLeft, BorderLayout.CENTER);

        btnSave = primaryButton("Simpan Presensi Kelas", "check_circle");
        btnSave.setPreferredSize(new Dimension(210, 40));
        btnSave.addActionListener(e -> saveSheet());
        footer.add(btnSave, BorderLayout.EAST);

        card.add(footer, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(12, 0, 0, 0));
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    /** Dipanggil saat menu Presensi dibuka dari sidebar. */
    public void refreshData() {
        User user = AppSession.getCurrentUser();
        boolean isRecapOnly = user != null && (user.getRole() == Role.ADMIN || user.getRole() == Role.KEPALA_SEKOLAH);

        // Reload class combos yang tersedia
        if (cbClass != null) reloadClassCombo(cbClass, user);
        reloadClassCombo(cbRecapClass, user);

        if (isRecapOnly) {
            // ADMIN & KEPALA SEKOLAH hanya melihat rekap — langsung muat rekap bulanan
            loadRecap();
            return;
        }

        // Non-ADMIN: cek data untuk tab input
        if (cbClass.getItemCount() == 0) {
            sheetModel.setRows(new ArrayList<>(), false);
            loadedClassId = -1;
            showSheetInfo(attendanceService.canAccessModule(user)
                            ? "Belum ada rombel kelas yang dapat Anda akses. Tambahkan kelas dan siswa di menu Data Induk terlebih dahulu."
                            : "Akun Anda tidak memiliki hak akses ke modul presensi.",
                    false);
            btnSave.setEnabled(false);
            btnMarkAll.setEnabled(false);
            return;
        }
        if (!dirty) loadSheet();
    }

    /**
     * Memilih kelas tertentu dan langsung memuat lembar presensinya (dipanggil dari pintasan Dashboard).
     * Untuk ADMIN, kelas dimuat pada rekap bulanan karena ADMIN tidak memiliki tab input.
     */
    public void selectClassAndLoad(int classId) {
        refreshData();
        if (classId <= 0) return;

        // ADMIN: pilih kelas di rekap
        if (cbClass == null) {
            for (int i = 0; i < cbRecapClass.getItemCount(); i++) {
                ClassRoom c = cbRecapClass.getItemAt(i);
                if (c != null && c.getId() == classId) {
                    cbRecapClass.setSelectedIndex(i);
                    loadRecap();
                    break;
                }
            }
            return;
        }

        for (int i = 0; i < cbClass.getItemCount(); i++) {
            ClassRoom c = cbClass.getItemAt(i);
            if (c != null && c.getId() == classId) {
                cbClass.setSelectedIndex(i);
                loadSheet();
                break;
            }
        }
    }

    private void reloadClassCombo(JComboBox<ClassRoom> combo, User user) {
        suppressClassChange = true;
        try {
            ClassRoom previous = (ClassRoom) combo.getSelectedItem();
            combo.removeAllItems();
            for (ClassRoom c : attendanceService.getAccessibleClasses(user)) {
                combo.addItem(c);
                if (previous != null && previous.getId() == c.getId()) combo.setSelectedItem(c);
            }
        } finally {
            suppressClassChange = false;
        }
    }

    private void loadSheet() {
        ClassRoom cls = (ClassRoom) cbClass.getSelectedItem();
        if (cls == null) return;
        LocalDate date = datePicker.getDate();

        if (dirty && !(cls.getId() == loadedClassId && date.equals(loadedDate))) {
            int c = JOptionPane.showConfirmDialog(this,
                    "Perubahan presensi sebelumnya belum disimpan. Abaikan perubahan tersebut?",
                    "Perubahan Belum Disimpan", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (c != JOptionPane.YES_OPTION) return;
        }

        try {
            List<Attendance> rows = attendanceService.getSheet(cls.getId(), date);
            String denied = attendanceService.getEditDeniedReason(AppSession.getCurrentUser(), cls.getId(), date);
            boolean editable = denied == null;

            sheetModel.setRows(rows, editable);
            loadedClassId = cls.getId();
            loadedDate = date;
            dirty = false;
            btnSave.setEnabled(editable && !rows.isEmpty());
            btnMarkAll.setEnabled(editable && !rows.isEmpty());

            String dateText = date.format(DATE_LONG);
            if (rows.isEmpty()) {
                showSheetInfo("Kelas " + cls.getClassName() + " belum memiliki siswa aktif pada tahun ajaran ini.", false);
            } else if (!editable) {
                showSheetInfo(dateText + " — Mode lihat saja: " + denied, true);
            } else {
                Attendance latest = rows.stream().filter(Attendance::isSaved)
                        .max((a, b) -> String.valueOf(a.getUpdatedAt()).compareTo(String.valueOf(b.getUpdatedAt())))
                        .orElse(null);
                if (latest == null) {
                    showSheetInfo(dateText + " — Belum ada presensi tersimpan. Status default siswa \"Belum Input\". "
                            + "Silakan ubah status kehadiran siswa atau gunakan tombol \"Setel Semua Hadir\" lalu klik Simpan.", false);
                } else {
                    showSheetInfo(dateText + " — Presensi sudah tersimpan (terakhir diperbarui " + latest.getUpdatedAt()
                            + (latest.getUpdatedByName() != null ? " oleh " + latest.getUpdatedByName() : "")
                            + "). Perubahan akan tercatat sebagai koreksi.", false);
                }
            }
        } catch (Exception ex) {
            showSheetInfo("Gagal memuat lembar presensi: " + ex.getMessage(), true);
        }
    }

    private void markAllPresent() {
        if (tblSheet.isEditing()) tblSheet.getCellEditor().stopCellEditing();
        sheetModel.setAllStatus(AttendanceStatus.HADIR);
    }

    private void saveSheet() {
        if (tblSheet.isEditing()) tblSheet.getCellEditor().stopCellEditing();
        if (loadedClassId < 0 || loadedDate == null) return;

        ClassRoom cls = (ClassRoom) cbClass.getSelectedItem();
        LocalDate selectedDate = datePicker.getDate();
        if (cls == null || cls.getId() != loadedClassId || !selectedDate.equals(loadedDate)) {
            JOptionPane.showMessageDialog(this,
                    "Kelas atau tanggal sudah diganti. Muat ulang terlebih dahulu sebelum menyimpan.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        long uninputCount = sheetModel.getRows().stream()
                .filter(r -> r.getStatus() == AttendanceStatus.BELUM_INPUT)
                .count();
        if (uninputCount > 0) {
            JOptionPane.showMessageDialog(this,
                    "Terdapat " + uninputCount + " siswa yang masih berstatus 'Belum Input'.\n"
                            + "Silakan tentukan status kehadiran seluruh siswa atau gunakan tombol 'Setel Semua Hadir' sebelum menyimpan.",
                    "Status Belum Lengkap", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int count = attendanceService.saveSheet(AppSession.getCurrentUser(), loadedClassId, loadedDate, sheetModel.getRows());
            dirty = false;
            JOptionPane.showMessageDialog(this,
                    "Presensi " + count + " siswa kelas " + cls.getClassName() + " berhasil disimpan.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadSheet();
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Tidak Dapat Menyimpan", JOptionPane.WARNING_MESSAGE);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan presensi: " + ex.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void updateSummary() {
        int un = 0, h = 0, s = 0, i = 0, a = 0;
        for (Attendance row : sheetModel.getRows()) {
            if (row.getStatus() == null) continue;
            switch (row.getStatus()) {
                case BELUM_INPUT -> un++;
                case HADIR -> h++;
                case SAKIT -> s++;
                case IZIN -> i++;
                case ALPA -> a++;
            }
        }
        int total = sheetModel.getRowCount();
        lblSummary.setText(total == 0 ? "Belum ada data siswa."
                : String.format("Belum Input: %d   |   Hadir: %d   |   Sakit: %d   |   Izin: %d   |   Alpa: %d   (Total: %d siswa)%s",
                un, h, s, i, a, total, dirty ? "   • belum disimpan" : ""));
    }

    private void showSheetInfo(String text, boolean warning) {
        lblSheetInfo.setText(text);
        lblSheetInfo.setBackground(warning ? UiTheme.WARNING_BG : UiTheme.INFO_BG);
        lblSheetInfo.setIcon(UiTheme.icon(warning ? "lock" : "info", 16, warning ? UiTheme.WARNING : UiTheme.INFO));
    }

    // =================================================================== TAB REKAP

    private JPanel createRecapTab() {
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 12), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        JPanel filters = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        filters.setOpaque(false);

        cbRecapClass = new JComboBox<>();
        cbRecapClass.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbRecapClass.setPreferredSize(new Dimension(190, 36));
        cbRecapClass.addActionListener(e -> {
            if (!suppressClassChange) loadRecap();
        });

        cbRecapMonth = new JComboBox<>();
        cbRecapMonth.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbRecapMonth.setPreferredSize(new Dimension(130, 36));
        for (Month m : Month.values()) {
            cbRecapMonth.addItem(m.getDisplayName(TextStyle.FULL, ID));
        }
        cbRecapMonth.setSelectedIndex(LocalDate.now().getMonthValue() - 1);
        cbRecapMonth.addActionListener(e -> loadRecap());

        spRecapYear = new JSpinner(new SpinnerNumberModel(LocalDate.now().getYear(), 2000, 2100, 1));
        spRecapYear.setEditor(new JSpinner.NumberEditor(spRecapYear, "#"));
        spRecapYear.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        spRecapYear.setPreferredSize(new Dimension(90, 36));

        JButton btnShow = primaryButton("Tampilkan Rekap", "search");
        btnShow.addActionListener(e -> loadRecap());

        filters.add(fieldLabel("Kelas"));
        filters.add(cbRecapClass);
        filters.add(fieldLabel("Bulan"));
        filters.add(cbRecapMonth);
        filters.add(spRecapYear);
        filters.add(btnShow);
        card.add(filters, BorderLayout.NORTH);

        String[] cols = {"No", "NIS", "Nama Siswa", "H", "S", "I", "A", "Tercatat", "% Hadir", "Peringatan"};
        recapModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                switch (columnIndex) {
                    case 0:
                    case 3:
                    case 4:
                    case 5:
                    case 6:
                    case 7:
                        return Integer.class;
                    default:
                        return String.class;
                }
            }
        };
        JTable tblRecap = new JTable(recapModel);
        UiTheme.styleTable(tblRecap);
        tblRecap.setAutoCreateRowSorter(true);

        int[] widths = {45, 110, 240, 50, 50, 50, 50, 80, 90, 170};
        for (int i = 0; i < widths.length; i++) {
            tblRecap.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        for (int c : new int[]{0, 3, 4, 5, 6, 7}) {
            tblRecap.getColumnModel().getColumn(c).setCellRenderer(center);
        }
        tblRecap.getColumnModel().getColumn(8).setCellRenderer(new PercentRenderer());
        tblRecap.getColumnModel().getColumn(9).setCellRenderer(new WarningRenderer());

        JScrollPane scroll = new JScrollPane(tblRecap);
        scroll.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1));
        card.add(scroll, BorderLayout.CENTER);

        lblRecapInfo = new JLabel(" ");
        lblRecapInfo.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblRecapInfo.setForeground(UiTheme.ON_SURFACE_VARIANT);
        lblRecapInfo.setBorder(new EmptyBorder(6, 2, 0, 2));
        card.add(lblRecapInfo, BorderLayout.SOUTH);

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setOpaque(false);
        wrapper.setBorder(new EmptyBorder(12, 0, 0, 0));
        wrapper.add(card, BorderLayout.CENTER);
        return wrapper;
    }

    private void loadRecap() {
        recapModel.setRowCount(0);
        ClassRoom cls = (ClassRoom) cbRecapClass.getSelectedItem();
        if (cls == null) {
            lblRecapInfo.setText("Belum ada rombel kelas yang dapat Anda akses.");
            return;
        }
        YearMonth ym = YearMonth.of((Integer) spRecapYear.getValue(), cbRecapMonth.getSelectedIndex() + 1);
        try {
            currentRecap = attendanceService.getMonthlyRecap(cls.getId(), ym);
            int threshold = attendanceService.getAlpaThreshold();
            int no = 1;
            int warnings = 0;
            for (AttendanceSummary s : currentRecap) {
                String warn = "";
                if (s.isAlpaWarning()) {
                    warn = "Alpa ≥ " + threshold + " (semester)";
                    warnings++;
                } else if (s.getTotalRecorded() > 0 && s.getAttendancePercentage() < AttendanceService.MIN_ATTENDANCE_PERCENT) {
                    warn = "Kehadiran < " + (int) AttendanceService.MIN_ATTENDANCE_PERCENT + "%";
                    warnings++;
                }
                recapModel.addRow(new Object[]{
                        no++, s.getStudentNis(), s.getStudentName(),
                        s.getHadir(), s.getSakit(), s.getIzin(), s.getAlpa(), s.getTotalRecorded(),
                        s.getTotalRecorded() == 0 ? null : s.getAttendancePercentage(),
                        warn
                });
            }
            lblRecapInfo.setText(String.format("Rekap %s %d kelas %s: %d siswa, %d siswa perlu perhatian. "
                            + "Peringatan alpa dihitung dari akumulasi semester berjalan (ambang: %d kali).",
                    cbRecapMonth.getSelectedItem(), ym.getYear(), cls.getClassName(),
                    currentRecap.size(), warnings, threshold));
        } catch (Exception ex) {
            lblRecapInfo.setText("Gagal memuat rekap: " + ex.getMessage());
        }
    }

    // =================================================================== HELPER UI

    private JLabel fieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(Font.BOLD, 12f));
        l.setForeground(UiTheme.ON_SURFACE_VARIANT);
        return l;
    }

    private JButton primaryButton(String text, String icon) {
        JButton b = new JButton(text);
        b.setFont(UiTheme.font(Font.BOLD, 12.5f));
        b.setForeground(Color.WHITE);
        b.setIcon(UiTheme.icon(icon, 16, Color.WHITE));
        b.setIconTextGap(6);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 16, 36));
        b.putClientProperty(FlatClientProperties.STYLE,
                "arc: 999; background: #4353FF; hoverBackground: #3444F2; foreground: #FFFFFF");
        return b;
    }

    private JButton secondaryButton(String text, String icon) {
        JButton b = new JButton(text);
        b.setFont(UiTheme.font(Font.BOLD, 12.5f));
        b.setForeground(UiTheme.PRIMARY);
        b.setIcon(UiTheme.icon(icon, 16, UiTheme.PRIMARY));
        b.setIconTextGap(6);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.setPreferredSize(new Dimension(b.getPreferredSize().width + 16, 36));
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #F0F3FC; hoverBackground: #E0E7FF");
        return b;
    }

    private static Color[] statusColors(AttendanceStatus st) {
        if (st == null) st = AttendanceStatus.BELUM_INPUT;
        return switch (st) {
            case BELUM_INPUT -> new Color[]{UiTheme.hex("#475569"), UiTheme.hex("#F1F5F9")};
            case HADIR -> new Color[]{UiTheme.SUCCESS, UiTheme.SUCCESS_BG};
            case SAKIT -> new Color[]{UiTheme.WARNING, UiTheme.WARNING_BG};
            case IZIN -> new Color[]{UiTheme.INFO, UiTheme.INFO_BG};
            case ALPA -> new Color[]{UiTheme.DANGER, UiTheme.DANGER_BG};
        };
    }

    private static JPanel badgeCell(JTable tbl, boolean isSel, int row, JLabel badge) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
        p.setOpaque(true);
        p.setBackground(isSel ? tbl.getSelectionBackground() : (row % 2 == 0 ? Color.WHITE : UiTheme.hex("#F8FAFC")));
        p.add(badge);
        return p;
    }

    // =================================================================== MODEL & RENDERER

    private class SheetTableModel extends AbstractTableModel {
        private final String[] cols = {"No", "NIS", "Nama Siswa", "L/P", "Status Kehadiran", "Keterangan / Catatan"};
        private List<Attendance> rows = new ArrayList<>();
        private boolean editable;

        void setRows(List<Attendance> rows, boolean editable) {
            this.rows = rows;
            this.editable = editable;
            fireTableDataChanged();
        }

        List<Attendance> getRows() {
            return rows;
        }

        void setAllStatus(AttendanceStatus st) {
            if (!editable) return;
            for (Attendance a : rows) {
                if (a.getStatus() != st) {
                    a.setStatus(st);
                    dirty = true;
                }
            }
            fireTableDataChanged();
        }

        @Override
        public int getRowCount() {
            return rows.size();
        }

        @Override
        public int getColumnCount() {
            return cols.length;
        }

        @Override
        public String getColumnName(int c) {
            return cols[c];
        }

        @Override
        public boolean isCellEditable(int r, int c) {
            return editable && (c == 4 || c == 5);
        }

        @Override
        public Object getValueAt(int r, int c) {
            Attendance a = rows.get(r);
            return switch (c) {
                case 0 -> r + 1;
                case 1 -> a.getStudentNis();
                case 2 -> a.getStudentName();
                case 3 -> a.getGender();
                case 4 -> a.getStatus();
                case 5 -> a.getNotes() != null ? a.getNotes() : "";
                default -> null;
            };
        }

        @Override
        public void setValueAt(Object value, int r, int c) {
            Attendance a = rows.get(r);
            if (c == 4 && value instanceof AttendanceStatus st && st != a.getStatus()) {
                a.setStatus(st);
                dirty = true;
            } else if (c == 5) {
                String v = value != null ? value.toString() : "";
                if (!v.equals(a.getNotes() != null ? a.getNotes() : "")) {
                    a.setNotes(v);
                    dirty = true;
                }
            }
            fireTableRowsUpdated(r, r);
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
            AttendanceStatus st = val instanceof AttendanceStatus s ? s : AttendanceStatus.BELUM_INPUT;
            Color[] col = statusColors(st);
            JLabel badge = UiTheme.createBadge(st.getLabel(), col[0], col[1]);
            badge.setPreferredSize(new Dimension(88, 24));
            JPanel p = badgeCell(tbl, isSel, r, badge);
            p.setToolTipText(tbl.isCellEditable(r, c) ? "Klik untuk mengubah status" : null);
            return p;
        }
    }

    private static class PercentRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
            JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
            l.setHorizontalAlignment(SwingConstants.CENTER);
            l.setFont(UiTheme.font(Font.BOLD, 12.5f));
            if (!isSel) l.setBackground(r % 2 == 0 ? Color.WHITE : UiTheme.hex("#F8FAFC"));
            if (val instanceof Double pct) {
                l.setText(String.format(ID, "%.1f%%", pct));
                l.setForeground(pct < AttendanceService.MIN_ATTENDANCE_PERCENT ? UiTheme.DANGER : UiTheme.SUCCESS);
            } else {
                l.setText("-");
                l.setForeground(UiTheme.OUTLINE);
            }
            return l;
        }
    }

    private static class WarningRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
            String text = val != null ? val.toString() : "";
            if (text.isEmpty()) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, "-", isSel, hasFocus, r, c);
                l.setHorizontalAlignment(SwingConstants.CENTER);
                l.setForeground(UiTheme.OUTLINE);
                if (!isSel) l.setBackground(r % 2 == 0 ? Color.WHITE : UiTheme.hex("#F8FAFC"));
                return l;
            }
            JLabel badge = UiTheme.createBadge(text, UiTheme.DANGER, UiTheme.DANGER_BG);
            return badgeCell(tbl, isSel, r, badge);
        }
    }
}
