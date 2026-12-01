package id.sch.smktanjungpriok2.kesiswaan.ui.discipline;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;

/**
 * Dialog pratinjau bukti foto pelanggaran siswa dalam ukuran penuh.
 */
public class PhotoViewerDialog extends JDialog {

    public PhotoViewerDialog(Window owner, String photoPath, String violationTitle) {
        super(owner, "Bukti Foto Pelanggaran - " + (violationTitle != null ? violationTitle : "SMK Tanjung Priok 2"), ModalityType.APPLICATION_MODAL);
        initComponents(photoPath, violationTitle);
    }

    private void initComponents(String photoPath, String violationTitle) {
        setLayout(new BorderLayout());
        getContentPane().setBackground(UiTheme.CANVAS_BG);

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.WHITE);
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(12, 20, 12, 20)
        ));

        JLabel lblTitle = new JLabel("Lampiran Bukti Foto Kejadian");
        lblTitle.setFont(UiTheme.font(Font.BOLD, 14f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);

        JLabel lblSubtitle = new JLabel(violationTitle != null ? violationTitle : "Dokumen visual penunjang tata tertib sekolah");
        lblSubtitle.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblSubtitle.setForeground(UiTheme.ON_SURFACE_VARIANT);

        JPanel titleBox = new JPanel(new GridLayout(2, 1, 0, 2));
        titleBox.setOpaque(false);
        titleBox.add(lblTitle);
        titleBox.add(lblSubtitle);
        headerPanel.add(titleBox, BorderLayout.WEST);

        add(headerPanel, BorderLayout.NORTH);

        // Center: Image Viewer
        JPanel imageContainer = new JPanel(new GridBagLayout());
        imageContainer.setBackground(UiTheme.hex("#0F172A")); // Dark theater background
        imageContainer.setBorder(new EmptyBorder(15, 15, 15, 15));

        JLabel lblImage = new JLabel();
        lblImage.setHorizontalAlignment(SwingConstants.CENTER);

        boolean loaded = false;
        if (photoPath != null && !photoPath.trim().isEmpty()) {
            try {
                File file = id.sch.smktanjungpriok2.kesiswaan.config.DatabaseConfig.resolveStoredFile(photoPath);
                if (file != null && file.exists() && file.isFile()) {
                    BufferedImage originalImage = ImageIO.read(file);
                    if (originalImage != null) {
                        int maxW = 750;
                        int maxH = 500;
                        int origW = originalImage.getWidth();
                        int origH = originalImage.getHeight();

                        double scale = Math.min((double) maxW / origW, (double) maxH / origH);
                        if (scale > 1.0) scale = 1.0;

                        int scaledW = (int) (origW * scale);
                        int scaledH = (int) (origH * scale);

                        Image scaledImg = originalImage.getScaledInstance(scaledW, scaledH, Image.SCALE_SMOOTH);
                        lblImage.setIcon(new ImageIcon(scaledImg));
                        loaded = true;
                    }
                }
            } catch (Exception e) {
                // fall through to error message
            }
        }

        if (!loaded) {
            lblImage.setText("Berkas foto tidak ditemukan atau tidak dapat dimuat: " + photoPath);
            lblImage.setForeground(Color.LIGHT_GRAY);
            lblImage.setFont(UiTheme.font(Font.ITALIC, 13f));
        }

        imageContainer.add(lblImage);
        JScrollPane scrollPane = new JScrollPane(imageContainer);
        scrollPane.setBorder(null);
        add(scrollPane, BorderLayout.CENTER);

        // Footer / Button Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 12));
        footerPanel.setBackground(Color.WHITE);
        footerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(0, 10, 0, 10)
        ));

        JButton btnClose = new JButton("Tutup");
        btnClose.setFont(UiTheme.font(Font.BOLD, 12.5f));
        btnClose.putClientProperty(FlatClientProperties.BUTTON_TYPE, FlatClientProperties.BUTTON_TYPE_BORDERLESS);
        btnClose.setBackground(UiTheme.PRIMARY);
        btnClose.setForeground(Color.WHITE);
        btnClose.setPreferredSize(new Dimension(100, 36));
        btnClose.addActionListener(e -> dispose());
        footerPanel.add(btnClose);

        add(footerPanel, BorderLayout.SOUTH);

        setSize(800, 620);
        setLocationRelativeTo(getOwner());
    }
}
