package id.sch.smktanjungpriok2.kesiswaan.ui.student;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Student;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.service.StudentService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import id.sch.smktanjungpriok2.kesiswaan.ui.component.DataImportDialog;
import id.sch.smktanjungpriok2.kesiswaan.util.ExcelTemplateGenerator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.util.ArrayList;
import java.util.List;

public class StudentPanel extends JPanel {

    private final User currentUser;
    private final StudentService studentService;
    private final MasterDataService masterDataService;
    private ClassRoom homeroomClass;

    private JTextField txtSearch;
    private JComboBox<ClassFilterItem> cbClassFilter;
    private JComboBox<String> cbStatusFilter;
    private JTable tblStudent;
    private DefaultTableModel tableModel;
    private JLabel lblCount;
    private JButton btnAdd;
    private JButton btnEdit;
    private JButton btnDelete;
    private JButton btnDetail;

    private List<Student> currentStudentList = new ArrayList<>();

    public StudentPanel() {
        this(null);
    }

    public StudentPanel(User currentUser) {
        this.currentUser = currentUser;
        this.studentService = new StudentService();
        this.masterDataService = new MasterDataService();
        if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS) {
            this.homeroomClass = masterDataService.getHomeroomClassForUser(currentUser);
        }

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        initComponents();
        loadClassFilterOptions();
        refreshData();
    }

    private void initComponents() {
        boolean isAdmin = (currentUser == null || currentUser.getRole() == Role.ADMIN);

        // 1. Header & Title Section
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);

        JLabel lblTitle = new JLabel("Data Induk Peserta Didik");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 22f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        String subtitleText = "Kelola data pokok siswa, penempatan rombongan belajar, dan status kesiswaan.";
        if (!isAdmin) {
            if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS && homeroomClass != null) {
                subtitleText = "Menampilkan data pokok peserta didik kelas binaan " + homeroomClass.getClassName() + ".";
            } else if (currentUser != null && currentUser.getRole() == Role.KEPALA_SEKOLAH) {
                subtitleText = "Direktori dan pemantauan eksekutif data pokok peserta didik SMK Tanjung Priok 2.";
            } else {
                subtitleText = "Direktori data pokok peserta didik SMK Tanjung Priok 2.";
            }
        }
        JLabel lblSubtitle = new JLabel(subtitleText);
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 13f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        titleBlock.add(lblTitle);
        titleBlock.add(lblSubtitle);
        topHeader.add(titleBlock, BorderLayout.WEST);

        // Tombol Aksi Admin di Kanan Atas (Unduh Template, Import Excel, Tambah Siswa)
        if (isAdmin) {
            JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            topActions.setOpaque(false);

            JButton btnTemplate = new JButton("Unduh Template");
            btnTemplate.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnTemplate.putClientProperty(FlatClientProperties.STYLE, "arc: 999;");
            btnTemplate.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnTemplate.setIcon(UiTheme.icon("export_excel", 16, UiTheme.PRIMARY));
            btnTemplate.setPreferredSize(new Dimension(150, 40));
            btnTemplate.addActionListener(e -> downloadStudentTemplate());

            JButton btnImport = new JButton("Import Excel");
            btnImport.setFont(UiTheme.font(Font.BOLD, 12.5f));
            btnImport.setForeground(new Color(22, 101, 52));
            btnImport.setBackground(new Color(220, 252, 231));
            btnImport.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #DCFCE7; hoverBackground: #BBF7D0;");
            btnImport.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnImport.setIcon(UiTheme.icon("history", 16, new Color(22, 101, 52)));
            btnImport.setPreferredSize(new Dimension(135, 40));
            btnImport.addActionListener(e -> openStudentImportDialog());

            btnAdd = new JButton("Tambah Siswa");
            btnAdd.setFont(UiTheme.font(Font.BOLD, 13f));
            btnAdd.setForeground(Color.WHITE);
            btnAdd.setBackground(UiTheme.PRIMARY);
            btnAdd.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #4353FF; hoverBackground: #3444F2");
            btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnAdd.setIcon(UiTheme.icon("add", 18, Color.WHITE));
            btnAdd.setIconTextGap(8);
            btnAdd.setPreferredSize(new Dimension(145, 40));
            btnAdd.addActionListener(e -> showStudentDialog(null));

            topActions.add(btnTemplate);
            topActions.add(btnImport);
            topActions.add(btnAdd);
            topHeader.add(topActions, BorderLayout.EAST);
        }

        add(topHeader, BorderLayout.NORTH);

        // 2. Card Container Utama (Putih, Rounded 16px, Border Halus)
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Toolbar: Search + Filter + Actions
        JPanel toolbar = new JPanel(new BorderLayout(12, 0));
        toolbar.setOpaque(false);

        // Sisi Kiri Toolbar: Search & Filter Combo
        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchBox.setOpaque(false);

        txtSearch = new JTextField();
        txtSearch.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        txtSearch.setPreferredSize(new Dimension(280, 36));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari NIS, NISN, atau Nama...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, UiTheme.icon("search", 18, UiTheme.OUTLINE));
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #F8FAFC; showClearButton: true");
        txtSearch.addActionListener(e -> refreshData());

        cbClassFilter = new JComboBox<>();
        cbClassFilter.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbClassFilter.setPreferredSize(new Dimension(170, 36));
        cbClassFilter.addActionListener(e -> refreshData());

        cbStatusFilter = new JComboBox<>(new String[]{"SEMUA STATUS", "AKTIF", "LULUS", "PINDAH", "DROPOUT"});
        cbStatusFilter.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbStatusFilter.setPreferredSize(new Dimension(140, 36));
        cbStatusFilter.addActionListener(e -> refreshData());

        searchBox.add(txtSearch);
        searchBox.add(cbClassFilter);
        searchBox.add(cbStatusFilter);

        toolbar.add(searchBox, BorderLayout.WEST);

        // Sisi Kanan Toolbar: Edit, Delete, Refresh
        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBox.setOpaque(false);

        if (isAdmin) {
            btnEdit = actionButton("Ubah", "edit", e -> editSelectedStudent());
            btnDelete = actionButton("Hapus", "delete", e -> deleteSelectedStudent());
            actionBox.add(btnEdit);
            actionBox.add(btnDelete);
        } else {
            btnDetail = actionButton("Lihat Rincian", "info", e -> viewSelectedStudentDetail());
            actionBox.add(btnDetail);
        }

        JButton btnRefresh = actionButton("Segarkan", "refresh", e -> refreshData());
        actionBox.add(btnRefresh);
        toolbar.add(actionBox, BorderLayout.EAST);

        card.add(toolbar, BorderLayout.NORTH);

        // 3. Modern JTable
        String[] columns = {"No", "NIS", "NISN", "Nama Lengkap", "L/P", "Kelas", "No. HP Ortu", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                return String.class;
            }
        };

        tblStudent = new JTable(tableModel);
        UiTheme.styleTable(tblStudent);
        tblStudent.setAutoCreateRowSorter(true);

        // Lebar kolom terukur
        tblStudent.getColumnModel().getColumn(0).setPreferredWidth(45);  // No
        tblStudent.getColumnModel().getColumn(1).setPreferredWidth(95);  // NIS
        tblStudent.getColumnModel().getColumn(2).setPreferredWidth(100); // NISN
        tblStudent.getColumnModel().getColumn(3).setPreferredWidth(220); // Nama
        tblStudent.getColumnModel().getColumn(4).setPreferredWidth(45);  // L/P
        tblStudent.getColumnModel().getColumn(5).setPreferredWidth(110); // Kelas
        tblStudent.getColumnModel().getColumn(6).setPreferredWidth(120); // Telp Ortu
        tblStudent.getColumnModel().getColumn(7).setPreferredWidth(95);  // Status

        // Center align kolom tertentu
        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        tblStudent.getColumnModel().getColumn(0).setCellRenderer(center);
        tblStudent.getColumnModel().getColumn(4).setCellRenderer(center);

        // Status Badge Pill Renderer (Flyweight)
        tblStudent.getColumnModel().getColumn(7).setCellRenderer(new UiTheme.BadgeCellRenderer());

        // Double click to edit or view detail
        tblStudent.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    if (isAdmin) {
                        editSelectedStudent();
                    } else {
                        viewSelectedStudentDetail();
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblStudent);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1));
        card.add(scrollPane, BorderLayout.CENTER);

        // Footer Summary
        JPanel footer = new JPanel(new BorderLayout());
        footer.setOpaque(false);
        footer.setBorder(new EmptyBorder(8, 4, 4, 4));

        lblCount = new JLabel("Memuat data...");
        lblCount.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblCount.setForeground(UiTheme.ON_SURFACE_VARIANT);
        footer.add(lblCount, BorderLayout.WEST);

        card.add(footer, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    private JButton actionButton(String text, String iconName, java.awt.event.ActionListener al) {
        JButton b = new JButton(text);
        b.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        b.setPreferredSize(new Dimension(100, 36));
        b.setIcon(UiTheme.icon(iconName, 16, UiTheme.ON_SURFACE));
        b.setIconTextGap(6);
        b.setCursor(new Cursor(Cursor.HAND_CURSOR));
        b.addActionListener(al);
        return b;
    }

    private void loadClassFilterOptions() {
        cbClassFilter.removeAllItems();
        if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS) {
            if (homeroomClass != null) {
                cbClassFilter.addItem(new ClassFilterItem(homeroomClass.getId(), homeroomClass.getClassName() + " (Kelas Binaan)"));
                cbClassFilter.setEnabled(false);
            } else {
                cbClassFilter.addItem(new ClassFilterItem(0, "Belum Ditugaskan Kelas"));
                cbClassFilter.setEnabled(false);
            }
            return;
        }

        cbClassFilter.addItem(new ClassFilterItem(0, "Semua Kelas"));
        List<ClassRoom> classes = masterDataService.getAllClasses();
        for (ClassRoom cr : classes) {
            cbClassFilter.addItem(new ClassFilterItem(cr.getId(), cr.getClassName()));
        }
    }

    public void refreshData() {
        String keyword = txtSearch != null ? txtSearch.getText().trim() : "";
        ClassFilterItem classFilter = cbClassFilter != null ? (ClassFilterItem) cbClassFilter.getSelectedItem() : null;
        Integer classId = null;

        if (currentUser != null && currentUser.getRole() == Role.WALI_KELAS) {
            if (homeroomClass != null) {
                classId = homeroomClass.getId();
            } else {
                classId = -1;
            }
        } else if (classFilter != null && classFilter.id > 0) {
            classId = classFilter.id;
        }

        String status = cbStatusFilter != null ? (String) cbStatusFilter.getSelectedItem() : null;
        if ("SEMUA STATUS".equalsIgnoreCase(status)) status = null;

        if (classId != null && classId == -1) {
            currentStudentList = new ArrayList<>();
        } else {
            currentStudentList = studentService.searchStudents(keyword, classId, status);
        }

        tableModel.setRowCount(0);
        int no = 1;
        for (Student s : currentStudentList) {
            tableModel.addRow(new Object[]{
                    no++,
                    s.getNis(),
                    s.getNisn() != null ? s.getNisn() : "-",
                    s.getFullName(),
                    s.getGender(),
                    s.getCurrentClassName() != null ? s.getCurrentClassName() : "Belum Ada",
                    s.getParentPhone() != null && !s.getParentPhone().isBlank() ? s.getParentPhone() : "-",
                    s.getStatus() != null ? s.getStatus() : "AKTIF"
            });
        }
        if (lblCount != null) {
            lblCount.setText("Menampilkan " + currentStudentList.size() + " data peserta didik.");
        }
    }

    private void viewSelectedStudentDetail() {
        int selectedRow = tblStudent.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris siswa yang ingin dilihat rinciannya terlebih dahulu.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblStudent.convertRowIndexToModel(selectedRow);
        Student s = currentStudentList.get(modelRow);
        showStudentDialog(s, true);
    }

    private void showStudentDialog(Student student) {
        showStudentDialog(student, false);
    }

    private void showStudentDialog(Student student, boolean readOnly) {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        StudentFormDialog dialog = new StudentFormDialog(parent, student, studentService, masterDataService, readOnly);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void editSelectedStudent() {
        int selectedRow = tblStudent.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris siswa yang ingin diubah terlebih dahulu.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblStudent.convertRowIndexToModel(selectedRow);
        Student s = currentStudentList.get(modelRow);
        showStudentDialog(s);
    }

    private void deleteSelectedStudent() {
        int selectedRow = tblStudent.getSelectedRow();
        if (selectedRow < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih baris siswa yang ingin dihapus terlebih dahulu.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblStudent.convertRowIndexToModel(selectedRow);
        Student s = currentStudentList.get(modelRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus data siswa:\n" + s.getFullName() + " (" + s.getNis() + ")?\n"
                        + "Perhatian: Tindakan ini akan menghapus riwayat presensi dan pelanggaran siswa terkait.",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                studentService.deleteStudent(s.getId());
                JOptionPane.showMessageDialog(this, "Data siswa berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus siswa: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void downloadStudentTemplate() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Berkas Template Import Siswa");
        fc.setSelectedFile(new File("Template_Import_Siswa.xlsx"));
        fc.setFileFilter(new FileNameExtensionFilter("Berkas Microsoft Excel (*.xlsx)", "xlsx"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = fc.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".xlsx")) {
                target = new File(target.getParentFile(), target.getName() + ".xlsx");
            }
            try {
                ExcelTemplateGenerator.generateStudentTemplate(target, masterDataService.getAllClasses());
                JOptionPane.showMessageDialog(this,
                        "Berkas template import data siswa berhasil disimpan di:\n" + target.getAbsolutePath(),
                        "Unduh Template Berhasil",
                        JOptionPane.INFORMATION_MESSAGE);
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this,
                        "Gagal membuat berkas template: " + ex.getMessage(),
                        "Galat Unduh Template",
                        JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void openStudentImportDialog() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih Berkas Excel Data Siswa (.xlsx)");
        fc.setFileFilter(new FileNameExtensionFilter("Berkas Microsoft Excel (*.xlsx)", "xlsx"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            DataImportDialog.showStudentImportDialog(
                    SwingUtilities.getWindowAncestor(this),
                    fc.getSelectedFile(),
                    this::refreshData
            );
        }
    }

    private static class ClassFilterItem {
        final int id;
        final String name;

        ClassFilterItem(int id, String name) {
            this.id = id;
            this.name = name;
        }

        @Override
        public String toString() {
            return name;
        }
    }

    private static class StatusBadgeRenderer extends DefaultTableCellRenderer {
        @Override
        public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
            String status = val != null ? val.toString().toUpperCase() : "AKTIF";
            Color fg;
            Color bg;
            switch (status) {
                case "LULUS" -> {
                    fg = UiTheme.INFO;
                    bg = UiTheme.INFO_BG;
                }
                case "PINDAH" -> {
                    fg = UiTheme.WARNING;
                    bg = UiTheme.WARNING_BG;
                }
                case "DROPOUT" -> {
                    fg = UiTheme.DANGER;
                    bg = UiTheme.DANGER_BG;
                }
                default -> {
                    fg = UiTheme.SUCCESS;
                    bg = UiTheme.SUCCESS_BG;
                }
            }

            JPanel container = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 6));
            container.setOpaque(isSel);
            if (isSel) container.setBackground(tbl.getSelectionBackground());
            else container.setBackground(r % 2 == 0 ? Color.WHITE : UiTheme.hex("#F8FAFC"));

            JLabel badge = UiTheme.createBadge(status, fg, bg);
            container.add(badge);
            return container;
        }
    }
}
