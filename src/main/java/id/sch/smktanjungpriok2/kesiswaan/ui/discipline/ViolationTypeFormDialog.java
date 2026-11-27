package id.sch.smktanjungpriok2.kesiswaan.ui.discipline;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.SeverityLevel;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.model.ViolationType;
import id.sch.smktanjungpriok2.kesiswaan.service.DisciplineService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Modal form dialog untuk menambah atau mengedit master jenis pelanggaran tata
 * tertib sekolah.
 * Memungkinkan sekolah beradaptasi dengan pelanggaran baru sesuai lingkungan
 * dan karakteristik murid.
 */
public class ViolationTypeFormDialog extends JDialog {

    private final DisciplineService disciplineService;
    private final User currentUser;
    private final ViolationType existingType;

    private JTextField tfName;
    private JComboBox<String> cbCategory;
    private JComboBox<SeverityLevel> cbSeverity;
    private JSpinner spPoints;
    private JLabel lblThresholdImpact;

    private ViolationType result;
    private boolean saved = false;

    public ViolationTypeFormDialog(Window owner, DisciplineService disciplineService, User currentUser,
            ViolationType existingType) {
        super(owner, existingType == null ? "Tambah Aturan / Jenis Pelanggaran Baru" : "Edit Master Aturan Pelanggaran",
                ModalityType.APPLICATION_MODAL);
        this.disciplineService = disciplineService;
        this.currentUser = currentUser;
        this.existingType = existingType;

        initComponents();
        populateDataIfEditing();
    }

    private void initComponents() {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.CANVAS_BG);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(14, 20, 14, 20)));

        String title = (existingType == null) ? "Tambah Jenis Pelanggaran & Tata Tertib Baru"
                : "Edit Master Jenis Pelanggaran";
        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        String subtitle = (existingType == null)
                ? "Adaptasikan aturan tata tertib dengan lingkungan dan karakteristik siswa SMK Tanjung Priok 2."
                : "Perbarui nama aturan, kategori bidang, tingkat keparahan, atau bobot poin pelanggaran.";
        JLabel lblSubtitle = new JLabel(subtitle);
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);
        headerPanel.add(titleBox, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Form Center
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(18, 24, 18, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 8, 7, 8);

        // 1. Nama Pelanggaran
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Nama Aturan / Pelanggaran *"), gbc);

        tfName = new JTextField();
        tfName.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfName.setPreferredSize(new Dimension(0, 36));
        tfName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Contoh: Membawa petasan / miras, Vandalisme fasilitas...");
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(tfName, gbc);

        // 2. Kategori Bidang Tata Tertib
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Kategori Bidang *"), gbc);

        String[] defaultCategories = {
                "Kedisiplinan Waktu",
                "Kerapihan & Seragam",
                "Ketertiban & KBM",
                "Kebersihan & Lingkungan",
                "Norma, Etika & Perilaku",
                "Keamanan & Ketertiban Umum",
                "Kesehatan & Anti-Zat Adiktif",
                "Karakteristik & Lingkungan Khusus",
                "Penggunaan Teknologi & Media Sosial",
                "Praktek Kerja Lapangan (PKL)"
        };
        cbCategory = new JComboBox<>(defaultCategories);
        cbCategory.setEditable(true);
        cbCategory.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbCategory.setPreferredSize(new Dimension(0, 36));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(cbCategory, gbc);

        // 3. Tingkat Keparahan
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Tingkat Keparahan *"), gbc);

        cbSeverity = new JComboBox<>(SeverityLevel.values());
        cbSeverity.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbSeverity.setPreferredSize(new Dimension(0, 36));
        cbSeverity.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index, boolean isSelected,
                    boolean cellHasFocus) {
                JLabel l = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof SeverityLevel sev) {
                    l.setText(sev.getDisplayName() + " (Rekomendasi: " + getSeverityRecommendedPoints(sev) + ")");
                    l.setBorder(new EmptyBorder(4, 6, 4, 6));
                }
                return l;
            }
        });
        cbSeverity.addActionListener(e -> onSeverityChanged());
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(cbSeverity, gbc);

        // 4. Bobot Poin Pelanggaran
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Bobot Poin Pelanggaran *"), gbc);

        JPanel pointsBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        pointsBox.setOpaque(false);

        spPoints = new JSpinner(new SpinnerNumberModel(5, 1, 100, 5));
        spPoints.setFont(UiTheme.font(Font.BOLD, 13f));
        spPoints.setPreferredSize(new Dimension(100, 36));
        pointsBox.add(spPoints);

        JLabel lblPtsUnit = new JLabel("Poin (Rentang nilai: 1 - 100)");
        lblPtsUnit.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblPtsUnit.setForeground(UiTheme.ON_SURFACE_VARIANT);
        pointsBox.add(lblPtsUnit);

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(pointsBox, gbc);

        // 5. Kartu Penjelasan Dampak Akumulasi Ambang Sanksi
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(12, 8, 4, 8);

        JPanel infoCard = new JPanel(new BorderLayout(10, 0));
        infoCard.setBackground(Color.decode("#F0FDF4"));
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#86EFAC"), 1, true),
                new EmptyBorder(10, 14, 10, 14)));

        lblThresholdImpact = new JLabel("<html><b>Pedoman Ambang Sanksi Sekolah:</b><br/>" +
                "• <b>30 Poin:</b> Memicu <b>SP 1</b> (Teguran tertulis & pembinaan wali kelas)<br/>" +
                "• <b>60 Poin:</b> Memicu <b>SP 2</b> (Panggilan orang tua tahap 1 & bimbingan BK)<br/>" +
                "• <b>100 Poin:</b> Memicu <b>SP 3</b> (Panggilan orang tua terakhir & konferensi kasus)</html>");
        lblThresholdImpact.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        lblThresholdImpact.setForeground(Color.decode("#166534"));

        infoCard.add(lblThresholdImpact, BorderLayout.CENTER);
        formPanel.add(infoCard, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Footer Actions
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(0, 20, 0, 20)));

        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        btnCancel.setPreferredSize(new Dimension(95, 38));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton(existingType == null ? "Simpan Aturan Baru" : "Perbarui Aturan");
        btnSave.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnSave.setBackground(UiTheme.PRIMARY);
        btnSave.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(175, 38));
        btnSave.addActionListener(e -> saveViolationType());

        footerPanel.add(btnCancel);
        footerPanel.add(btnSave);

        add(footerPanel, BorderLayout.SOUTH);

        setSize(720, 640);
        setMinimumSize(new Dimension(600, 450));
        setLocationRelativeTo(getOwner());
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(Font.BOLD, 12f));
        l.setForeground(UiTheme.ON_SURFACE);
        return l;
    }

    private String getSeverityRecommendedPoints(SeverityLevel sev) {
        if (sev == SeverityLevel.RINGAN)
            return "5 - 10 Poin";
        if (sev == SeverityLevel.SEDANG)
            return "15 - 35 Poin";
        return "50 - 100 Poin";
    }

    private void onSeverityChanged() {
        if (existingType != null) {
            return; // Jangan override jika sedang mode edit
        }
        SeverityLevel sev = (SeverityLevel) cbSeverity.getSelectedItem();
        if (sev == SeverityLevel.RINGAN) {
            spPoints.setValue(5);
        } else if (sev == SeverityLevel.SEDANG) {
            spPoints.setValue(20);
        } else if (sev == SeverityLevel.BERAT) {
            spPoints.setValue(50);
        }
    }

    private void populateDataIfEditing() {
        if (existingType != null) {
            tfName.setText(existingType.getName());
            cbCategory.setSelectedItem(existingType.getCategory());
            cbSeverity.setSelectedItem(existingType.getSeverityLevel());
            spPoints.setValue(existingType.getPoints());
        }
    }

    private void saveViolationType() {
        String name = tfName.getText().trim();
        if (name.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Nama aturan / jenis pelanggaran tidak boleh kosong.", "Validasi Gagal",
                    JOptionPane.WARNING_MESSAGE);
            tfName.requestFocus();
            return;
        }

        Object catObj = cbCategory.getSelectedItem();
        String category = catObj != null ? catObj.toString().trim() : "";
        if (category.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Kategori bidang tidak boleh kosong.", "Validasi Gagal",
                    JOptionPane.WARNING_MESSAGE);
            cbCategory.requestFocus();
            return;
        }

        SeverityLevel severity = (SeverityLevel) cbSeverity.getSelectedItem();
        if (severity == null) {
            severity = SeverityLevel.RINGAN;
        }

        int points = ((Number) spPoints.getValue()).intValue();
        if (points <= 0) {
            JOptionPane.showMessageDialog(this, "Bobot poin pelanggaran minimal 1 poin.", "Validasi Gagal",
                    JOptionPane.WARNING_MESSAGE);
            spPoints.requestFocus();
            return;
        }

        try {
            ViolationType vt = (existingType != null) ? existingType : new ViolationType();
            vt.setName(name);
            vt.setCategory(category);
            vt.setSeverityLevel(severity);
            vt.setPoints(points);

            int savedId = disciplineService.saveType(vt, currentUser);
            vt.setId(savedId);

            this.result = vt;
            this.saved = true;

            JOptionPane.showMessageDialog(this,
                    "Master aturan pelanggaran berhasil " + (existingType == null ? "ditambahkan" : "diperbarui")
                            + "!\n" +
                            "\"" + vt.getName() + "\" (" + vt.getPoints() + " Poin - "
                            + vt.getSeverityLevel().getDisplayName() + ")",
                    "Sukses",
                    JOptionPane.INFORMATION_MESSAGE);

            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this,
                    "Gagal menyimpan aturan pelanggaran: " + ex.getMessage(),
                    "Kesalahan",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }

    public ViolationType getResult() {
        return result;
    }
}
