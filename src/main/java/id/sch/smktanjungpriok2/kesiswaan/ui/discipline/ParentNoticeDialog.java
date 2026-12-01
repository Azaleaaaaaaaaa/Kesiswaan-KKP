package id.sch.smktanjungpriok2.kesiswaan.ui.discipline;

import id.sch.smktanjungpriok2.kesiswaan.dao.ClassRoomDao;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.Violation;
import id.sch.smktanjungpriok2.kesiswaan.service.DisciplineService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.DatePickerField;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;
import id.sch.smktanjungpriok2.kesiswaan.util.PdfLetterGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

/**
 * Dialog konfirmasi dan penerbitan Dokumen Resmi Kedisiplinan Siswa format PDF
 * (OpenPDF)
 * Mendukung opsi Surat Peringatan & Pernyataan Siswa (SP 1 / SP 2) maupun Surat
 * Panggilan Orang Tua Resmi (SP 1 / SP 2 / SP 3).
 */
public class ParentNoticeDialog extends JDialog {

    public enum NoticeDocumentType {
        SP1_SISWA("1. Surat Peringatan 1 (SP 1) & Surat Pernyataan Siswa (Ambang 30 Poin)", true,
                "SURAT PERINGATAN 1 (SP 1)", "Surat_Peringatan_1_"),
        SP2_SISWA("2. Surat Peringatan 2 (SP 2) & Surat Perjanjian Siswa (Ambang 60 Poin)", true,
                "SURAT PERINGATAN 2 (SP 2)", "Surat_Peringatan_2_"),
        PANGGILAN_ORTU_SP1("3. Surat Panggilan Orang Tua / Wali - Tahap I (Ambang SP 1)", false,
                "Surat Panggilan Orang Tua / Wali Siswa (Ambang SP 1)", "Surat_Panggilan_Ortu_SP1_"),
        PANGGILAN_ORTU_SP2("4. Surat Panggilan Orang Tua / Wali - Tahap II (Ambang SP 2)", false,
                "Surat Panggilan Orang Tua / Wali Siswa (Ambang SP 2)", "Surat_Panggilan_Ortu_SP2_"),
        PANGGILAN_ORTU_SP3("5. Surat Panggilan Orang Tua Terakhir / Kasus Kritis (Ambang SP 3 - 100 Poin)", false,
                "Surat Panggilan Orang Tua / Wali Siswa (Ambang SP 3 - Konferensi Kasus)", "Surat_Panggilan_Ortu_SP3_");

        private final String displayName;
        private final boolean studentWarning;
        private final String officialSubject;
        private final String filePrefix;

        NoticeDocumentType(String displayName, boolean studentWarning, String officialSubject, String filePrefix) {
            this.displayName = displayName;
            this.studentWarning = studentWarning;
            this.officialSubject = officialSubject;
            this.filePrefix = filePrefix;
        }

        public String getDisplayName() {
            return displayName;
        }

        public boolean isStudentWarning() {
            return studentWarning;
        }

        public String getOfficialSubject() {
            return officialSubject;
        }

        public String getFilePrefix() {
            return filePrefix;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }

    private final DisciplineService disciplineService;
    private final Student student;
    private final String className;
    private final String homeroomTeacherName;
    private final int totalPoints;

    private JComboBox<NoticeDocumentType> cbDocumentType;
    private JTextField tfLetterNumber;

    // Komponen Khusus Surat Panggilan Orang Tua
    private JLabel lblMeetingDate;
    private DatePickerField dpMeetingDate;
    private JLabel lblMeetingTime;
    private JTextField tfMeetingTime;
    private JLabel lblMeetingRoom;
    private JTextField tfMeetingRoom;

    // Komponen Khusus Surat Peringatan Siswa
    private JLabel lblReturnDeadline;
    private DatePickerField dpReturnDeadline;
    private JPanel pnlStudentNote;

    // Pejabat Tanda Tangan
    private JTextField tfCounselorName;
    private JTextField tfHomeroomTeacher;
    private JTextField tfPrincipalName;

    public ParentNoticeDialog(Window owner, DisciplineService disciplineService, Student student, String className,
            int totalPoints) {
        this(owner, disciplineService, student, className, null, totalPoints);
    }

    public ParentNoticeDialog(Window owner, DisciplineService disciplineService, Student student, String className,
            String homeroomTeacherName, int totalPoints) {
        super(owner, "Penerbitan Dokumen Resmi Kedisiplinan Siswa", ModalityType.APPLICATION_MODAL);
        this.disciplineService = disciplineService;
        this.student = student;
        this.className = className != null ? className : "-";
        this.homeroomTeacherName = resolveHomeroomTeacher(homeroomTeacherName, student, this.className);
        this.totalPoints = totalPoints;

        initComponents();
    }

    private static String resolveHomeroomTeacher(String explicitTeacher, Student s, String clsName) {
        if (explicitTeacher != null && !explicitTeacher.isBlank()) {
            return explicitTeacher.trim();
        }
        try {
            ClassRoomDao crDao = new ClassRoomDao();
            if (s != null && s.getCurrentClassId() != null && s.getCurrentClassId() > 0) {
                ClassRoom cr = crDao.findById(s.getCurrentClassId());
                if (cr != null && cr.getHomeroomTeacherName() != null && !cr.getHomeroomTeacherName().isBlank()) {
                    return cr.getHomeroomTeacherName().trim();
                }
            }
            if (clsName != null && !clsName.isBlank() && !"-".equals(clsName)) {
                ClassRoom cr = crDao.findByClassName(clsName);
                if (cr != null && cr.getHomeroomTeacherName() != null && !cr.getHomeroomTeacherName().isBlank()) {
                    return cr.getHomeroomTeacherName().trim();
                }
            }
        } catch (Exception ignored) {
        }
        return "Wali Kelas " + (clsName != null ? clsName : "");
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

        JLabel lblTitle = new JLabel("Penerbitan Dokumen Resmi Kedisiplinan Siswa (PDF)");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 15f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSubtitle = new JLabel(
                "Pilih jenis dokumen: Surat Peringatan Siswa atau Surat Panggilan Resmi Orang Tua ber-kop sekolah");
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 3));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);
        headerPanel.add(titleBox, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Center Form
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(Color.WHITE);
        formPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 6, 5, 6);

        // Row 0: Siswa Info Card
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JPanel infoCard = new JPanel(new GridLayout(1, 3, 10, 0));
        infoCard.setBackground(UiTheme.hex("#EFF6FF"));
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UiTheme.hex("#BFDBFE"), 1, true),
                new EmptyBorder(8, 14, 8, 14)));

        JLabel lblSiswa = new JLabel(
                "<html><b>Nama Siswa:</b><br>" + student.getFullName() + " (NIS: " + student.getNis() + ")</html>");
        lblSiswa.setFont(UiTheme.font(Font.PLAIN, 12f));

        JLabel lblKelas = new JLabel("<html><b>Kelas:</b><br>" + className + "</html>");
        lblKelas.setFont(UiTheme.font(Font.PLAIN, 12f));

        JLabel lblPoin = new JLabel(
                "<html><b>Akumulasi Poin:</b><br><font color='#DC2626'><b>" + totalPoints + " Poin</b></font></html>");
        lblPoin.setFont(UiTheme.font(Font.PLAIN, 12f));

        infoCard.add(lblSiswa);
        infoCard.add(lblKelas);
        infoCard.add(lblPoin);
        formPanel.add(infoCard, gbc);

        gbc.gridwidth = 1;

        // Row 1: Pilihan Jenis Dokumen
        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Jenis Dokumen Resmi *"), gbc);

        cbDocumentType = new JComboBox<>(NoticeDocumentType.values());
        cbDocumentType.setFont(UiTheme.font(Font.BOLD, 12f));
        cbDocumentType.setPreferredSize(new Dimension(0, 36));

        // Auto-select rekomendasi berdasarkan akumulasi poin
        if (totalPoints >= 100) {
            cbDocumentType.setSelectedItem(NoticeDocumentType.PANGGILAN_ORTU_SP3);
        } else if (totalPoints >= 60) {
            cbDocumentType.setSelectedItem(NoticeDocumentType.PANGGILAN_ORTU_SP2);
        } else {
            cbDocumentType.setSelectedItem(NoticeDocumentType.SP1_SISWA);
        }

        cbDocumentType.addActionListener(e -> onDocumentTypeChanged());
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(cbDocumentType, gbc);

        // Row 2: Nomor Surat
        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Nomor Surat Resmi"), gbc);

        tfLetterNumber = new JTextField();
        tfLetterNumber.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfLetterNumber.setPreferredSize(new Dimension(0, 34));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(tfLetterNumber, gbc);

        // Row 3: Komponen Jadwal Pertemuan Orang Tua (Conditional)
        lblMeetingDate = createFieldLabel("Hari & Tanggal Undangan *");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.28;
        formPanel.add(lblMeetingDate, gbc);

        dpMeetingDate = new DatePickerField();
        dpMeetingDate.setDate(LocalDate.now().plusDays(2));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(dpMeetingDate, gbc);

        lblMeetingTime = createFieldLabel("Waktu Pertemuan *");
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.weightx = 0.28;
        formPanel.add(lblMeetingTime, gbc);

        tfMeetingTime = new JTextField("08:30 WIB");
        tfMeetingTime.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfMeetingTime.setPreferredSize(new Dimension(0, 34));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(tfMeetingTime, gbc);

        lblMeetingRoom = createFieldLabel("Tempat Pertemuan *");
        gbc.gridx = 0;
        gbc.gridy = 5;
        gbc.weightx = 0.28;
        formPanel.add(lblMeetingRoom, gbc);

        tfMeetingRoom = new JTextField("Ruang Bimbingan & Konseling (BK) SMK Tanjung Priok 2");
        tfMeetingRoom.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfMeetingRoom.setPreferredSize(new Dimension(0, 34));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(tfMeetingRoom, gbc);

        // Row 3-Alt: Komponen Batas Pengembalian Surat Peringatan Siswa (Conditional)
        lblReturnDeadline = createFieldLabel("Batas Pengembalian Surat *");
        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.weightx = 0.28;
        formPanel.add(lblReturnDeadline, gbc);

        dpReturnDeadline = new DatePickerField();
        dpReturnDeadline.setDate(LocalDate.now().plusDays(3));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(dpReturnDeadline, gbc);

        // Catatan Surat Pernyataan Siswa
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        pnlStudentNote = new JPanel(new BorderLayout());
        pnlStudentNote.setBackground(Color.decode("#F0FDF4"));
        pnlStudentNote.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.decode("#86EFAC"), 1, true),
                new EmptyBorder(8, 12, 8, 12)));
        JLabel lblNote = new JLabel(
                "<html><b>Catatan Pembinaan:</b> Surat Peringatan & Pernyataan ini diserahkan langsung kepada siswa untuk ditandatangani siswa dan orang tua/wali di rumah, kemudian diserahkan kembali ke sekolah.</html>");
        lblNote.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        lblNote.setForeground(Color.decode("#166534"));
        pnlStudentNote.add(lblNote, BorderLayout.CENTER);
        formPanel.add(pnlStudentNote, gbc);

        gbc.gridwidth = 1;

        // Row 6: Pejabat Tanda Tangan
        gbc.gridx = 0;
        gbc.gridy = 6;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Nama Guru BK"), gbc);

        tfCounselorName = new JTextField("Afrita Bachtiar");
        tfCounselorName.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfCounselorName.setPreferredSize(new Dimension(0, 34));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(tfCounselorName, gbc);

        gbc.gridx = 0;
        gbc.gridy = 7;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Nama Wali Kelas"), gbc);

        tfHomeroomTeacher = new JTextField(
                homeroomTeacherName != null ? homeroomTeacherName : ("Wali Kelas " + className));
        tfHomeroomTeacher.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfHomeroomTeacher.setPreferredSize(new Dimension(0, 34));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(tfHomeroomTeacher, gbc);

        gbc.gridx = 0;
        gbc.gridy = 8;
        gbc.weightx = 0.28;
        formPanel.add(createFieldLabel("Kepala Sekolah"), gbc);

        tfPrincipalName = new JTextField("Drs. H. Supriyanto, M.Pd.");
        tfPrincipalName.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tfPrincipalName.setPreferredSize(new Dimension(0, 34));
        gbc.gridx = 1;
        gbc.weightx = 0.72;
        formPanel.add(tfPrincipalName, gbc);

        add(formPanel, BorderLayout.CENTER);

        // Footer Actions
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(0, 15, 0, 15)));

        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        btnCancel.setPreferredSize(new Dimension(90, 36));
        btnCancel.addActionListener(e -> dispose());

        JButton btnExport = new JButton("Cetak Dokumen PDF (OpenPDF)");
        btnExport.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnExport.setBackground(UiTheme.PRIMARY);
        btnExport.setForeground(Color.WHITE);
        btnExport.setPreferredSize(new Dimension(225, 36));
        btnExport.addActionListener(e -> exportPdf());

        footerPanel.add(btnCancel);
        footerPanel.add(btnExport);

        add(footerPanel, BorderLayout.SOUTH);

        // Set status tampilan awal
        onDocumentTypeChanged();

        setSize(680, 600);
        setMinimumSize(new Dimension(630, 540));
        setLocationRelativeTo(getOwner());
    }

    private JLabel createFieldLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(Font.BOLD, 12f));
        l.setForeground(UiTheme.ON_SURFACE);
        return l;
    }

    private void onDocumentTypeChanged() {
        NoticeDocumentType type = (NoticeDocumentType) cbDocumentType.getSelectedItem();
        if (type == null)
            return;

        int randomNum = (int) (Math.random() * 800 + 100);
        int year = LocalDate.now().getYear();

        if (type.isStudentWarning()) {
            tfLetterNumber.setText("421.5/" + String.format("%03d", randomNum) + "/SMK-TP2-SP/" + year);

            // Sembunyikan jadwal pertemuan ortu
            lblMeetingDate.setVisible(false);
            dpMeetingDate.setVisible(false);
            lblMeetingTime.setVisible(false);
            tfMeetingTime.setVisible(false);
            lblMeetingRoom.setVisible(false);
            tfMeetingRoom.setVisible(false);

            // Tampilkan deadline pengembalian surat pernyataan
            lblReturnDeadline.setVisible(true);
            dpReturnDeadline.setVisible(true);
            pnlStudentNote.setVisible(true);
        } else {
            tfLetterNumber.setText("421.5/" + String.format("%03d", randomNum) + "/SMK-TP2/" + year);

            // Tampilkan jadwal pertemuan ortu
            lblMeetingDate.setVisible(true);
            dpMeetingDate.setVisible(true);
            lblMeetingTime.setVisible(true);
            tfMeetingTime.setVisible(true);
            lblMeetingRoom.setVisible(true);
            tfMeetingRoom.setVisible(true);

            // Sembunyikan deadline surat pernyataan
            lblReturnDeadline.setVisible(false);
            dpReturnDeadline.setVisible(false);
            pnlStudentNote.setVisible(false);
        }

        revalidate();
        repaint();
    }

    private void exportPdf() {
        NoticeDocumentType type = (NoticeDocumentType) cbDocumentType.getSelectedItem();
        if (type == null) {
            type = NoticeDocumentType.SP1_SISWA;
        }
        final NoticeDocumentType selectedType = type;

        try {
            List<Violation> violations = disciplineService.findViolationsByStudent(student.getId(), 0);
            String safeName = student.getFullName().replaceAll("[^a-zA-Z0-9.-]", "_");
            String defaultFileName = selectedType.getFilePrefix() + safeName;
            String letterNo = tfLetterNumber.getText().trim();
            String counselor = tfCounselorName.getText().trim();
            String homeroom = tfHomeroomTeacher.getText().trim();
            String principal = tfPrincipalName.getText().trim();

            final String formattedDeadline;
            final String formattedMeetDate;
            if (selectedType.isStudentWarning()) {
                String deadlineStr = dpReturnDeadline.getDateString();
                String tmpDeadline = deadlineStr;
                try {
                    LocalDate ld = LocalDate.parse(deadlineStr);
                    tmpDeadline = ld.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID")));
                } catch (Exception ignore) {
                }
                formattedDeadline = tmpDeadline;
                formattedMeetDate = null;
            } else {
                String meetDateStr = dpMeetingDate.getDateString();
                String tmpMeet = meetDateStr;
                try {
                    LocalDate ld = LocalDate.parse(meetDateStr);
                    tmpMeet = ld.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", new Locale("id", "ID")));
                } catch (Exception ignore) {
                }
                formattedMeetDate = tmpMeet;
                formattedDeadline = null;
            }

            id.sch.smktanjungpriok2.kesiswaan.ui.report.PdfPreviewDialog.showPreview(
                    this,
                    selectedType.getOfficialSubject() + " - " + student.getFullName(),
                    defaultFileName,
                    targetFile -> {
                        if (selectedType.isStudentWarning()) {
                            PdfLetterGenerator.generateStudentWarningLetter(
                                    targetFile,
                                    letterNo,
                                    selectedType.getOfficialSubject(),
                                    student.getFullName(),
                                    student.getNis(),
                                    className,
                                    totalPoints,
                                    formattedDeadline,
                                    counselor,
                                    homeroom,
                                    principal,
                                    violations
                            );
                        } else {
                            PdfLetterGenerator.generateParentNoticeLetter(
                                    targetFile,
                                    letterNo,
                                    selectedType.getOfficialSubject(),
                                    student.getFullName(),
                                    student.getNis(),
                                    className,
                                    totalPoints,
                                    formattedMeetDate,
                                    tfMeetingTime.getText().trim(),
                                    tfMeetingRoom.getText().trim(),
                                    counselor,
                                    homeroom,
                                    principal,
                                    violations
                            );
                        }
                    },
                    null,
                    true
            );
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Gagal memuat pratinjau dokumen PDF: " + ex.getMessage(), "Kesalahan Pratinjau", JOptionPane.ERROR_MESSAGE);
        }
    }
}
