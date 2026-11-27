package id.sch.smktanjungpriok2.kesiswaan;

import com.formdev.flatlaf.FlatLightLaf;
import id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig;
import id.sch.smktanjungpriok2.kesiswaan.ui.auth.LoginForm;

import javax.swing.*;
import java.awt.*;
import java.util.logging.Level;
import java.util.logging.Logger;

public class Main {

    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());

    public static void main(String[] args) {
        // 1. Inisialisasi Look and Feel FlatLaf Modern
        try {
            FlatLightLaf.setup();
            id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme.registerFonts();
            UIManager.put("defaultFont",
                    id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme.font(java.awt.Font.PLAIN, 13));
            UIManager.put("Button.arc", 8);
            UIManager.put("Component.arc", 8);
            UIManager.put("ProgressBar.arc", 8);
            UIManager.put("TextComponent.arc", 8);
        } catch (Exception ex) {
            LOGGER.log(Level.WARNING, "Gagal memuat tema FlatLaf: " + ex.getMessage());
        }

        // 2. Inisialisasi Basis Data SQLite & Skema Awal
        try {
            DatabaseConfig.ensureDatabaseInitialized();
            LOGGER.info("Inisialisasi basis data SQLite kesiswaan.db berhasil.");
        } catch (Exception ex) {
            LOGGER.log(Level.SEVERE, "Kesalahan saat inisialisasi basis data: " + ex.getMessage(), ex);
            JOptionPane.showMessageDialog(null,
                    "Gagal menghubungkan ke database SQLite:\n" + ex.getMessage(),
                    "Kesalahan Database",
                    JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        // 3. Tampilkan Form Login pada Swing EDT
        SwingUtilities.invokeLater(() -> {
            LoginForm loginForm = new LoginForm();
            loginForm.setVisible(true);
        });
    }
}
