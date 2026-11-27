package id.sch.smktanjungpriok2.kesiswaan.ui.user;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.config.AppSession;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class UserPanel extends JPanel {

    private final UserService userService;

    private JTextField txtSearch;
    private JComboBox<String> cbRoleFilter;
    private JComboBox<String> cbStatusFilter;
    private JTable tblUser;
    private DefaultTableModel tableModel;
    private JLabel lblCount;
    private List<User> currentUserList = new ArrayList<>();

    public UserPanel() {
        this.userService = new UserService();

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

        User currentUser = AppSession.getCurrentUser();
        boolean isAdmin = (currentUser != null && currentUser.getRole() == Role.ADMIN);

        JLabel lblTitle = new JLabel("Manajemen Akun Pengguna");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 22f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSubtitle = new JLabel(isAdmin
                ? "Pengelolaan kredensial login, peran hak akses, reset kata sandi, dan status akun."
                : "Supervisi dan audit direktori akun pengguna serta peran hak akses sistem.");
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 13f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        titleBlock.add(lblTitle);
        titleBlock.add(lblSubtitle);
        topHeader.add(titleBlock, BorderLayout.WEST);

        if (isAdmin) {
            JButton btnAdd = new JButton("Tambah Akun");
            btnAdd.setFont(UiTheme.font(Font.BOLD, 13f));
            btnAdd.setForeground(Color.WHITE);
            btnAdd.setBackground(UiTheme.PRIMARY);
            btnAdd.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #4353FF; hoverBackground: #3444F2");
            btnAdd.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnAdd.setIcon(UiTheme.icon("add", 18, Color.WHITE));
            btnAdd.setIconTextGap(8);
            btnAdd.setPreferredSize(new Dimension(145, 40));
            btnAdd.addActionListener(e -> showAddUserDialog());
            topHeader.add(btnAdd, BorderLayout.EAST);
        }

        add(topHeader, BorderLayout.NORTH);

        // 2. Card Container
        RoundedPanel card = new RoundedPanel(new BorderLayout(0, 14), 16, UiTheme.SURFACE_CARD, UiTheme.CARD_BORDER);
        card.setBorder(new EmptyBorder(16, 18, 16, 18));

        // Toolbar: 2 Baris Terpisah (Pencarian & Aksi) agar tidak tumpang tindih
        JPanel toolbar = new JPanel(new GridLayout(2, 1, 0, 10));
        toolbar.setOpaque(false);

        // Baris 1: Pencarian dan Filter
        JPanel rowFilter = new JPanel(new BorderLayout(10, 0));
        rowFilter.setOpaque(false);

        JPanel searchBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchBox.setOpaque(false);

        txtSearch = new JTextField();
        txtSearch.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        txtSearch.setPreferredSize(new Dimension(230, 36));
        txtSearch.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Cari nama / ID login...");
        txtSearch.putClientProperty(FlatClientProperties.TEXT_FIELD_LEADING_ICON, UiTheme.icon("search", 18, UiTheme.OUTLINE));
        txtSearch.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #F8FAFC; showClearButton: true");
        txtSearch.addActionListener(e -> refreshData());

        cbRoleFilter = new JComboBox<>(new String[]{"SEMUA ROLE", "ADMIN", "KEPALA_SEKOLAH", "GURU", "GURU_PIKET", "WALI_KELAS", "GURU_BK", "SISWA"});
        cbRoleFilter.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbRoleFilter.setPreferredSize(new Dimension(140, 36));
        cbRoleFilter.addActionListener(e -> refreshData());

        cbStatusFilter = new JComboBox<>(new String[]{"SEMUA STATUS", "AKTIF", "NONAKTIF"});
        cbStatusFilter.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbStatusFilter.setPreferredSize(new Dimension(135, 36));
        cbStatusFilter.addActionListener(e -> refreshData());

        searchBox.add(txtSearch);
        searchBox.add(cbRoleFilter);
        searchBox.add(cbStatusFilter);
        rowFilter.add(searchBox, BorderLayout.WEST);

        JButton btnRefresh = new JButton("Segarkan");
        btnRefresh.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        btnRefresh.setIcon(UiTheme.icon("refresh", 16, UiTheme.ON_SURFACE));
        btnRefresh.setIconTextGap(6);
        btnRefresh.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnRefresh.addActionListener(e -> refreshData());
        rowFilter.add(btnRefresh, BorderLayout.EAST);

        toolbar.add(rowFilter);

        // Baris 2: Ringkasan Jumlah Baris (Kiri) dan Tombol Aksi (Kanan)
        JPanel rowActions = new JPanel(new BorderLayout(10, 0));
        rowActions.setOpaque(false);

        lblCount = new JLabel("Memuat data akun...");
        lblCount.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblCount.setForeground(UiTheme.ON_SURFACE_VARIANT);
        rowActions.add(lblCount, BorderLayout.WEST);

        JPanel actionBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionBox.setOpaque(false);

        if (isAdmin) {
            JButton btnChangeRole = new JButton("Ubah Peran");
            btnChangeRole.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnChangeRole.setIcon(UiTheme.icon("badge", 16, UiTheme.PRIMARY));
            btnChangeRole.setIconTextGap(6);
            btnChangeRole.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnChangeRole.addActionListener(e -> changeSelectedRole());

            JButton btnResetPass = new JButton("Reset Sandi");
            btnResetPass.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnResetPass.setIcon(UiTheme.icon("lock", 16, UiTheme.ON_SURFACE));
            btnResetPass.setIconTextGap(6);
            btnResetPass.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnResetPass.addActionListener(e -> resetSelectedPassword());

            JButton btnToggleStatus = new JButton("Ubah Status");
            btnToggleStatus.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnToggleStatus.setIcon(UiTheme.icon("check_circle", 16, UiTheme.ON_SURFACE));
            btnToggleStatus.setIconTextGap(6);
            btnToggleStatus.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnToggleStatus.addActionListener(e -> toggleSelectedStatus());

            JButton btnDelete = new JButton("Hapus");
            btnDelete.setFont(UiTheme.font(Font.PLAIN, 12.5f));
            btnDelete.setIcon(UiTheme.icon("delete", 16, UiTheme.ON_SURFACE));
            btnDelete.setIconTextGap(6);
            btnDelete.setCursor(new Cursor(Cursor.HAND_CURSOR));
            btnDelete.addActionListener(e -> deleteSelectedUser());

            actionBox.add(btnChangeRole);
            actionBox.add(btnResetPass);
            actionBox.add(btnToggleStatus);
            actionBox.add(btnDelete);
        } else {
            JLabel lblAudit = new JLabel("Mode Supervisi Eksekutif (Read-Only) • Modifikasi akun oleh Admin TU");
            lblAudit.setFont(UiTheme.font(Font.BOLD, 12f));
            lblAudit.setForeground(UiTheme.hex("#4F46E5"));
            lblAudit.setIcon(UiTheme.icon("verified_user", 16, UiTheme.hex("#4F46E5")));
            lblAudit.setIconTextGap(6);
            actionBox.add(lblAudit);
        }
        rowActions.add(actionBox, BorderLayout.EAST);

        toolbar.add(rowActions);

        card.add(toolbar, BorderLayout.NORTH);

        // 3. Table
        String[] columns = {"No", "ID", "ID Login (NIS/Email)", "Nama Pengguna (Display)", "Peran (Hak Akses)", "Status Akun", "Login Pertama?", "Dibuat Pada"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0 || columnIndex == 1) return Integer.class;
                return String.class;
            }
        };

        tblUser = new JTable(tableModel);
        UiTheme.styleTable(tblUser);
        tblUser.setAutoCreateRowSorter(true);

        tblUser.getColumnModel().getColumn(0).setPreferredWidth(45);  // No
        tblUser.getColumnModel().getColumn(1).setPreferredWidth(50);  // ID
        tblUser.getColumnModel().getColumn(2).setPreferredWidth(150); // ID Login
        tblUser.getColumnModel().getColumn(3).setPreferredWidth(190); // Nama Pengguna
        tblUser.getColumnModel().getColumn(4).setPreferredWidth(160); // Role
        tblUser.getColumnModel().getColumn(5).setPreferredWidth(110); // Status
        tblUser.getColumnModel().getColumn(6).setPreferredWidth(115); // First Login
        tblUser.getColumnModel().getColumn(7).setPreferredWidth(140); // Created At

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(SwingConstants.CENTER);
        tblUser.getColumnModel().getColumn(0).setCellRenderer(center);
        tblUser.getColumnModel().getColumn(1).setCellRenderer(center);
        tblUser.getColumnModel().getColumn(6).setCellRenderer(center);
        tblUser.getColumnModel().getColumn(7).setCellRenderer(center);

        // Flyweight Badge Renderers untuk Role dan Status
        UiTheme.BadgeCellRenderer badgeRenderer = new UiTheme.BadgeCellRenderer();
        tblUser.getColumnModel().getColumn(4).setCellRenderer(badgeRenderer);
        tblUser.getColumnModel().getColumn(5).setCellRenderer(badgeRenderer);

        JScrollPane scrollPane = new JScrollPane(tblUser);
        scrollPane.setBorder(BorderFactory.createLineBorder(UiTheme.CARD_BORDER, 1));
        card.add(scrollPane, BorderLayout.CENTER);

        add(card, BorderLayout.CENTER);
    }

    public void refreshData() {
        String keyword = txtSearch.getText().trim();
        String roleStr = (String) cbRoleFilter.getSelectedItem();
        String statusStr = (String) cbStatusFilter.getSelectedItem();

        currentUserList = userService.searchUsers(keyword, roleStr, statusStr);

        tableModel.setRowCount(0);
        int no = 1;
        DateTimeFormatter dtf = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

        for (User u : currentUserList) {
            String created = u.getCreatedAt() != null ? u.getCreatedAt().format(dtf) : "-";
            tableModel.addRow(new Object[]{
                    no++,
                    u.getId(),
                    u.getUsername(),
                    u.getDisplayName(),
                    u.getRole().getDisplayName(),
                    u.isActive() ? "AKTIF" : "NONAKTIF",
                    u.isFirstLogin() ? "Ya (Wajib Ubah)" : "Sudah Login",
                    created
            });
        }
        lblCount.setText("Total akun pengguna: " + currentUserList.size() + " akun.");
    }

    private void showAddUserDialog() {
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        UserFormDialog dialog = new UserFormDialog(parent, userService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void changeSelectedRole() {
        int row = tblUser.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih akun yang ingin diubah perannya.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblUser.convertRowIndexToModel(row);
        User u = currentUserList.get(modelRow);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        UserChangeRoleDialog dialog = new UserChangeRoleDialog(parent, u, userService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void resetSelectedPassword() {
        int row = tblUser.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih akun yang ingin di-reset kata sandinya.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblUser.convertRowIndexToModel(row);
        User u = currentUserList.get(modelRow);
        Frame parent = (Frame) SwingUtilities.getWindowAncestor(this);
        UserResetPasswordDialog dialog = new UserResetPasswordDialog(parent, u, userService);
        dialog.setVisible(true);
        if (dialog.isSaved()) {
            refreshData();
        }
    }

    private void toggleSelectedStatus() {
        int row = tblUser.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih akun yang ingin diubah statusnya.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblUser.convertRowIndexToModel(row);
        User u = currentUserList.get(modelRow);
        User me = AppSession.getCurrentUser();
        if (me != null && me.getId() == u.getId()) {
            JOptionPane.showMessageDialog(this, "Anda tidak dapat menonaktifkan akun Anda sendiri saat sedang aktif.",
                    "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String targetStatus = u.isActive() ? "NONAKTIF" : "AKTIF";
        int confirm = JOptionPane.showConfirmDialog(this,
                "Ubah status akun '" + u.getUsername() + "' menjadi " + targetStatus + "?",
                "Konfirmasi Status", JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            userService.toggleStatus(u.getId(), u.isActive());
            refreshData();
        }
    }

    private void deleteSelectedUser() {
        int row = tblUser.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this, "Silakan pilih akun yang ingin dihapus.",
                    "Pemberitahuan", JOptionPane.WARNING_MESSAGE);
            return;
        }
        int modelRow = tblUser.convertRowIndexToModel(row);
        User u = currentUserList.get(modelRow);
        User me = AppSession.getCurrentUser();
        int myId = me != null ? me.getId() : 0;

        int confirm = JOptionPane.showConfirmDialog(this,
                "Apakah Anda yakin ingin menghapus akun pengguna:\n" + u.getUsername() + " (" + u.getRole().getDisplayName() + ")?",
                "Konfirmasi Hapus Akun", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                userService.deleteUser(u.getId(), myId);
                JOptionPane.showMessageDialog(this, "Akun berhasil dihapus.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                refreshData();
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}
