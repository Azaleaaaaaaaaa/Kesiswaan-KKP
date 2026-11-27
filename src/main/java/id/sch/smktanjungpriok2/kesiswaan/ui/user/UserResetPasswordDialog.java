package id.sch.smktanjungpriok2.kesiswaan.ui.user;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.model.User;
import id.sch.smktanjungpriok2.kesiswaan.service.UserService;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class UserResetPasswordDialog extends JDialog {

    private final User user;
    private final UserService userService;
    private boolean saved = false;

    private JPasswordField txtNewPassword;
    private JLabel lblError;

    public UserResetPasswordDialog(Frame parent, User user, UserService userService) {
        super(parent, "Reset Kata Sandi Akun", true);
        this.user = user;
        this.userService = userService;

        initComponents();
    }

    private void initComponents() {
        setSize(420, 290);
        setResizable(false);
        setLocationRelativeTo(getParent());

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(Color.WHITE);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        header.setBorder(new EmptyBorder(14, 18, 14, 18));

        JLabel title = new JLabel("Reset Sandi: " + user.getDisplayName() + " (" + user.getUsername() + ")");
        title.setFont(UiTheme.font(Font.BOLD, 15f));
        title.setForeground(UiTheme.ON_SURFACE);
        title.setIcon(UiTheme.icon("lock", 20, UiTheme.PRIMARY));
        title.setIconTextGap(8);
        header.add(title, BorderLayout.CENTER);
        root.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel(new GridLayout(4, 1, 0, 6));
        form.setOpaque(false);
        form.setBorder(new EmptyBorder(18, 20, 18, 20));

        JLabel lbl = new JLabel("Masukkan Kata Sandi Baru (Min. 6 Karakter):");
        lbl.setFont(UiTheme.font(Font.BOLD, 12f));
        form.add(lbl);

        txtNewPassword = new JPasswordField();
        txtNewPassword.setFont(UiTheme.font(Font.PLAIN, 13f));
        txtNewPassword.putClientProperty(FlatClientProperties.STYLE, "arc: 8; background: #F8FAFC; showRevealButton: true");
        form.add(txtNewPassword);

        lblError = new JLabel(" ");
        lblError.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblError.setForeground(UiTheme.COLOR_ERROR);
        form.add(lblError);

        root.add(form, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        footer.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        footer.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER));

        JButton btnCancel = new JButton("Batal");
        btnCancel.setFont(UiTheme.font(Font.PLAIN, 12.5f));
        btnCancel.addActionListener(e -> dispose());

        JButton btnSave = new JButton("Simpan Kata Sandi");
        btnSave.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnSave.setForeground(Color.WHITE);
        btnSave.setBackground(UiTheme.PRIMARY);
        btnSave.putClientProperty(FlatClientProperties.STYLE, "arc: 999; background: #4353FF");
        btnSave.addActionListener(e -> handleSave());

        footer.add(btnCancel);
        footer.add(btnSave);
        root.add(footer, BorderLayout.SOUTH);

        setContentPane(root);
    }

    private void handleSave() {
        try {
            String newPass = new String(txtNewPassword.getPassword());
            userService.resetPassword(user.getId(), newPass);
            saved = true;
            JOptionPane.showMessageDialog(this, "Kata sandi untuk akun '" + user.getDisplayName() + "' (" + user.getUsername() + ") berhasil diubah.",
                    "Sukses", JOptionPane.INFORMATION_MESSAGE);
            dispose();
        } catch (Exception ex) {
            lblError.setText(ex.getMessage());
        }
    }

    public boolean isSaved() {
        return saved;
    }
}
