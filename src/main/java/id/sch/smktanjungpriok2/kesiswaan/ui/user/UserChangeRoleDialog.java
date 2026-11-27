package id.sch.smktanjungpriok2.kesiswaan.ui.user;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.config.AppSession;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dialog modern untuk mengubah hak akses / peran pengguna (Role).
 */
public class UserChangeRoleDialog extends JDialog {

    private final User targetUser;
    private final UserService userService;
    private boolean saved = false;

    private JComboBox<RoleComboItem> cbRole;
    private JTextArea txtRoleDescription;
    private JLabel lblError;

    public UserChangeRoleDialog(Frame parent, User targetUser, UserService userService) {
        super(parent, "Ubah Peran Pengguna", true);
        this.targetUser = targetUser;
        this.userService = userService;

        setSize(480, 480);
        setResizable(false);
        setLocationRelativeTo(parent);

        initComponents();
    }

    private void initComponents() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // 1. Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Ubah Peran / Hak Akses");
        title.setFont(UiTheme.font(Font.BOLD, 17f));
        title.setForeground(UiTheme.ON_SURFACE);
        title.setIcon(UiTheme.icon("badge", 22, UiTheme.PRIMARY));
        title.setIconTextGap(8);

        JLabel subtitle = new JLabel("Sesuaikan penugasan dan batasan menu akun login.");
        subtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        subtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel headerText = new JPanel(new GridLayout(2, 1, 0, 4));
        headerText.setOpaque(false);
        headerText.add(title);
        headerText.add(subtitle);
        header.add(headerText, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        // 2. Form Body
        JPanel body = new JPanel(new BorderLayout(0, 14));
        body.setOpaque(false);
        body.setBorder(new EmptyBorder(16, 22, 16, 22));

        // Info Akun Ringkas
        JPanel infoCard = new JPanel(new GridLayout(3, 1, 0, 6));
        infoCard.setBackground(new Color(248, 250, 252));
        infoCard.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(226, 232, 240), 1),
                new EmptyBorder(12, 14, 12, 14)
        ));

        JLabel lblUsername = new JLabel("ID Login: " + targetUser.getUsername());
        lblUsername.setFont(UiTheme.font(Font.BOLD, 12.5f));
        lblUsername.setForeground(new Color(30, 41, 59));

        JLabel lblFullName = new JLabel("Nama Pengguna: " + targetUser.getFullName());
        lblFullName.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        lblFullName.setForeground(new Color(71, 85, 105));

        JLabel lblCurrentRole = new JLabel("Peran Saat Ini: " + targetUser.getRole().getDisplayName() + " (" + targetUser.getRole().name() + ")");
        lblCurrentRole.setFont(UiTheme.font(Font.BOLD, 12f));
        lblCurrentRole.setForeground(UiTheme.PRIMARY);

        infoCard.add(lblUsername);
        infoCard.add(lblFullName);
        infoCard.add(lblCurrentRole);
        body.add(infoCard, BorderLayout.NORTH);

        // Form Ganti Peran
        JPanel formSelect = new JPanel(new BorderLayout(0, 8));
        formSelect.setOpaque(false);

        JLabel lblSelect = new JLabel("Pilih Peran Baru:");
        lblSelect.setFont(UiTheme.font(Font.BOLD, 12.5f));
        lblSelect.setForeground(UiTheme.ON_SURFACE);
        formSelect.add(lblSelect, BorderLayout.NORTH);

        cbRole = new JComboBox<>();
        cbRole.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        cbRole.setPreferredSize(new Dimension(10, 36));

        RoleComboItem selectedItem = null;
        for (Role r : Role.values()) {
            RoleComboItem item = new RoleComboItem(r, r.getDisplayName() + " (" + r.name() + ")");
            cbRole.addItem(item);
            if (r == targetUser.getRole()) {
                selectedItem = item;
            }
        }
        if (selectedItem != null) {
            cbRole.setSelectedItem(selectedItem);
        }

        cbRole.addActionListener(e -> updateDescription());
        formSelect.add(cbRole, BorderLayout.CENTER);

        // Deskripsi Hak Akses
        txtRoleDescription = new JTextArea();
        txtRoleDescription.setEditable(false);
        txtRoleDescription.setLineWrap(true);
        txtRoleDescription.setWrapStyleWord(true);
        txtRoleDescription.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        txtRoleDescription.setBackground(new Color(241, 245, 249));
        txtRoleDescription.setForeground(new Color(51, 65, 85));
        txtRoleDescription.setBorder(new EmptyBorder(8, 10, 8, 10));
        txtRoleDescription.setPreferredSize(new Dimension(10, 75));
        formSelect.add(txtRoleDescription, BorderLayout.SOUTH);

        body.add(formSelect, BorderLayout.CENTER);

        // Error Label
        lblError = new JLabel(" ");
        lblError.setFont(UiTheme.font(Font.PLAIN, 11.5f));
        lblError.setForeground(UiTheme.COLOR_ERROR);
        body.add(lblError, BorderLayout.SOUTH);

        root.add(body, BorderLayout.CENTER);

        // 3. Footer Buttons
        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER));

        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton("Simpan Peran Baru");
        btnSave.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(UiTheme.PRIMARY);
        btnSave.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #4353FF; hoverBackground: #3444F2");
        btnSave.setIcon(UiTheme.icon("check_circle", 16, Color.WHITE));
        btnSave.addActionListener(e -> handleSave());

        footer.add(btnCancel);
        footer.add(btnSave);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
        updateDescription();
    }

    private void updateDescription() {
        RoleComboItem item = (RoleComboItem) cbRole.getSelectedItem();
        if (item == null) return;

        switch (item.role) {
            case GURU_PIKET -> txtRoleDescription.setText(
                    "Hak Akses GURU PIKET:\n"
                            + "• Input pelanggaran gerbang harian untuk seluruh siswa.\n"
                            + "• Melihat riwayat pelaporan pribadi di gerbang.\n"
                            + "• Tombol sanksi formal & surat panggilan dinonaktifkan."
            );
            case GURU -> txtRoleDescription.setText(
                    "Hak Akses GURU PENGAJAR:\n"
                            + "• Input catatan pelanggaran di kelas dengan identitas terkunci.\n"
                            + "• Hanya dapat melihat catatan pelanggaran yang dilaporkan sendiri.\n"
                            + "• Tombol sanksi & surat panggilan dinonaktifkan."
            );
            case WALI_KELAS -> txtRoleDescription.setText(
                    "Hak Akses WALI KELAS:\n"
                            + "• Kelola presensi & riwayat kedisiplinan siswa kelas binaannya.\n"
                            + "• Proses pembinaan & tindak lanjut pelanggaran kelas binaan."
            );
            case GURU_BK -> txtRoleDescription.setText(
                    "Hak Akses GURU BK:\n"
                            + "• Akses penuh layanan bimbingan & konseling, kotak aspirasi siswa.\n"
                            + "• Tindak lanjut sanksi seluruh siswa & cetak Surat Panggilan (SP)."
            );
            case ADMIN -> txtRoleDescription.setText(
                    "Hak Akses ADMINISTRATOR TU:\n"
                            + "• Akses penuh seluruh modul master data, akun pengguna, dan laporan eksekutif."
            );
            case KEPALA_SEKOLAH -> txtRoleDescription.setText(
                    "Hak Akses KEPALA SEKOLAH (Eksekutif):\n"
                            + "• Visibilitas 100% seluruh modul master data, presensi, kedisiplinan & BK, aspirasi, dan laporan.\n"
                            + "• Mode Read-Only (tanpa hak input/mutasi data operasional mentah).\n"
                            + "• Akses penuh cetak dokumen resmi ber-kop sekolah (PDF/Excel)."
            );
            case SISWA -> txtRoleDescription.setText(
                    "Hak Akses SISWA:\n"
                            + "• Portal mandiri siswa (jadwal, kartu presensi, riwayat poin, kotak aspirasi)."
            );
        }
    }

    private void handleSave() {
        try {
            RoleComboItem item = (RoleComboItem) cbRole.getSelectedItem();
            if (item == null) throw new IllegalArgumentException("Silakan pilih peran pengguna.");

            int currentAdminId = 0;
            if (AppSession.getCurrentUser() != null) {
                currentAdminId = AppSession.getCurrentUser().getId();
            }

            userService.updateRole(targetUser.getId(), item.role, currentAdminId);
            targetUser.setRole(item.role);
            saved = true;

            JOptionPane.showMessageDialog(this,
                    "Peran akun '" + targetUser.getFullName() + "' berhasil diubah menjadi: " + item.displayName,
                    "Peran Berhasil Diperbarui",
                    JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            lblError.setText(ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }

    private static class RoleComboItem {
        final Role role;
        final String displayName;

        RoleComboItem(Role role, String displayName) {
            this.role = role;
            this.displayName = displayName;
        }

        @Override
        public String toString() {
            return displayName;
        }
    }
}
