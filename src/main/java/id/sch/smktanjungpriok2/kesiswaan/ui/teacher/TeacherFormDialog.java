package id.sch.smktanjungpriok2.kesiswaan.ui.teacher;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.config.AppSession;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.service.TeacherService;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class TeacherFormDialog extends JDialog {

    private final Teacher teacher;
    private final TeacherService teacherService;
    private final UserService userService;
    private boolean saved = false;

    private JTextField txtNip;
    private JTextField txtFullName;
    private JRadioButton rbMale;
    private JRadioButton rbFemale;
    private JTextField txtPhone;
    private JComboBox<String> cbRoleAssignment;
    private JLabel lblError;

    public TeacherFormDialog(Frame parent, Teacher teacher, TeacherService teacherService) {
        this(parent, teacher, teacherService, new UserService());
    }

    public TeacherFormDialog(Frame parent, Teacher teacher, TeacherService teacherService, UserService userService) {
        super(parent, teacher == null || teacher.getId() == 0 ? "Tambah Data Guru / Staf" : "Ubah Data Guru", true);
        this.teacher = teacher != null ? teacher : new Teacher();
        this.teacherService = teacherService;
        this.userService = userService != null ? userService : new UserService();

        initComponents();
        populateFields();
    }

    private void initComponents() {
        setSize(520, 500);
        setResizable(false);
        setLocationRelativeTo(getParent());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel(teacher.getId() == 0 ? "Formulir Guru Baru" : "Edit Informasi Guru");
        title.setFont(UiTheme.font(Font.BOLD, 17f));
        title.setForeground(UiTheme.ON_SURFACE);
        title.setIcon(UiTheme.icon("badge", 22, UiTheme.PRIMARY));
        title.setIconTextGap(8);

        JLabel subtitle = new JLabel("Pencatatan data tenaga pendidik dan konselor bimbingan SMK Tanjung Priok 2.");
        subtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        subtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 4));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(subtitle);
        header.add(headerText, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // Form
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 4, 6, 4);
        c.weightx = 1.0;
        int row = 0;

        // NIP
        txtNip = createInput("197508122001121002 (Opsional)");
        addField(form, c, row++, "Nomor Induk Pegawai (NIP)", txtNip);

        // Nama Lengkap
        txtFullName = createInput("Contoh: Dra. Hj. Siti Rahmawati, M.Pd.");
        addField(form, c, row++, "Nama Lengkap Guru / Pengajar *", txtFullName);

        // Jenis Kelamin
        JPanel genderPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        genderPanel.setOpaque(false);
        rbMale = new JRadioButton("Laki-laki (L)");
        rbFemale = new JRadioButton("Perempuan (P)");
        rbMale.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        rbFemale.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        ButtonGroup bg = new ButtonGroup();
        bg.add(rbMale);
        bg.add(rbFemale);
        rbMale.setSelected(true);
        genderPanel.add(rbMale);
        genderPanel.add(rbFemale);
        addField(form, c, row++, "Jenis Kelamin *", genderPanel);

        // No HP
        txtPhone = createInput("08xxxxxxxxxx");
        addField(form, c, row++, "Nomor WhatsApp / Telepon", txtPhone);

        // Penugasan Peran Guru
        cbRoleAssignment = new JComboBox<>(new String[]{
                "Guru Pengajar (Bawaan)",
                "Guru Piket (Petugas Gerbang & Ketertiban)",
                "Guru BK (Bimbingan Konseling)",
                "Wali Kelas (Pembina Rombel)"
        });
        cbRoleAssignment.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbRoleAssignment.setPreferredSize(new Dimension(10, 36));
        addField(form, c, row++, "Penugasan / Peran Guru *", cbRoleAssignment);

        // Error message
        lblError = new JLabel(" ");
        lblError.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblError.setForeground(UiTheme.COLOR_ERROR);
        c.gridy = row * 2;
        form.add(lblError, c);

        root.add(form, BorderLayout.CENTER);

        // Footer
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 14));
        footer.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER));

        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.PLAIN, 13f));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton("Simpan Data Guru");
        btnSave.setFont(UiTheme.font(Font.BOLD, 13f));
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(UiTheme.PRIMARY);
        btnSave.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #4353FF; hoverBackground: #3444F2");
        btnSave.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnSave.setIcon(UiTheme.icon("check_circle", 18, Color.WHITE));
        btnSave.setIconTextGap(8);
        btnSave.addActionListener(e -> handleSave());

        footer.add(btnCancel);
        footer.add(btnSave);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void addField(JPanel p, GridBagConstraints c, int row, String lbl, JComponent comp) {
        c.gridy = row * 2;
        JLabel l = new JLabel(lbl);
        l.setFont(UiTheme.font(Font.BOLD, 11.5f));
        l.setForeground(UiTheme.ON_SURFACE);
        p.add(l, c);

        c.gridy = row * 2 + 1;
        p.add(comp, c);
    }

    private JTextField createInput(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tf.setPreferredSize(new Dimension(10, 36));
        tf.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #F8FAFC");
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return tf;
    }

    private void populateFields() {
        if (teacher.getId() > 0) {
            txtNip.setText(teacher.getNip() != null ? teacher.getNip() : "");
            txtFullName.setText(teacher.getFullName());
            if ("P".equalsIgnoreCase(teacher.getGender())) rbFemale.setSelected(true);
            else rbMale.setSelected(true);
            txtPhone.setText(teacher.getPhoneNumber() != null ? teacher.getPhoneNumber() : "");

            if (teacher.getUserRole() == Role.GURU_PIKET) {
                cbRoleAssignment.setSelectedIndex(1);
            } else if (teacher.isCounselor() || teacher.getUserRole() == Role.GURU_BK) {
                cbRoleAssignment.setSelectedIndex(2);
            } else if (teacher.getUserRole() == Role.WALI_KELAS) {
                cbRoleAssignment.setSelectedIndex(3);
            } else {
                cbRoleAssignment.setSelectedIndex(0);
            }
        }
    }

    private void handleSave() {
        try {
            teacher.setNip(txtNip.getText().trim());
            teacher.setFullName(txtFullName.getText().trim());
            teacher.setGender(rbFemale.isSelected() ? "P" : "L");
            teacher.setPhoneNumber(txtPhone.getText().trim());

            int roleIndex = cbRoleAssignment.getSelectedIndex();
            boolean isCounselor = (roleIndex == 2);
            teacher.setCounselor(isCounselor);

            teacherService.saveTeacher(teacher);

            // Jika guru ini sudah memiliki akun login pengguna, selaraskan peran akunnya
            if (teacher.getUserId() != null && teacher.getUserId() > 0) {
                Role targetRole;
                if (roleIndex == 1) {
                    targetRole = Role.GURU_PIKET;
                } else if (roleIndex == 2) {
                    targetRole = Role.GURU_BK;
                } else if (roleIndex == 3) {
                    targetRole = Role.WALI_KELAS;
                } else {
                    targetRole = Role.GURU;
                }

                int currentAdminId = 0;
                if (AppSession.getCurrentUser() != null) {
                    currentAdminId = AppSession.getCurrentUser().getId();
                }

                try {
                    userService.updateRole(teacher.getUserId(), targetRole, currentAdminId);
                    teacher.setUserRole(targetRole);
                } catch (Exception ignored) {
                }
            }

            saved = true;
            JOptionPane.showMessageDialog(this, "Data guru berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            lblError.setText(ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
