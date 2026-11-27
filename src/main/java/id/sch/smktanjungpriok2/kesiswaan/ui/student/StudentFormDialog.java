package id.sch.smktanjungpriok2.kesiswaan.ui.student;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.service.StudentService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class StudentFormDialog extends JDialog {

    private final Student student;
    private final StudentService studentService;
    private final MasterDataService masterDataService;
    private final boolean readOnly;
    private boolean saved = false;

    private JTextField txtNis;
    private JTextField txtNisn;
    private JTextField txtFullName;
    private JRadioButton rbMale;
    private JRadioButton rbFemale;
    private JComboBox<ClassRoomComboItem> cbClass;
    private JTextField txtBirthPlace;
    private JTextField txtBirthDate;
    private JComboBox<String> cbReligion;
    private JTextField txtAddress;
    private JTextField txtPhone;
    private JTextField txtParentName;
    private JTextField txtParentPhone;
    private JComboBox<String> cbStatus;
    private JLabel lblError;
    private JButton btnSave;
    private JButton btnCancel;

    public StudentFormDialog(Frame parent, Student student, StudentService studentService, MasterDataService masterDataService) {
        this(parent, student, studentService, masterDataService, false);
    }

    public StudentFormDialog(Frame parent, Student student, StudentService studentService, MasterDataService masterDataService, boolean readOnly) {
        super(parent, readOnly ? "Rincian Data Siswa (Lihat Saja)" : (student == null || student.getId() == 0 ? "Tambah Data Siswa Baru" : "Ubah Data Siswa"), true);
        this.student = student != null ? student : new Student();
        this.studentService = studentService;
        this.masterDataService = masterDataService;
        this.readOnly = readOnly;

        initComponents();
        populateFields();
        if (readOnly) {
            applyReadOnlyState();
        }
    }

    private void initComponents() {
        setSize(650, 680);
        setResizable(false);
        setLocationRelativeTo(getParent());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header Modal
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        header.setBorder(new EmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel(student.getId() == 0 ? "Formulir Siswa Baru" : "Edit Informasi Siswa");
        title.setFont(UiTheme.font(Font.BOLD, 18f));
        title.setForeground(UiTheme.ON_SURFACE);
        title.setIcon(UiTheme.icon("school", 24, UiTheme.PRIMARY));
        title.setIconTextGap(10);

        JLabel subtitle = new JLabel("Lengkapi data identitas peserta didik SMK Tanjung Priok 2.");
        subtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        subtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 4));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(subtitle);
        header.add(headerText, BorderLayout.CENTER);

        root.add(header, BorderLayout.NORTH);

        // Form Fields (Scrollable)
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(20, 24, 20, 24));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(6, 6, 6, 6);
        c.weightx = 1.0;

        int row = 0;

        // NIS & NISN
        txtNis = createInput("Contoh: 212210045");
        txtNisn = createInput("Contoh: 0051234567");
        addFieldPair(form, c, row++, "Nomor Induk Siswa (NIS) *", txtNis, "NISN", txtNisn);

        // Nama Lengkap
        txtFullName = createInput("Nama lengkap siswa sesuai akta");
        addFieldFull(form, c, row++, "Nama Lengkap Peserta Didik *", txtFullName);

        // Jenis Kelamin & Kelas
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

        cbClass = new JComboBox<>();
        cbClass.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        loadClassOptions();
        addFieldPair(form, c, row++, "Jenis Kelamin *", genderPanel, "Rombel Kelas Saat Ini", cbClass);

        // Tempat & Tanggal Lahir
        txtBirthPlace = createInput("Kota Lahir");
        txtBirthDate = createInput("YYYY-MM-DD (Contoh: 2008-05-14)");
        addFieldPair(form, c, row++, "Tempat Lahir", txtBirthPlace, "Tanggal Lahir (YYYY-MM-DD)", txtBirthDate);

        // Agama & Status
        cbReligion = new JComboBox<>(new String[]{"Islam", "Kristen Protestan", "Katolik", "Hindu", "Buddha", "Konghucu"});
        cbReligion.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbStatus = new JComboBox<>(new String[]{"AKTIF", "LULUS", "PINDAH", "DROPOUT"});
        cbStatus.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        addFieldPair(form, c, row++, "Agama", cbReligion, "Status Kesiswaan", cbStatus);

        // No Telepon Siswa & No HP Orang Tua
        txtPhone = createInput("08xxxxxxxxxx");
        txtParentPhone = createInput("08xxxxxxxxxx");
        addFieldPair(form, c, row++, "No. HP Siswa", txtPhone, "No. HP Orang Tua / Wali *", txtParentPhone);

        // Nama Orang Tua
        txtParentName = createInput("Nama ayah / ibu / wali");
        addFieldFull(form, c, row++, "Nama Orang Tua / Wali", txtParentName);

        // Alamat
        txtAddress = createInput("Alamat domisili lengkap siswa");
        addFieldFull(form, c, row++, "Alamat Lengkap Tempat Tinggal", txtAddress);

        // Pesan Error
        lblError = new JLabel(" ");
        lblError.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblError.setForeground(UiTheme.COLOR_ERROR);
        c.gridx = 0;
        c.gridy = row++;
        c.gridwidth = 2;
        form.add(lblError, c);

        JScrollPane scroll = new JScrollPane(form);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        root.add(scroll, BorderLayout.CENTER);

        // Bottom Action Bar
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 16));
        footer.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER));

        btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.PLAIN, 13f));
        btnCancel.addActionListener(e -> dispose());

        btnSave = new JButton("Simpan Data Siswa");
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

    private void applyReadOnlyState() {
        txtNis.setEditable(false);
        txtNisn.setEditable(false);
        txtFullName.setEditable(false);
        rbMale.setEnabled(false);
        rbFemale.setEnabled(false);
        cbClass.setEnabled(false);
        txtBirthPlace.setEditable(false);
        txtBirthDate.setEditable(false);
        cbReligion.setEnabled(false);
        cbStatus.setEnabled(false);
        txtAddress.setEditable(false);
        txtPhone.setEditable(false);
        txtParentName.setEditable(false);
        txtParentPhone.setEditable(false);
        if (btnSave != null) btnSave.setVisible(false);
        if (btnCancel != null) btnCancel.setText("Tutup");
    }

    private void addFieldPair(JPanel p, GridBagConstraints c, int row, String lbl1, JComponent comp1, String lbl2, JComponent comp2) {
        c.gridy = row * 2;
        c.gridx = 0;
        c.gridwidth = 1;
        p.add(createLabel(lbl1), c);
        c.gridx = 1;
        p.add(createLabel(lbl2), c);

        c.gridy = row * 2 + 1;
        c.gridx = 0;
        p.add(comp1, c);
        c.gridx = 1;
        p.add(comp2, c);
    }

    private void addFieldFull(JPanel p, GridBagConstraints c, int row, String lbl, JComponent comp) {
        c.gridy = row * 2;
        c.gridx = 0;
        c.gridwidth = 2;
        p.add(createLabel(lbl), c);

        c.gridy = row * 2 + 1;
        p.add(comp, c);
    }

    private JLabel createLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(UiTheme.font(Font.BOLD, 11.5f));
        l.setForeground(UiTheme.ON_SURFACE);
        return l;
    }

    private JTextField createInput(String placeholder) {
        JTextField tf = new JTextField();
        tf.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        tf.setPreferredSize(new Dimension(10, 36));
        tf.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #F8FAFC");
        tf.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, placeholder);
        return tf;
    }

    private void loadClassOptions() {
        cbClass.removeAllItems();
        cbClass.addItem(new ClassRoomComboItem(0, "-- Belum Ditempatkan --"));
        List<ClassRoom> classes = masterDataService.getAllClasses();
        for (ClassRoom cr : classes) {
            cbClass.addItem(new ClassRoomComboItem(cr.getId(), cr.getClassName() + " (" + cr.getGradeLevel() + ")"));
        }
    }

    private void populateFields() {
        if (student.getId() > 0) {
            txtNis.setText(student.getNis());
            txtNisn.setText(student.getNisn() != null ? student.getNisn() : "");
            txtFullName.setText(student.getFullName());
            if ("P".equalsIgnoreCase(student.getGender())) rbFemale.setSelected(true);
            else rbMale.setSelected(true);

            if (student.getCurrentClassId() != null) {
                for (int i = 0; i < cbClass.getItemCount(); i++) {
                    if (cbClass.getItemAt(i).id == student.getCurrentClassId()) {
                        cbClass.setSelectedIndex(i);
                        break;
                    }
                }
            }

            txtBirthPlace.setText(student.getBirthPlace() != null ? student.getBirthPlace() : "");
            txtBirthDate.setText(student.getBirthDate() != null ? student.getBirthDate() : "");
            if (student.getReligion() != null) cbReligion.setSelectedItem(student.getReligion());
            if (student.getStatus() != null) cbStatus.setSelectedItem(student.getStatus());
            txtAddress.setText(student.getAddress() != null ? student.getAddress() : "");
            txtPhone.setText(student.getPhoneNumber() != null ? student.getPhoneNumber() : "");
            txtParentName.setText(student.getParentName() != null ? student.getParentName() : "");
            txtParentPhone.setText(student.getParentPhone() != null ? student.getParentPhone() : "");
        }
    }

    private void handleSave() {
        try {
            student.setNis(txtNis.getText().trim());
            student.setNisn(txtNisn.getText().trim());
            student.setFullName(txtFullName.getText().trim());
            student.setGender(rbFemale.isSelected() ? "P" : "L");

            ClassRoomComboItem selectedClass = (ClassRoomComboItem) cbClass.getSelectedItem();
            if (selectedClass != null && selectedClass.id > 0) {
                student.setCurrentClassId(selectedClass.id);
            } else {
                student.setCurrentClassId(null);
            }

            student.setBirthPlace(txtBirthPlace.getText().trim());
            student.setBirthDate(txtBirthDate.getText().trim());
            student.setReligion((String) cbReligion.getSelectedItem());
            student.setStatus((String) cbStatus.getSelectedItem());
            student.setAddress(txtAddress.getText().trim());
            student.setPhoneNumber(txtPhone.getText().trim());
            student.setParentName(txtParentName.getText().trim());
            student.setParentPhone(txtParentPhone.getText().trim());

            studentService.saveStudent(student);
            saved = true;
            JOptionPane.showMessageDialog(this, "Data siswa berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            lblError.setText(ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }

    private static class ClassRoomComboItem {
        final int id;
        final String name;

        ClassRoomComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
