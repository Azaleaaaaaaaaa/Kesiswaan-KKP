package id.sch.smktanjungpriok2.kesiswaan.ui.discipline;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.model.*;
import id.sch.smktanjungpriok2.kesiswaan.service.DisciplineService;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.DatePickerField;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

/**
 * Dialog modern FlatLaf untuk mencatat kejadian pelanggaran tata tertib siswa.
 */
public class ViolationEntryDialog extends JDialog {

    private final DisciplineService disciplineService;
    private final User currentUser;
    private final StudentDao studentDao;
    private final ClassRoomDao classRoomDao;

    private JComboBox<ClassRoom> cbClass;
    private JComboBox<Student> cbStudent;
    private DatePickerField dpIncidentDate;
    private JSpinner spTime;
    private JComboBox<ViolationType> cbViolationType;
    private JTextField tfReporterInfo;
    private JTextArea taDescription;

    private final List<ViolationType> allViolationTypes = new ArrayList<>();
    private SeverityLevel selectedSeverityFilter = null; // null = Semua
    private JTextField tfViolationSearch;
    private JButton btnFilterAll;
    private JButton btnFilterRingan;
    private JButton btnFilterSedang;
    private JButton btnFilterBerat;
    private JButton btnQuickAddType;

    private JLabel lblPointsBadge;
    private JLabel lblSeverityBadge;
    private JLabel lblCategoryInfo;
    private JLabel lblProjectedPoints;

    private File selectedPhotoFile;
    private JLabel lblPhotoPreview;
    private JButton btnSelectPhoto;
    private JButton btnRemovePhoto;

    private boolean saved = false;
    private DisciplineService.RecordResult result;

    public ViolationEntryDialog(Window owner, DisciplineService disciplineService, User currentUser) {
        super(owner, "Catat Pelanggaran Siswa Baru", ModalityType.APPLICATION_MODAL);
        this.disciplineService = disciplineService;
        this.currentUser = currentUser;
        this.studentDao = new StudentDao();
        this.classRoomDao = new ClassRoomDao();

        initComponents();
        loadInitialData();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.CANVAS_BG);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(14, 20, 14, 20)
        ));

        JLabel lblTitle = new JLabel("Formulir Pencatatan Pelanggaran Siswa");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSubtitle = new JLabel("Pencatatan tata tertib harian terintegrasi dengan saldo poin dan evaluasi ambang sanksi bertingkat");
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);
        headerPanel.add(titleBox, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Center: Form content
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(6, 6, 6, 6);

        // Row 0: Kelas & Siswa
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        formPanel.add(createFieldLabel("Filter Kelas"), gbc);

        cbClass = new JComboBox<>();
        cbClass.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "-- Semua Kelas --");
        cbClass.addActionListener(e -> onClassChanged());
        gbc.gridx = 1; gbc.weightx = 0.8;
        formPanel.add(cbClass, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.2;
        formPanel.add(createFieldLabel("Siswa Pelanggar *"), gbc);

        cbStudent = new JComboBox<>();
        cbStudent.addActionListener(e -> updateProjectedPoints());
        gbc.gridx = 1; gbc.weightx = 0.8;
        formPanel.add(cbStudent, gbc);

        // Row 2: Tanggal & Waktu Kejadian
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.2;
        formPanel.add(createFieldLabel("Tanggal Kejadian *"), gbc);

        JPanel timeBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        timeBox.setOpaque(false);

        dpIncidentDate = new DatePickerField();
        dpIncidentDate.setPreferredSize(new Dimension(170, 36));
        timeBox.add(dpIncidentDate);

        JLabel lblAt = new JLabel("Pukul:");
        lblAt.setFont(UiTheme.font(Font.BOLD, 12f));
        timeBox.add(lblAt);

        SpinnerDateModel timeModel = new SpinnerDateModel();
        spTime = new JSpinner(timeModel);
        JSpinner.DateEditor timeEditor = new JSpinner.DateEditor(spTime, "HH:mm");
        spTime.setEditor(timeEditor);
        spTime.setPreferredSize(new Dimension(90, 36));
        timeBox.add(spTime);

        gbc.gridx = 1; gbc.weightx = 0.8;
        formPanel.add(timeBox, gbc);

        // Row 3: Jenis Pelanggaran (Kategori Chips + Kolom Pencarian Cepat + Dropdown Terfilter)
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.22;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(createFieldLabel("Jenis Pelanggaran *"), gbc);

        JPanel violationBox = new JPanel();
        violationBox.setLayout(new BoxLayout(violationBox, BoxLayout.Y_AXIS));
        violationBox.setOpaque(false);

        // 1. Kategori Filter Buttons / Chips
        JPanel chipPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        chipPanel.setOpaque(false);

        btnFilterAll = new JButton("Semua (22)");
        btnFilterRingan = new JButton("Ringan (8)");
        btnFilterSedang = new JButton("Sedang (7)");
        btnFilterBerat = new JButton("Berat (7)");

        btnFilterAll.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFilterRingan.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFilterSedang.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnFilterBerat.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnFilterAll.addActionListener(e -> setSeverityFilter(null));
        btnFilterRingan.addActionListener(e -> setSeverityFilter(SeverityLevel.RINGAN));
        btnFilterSedang.addActionListener(e -> setSeverityFilter(SeverityLevel.SEDANG));
        btnFilterBerat.addActionListener(e -> setSeverityFilter(SeverityLevel.BERAT));

        btnQuickAddType = new JButton("+ Jenis Baru...");
        btnQuickAddType.setFont(UiTheme.font(Font.BOLD, 11.5f));
        btnQuickAddType.setBackground(UiTheme.hex("#EEF2FF"));
        btnQuickAddType.setForeground(UiTheme.PRIMARY);
        btnQuickAddType.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnQuickAddType.putClientProperty(FlatClientProperties.STYLE, "arc: 10; borderWidth: 1; borderColor: #C7D2FE");
        btnQuickAddType.setToolTipText("Tambah aturan / jenis pelanggaran baru ke daftar tata tertib sekolah");
        btnQuickAddType.addActionListener(e -> onQuickAddViolationType());

        chipPanel.add(btnFilterAll);
        chipPanel.add(btnFilterRingan);
        chipPanel.add(btnFilterSedang);
        chipPanel.add(btnFilterBerat);
        if (currentUser == null || currentUser.getRole() == Role.ADMIN || currentUser.getRole() == Role.GURU_BK) {
            chipPanel.add(btnQuickAddType);
        }

        violationBox.add(chipPanel);
        violationBox.add(Box.createRigidArea(new Dimension(0, 8)));

        // 2. Kolom Pencarian Cepat
        tfViolationSearch = new JTextField();
        tfViolationSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Ketik untuk mencari (misal: merokok, bolos, seragam, terlambat)...");
        tfViolationSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_SHOW_CLEAR_BUTTON, true);
        tfViolationSearch.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfViolationSearch.setPreferredSize(new Dimension(0, 36));

        tfViolationSearch.getDocument().addDocumentListener(new javax.swing.event.DocumentListener() {
            public void insertUpdate(javax.swing.event.DocumentEvent e) { applyViolationFilter(); }
            public void removeUpdate(javax.swing.event.DocumentEvent e) { applyViolationFilter(); }
            public void changedUpdate(javax.swing.event.DocumentEvent e) { applyViolationFilter(); }
        });

        violationBox.add(tfViolationSearch);
        violationBox.add(Box.createRigidArea(new Dimension(0, 8)));

        // 3. Dropdown Jenis Pelanggaran Terfilter
        cbViolationType = new JComboBox<>();
        cbViolationType.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbViolationType.setPreferredSize(new Dimension(0, 38));
        cbViolationType.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected, boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof ViolationType vt) {
                    l.setText("[" + vt.getSeverityLevel().getDisplayName() + " • +" + vt.getPoints() + " Poin] " + vt.getName());
                    l.setBorder(new EmptyBorder(4, 6, 4, 6));
                }
                return l;
            }
        });
        cbViolationType.addActionListener(e -> onViolationTypeChanged());

        violationBox.add(cbViolationType);

        gbc.gridx = 1; gbc.weightx = 0.78;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(violationBox, gbc);

        // Row 4: Informasi Bobot Poin & Kategori
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Detail & Bobot"), gbc);

        JPanel badgeBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        badgeBox.setOpaque(false);

        lblPointsBadge = UiTheme.createBadge("+0 Poin", Color.WHITE, UiTheme.PRIMARY);
        lblSeverityBadge = UiTheme.createBadge("RINGAN", UiTheme.hex("#0D9488"), UiTheme.hex("#E6FFFA"));
        lblCategoryInfo = new JLabel("Kategori: -");
        lblCategoryInfo.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblCategoryInfo.setForeground(UiTheme.ON_SURFACE_VARIANT);

        badgeBox.add(lblPointsBadge);
        badgeBox.add(lblSeverityBadge);
        badgeBox.add(lblCategoryInfo);

        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(badgeBox, gbc);

        // Row 5: Akun Pelapor (Otomatis terhubung dengan akun yang sedang login)
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Dilaporkan oleh"), gbc);

        String reporterText = "Staf Kesiswaan";
        if (currentUser != null) {
            String roleLabel = currentUser.getRole() != null ? currentUser.getRole().getDisplayName() : "Petugas";
            reporterText = currentUser.getDisplayName() + " (" + roleLabel + ")";
        }
        tfReporterInfo = new JTextField(reporterText);
        tfReporterInfo.setEditable(false);
        tfReporterInfo.setFocusable(false);
        tfReporterInfo.setFont(UiTheme.font(Font.BOLD, 12.5f));
        tfReporterInfo.setForeground(UiTheme.ON_SURFACE);
        tfReporterInfo.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        tfReporterInfo.setPreferredSize(new Dimension(0, 36));
        tfReporterInfo.putClientProperty(FlatClientProperties.STYLE, "arc: 8; borderColor: #E2E8F0");
        tfReporterInfo.setToolTipText("Pelapor terhubung langsung secara otomatis dengan akun yang sedang digunakan");

        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(tfReporterInfo, gbc);

        // Row 6: Lampiran Bukti Foto
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Foto Bukti (Opsional)"), gbc);

        JPanel photoBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        photoBox.setOpaque(false);

        lblPhotoPreview = new JLabel("Belum ada foto");
        lblPhotoPreview.setPreferredSize(new Dimension(150, 40));
        lblPhotoPreview.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblPhotoPreview.setForeground(UiTheme.ON_SURFACE_VARIANT);

        btnSelectPhoto = new JButton("Pilih Foto Bukti...");
        btnSelectPhoto.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnSelectPhoto.addActionListener(e -> choosePhoto());

        btnRemovePhoto = new JButton("Hapus");
        btnRemovePhoto.setFont(UiTheme.font(Font.PLAIN, 12f));
        btnRemovePhoto.setForeground(UiTheme.DANGER);
        btnRemovePhoto.setVisible(false);
        btnRemovePhoto.addActionListener(e -> removePhoto());

        photoBox.add(btnSelectPhoto);
        photoBox.add(btnRemovePhoto);
        photoBox.add(lblPhotoPreview);

        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(photoBox, gbc);

        // Row 7: Deskripsi / Kronologi
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.22;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(createFieldLabel("Keterangan Kejadian"), gbc);

        taDescription = new JTextArea(3, 20);
        taDescription.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        taDescription.setLineWrap(true);
        taDescription.setWrapStyleWord(true);
        JScrollPane spDesc = new JScrollPane(taDescription);
        spDesc.setPreferredSize(new Dimension(0, 75));

        gbc.gridx = 1; gbc.weightx = 0.78;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(spDesc, gbc);

        // Row 8: Proyeksi Akumulasi Poin Siswa
        gbc.gridx = 0; gbc.gridy = 8; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Status Saldo Poin"), gbc);

        lblProjectedPoints = new JLabel("Pilih siswa untuk melihat proyeksi akumulasi poin.");
        lblProjectedPoints.setFont(UiTheme.font(Font.BOLD, 12.5f));
        lblProjectedPoints.setForeground(UiTheme.PRIMARY);

        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(lblProjectedPoints, gbc);

        JScrollPane centerScroll = new JScrollPane(formPanel);
        centerScroll.setBorder(null);
        add(centerScroll, BorderLayout.CENTER);

        // Footer Actions
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 14, 16));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(0, 20, 0, 20)
        ));

        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        btnCancel.setPreferredSize(new Dimension(100, 38));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton("Simpan Pelanggaran");
        btnSave.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnSave.setBackground(UiTheme.PRIMARY);
        btnSave.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(185, 38));
        btnSave.addActionListener(e -> saveViolation());

        footerPanel.add(btnCancel);
        footerPanel.add(btnSave);

        add(footerPanel, BorderLayout.SOUTH);

        setSize(920, 750);
        setMinimumSize(new Dimension(860, 680));
        setLocationRelativeTo(getOwner());
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(Font.BOLD, 12f));
        l.setForeground(UiTheme.ON_SURFACE);
        return l;
    }

    private void loadInitialData() {
        // Load Classes
        cbClass.removeAllItems();
        if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS) {
            ClassRoom homeroom = new MasterDataService().getHomeroomClassForUser(currentUser);
            if (homeroom != null) {
                cbClass.addItem(homeroom);
                cbClass.setSelectedItem(homeroom);
            } else {
                ClassRoom empty = new ClassRoom();
                empty.setId(-1);
                empty.setClassName("(Bukan Wali Kelas)");
                cbClass.addItem(empty);
            }
            cbClass.setEnabled(false);
            cbClass.setToolTipText("Wali Kelas hanya dapat mencatat pelanggaran siswa kelas bimbingan.");
        } else {
            ClassRoom allClass = new ClassRoom();
            allClass.setId(0);
            allClass.setClassName("-- Semua Kelas --");
            cbClass.addItem(allClass);
            List<ClassRoom> classes = classRoomDao.findAll();
            for (ClassRoom c : classes) {
                cbClass.addItem(c);
            }
        }

        // Load Violation Types into master list
        allViolationTypes.clear();
        allViolationTypes.addAll(disciplineService.findAllTypes());
        updateFilterButtonStyles();
        applyViolationFilter();

        // Populate initial students
        onClassChanged();
    }

    private void setSeverityFilter(SeverityLevel severity) {
        this.selectedSeverityFilter = severity;
        updateFilterButtonStyles();
        applyViolationFilter();
    }

    private void updateFilterButtonStyles() {
        long countRingan = allViolationTypes.stream().filter(v -> v.getSeverityLevel() == SeverityLevel.RINGAN).count();
        long countSedang = allViolationTypes.stream().filter(v -> v.getSeverityLevel() == SeverityLevel.SEDANG).count();
        long countBerat = allViolationTypes.stream().filter(v -> v.getSeverityLevel() == SeverityLevel.BERAT).count();

        btnFilterAll.setText("Semua (" + allViolationTypes.size() + ")");
        btnFilterRingan.setText("Ringan (" + countRingan + ")");
        btnFilterSedang.setText("Sedang (" + countSedang + ")");
        btnFilterBerat.setText("Berat (" + countBerat + ")");

        styleFilterButton(btnFilterAll, selectedSeverityFilter == null, UiTheme.PRIMARY);
        styleFilterButton(btnFilterRingan, selectedSeverityFilter == SeverityLevel.RINGAN, UiTheme.hex("#0D9488"));
        styleFilterButton(btnFilterSedang, selectedSeverityFilter == SeverityLevel.SEDANG, UiTheme.hex("#D97706"));
        styleFilterButton(btnFilterBerat, selectedSeverityFilter == SeverityLevel.BERAT, UiTheme.hex("#DC2626"));
    }

    private void styleFilterButton(JButton btn, boolean active, Color activeColor) {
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

    private void onQuickAddViolationType() {
        if (currentUser != null && currentUser.getRole() != Role.ADMIN && currentUser.getRole() != Role.GURU_BK) {
            JOptionPane.showMessageDialog(this,
                    "Penambahan master aturan tata tertib baru memerlukan wewenang Administrator atau Guru BK.\n" +
                    "Silakan pilih jenis pelanggaran yang tersedia atau hubungi pihak Guru BK / Admin.",
                    "Akses Terbatas",
                    JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        ViolationTypeFormDialog dlg = new ViolationTypeFormDialog(this, disciplineService, currentUser, null);
        dlg.setVisible(true);
        if (dlg.isSaved() && dlg.getResult() != null) {
            ViolationType created = dlg.getResult();
            allViolationTypes.clear();
            allViolationTypes.addAll(disciplineService.findAllTypes());
            updateFilterButtonStyles();
            applyViolationFilter();

            for (int i = 0; i < cbViolationType.getItemCount(); i++) {
                ViolationType item = cbViolationType.getItemAt(i);
                if (item != null && item.getId() == created.getId()) {
                    cbViolationType.setSelectedIndex(i);
                    break;
                }
            }
        }
    }

    private void applyViolationFilter() {
        cbViolationType.removeAllItems();
        String keyword = tfViolationSearch.getText().trim().toLowerCase();

        for (ViolationType vt : allViolationTypes) {
            if (selectedSeverityFilter != null && vt.getSeverityLevel() != selectedSeverityFilter) {
                continue;
            }
            if (!keyword.isEmpty()) {
                boolean matchName = vt.getName().toLowerCase().contains(keyword);
                boolean matchCat = vt.getCategory() != null && vt.getCategory().toLowerCase().contains(keyword);
                if (!matchName && !matchCat) {
                    continue;
                }
            }
            cbViolationType.addItem(vt);
        }

        if (cbViolationType.getItemCount() > 0) {
            cbViolationType.setSelectedIndex(0);
        } else {
            lblPointsBadge.setText("+0 Poin");
            lblSeverityBadge.setText("-");
            lblCategoryInfo.setText("Tidak ditemukan jenis pelanggaran yang sesuai.");
        }
        onViolationTypeChanged();
    }

    private void onClassChanged() {
        cbStudent.removeAllItems();
        ClassRoom sel = (ClassRoom) cbClass.getSelectedItem();
        Integer cId = (sel != null && sel.getId() > 0) ? sel.getId() : null;

        List<Student> students = studentDao.search(null, cId, "AKTIF");
        for (Student s : students) {
            cbStudent.addItem(s);
        }
        updateProjectedPoints();
    }

    private void onViolationTypeChanged() {
        ViolationType vt = (ViolationType) cbViolationType.getSelectedItem();
        if (vt != null) {
            lblPointsBadge.setText("+" + vt.getPoints() + " Poin");
            SeverityLevel sev = vt.getSeverityLevel();
            lblSeverityBadge.setText(sev.getDisplayName().toUpperCase());
            lblSeverityBadge.setForeground(Color.decode(sev.getHexColor()));
            lblSeverityBadge.setBackground(Color.decode(sev.getBgHexColor()));
            lblCategoryInfo.setText("Kategori: " + vt.getCategory());
        }
        updateProjectedPoints();
    }

    private void updateProjectedPoints() {
        Student s = (Student) cbStudent.getSelectedItem();
        ViolationType vt = (ViolationType) cbViolationType.getSelectedItem();
        if (s != null && vt != null) {
            int currentPts = disciplineService.getStudentTotalPoints(s.getId(), 0);
            int newPts = currentPts + vt.getPoints();
            SanctionLevel level = disciplineService.determineSanctionLevel(newPts);

            String text = "Poin Saat Ini: " + currentPts + " + " + vt.getPoints() + " = Total " + newPts + " Poin (" + level.getDisplayName() + ")";
            lblProjectedPoints.setText(text);
            lblProjectedPoints.setForeground(Color.decode(level.getHexColor()));
        } else {
            lblProjectedPoints.setText("-");
        }
    }

    private void choosePhoto() {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Pilih Bukti Foto Kejadian Pelanggaran");
        chooser.setFileFilter(new FileNameExtensionFilter("Berkas Gambar (*.jpg, *.png)", "jpg", "jpeg", "png"));

        int res = chooser.showOpenDialog(this);
        if (res == JFileChooser.APPROVE_OPTION) {
            selectedPhotoFile = chooser.getSelectedFile();
            lblPhotoPreview.setText(selectedPhotoFile.getName());
            lblPhotoPreview.setToolTipText(selectedPhotoFile.getAbsolutePath());
            btnRemovePhoto.setVisible(true);
        }
    }

    private void removePhoto() {
        selectedPhotoFile = null;
        lblPhotoPreview.setText("Belum ada foto");
        lblPhotoPreview.setToolTipText(null);
        btnRemovePhoto.setVisible(false);
    }

    private void saveViolation() {
        Student s = (Student) cbStudent.getSelectedItem();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih siswa pelanggar.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        ViolationType vt = (ViolationType) cbViolationType.getSelectedItem();
        if (vt == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih jenis pelanggaran.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String incidentDate = dpIncidentDate.getDateString();
        if (incidentDate == null || incidentDate.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal kejadian wajib diisi.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Parse Time from Spinner
        DateTimeFormatter timeFmt = DateTimeFormatter.ofPattern("HH:mm");
        String incidentTime = LocalTime.now().format(timeFmt);
        if (spTime.getValue() instanceof java.util.Date d) {
            LocalTime lt = d.toInstant().atZone(java.time.ZoneId.systemDefault()).toLocalTime();
            incidentTime = lt.format(timeFmt);
        }

        // Process Evidence Photo if selected
        String storedPhotoPath = null;
        if (selectedPhotoFile != null && selectedPhotoFile.exists()) {
            try {
                File uploadDir = new File("uploads/violations");
                if (!uploadDir.exists()) {
                    uploadDir.mkdirs();
                }
                String ext = "jpg";
                int dot = selectedPhotoFile.getName().lastIndexOf('.');
                if (dot > 0) ext = selectedPhotoFile.getName().substring(dot + 1);

                String newName = "EV_" + System.currentTimeMillis() + "_" + s.getNis() + "." + ext;
                File destFile = new File(uploadDir, newName);
                Files.copy(selectedPhotoFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
                storedPhotoPath = destFile.getPath();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal mengunggah foto bukti: " + ex.getMessage(), "Kesalahan File", JOptionPane.ERROR_MESSAGE);
                return;
            }
        }

        Violation v = new Violation();
        v.setStudentId(s.getId());
        v.setViolationTypeId(vt.getId());
        v.setIncidentDate(incidentDate);
        v.setIncidentTime(incidentTime);
        v.setEvidencePhotoPath(storedPhotoPath);
        v.setDescription(taDescription.getText().trim());

        try {
            this.result = disciplineService.recordViolation(v, currentUser);
            this.saved = true;

            if (result.isThresholdTriggered()) {
                JOptionPane.showMessageDialog(this, result.getAlertMessage(), "Peringatan Ambang Sanksi", JOptionPane.WARNING_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, "Pelanggaran berhasil dicatat. Poin ditambahkan: " + vt.getPoints() + " Poin.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            }
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan pelanggaran: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }

    public DisciplineService.RecordResult getResult() {
        return result;
    }
}
