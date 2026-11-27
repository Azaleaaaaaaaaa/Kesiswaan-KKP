package id.sch.smktanjungpriok2.kesiswaan.ui.classroom;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.ClassRoom;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.MasterDataService;
import id.sch.smktanjungpriok2.kesiswaan.service.TeacherService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.util.ArrayList;
import java.util.List;

public class ClassRoomPanel extends JPanel {

    private final User currentUser;
    private final MasterDataService masterDataService;
    private final TeacherService teacherService;

    private JTable tblClass;
    private DefaultTableModel tableModel;
    private JLabel lblCount;
    private List<ClassRoom> currentClassList = new ArrayList<>();

    public ClassRoomPanel() {
        this(null);
    }

    public ClassRoomPanel(User currentUser) {
        this.currentUser = currentUser;
        this.masterDataService = new MasterDataService();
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

        JLabel lblTitle = new JLabel("Rombongan Belajar & Kelas");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 22f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSubtitle = new JLabel("Pengaturan kelas aktif per tingkat, program keahlian, dan penugasan wali kelas.");
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 13f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        titleBlock.add(lblTitle);
        titleBlock.add(lblSubtitle);
        topHeader.add(titleBlock, BorderLayout.WEST);

        boolean isAdmin = (currentUser == null || currentUser.getRole() == Role.ADMIN);

        if (isAdmin) {
            JButton btnAdd = new JButton("Tambah Kelas");
            btnAdd.setFont(UiTheme.font(Font.BOLD, 13f));
            btnAdd.setForeground(Color.WHITE);
            btnAdd.setBackground(UiTheme.PRIMARY);
            btnAdd.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #4353FF; hoverBackground: #3444F2");
            btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnAdd.setIcon(UiTheme.icon("add", 18, Color.WHITE));
            btnAdd.setIconTextGap(8);
            btnAdd.setPreferredSize(new Dimension(145, 40));
            btnAdd.addActionListener(e -> showClassDialog(null));
            topHeader.add(btnAdd, BorderLayout.EAST);
        }

        add(topHeader, BorderLayout.NORTH);

        // 2. Card Container
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Toolbar
        JPanel toolbar = new JPanel(new BorderLayout());
        toolbar.setOpaque(false);

        JLabel hint = new JLabel("Daftar rombel aktif SMK Tanjung Priok 2.");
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
            btnEdit.addActionListener(e -> editSelectedClass());

            JButton btnDelete = new JButton("Hapus");
            btnDelete.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnDelete.setPreferredSize(new Dimension(95, 36));
            btnDelete.setIcon(UiTheme.icon("delete", 16, UiTheme.ON_SURFACE));
            btnDelete.setIconTextGap(6);
            btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnDelete.addActionListener(e -> deleteSelectedClass());

            actionBox.add(btnEdit);
            actionBox.add(btnDelete);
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
        String[] columns = {"No", "Tingkat", "Program Keahlian (Jurusan)", "Nama Rombel / Kelas", "Wali Kelas Penanggung Jawab"};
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

        tblClass = new JTable(tableModel);
        UiTheme.styleTable(tblClass);
        tblClass.setAutoCreateRowSorter(true);

        tblClass.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblClass.getColumnModel().getColumn(1).setPreferredWidth(80);
        tblClass.getColumnModel().getColumn(2).setPreferredWidth(250);
        tblClass.getColumnModel().getColumn(3).setPreferredWidth(160);
        tblClass.getColumnModel().getColumn(4).setPreferredWidth(260);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        tblClass.getColumnModel().getColumn(0).setCellRenderer(center);
        tblClass.getColumnModel().getColumn(1).setCellRenderer(center);

        tblClass.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2 && isAdmin) editSelectedClass();
            }
        });

        JScrollPane scrollPane = new JScrollPane(tblClass);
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
        currentClassList = masterDataService.getAllClasses();
        tableModel.setRowCount(0);
        int no = 1;
        for (ClassRoom cr : currentClassList) {
            tableModel.addRow(new Object[]{
                    no++,
                    cr.getGradeLevel(),
                    cr.getDepartmentCode() + " - " + cr.getDepartmentName(),
                    cr.getClassName(),
                    cr.getHomeroomTeacherName() != null ? cr.getHomeroomTeacherName() : "Belum Ditentukan"
            });
        }
        lblCount.setText("Total rombongan belajar aktif: " + currentClassList.size() + " kelas.");
    }

    private void showClassDialog(ClassRoom cr) {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        ClassRoomFormDialog dialog = new ClassRoomFormDialog(parent, cr, masterDataService, teacherService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void editSelectedClass() {
        int row = tblClass.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih kelas yang ingin diubah terlebih dahulu.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblClass.convertRowIndexToModel(row);
        showClassDialog(currentClassList.get(modelRow));
    }

    private void deleteSelectedClass() {
        int row = tblClass.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih kelas yang ingin dihapus terlebih dahulu.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblClass.convertRowIndexToModel(row);
        ClassRoom cr = currentClassList.get(modelRow);
        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus rombel kelas:\n" + cr.getClassName() + "?",
                "Konfirmasi Hapus", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                masterDataService.deleteClass(cr.getId());
                JOptionPane.showMessageDialog(this, "Data kelas berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Gagal menghapus kelas: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
