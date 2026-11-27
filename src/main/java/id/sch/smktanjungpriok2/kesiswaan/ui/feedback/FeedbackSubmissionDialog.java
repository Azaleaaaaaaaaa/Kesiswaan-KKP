package id.sch.smktanjungpriok2.kesiswaan.ui.feedback;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.FeedbackCategory;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.FeedbackService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Dialog formulir pengiriman aspirasi / masukan siswa (FDB-01 / UC-23).
 */
public class FeedbackSubmissionDialog extends JDialog {

    private final User currentUser;
    private final Student fixedStudent;
    private final FeedbackService feedbackService;
    private final StudentDao studentDao;
    private final ClassRoomDao classRoomDao;

    private JComboBox<ClassRoomItem> cbClassFilter;
    private JComboBox<StudentItem> cbStudent;
    private JComboBox<FeedbackCategory> cbCategory;
    private JLabel lblTargetRoleInfo;
    private JTextField tfSubject;
    private JTextArea taContent;

    private boolean saved = false;

    public FeedbackSubmissionDialog(Window owner, User currentUser, Student fixedStudent) {
        super(owner, "Kirim Aspirasi & Masukan Siswa", ModalityType.APPLICATION_MODAL);
        this.currentUser = currentUser;
        this.fixedStudent = fixedStudent;
        this.feedbackService = new FeedbackService();
        this.studentDao = new StudentDao();
        this.classRoomDao = new ClassRoomDao();

        setSize(680, 580);
        setMinimumSize(new Dimension(620, 520));
        setLocationRelativeTo(owner);

        initComponents();
        loadInitialData();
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
        JLabel lblTitle = new JLabel("Formulir Pengajuan Aspirasi & Masukan Siswa");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Sampaikan saran, keluhan fasilitas, atau permohonan konsultasi secara sopan dan jelas.");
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

        // Filter Kelas & Pilihan Siswa
        if (fixedStudent == null) {
            gbc.gridx = 0;
            gbc.gridy = row;
            gbc.weightx = 0.28;
            formCard.add(createFieldLabel("Filter Rombel Kelas"), gbc);

            cbClassFilter = new JComboBox<>();
            cbClassFilter.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            cbClassFilter.setPreferredSize(new Dimension(200, 36));
            cbClassFilter.addActionListener(e -> reloadStudents());

            gbc.gridx = 1;
            gbc.weightx = 0.72;
            formCard.add(cbClassFilter, gbc);
            row++;
        }

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        formCard.add(createFieldLabel("Siswa Pengirim *"), gbc);

        cbStudent = new JComboBox<>();
        cbStudent.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbStudent.setPreferredSize(new Dimension(200, 36));
        if (fixedStudent != null) {
            cbStudent.setEnabled(false);
        }

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formCard.add(cbStudent, gbc);
        row++;

        // Kategori Aspirasi
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        formCard.add(createFieldLabel("Kategori Aspirasi *"), gbc);

        cbCategory = new JComboBox<>();
        cbCategory.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbCategory.setPreferredSize(new Dimension(200, 36));
        cbCategory.addActionListener(e -> updateCategoryTargetLabel());

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formCard.add(cbCategory, gbc);
        row++;

        // Info Rute Tujuan
        gbc.gridx = 1;
        gbc.gridy = row;
        lblTargetRoleInfo = new JLabel("Tujuan Penanganan: -");
        lblTargetRoleInfo.setFont(UiTheme.font(Font.BOLD, 11.5f));
        lblTargetRoleInfo.setForeground(UiTheme.PRIMARY);
        formCard.add(lblTargetRoleInfo, gbc);
        row++;

        // Subjek
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        formCard.add(createFieldLabel("Subjek / Judul *"), gbc);

        tfSubject = new JTextField();
        tfSubject.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfSubject.setPreferredSize(new Dimension(200, 36));
        tfSubject.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT,
                "Contoh: Usulan perbaikan proyektor kelas / Permohonan jadwal konseling...");

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formCard.add(tfSubject, gbc);
        row++;

        // Isi Pesan
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.28;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formCard.add(createFieldLabel("Isi Aspirasi / Pesan *"), gbc);

        taContent = new JTextArea(6, 30);
        taContent.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        taContent.setLineWrap(true);
        taContent.setWrapStyleWord(true);
        taContent.setBorder(new EmptyBorder(8, 10, 8, 10));
        JScrollPane spContent = new JScrollPane(taContent);
        spContent.setPreferredSize(new Dimension(200, 140));

        gbc.gridx = 1;
        gbc.weightx = 0.72;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        formCard.add(spContent, gbc);

        root.add(formCard, BorderLayout.CENTER);

        // Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);

        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnCancel.setPreferredSize(new Dimension(110, 38));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSubmit = new JButton("Kirim Aspirasi");
        btnSubmit.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setBackground(UiTheme.PRIMARY);
        btnSubmit.setIcon(UiTheme.icon("check_circle", 16, Color.WHITE));
        btnSubmit.setIconTextGap(8);
        btnSubmit.setPreferredSize(new Dimension(165, 38));
        btnSubmit.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnSubmit.addActionListener(e -> handleSave());

        footer.add(btnCancel);
        footer.add(btnSubmit);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(Font.BOLD, 12.5f));
        l.setForeground(UiTheme.ON_SURFACE);
        return l;
    }

    private void loadInitialData() {
        List<FeedbackCategory> categories = feedbackService.getAllCategories();
        cbCategory.removeAllItems();
        for (FeedbackCategory c : categories) {
            cbCategory.addItem(c);
        }
        updateCategoryTargetLabel();

        if (fixedStudent != null) {
            cbStudent.removeAllItems();
            cbStudent.addItem(new StudentItem(fixedStudent));
        } else {
            cbClassFilter.removeAllItems();
            cbClassFilter.addItem(new ClassRoomItem(null, "-- Semua Rombel Kelas --"));
            for (ClassRoom cr : classRoomDao.findAll()) {
                cbClassFilter.addItem(new ClassRoomItem(cr.getId(), cr.getClassName()));
            }
            reloadStudents();
        }
    }

    private void reloadStudents() {
        if (fixedStudent != null) return;
        ClassRoomItem selectedClass = (ClassRoomItem) cbClassFilter.getSelectedItem();
        Integer classId = selectedClass != null ? selectedClass.id : null;
        List<Student> students = studentDao.search(null, classId, "AKTIF");
        cbStudent.removeAllItems();
        for (Student s : students) {
            cbStudent.addItem(new StudentItem(s));
        }
    }

    private void updateCategoryTargetLabel() {
        FeedbackCategory cat = (FeedbackCategory) cbCategory.getSelectedItem();
        if (cat != null && cat.getDefaultTargetRole() != null) {
            lblTargetRoleInfo.setText("Diteruskan otomatis ke: " + cat.getDefaultTargetRole().getDisplayName());
        } else {
            lblTargetRoleInfo.setText("Diteruskan otomatis ke: Staf Kesiswaan");
        }
    }

    private void handleSave() {
        StudentItem studentItem = (StudentItem) cbStudent.getSelectedItem();
        FeedbackCategory category = (FeedbackCategory) cbCategory.getSelectedItem();
        if (studentItem == null || studentItem.student == null) {
            JOptionPane.showMessageDialog(this, "Pilih siswa pengirim terlebih dahulu.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (category == null) {
            JOptionPane.showMessageDialog(this, "Pilih kategori aspirasi.", "Validasi", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            feedbackService.submitFeedback(
                    studentItem.student.getId(),
                    category.getId(),
                    tfSubject.getText(),
                    taContent.getText(),
                    currentUser
            );
            saved = true;
            JOptionPane.showMessageDialog(this,
                    "Aspirasi berhasil dikirim dan tercatat di sistem sekolah.",
                    "Berhasil Terkirim", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Gagal Mengirim Aspirasi", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }

    private static class ClassRoomItem {
        final Integer id;
        final String label;

        ClassRoomItem(Integer id, String label) {
            this.id = id;
            this.label = label;
        }

        @Override
        public String toString() {
            return label;
        }
    }

    private static class StudentItem {
        final Student student;

        StudentItem(Student student) {
            this.student = student;
        }

        @Override
        public String toString() {
            String cls = student.getCurrentClassName() != null ? " (" + student.getCurrentClassName() + ")" : "";
            return student.getNis() + " - " + student.getFullName() + cls;
        }
    }
}
