package id.sch.smktanjungpriok2.kesiswaan.ui.user;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.Role;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UserFormDialog extends JDialog {

    private final UserService userService;
    private boolean saved = false;

    private JTextField txtFullName;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JComboBox<RoleComboItem> cbRole;
    private JCheckBox chkActive;
    private JCheckBox chkFirstLogin;
    private JLabel lblError;

    public UserFormDialog(Frame parent, UserService userService) {
        super(parent, "Tambah Akun Pengguna Baru", true);
        this.userService = userService;

        initComponents();
    }

    private void initComponents() {
        setSize(500, 530);
        setResizable(false);
        setLocationRelativeTo(getParent());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        // Header
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        header.setBorder(new EmptyBorder(16, 20, 16, 20));

        JLabel title = new JLabel("Buat Akun Akses Sistem");
        title.setFont(UiTheme.font(Font.BOLD, 17f));
        title.setForeground(UiTheme.ON_SURFACE);
        title.setIcon(UiTheme.icon("account_circle", 22, UiTheme.PRIMARY));
        title.setIconTextGap(8);

        JLabel subtitle = new JLabel("Pendaftaran hak akses login staf, pengajar, atau siswa.");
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
        form.setBorder(new EmptyBorder(18, 24, 16, 24));

        GridBagConstraints c = new GridBagConstraints();
        c.fill = GridBagConstraints.HORIZONTAL;
        c.insets = new Insets(5, 4, 5, 4);
        c.weightx = 1.0;
        int row = 0;

        // 1. Nama Pengguna (Tampilan di Dashboard)
        txtFullName = createInput("Contoh: Ahmad Rizky Pratama / Drs. Budi Santoso");
        addField(form, c, row++, "Nama Pengguna (Tampilan di Dashboard & Info) *", txtFullName);

        // 2. ID Unik untuk Login
        txtUsername = createInput("Contoh: 212210045 (NIS) / NIP / email@smk.sch.id");
        addField(form, c, row++, "ID Unik untuk Login (NIS / NIP / Email) *", txtUsername);

        // 3. Password
        txtPassword = new JPasswordField();
        txtPassword.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        txtPassword.setPreferredSize(new Dimension(10, 36));
        txtPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #F8FAFC; showRevealButton: true");
        txtPassword.putClientProperty(FlatClientProperties.PLACEHOLDER_TEXT, "Minimal 6 karakter");
        addField(form, c, row++, "Kata Sandi Awal *", txtPassword);

        // 4. Role
        cbRole = new JComboBox<>();
        cbRole.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        for (Role r : Role.values()) {
            cbRole.addItem(new RoleComboItem(r, r.getDisplayName() + " (" + r.name() + ")"));
        }
        addField(form, c, row++, "Peran Pengguna (Hak Akses) *", cbRole);

        // Checkboxes
        JPanel checkPanel = new JPanel(new GridLayout(2, 1, 0, 6));
        checkPanel.setOpaque(false);

        chkActive = new JCheckBox("Akun Aktif (Dapat langsung digunakan untuk login)", true);
        chkActive.setFont(UiTheme.font(Font.PLAIN, 12f));

        chkFirstLogin = new JCheckBox("Wajib perbarui kata sandi pada saat sesi login pertama kali", true);
        chkFirstLogin.setFont(UiTheme.font(Font.PLAIN, 12f));

        checkPanel.add(chkActive);
        checkPanel.add(chkFirstLogin);

        c.gridy = row * 2;
        form.add(checkPanel, c);
        row++;

        // Error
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

        JButton btnSave = new JButton("Buat Akun");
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

    private void handleSave() {
        try {
            String fullName = txtFullName.getText().trim();
            String username = txtUsername.getText().trim();
            String password = new String(txtPassword.getPassword());
            RoleComboItem selectedRole = (RoleComboItem) cbRole.getSelectedItem();

            if (selectedRole == null) throw new IllegalArgumentException("Silakan pilih peran pengguna.");

            userService.createUser(username, fullName, password, selectedRole.role, chkFirstLogin.isSelected(), chkActive.isSelected());
            saved = true;
            JOptionPane.showMessageDialog(this, "Akun pengguna '" + fullName + "' (" + username + ") berhasil dibuat.", "Sukses", JOptionPane.INFORMATION_MESSAGE);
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
