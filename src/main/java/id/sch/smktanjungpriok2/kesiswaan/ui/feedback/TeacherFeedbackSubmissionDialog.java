package id.sch.smktanjungpriok2.kesiswaan.ui.feedback;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackCategory;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Dialog formulir pengiriman aspirasi / usulan kedinasan oleh Guru dan Staf
 * kepada pihak sekolah.
 */
public class TeacherFeedbackSubmissionDialog extends JDialog {

    private final User currentUser;
    private final FeedbackService feedbackService;

    private JComboBox<FeedbackCategory> cbCategory;
    private JLabel lblTargetRoleInfo;
    private JTextField tfSubject;
    private JTextArea taContent;

    private boolean saved = false;

    public TeacherFeedbackSubmissionDialog(Window owner, User currentUser) {
        super(owner, "Kirim Aspirasi & Usulan Guru / Staf", ModalityType.APPLICATION_MODAL);
        this.currentUser = currentUser;
        this.feedbackService = new FeedbackService();

        setSize(680, 560);
        setMinimumSize(new Dimension(600, 500));
        setLocationRelativeTo(owner);

        initComponents();
        loadCategories();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout(0, 14));
        root.setBackground(UiTheme.CANVAS_BG);
        root.setBorder(new EmptyBorder(18, 22, 18, 22));

        // Header
        RoundedPanel header = new RoundedPanel(new BorderLayout(12, 0), 14, UiTheme.SIDEBAR_BG, null);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        JLabel lblTitle = new JLabel("Formulir Aspirasi & Usulan Kedinasan Guru / Staf");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel(
                "Sampaikan usulan sarana pembelajaran, tata tertib, kurikulum, atau aspirasi dinas kepada pihak sekolah.");
        lblSub.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        lblSub.setForeground(UiTheme.SIDEBAR_TEXT_MUTED);
        titleBox.add(lblTitle);
        titleBox.add(lblSub);
        header.add(titleBox, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Form Card
        RoundedPanel formCard = new RoundedPanel(new GridBagLayout(), 14, Color.WHITE, UiTheme.CARD_BORDER);
        formCard.setBorder(new EmptyBorder(16, 18, 16, 18));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;

        int row = 0;

        // Info Pendidik Pengirim (Read-Only)
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        formCard.add(createFieldLabel("Pendidik / Staf Pengirim"), gbc);

        String senderDesc = (currentUser != null)
                ? String.format("%s (%s • %s)", currentUser.getDisplayName(), currentUser.getUsername(),
                        currentUser.getRole().getDisplayName())
                : "-";
        JTextField tfSender = new JTextField(senderDesc);
        tfSender.setFont(UiTheme.font(Font.BOLD, 12f));
        tfSender.setEditable(false);
        tfSender.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        tfSender.setPreferredSize(new Dimension(200, 36));

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formCard.add(tfSender, gbc);
        row++;

        // Kategori Aspirasi
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        formCard.add(createFieldLabel("Kategori Usulan *"), gbc);

        cbCategory = new JComboBox<>();
        cbCategory.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbCategory.setPreferredSize(new Dimension(200, 36));
        cbCategory.addActionListener(e -> updateCategoryTargetLabel());

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formCard.add(cbCategory, gbc);
        row++;

        // Info Rute Penanganan
        gbc.gridx = 1;
        gbc.gridy = row;
        lblTargetRoleInfo = new JLabel("Tujuan Penanganan: Administrator & Pimpinan Sekolah (Terkunci Otomatis)");
        lblTargetRoleInfo.setFont(UiTheme.font(Font.BOLD, 11.5f));
        lblTargetRoleInfo.setForeground(UiTheme.PRIMARY);
        formCard.add(lblTargetRoleInfo, gbc);
        row++;

        // Subjek / Judul
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        formCard.add(createFieldLabel("Subjek / Judul Usulan *"), gbc);

        tfSubject = new JTextField();
        tfSubject.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfSubject.setPreferredSize(new Dimension(200, 36));
        tfSubject.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Contoh: Perbaikan pendingin ruangan Lab Komputer / Usulan jadwal piket gerbang...");

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formCard.add(tfSubject, gbc);
        row++;

        // Uraian Isi Pesan
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createFieldLabel("Uraian Lengkap Usulan *"), gbc);

        taContent = new JTextArea(5, 30);
        taContent.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        taContent.setLineWrap(true);
        taContent.setWrapStyleWord(true);
        taContent.setBorder(new EmptyBorder(8, 10, 8, 10));
        taContent.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Tuliskan rincian usulan, kendala sarana prasarana yang dihadapi, atau masukan pengembangan pembelajaran secara detail...");

        JScrollPane spContent = new JScrollPane(taContent);
        spContent.setPreferredSize(new Dimension(200, 110));
        spContent.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER));

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        gbc.fill = GridBagConstraints.BOTH;
        gbc.weighty = 1.0;
        formCard.add(spContent, gbc);

        root.add(formCard, BorderLayout.CENTER);

        // Buttons
        JPanel btnBar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnBar.setOpaque(false);

        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.BOLD, 12f));
        btnCancel.setPreferredSize(new Dimension(100, 36));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSubmit = new JButton("Kirim Aspirasi Guru");
        btnSubmit.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setBackground(UiTheme.PRIMARY);
        btnSubmit.setIcon(UiTheme.icon("check_circle", 16, Color.WHITE));
        btnSubmit.setIconTextGap(8);
        btnSubmit.setPreferredSize(new Dimension(185, 36));
        btnSubmit.putClientProperty(FlatClientProperties.STYLE,
                "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnSubmit.addActionListener(e -> handleSubmit());

        btnBar.add(btnCancel);
        btnBar.add(btnSubmit);
        root.add(btnBar, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void loadCategories() {
        cbCategory.removeAllItems();
        Role userRole = (currentUser != null) ? currentUser.getRole() : Role.GURU;
        List<FeedbackCategory> categories = feedbackService.getCategoriesForTeacherRole(userRole);
        for (FeedbackCategory fc : categories) {
            cbCategory.addItem(fc);
        }
        updateCategoryTargetLabel();
    }

    private void updateCategoryTargetLabel() {
        FeedbackCategory fc = (FeedbackCategory) cbCategory.getSelectedItem();
        if (fc != null && fc.getDefaultTargetRole() != null) {
            String roleName = fc.getDefaultTargetRole().getDisplayName();
            lblTargetRoleInfo.setText("Tujuan Penanganan: " + roleName);
        } else {
            lblTargetRoleInfo.setText("Tujuan Penanganan: Administrator & Pimpinan Sekolah");
        }
    }

    private void handleSubmit() {
        FeedbackCategory selectedCat = (FeedbackCategory) cbCategory.getSelectedItem();
        if (selectedCat == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih kategori usulan terlebih dahulu.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String subject = tfSubject.getText();
        if (subject == null || subject.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Subjek / judul usulan tidak boleh kosong.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            tfSubject.requestFocus();
            return;
        }

        String content = taContent.getText();
        if (content == null || content.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Uraian lengkap usulan tidak boleh kosong.",
                    "Validasi", JOptionPane.WARNING_MESSAGE);
            taContent.requestFocus();
            return;
        }

        try {
            feedbackService.submitTeacherFeedback(selectedCat.getId(), subject, content, currentUser);
            saved = true;
            JOptionPane.showMessageDialog(this,
                    "Aspirasi/usulan Anda berhasil dikirimkan ke pihak sekolah.\nStatus penanganan dapat dipantau pada daftar aspirasi Anda.",
                    "Aspirasi Berhasil Dikirim", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal mengirim aspirasi: " + ex.getMessage(),
                    "Terjadi Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(Font.BOLD, 12f));
        l.setForeground(UiTheme.ON_SURFACE);
        return l;
    }

    public boolean isSaved() {
        return saved;
    }
}
