package id.sch.smktanjungpriok2.kesiswaan.ui.classroom;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Department;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.service.TeacherService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.List;

public class ClassRoomFormDialog extends JDialog {

    private final ClassRoom classRoom;
    private final MasterDataService masterDataService;
    private final TeacherService teacherService;
    private boolean saved = false;

    private JComboBox<DepartmentComboItem> cbDepartment;
    private JComboBox<String> cbGradeLevel;
    private JTextField txtClassName;
    private JComboBox<TeacherComboItem> cbHomeroomTeacher;
    private JLabel lblError;

    public ClassRoomFormDialog(Frame parent, ClassRoom classRoom, MasterDataService masterDataService, TeacherService teacherService) {
        super(parent, classRoom == null || classRoom.getId() == 0 ? "Tambah Rombel Kelas Baru" : "Ubah Data Kelas", true);
        this.classRoom = classRoom != null ? classRoom : new ClassRoom();
        this.masterDataService = masterDataService;
        this.teacherService = teacherService;

        initComponents();
        populateFields();
    }

    private void initComponents() {
        setSize(480, 440);
        setResizable(false);
        setLocationRelativeTo(getParent());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel(classRoom.getId() == 0 ? "Tambah Rombongan Belajar" : "Edit Informasi Kelas");
        title.setFont(UiTheme.font(Font.BOLD, 17f));
        title.setForeground(UiTheme.ON_SURFACE);
        title.setIcon(UiTheme.icon("meeting_room", 22, UiTheme.PRIMARY));
        title.setIconTextGap(8);

        JLabel subtitle = new JLabel("Atur tingkat, jurusan, dan penugasan wali kelas binaan.");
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

        // Jurusan
        cbDepartment = new JComboBox<>();
        cbDepartment.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        loadDepartments();
        addField(form, c, row++, "Program Keahlian / Jurusan *", cbDepartment);

        // Tingkat
        cbGradeLevel = new JComboBox<>(new String[]{"X", "XI", "XII"});
        cbGradeLevel.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        addField(form, c, row++, "Tingkat Kelas (Fase) *", cbGradeLevel);

        // Nama Kelas
        txtClassName = new JTextField();
        txtClassName.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        txtClassName.setPreferredSize(new Dimension(10, 36));
        txtClassName.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #F8FAFC");
        txtClassName.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Contoh: X TKJ 1");
        addField(form, c, row++, "Nama Rombongan Belajar (Rombel) *", txtClassName);

        // Wali Kelas
        cbHomeroomTeacher = new JComboBox<>();
        cbHomeroomTeacher.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        loadTeachers();
        addField(form, c, row++, "Wali Kelas Penanggung Jawab", cbHomeroomTeacher);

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

        JButton btnSave = new JButton("Simpan Kelas");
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

    private void loadDepartments() {
        cbDepartment.removeAllItems();
        List<Department> list = masterDataService.getAllDepartments();
        for (Department d : list) {
            cbDepartment.addItem(new DepartmentComboItem(d.getId(), d.getCode() + " - " + d.getName()));
        }
    }

    private void loadTeachers() {
        cbHomeroomTeacher.removeAllItems();
        cbHomeroomTeacher.addItem(new TeacherComboItem(0, "-- Belum Ada Wali Kelas --"));
        List<Teacher> teachers = teacherService.getAllTeachers();
        for (Teacher t : teachers) {
            cbHomeroomTeacher.addItem(new TeacherComboItem(t.getId(), t.getFullName()));
        }
    }

    private void populateFields() {
        if (classRoom.getId() > 0) {
            for (int i = 0; i < cbDepartment.getItemCount(); i++) {
                if (cbDepartment.getItemAt(i).id == classRoom.getDepartmentId()) {
                    cbDepartment.setSelectedIndex(i);
                    break;
                }
            }
            cbGradeLevel.setSelectedItem(classRoom.getGradeLevel());
            txtClassName.setText(classRoom.getClassName());

            if (classRoom.getHomeroomTeacherId() != null) {
                for (int i = 0; i < cbHomeroomTeacher.getItemCount(); i++) {
                    if (cbHomeroomTeacher.getItemAt(i).id == classRoom.getHomeroomTeacherId()) {
                        cbHomeroomTeacher.setSelectedIndex(i);
                        break;
                    }
                }
            }
        }
    }

    private void handleSave() {
        try {
            DepartmentComboItem dept = (DepartmentComboItem) cbDepartment.getSelectedItem();
            if (dept == null || dept.id <= 0) {
                throw new IllegalArgumentException("Silakan pilih jurusan.");
            }

            classRoom.setDepartmentId(dept.id);
            classRoom.setGradeLevel((String) cbGradeLevel.getSelectedItem());
            classRoom.setClassName(txtClassName.getText().trim());

            TeacherComboItem teacherItem = (TeacherComboItem) cbHomeroomTeacher.getSelectedItem();
            if (teacherItem != null && teacherItem.id > 0) {
                classRoom.setHomeroomTeacherId(teacherItem.id);
            } else {
                classRoom.setHomeroomTeacherId(null);
            }

            masterDataService.saveClass(classRoom);
            saved = true;
            JOptionPane.showMessageDialog(this, "Data kelas berhasil disimpan.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            lblError.setText(ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }

    private static class DepartmentComboItem {
        final int id;
        final String name;

        DepartmentComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static class TeacherComboItem {
        final int id;
        final String name;

        TeacherComboItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }
}
