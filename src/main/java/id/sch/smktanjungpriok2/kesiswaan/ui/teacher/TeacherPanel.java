package id.sch.smktanjungpriok2.kesiswaan.ui.teacher;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.Teacher;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.TeacherService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.DataImportDialog;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;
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

public class TeacherPanel extends JPanel {

    private final User currentUser;
    private final TeacherService teacherService;

    private JTable tblTeacher;
    private DefaultTableModel tableModel;
    private JLabel lblCount;
    private List<Teacher> currentTeacherList = new ArrayList<>();

    public TeacherPanel() {
        this(null);
    }

    public TeacherPanel(User currentUser) {
        this.currentUser = currentUser;
        this.teacherService = new TeacherService();

        setLayout(new BorderLayout(0, 16));
        setOpaque(false);
        setBorder(new EmptyBorder(20, 24, 20, 24));

        initComponents();
        refreshData();
    }

    private void initComponents() {
        // 1. Header
        JPanel topHeader = new JPanel(new BorderLayout());
        topHeader.setOpaque(false);

        JPanel titleBlock = new JPanel(new GridLayout(2, 1, 0, 4));
        titleBlock.setOpaque(false);

        JLabel lblTitle = new JLabel("Direktori Guru & Tenaga Pendidik");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 22f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSubtitle = new JLabel("Daftar pengajar, nomor kontak, serta penugasan konselor bimbingan siswa.");
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 13f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        titleBlock.add(lblTitle);
        titleBlock.add(lblSubtitle);
        topHeader.add(titleBlock, BorderLayout.WEST);

        boolean isAdmin = (currentUser == null || currentUser.getRole() == Role.ADMIN);

        if (isAdmin) {
            JPanel topActions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
            topActions.setOpaque(false);

            JButton btnTemplate = new JButton("Unduh Template");
            btnTemplate.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnTemplate.putClientProperty(FlatClientProperties.STYLE, "arc: 999;");
            btnTemplate.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnTemplate.setIcon(UiTheme.icon("export_excel", 16, UiTheme.PRIMARY));
            btnTemplate.setPreferredSize(new Dimension(150, 40));
            btnTemplate.addActionListener(e -> downloadTeacherTemplate());

            JButton btnImport = new JButton("Import Excel");
            btnImport.setFont(UiTheme.font(Font.BOLD, 12.5f));
            btnImport.setForeground(new Color(22, 101, 52));
            btnImport.setBackground(new Color(220, 252, 231));
            btnImport.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #DCFCE7; hoverBackground: #BBF7D0;");
            btnImport.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnImport.setIcon(UiTheme.icon("history", 16, new Color(22, 101, 52)));
            btnImport.setPreferredSize(new Dimension(135, 40));
            btnImport.addActionListener(e -> openTeacherImportDialog());

            JButton btnAdd = new JButton("Tambah Guru");
            btnAdd.setFont(UiTheme.font(Font.BOLD, 13f));
            btnAdd.setForeground(Color.WHITE);
            btnAdd.setBackground(UiTheme.PRIMARY);
            btnAdd.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #4353FF; hoverBackground: #3444F2");
            btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnAdd.setIcon(UiTheme.icon("add", 18, Color.WHITE));
            btnAdd.setIconTextGap(8);
            btnAdd.setPreferredSize(new Dimension(145, 40));
            btnAdd.addActionListener(e -> showTeacherDialog(null));

            topActions.add(btnTemplate);
            topActions.add(btnImport);
            topActions.add(btnAdd);
            topHeader.add(topActions, BorderLayout.EAST);
        }

        add(topHeader, BorderLayout.NORTH);

        // 2. Card Container
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JLabel hint = new JLabel("Daftar lengkap guru SMK Tanjung Priok 2.");
        hint.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        hint.setForeground(UiTheme.ON_SURFACE_VARIANT);
        toolbar.add(hint, BorderLayout.WEST);

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBox.setOpaque(false);

        if (isAdmin) {
            JButton btnEdit = new JButton("Ubah");
            btnEdit.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnEdit.setPreferredSize(new Dimension(95, 36));
            btnEdit.setIcon(UiTheme.icon("edit", 16, UiTheme.ON_SURFACE));
            btnEdit.setIconTextGap(6);
            btnEdit.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnEdit.addActionListener(e -> editSelectedTeacher());

            JButton btnDelete = new JButton("Hapus");
            btnDelete.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnDelete.setPreferredSize(new Dimension(95, 36));
            btnDelete.setIcon(UiTheme.icon("delete", 16, UiTheme.ON_SURFACE));
            btnDelete.setIconTextGap(6);
            btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnDelete.addActionListener(e -> deleteSelectedTeacher());

            actionBox.add(btnEdit);
            actionBox.add(btnDelete);
        } else {
            JButton btnDetail = new JButton("Lihat Rincian");
            btnDetail.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnDetail.setPreferredSize(new Dimension(130, 36));
            btnDetail.setIcon(UiTheme.icon("info", 16, UiTheme.ON_SURFACE));
            btnDetail.setIconTextGap(6);
            btnDetail.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnDetail.addActionListener(e -> viewSelectedTeacherDetail());
            actionBox.add(btnDetail);
        }

        JButton btnRefresh = new JButton("Segarkan");
        btnRefresh.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        btnRefresh.setPreferredSize(new Dimension(105, 36));
        btnRefresh.setIcon(UiTheme.icon("refresh", 16, UiTheme.ON_SURFACE));
        btnRefresh.setIconTextGap(6);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshData());

        actionBox.add(btnRefresh);
        toolbar.add(actionBox, BorderLayout.EAST);
        card.add(toolbar, BorderLayout.NORTH);

        // 3. Table
        String[] columns = {"No", "NIP", "Nama Lengkap Guru", "L/P", "No. Telepon / WhatsApp", "Peran Khusus"};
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

        tblTeacher = new JTable(tableModel);
        UiTheme.styleTable(tblTeacher);
        tblTeacher.setAutoCreateRowSorter(true);

        tblTeacher.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblTeacher.getColumnModel().getColumn(1).setPreferredWidth(140);
        tblTeacher.getColumnModel().getColumn(2).setPreferredWidth(260);
        tblTeacher.getColumnModel().getColumn(3).setPreferredWidth(50);
        tblTeacher.getColumnModel().getColumn(4).setPreferredWidth(160);
        tblTeacher.getColumnModel().getColumn(5).setPreferredWidth(150);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        tblTeacher.getColumnModel().getColumn(0).setCellRenderer(center);
        tblTeacher.getColumnModel().getColumn(3).setCellRenderer(center);

        // Flyweight Badge Renderer
        tblTeacher.getColumnModel().getColumn(5).setCellRenderer(new UiTheme.BadgeCellRenderer());

        tblTeacher.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    if (isAdmin) {
                        editSelectedTeacher();
                    } else {
                        viewSelectedTeacherDetail();
                    }
                }
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblTeacher);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1));
        card.add(scrollPane, BorderLayout.CENTER);

        // Footer
        lblCount = new JLabel("Memuat data...");
        lblCount.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblCount.setForeground(UiTheme.ON_SURFACE_VARIANT);
        card.add(lblCount, BorderLayout.SOUTH);

        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        currentTeacherList = teacherService.getAllTeachers();
        tableModel.setRowCount(0);
        int no = 1;
        for (Teacher t : currentTeacherList) {
            String roleBadge = "Pengajar";
            if (t.getUserRole() == Role.GURU_PIKET) {
                roleBadge = "Guru Piket";
            } else if (t.isCounselor() || t.getUserRole() == Role.GURU_BK) {
                roleBadge = "Guru BK";
            } else if (t.getUserRole() == Role.WALI_KELAS) {
                roleBadge = "Wali Kelas";
            }

            tableModel.addRow(new Object[]{
                    no++,
                    t.getNip() != null && !t.getNip().isBlank() ? t.getNip() : "-",
                    t.getFullName(),
                    t.getGender(),
                    t.getPhoneNumber() != null && !t.getPhoneNumber().isBlank() ? t.getPhoneNumber() : "-",
                    roleBadge
            });
        }
        lblCount.setText("Total guru dan tenaga pendidik terdaftar: " + currentTeacherList.size() + " orang.");
    }

    private void showTeacherDialog(Teacher teacher) {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        TeacherFormDialog dialog = new TeacherFormDialog(parent, teacher, teacherService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void editSelectedTeacher() {
        int row = tblTeacher.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih guru yang ingin diubah terlebih dahulu.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblTeacher.convertRowIndexToModel(row);
        showTeacherDialog(currentTeacherList.get(modelRow));
    }

    private void deleteSelectedTeacher() {
        int row = tblTeacher.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih guru yang ingin dihapus terlebih dahulu.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblTeacher.convertRowIndexToModel(row);
        Teacher t = currentTeacherList.get(modelRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus data guru:\n" + t.getFullName() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                teacherService.deleteTeacher(t.getId());
                JOptionPane.showMessageDialog(this, "Data guru berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus guru: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void viewSelectedTeacherDetail() {
        int row = tblTeacher.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih data guru yang ingin dilihat terlebih dahulu.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblTeacher.convertRowIndexToModel(row);
        Teacher t = currentTeacherList.get(modelRow);
        String info = String.format("<html><body style='width: 320px; font-family: sans-serif; padding: 6px;'>"
                + "<h3 style='margin: 0 0 8px 0; color: #1E293B;'>%s</h3>"
                + "<table cellpadding='4' cellspacing='0' style='font-size: 12px; color: #475569;'>"
                + "<tr><td><b>NIP</b></td><td>: %s</td></tr>"
                + "<tr><td><b>Jenis Kelamin</b></td><td>: %s</td></tr>"
                + "<tr><td><b>No. Telepon / WA</b></td><td>: %s</td></tr>"
                + "<tr><td><b>Peran / Tugas Khusus</b></td><td>: %s</td></tr>"
                + "</table></body></html>",
                t.getFullName(),
                (t.getNip() != null && !t.getNip().isBlank()) ? t.getNip() : "-",
                "L".equalsIgnoreCase(t.getGender()) ? "Laki-laki" : "Perempuan",
                (t.getPhoneNumber() != null && !t.getPhoneNumber().isBlank()) ? t.getPhoneNumber() : "-",
                t.getUserRole() != null ? t.getUserRole().getDisplayName() : "Guru Pengajar");
        JOptionPane.showMessageDialog(this, info, "Rincian Profil Guru & Staf", JOptionPane.INFORMATION_MESSAGE);
    }

    private void downloadTeacherTemplate() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Simpan Berkas Template Import Guru");
        fc.setSelectedFile(new File("Template_Import_Guru.xlsx"));
        fc.setFileFilter(new FileNameExtensionFilter("Berkas Microsoft Excel (*.xlsx)", "xlsx"));
        if (fc.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            File target = fc.getSelectedFile();
            if (!target.getName().toLowerCase().endsWith(".xlsx")) {
                target = new File(target.getParentFile(), target.getName() + ".xlsx");
            }
            try {
                ExcelTemplateGenerator.generateTeacherTemplate(target);
                JOptionPane.showMessageDialog(this,
                        "Berkas template import data guru berhasil disimpan di:\n" + target.getAbsolutePath(),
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

    private void openTeacherImportDialog() {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Pilih Berkas Excel Data Guru (.xlsx)");
        fc.setFileFilter(new FileNameExtensionFilter("Berkas Microsoft Excel (*.xlsx)", "xlsx"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            DataImportDialog.showTeacherImportDialog(
                    SwingUtilities.getWindowAncestor(this),
                    fc.getSelectedFile(),
                    this::refreshData
            );
        }
    }
}
