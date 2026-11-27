package id.sch.smktanjungpriok2.kesiswaan.ui.discipline;

import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.StudentDao;
import id.sch.smktanjungpriok2.kesiswaan.dao.TeacherDao;
import id.sch.smktanjungpriok2.kesiswaan.model.*;
import id.sch.smktanjungpriok2.kesiswaan.service.CounselingService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.DatePickerField;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

/**
 * Dialog pencatatan sesi bimbingan konseling privat khusus peran GURU_BK dan ADMIN.
 */
public class CounselingEntryDialog extends JDialog {

    private final CounselingService counselingService;
    private final User currentUser;
    private final StudentDao studentDao;
    private final ClassRoomDao classRoomDao;
    private final TeacherDao teacherDao;

    private JComboBox<ClassRoom> cbClass;
    private JComboBox<Student> cbStudent;
    private DatePickerField dpSessionDate;
    private JComboBox<Teacher> cbCounselor;
    private JComboBox<String> cbProblemCategory;
    private JTextArea taDiscussion;
    private JTextArea taActionPlan;
    private JComboBox<CounselingStatus> cbStatus;

    private boolean saved = false;

    public CounselingEntryDialog(Window owner, CounselingService counselingService, User currentUser) {
        super(owner, "Pencatatan Bimbingan Konseling Privat (BK)", ModalityType.APPLICATION_MODAL);
        this.counselingService = counselingService;
        this.currentUser = currentUser;
        this.studentDao = new StudentDao();
        this.classRoomDao = new ClassRoomDao();
        this.teacherDao = new TeacherDao();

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

        JLabel lblTitle = new JLabel("Formulir Layanan Bimbingan & Konseling Siswa");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSubtitle = new JLabel("Catatan konsultasi bersifat rahasia (Confidential) khusus Guru BK dan Administrator");
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);
        headerPanel.add(titleBox, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(18, 24, 18, 24));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(7, 8, 7, 8);

        // Filter Kelas & Siswa
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Filter Kelas"), gbc);

        cbClass = new JComboBox<>();
        cbClass.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbClass.setPreferredSize(new Dimension(0, 36));
        cbClass.addActionListener(e -> onClassChanged());
        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(cbClass, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Siswa Konseling *"), gbc);

        cbStudent = new JComboBox<>();
        cbStudent.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbStudent.setPreferredSize(new Dimension(0, 36));
        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(cbStudent, gbc);

        // Tanggal & Konselor
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Tanggal Konseling *"), gbc);

        dpSessionDate = new DatePickerField();
        dpSessionDate.setPreferredSize(new Dimension(0, 36));
        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(dpSessionDate, gbc);

        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Guru Konselor (BK) *"), gbc);

        cbCounselor = new JComboBox<>();
        cbCounselor.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbCounselor.setPreferredSize(new Dimension(0, 36));
        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(cbCounselor, gbc);

        // Kategori Masalah
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Kategori Masalah *"), gbc);

        String[] categories = {
                "Kedisiplinan & Perilaku Sekolah",
                "Bimbingan Pribadi & Emosional",
                "Bimbingan Sosial & Hubungan Teman",
                "Bimbingan Belajar & Akademik",
                "Bimbingan Karier & Minat Kejuruan",
                "Masalah Keluarga / Lingkungan Rumah"
        };
        cbProblemCategory = new JComboBox<>(categories);
        cbProblemCategory.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbProblemCategory.setPreferredSize(new Dimension(0, 36));
        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(cbProblemCategory, gbc);

        // Ringkasan Pembahasan
        gbc.gridx = 0; gbc.gridy = 5; gbc.weightx = 0.22;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(createFieldLabel("Ringkasan Diskusi *"), gbc);

        taDiscussion = new JTextArea(4, 20);
        taDiscussion.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        taDiscussion.setLineWrap(true);
        taDiscussion.setWrapStyleWord(true);
        JScrollPane spDisc = new JScrollPane(taDiscussion);
        spDisc.setPreferredSize(new Dimension(0, 100));

        gbc.gridx = 1; gbc.weightx = 0.78;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(spDisc, gbc);

        // Rencana Aksi Pemulihan
        gbc.gridx = 0; gbc.gridy = 6; gbc.weightx = 0.22;
        gbc.anchor = GridBagConstraints.NORTHWEST;
        formPanel.add(createFieldLabel("Rencana Aksi & Solusi"), gbc);

        taActionPlan = new JTextArea(3, 20);
        taActionPlan.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        taActionPlan.setLineWrap(true);
        taActionPlan.setWrapStyleWord(true);
        JScrollPane spPlan = new JScrollPane(taActionPlan);
        spPlan.setPreferredSize(new Dimension(0, 85));

        gbc.gridx = 1; gbc.weightx = 0.78;
        gbc.anchor = GridBagConstraints.CENTER;
        formPanel.add(spPlan, gbc);

        // Status Penanganan
        gbc.gridx = 0; gbc.gridy = 7; gbc.weightx = 0.22;
        formPanel.add(createFieldLabel("Status Penanganan"), gbc);

        cbStatus = new JComboBox<>(CounselingStatus.values());
        cbStatus.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbStatus.setPreferredSize(new Dimension(0, 36));
        gbc.gridx = 1; gbc.weightx = 0.78;
        formPanel.add(cbStatus, gbc);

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

        JButton btnSave = new JButton("Simpan Sesi Konseling");
        btnSave.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnSave.setBackground(UiTheme.PRIMARY);
        btnSave.setForeground(Color.WHITE);
        btnSave.setPreferredSize(new Dimension(210, 38));
        btnSave.addActionListener(e -> saveCounseling());

        footerPanel.add(btnCancel);
        footerPanel.add(btnSave);

        add(footerPanel, BorderLayout.SOUTH);

        setSize(880, 720);
        setMinimumSize(new Dimension(820, 660));
        setLocationRelativeTo(getOwner());
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(Font.BOLD, 12f));
        l.setForeground(UiTheme.ON_SURFACE);
        return l;
    }

    private void loadInitialData() {
        cbClass.removeAllItems();
        ClassRoom allClass = new ClassRoom();
        allClass.setId(0);
        allClass.setClassName("-- Semua Kelas --");
        cbClass.addItem(allClass);
        for (ClassRoom c : classRoomDao.findAll()) {
            cbClass.addItem(c);
        }

        cbCounselor.removeAllItems();
        Teacher bkTeacher = null;
        for (Teacher t : teacherDao.findAll()) {
            cbCounselor.addItem(t);
            if (t.getFullName().toLowerCase().contains("afrita") ||
                    (currentUser != null && currentUser.getFullName() != null && currentUser.getFullName().equalsIgnoreCase(t.getFullName()))) {
                bkTeacher = t;
            }
        }
        if (bkTeacher != null) {
            cbCounselor.setSelectedItem(bkTeacher);
        }

        onClassChanged();
    }

    private void onClassChanged() {
        cbStudent.removeAllItems();
        ClassRoom sel = (ClassRoom) cbClass.getSelectedItem();
        Integer cId = (sel != null && sel.getId() > 0) ? sel.getId() : null;

        List<Student> students = studentDao.search(null, cId, "AKTIF");
        for (Student s : students) {
            cbStudent.addItem(s);
        }
    }

    private void saveCounseling() {
        Student s = (Student) cbStudent.getSelectedItem();
        if (s == null) {
            JOptionPane.showMessageDialog(this, "Silakan pilih siswa yang dikonseling.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        Teacher c = (Teacher) cbCounselor.getSelectedItem();
        if (c == null || c.getId() <= 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih guru konselor (BK).", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String sessionDate = dpSessionDate.getDateString();
        if (sessionDate == null || sessionDate.trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Tanggal sesi konseling wajib diisi.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String disc = taDiscussion.getText().trim();
        if (disc.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Ringkasan diskusi wajib diisi.", "Validasi Input", JOptionPane.WARNING_MESSAGE);
            return;
        }

        CounselingSession cs = new CounselingSession();
        cs.setStudentId(s.getId());
        cs.setCounselorTeacherId(c.getId());
        cs.setSessionDate(sessionDate);
        cs.setProblemCategory((String) cbProblemCategory.getSelectedItem());
        cs.setDiscussionSummary(disc);
        cs.setActionPlan(taActionPlan.getText().trim());
        cs.setStatus((CounselingStatus) cbStatus.getSelectedItem());

        try {
            counselingService.recordSession(cs, currentUser);
            this.saved = true;
            JOptionPane.showMessageDialog(this, "Sesi bimbingan konseling berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal menyimpan konseling: " + ex.getMessage(), "Kesalahan", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
