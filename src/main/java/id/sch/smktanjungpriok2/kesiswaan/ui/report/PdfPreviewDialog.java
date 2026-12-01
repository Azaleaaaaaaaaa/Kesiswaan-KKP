package id.sch.smktanjungpriok2.kesiswaan.ui.report;

import com.formdev.flatlaf.FlatClientProperties;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.RoundedPanel;
import id.sch.smktanjungpriok2.kesiswaan.ui.component.UiTheme;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.rendering.ImageType;
import org.apache.pdfbox.rendering.PDFRenderer;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Dialog Pratinjau Halaman PDF Asli (WYSIWYG Print Preview) menggunakan Apache
 * PDFBox.
 * Merender setiap halaman dokumen PDF resmi (lengkap dengan kop surat SMK
 * Tanjung Priok 2,
 * orientasi kertas A4 Portrait/Landscape, tabel, dan blok tanda tangan) sebelum
 * diunduh.
 */
public class PdfPreviewDialog extends JDialog {

    @FunctionalInterface
    public interface FileExporter {
        void exportToFile(File targetFile) throws Exception;
    }

    private static final Color VIEWER_CANVAS_BG = UiTheme.hex("#1E293B");
    private static final float BASE_DPI = 130f;
    private static final int[] ZOOM_LEVELS = { 50, 75, 100, 125, 150, 175 };

    private final String documentTitle;
    private final String defaultFileName;
    private final File previewPdfFile;
    private final FileExporter excelExporter;
    private final boolean preferPdf;
    private final boolean deleteTempOnClose;

    private int zoomIndex = 2; // Default 100%
    private int currentPageIndex = 0;
    private int totalPages = 0;
    private boolean suppressScrollSync = false;

    private final List<JPanel> pageWrappers = new ArrayList<>();

    private JLabel lblPageBadge;
    private JLabel lblPageIndicator;
    private JButton btnPrevPage;
    private JButton btnNextPage;
    private JButton btnZoomOut;
    private JButton btnZoomIn;
    private JButton btnZoomReset;
    private JLabel lblZoomPercent;
    private JPanel pagesContainer;
    private JScrollPane scrollPane;

    public PdfPreviewDialog(Window owner,
            String documentTitle,
            String defaultFileName,
            File previewPdfFile,
            FileExporter excelExporter,
            boolean preferPdf,
            boolean deleteTempOnClose) {
        super(owner, "Pratinjau Dokumen - " + (documentTitle != null ? documentTitle : "PDF"),
                ModalityType.APPLICATION_MODAL);
        this.documentTitle = documentTitle != null ? documentTitle : "Pratinjau Dokumen ";
        this.defaultFileName = defaultFileName != null ? defaultFileName : "Laporan_Kesiswaan";
        this.previewPdfFile = previewPdfFile;
        this.excelExporter = excelExporter;
        this.preferPdf = preferPdf;
        this.deleteTempOnClose = deleteTempOnClose;

        initComponents();
        registerShortcutsAndCleanup();
        loadPagesSynchronously();
    }

    /**
     * Membuat berkas PDF sementara dari generator resmi, merendernya ke dalam
     * dialog pratinjau WYSIWYG, dan menghapus berkas sementara otomatis saat
     * ditutup.
     */
    public static void showPreview(Component parent,
            String documentTitle,
            String defaultFileName,
            FileExporter pdfGenerator,
            FileExporter excelExporter,
            boolean preferPdf) {
        Window owner = parent != null ? SwingUtilities.getWindowAncestor(parent) : null;
        if (owner == null && parent instanceof Window w) {
            owner = w;
        }

        Cursor oldCursor = parent != null ? parent.getCursor() : null;
        if (parent != null) {
            parent.setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        }

        File tempPdf = null;
        try {
            tempPdf = Files.createTempFile("kkp_pdf_preview_", ".pdf").toFile();
            tempPdf.deleteOnExit();
            pdfGenerator.exportToFile(tempPdf);
        } catch (Exception ex) {
            if (parent != null && oldCursor != null) {
                parent.setCursor(oldCursor);
            }
            if (tempPdf != null) {
                try {
                    Files.deleteIfExists(tempPdf.toPath());
                } catch (IOException ignored) {
                }
            }
            JOptionPane.showMessageDialog(
                    parent,
                    "Gagal menyiapkan pratinjau dokumen PDF: " + ex.getMessage(),
                    "Kesalahan Pratinjau",
                    JOptionPane.ERROR_MESSAGE);
            return;
        } finally {
            if (parent != null && oldCursor != null) {
                parent.setCursor(oldCursor);
            }
        }

        PdfPreviewDialog dialog = new PdfPreviewDialog(
                owner,
                documentTitle,
                defaultFileName,
                tempPdf,
                excelExporter,
                preferPdf,
                true);
        dialog.setVisible(true);
    }

    /**
     * Merender seluruh halaman berkas PDF menjadi daftar {@link BufferedImage}
     * tajam,
     * lalu langsung menutup {@link PDDocument} agar tidak mengunci berkas di
     * Windows.
     */
    public static List<BufferedImage> renderPdfPages(File pdfFile, float dpi) throws IOException {
        if (pdfFile == null || !pdfFile.exists()) {
            return Collections.emptyList();
        }
        List<BufferedImage> images = new ArrayList<>();
        try (PDDocument document = PDDocument.load(pdfFile)) {
            PDFRenderer renderer = new PDFRenderer(document);
            int count = document.getNumberOfPages();
            for (int i = 0; i < count; i++) {
                BufferedImage img = renderer.renderImageWithDPI(i, dpi, ImageType.RGB);
                images.add(img);
            }
        }
        return images;
    }

    private void initComponents() {
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(VIEWER_CANVAS_BG);

        // 1. Top Toolbar (Judul + Navigasi Halaman + Zoom)
        add(createTopToolbar(), BorderLayout.NORTH);

        // 2. Center PDF Paper Canvas
        pagesContainer = new JPanel();
        pagesContainer.setLayout(new BoxLayout(pagesContainer, BoxLayout.Y_AXIS));
        pagesContainer.setBackground(VIEWER_CANVAS_BG);
        pagesContainer.setBorder(new EmptyBorder(24, 28, 28, 28));

        scrollPane = new JScrollPane(pagesContainer);
        scrollPane.setBorder(null);
        scrollPane.getViewport().setBackground(VIEWER_CANVAS_BG);
        scrollPane.getVerticalScrollBar().setUnitIncrement(26);
        scrollPane.getHorizontalScrollBar().setUnitIncrement(20);
        scrollPane.getVerticalScrollBar().addAdjustmentListener(e -> syncCurrentPageFromScroll());

        add(scrollPane, BorderLayout.CENTER);

        // 3. Footer Aksi Unduh PDF / Unduh Excel / Tutup
        add(createFooterBar(), BorderLayout.SOUTH);

        setSize(1160, 760);
        setMinimumSize(new Dimension(880, 580));
        setResizable(true);
        setLocationRelativeTo(getOwner());
    }

    private JPanel createTopToolbar() {
        JPanel bar = new JPanel(new BorderLayout(16, 0));
        bar.setBackground(Color.WHITE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(12, 20, 12, 20)));

        // Kiri: Ikon + Judul Dokumen + Badge Halaman
        JPanel leftBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        leftBox.setOpaque(false);

        RoundedPanel iconBox = new RoundedPanel(new GridBagLayout(), 10, UiTheme.alpha(UiTheme.PRIMARY, 0.12), null);
        iconBox.setPreferredSize(new Dimension(38, 38));
        iconBox.add(new JLabel(UiTheme.icon("school", 20, UiTheme.PRIMARY)));
        leftBox.add(iconBox);

        JLabel lblTitle = new JLabel(documentTitle);
        lblTitle.setFont(UiTheme.font(Font.BOLD, 14.5f));
        lblTitle.setForeground(UiTheme.ON_SURFACE);
        leftBox.add(lblTitle);

        lblPageBadge = UiTheme.createBadge("Memuat...", UiTheme.PRIMARY, UiTheme.INDIGO_BG);
        leftBox.add(lblPageBadge);

        bar.add(leftBox, BorderLayout.WEST);

        // Kanan: Grup Navigasi Halaman & Kontrol Zoom
        JPanel controlsBox = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 2));
        controlsBox.setOpaque(false);

        btnPrevPage = createToolbarButton("◀", "Halaman Sebelumnya", 36);
        btnPrevPage.addActionListener(e -> goToPage(currentPageIndex - 1));

        lblPageIndicator = new JLabel("Hal. 1 / 1", SwingConstants.CENTER);
        lblPageIndicator.setFont(UiTheme.font(Font.BOLD, 12f));
        lblPageIndicator.setForeground(UiTheme.ON_SURFACE);
        lblPageIndicator.setPreferredSize(new Dimension(92, 32));

        btnNextPage = createToolbarButton("▶", "Halaman Berikutnya", 36);
        btnNextPage.addActionListener(e -> goToPage(currentPageIndex + 1));

        controlsBox.add(btnPrevPage);
        controlsBox.add(lblPageIndicator);
        controlsBox.add(btnNextPage);

        JSeparator sep = new JSeparator(SwingConstants.VERTICAL);
        sep.setPreferredSize(new Dimension(2, 24));
        controlsBox.add(sep);

        btnZoomOut = createToolbarButton("−", "Perkecil Tampilan (Ctrl + -)", 36);
        btnZoomOut.addActionListener(e -> changeZoom(-1));

        lblZoomPercent = new JLabel("100%", SwingConstants.CENTER);
        lblZoomPercent.setFont(UiTheme.font(Font.BOLD, 12f));
        lblZoomPercent.setForeground(UiTheme.PRIMARY);
        lblZoomPercent.setPreferredSize(new Dimension(54, 32));

        btnZoomIn = createToolbarButton("+", "Perbesar Tampilan (Ctrl + +)", 36);
        btnZoomIn.addActionListener(e -> changeZoom(1));

        btnZoomReset = createToolbarButton("Reset", "Kembalikan Ukuran 100% (Ctrl + 0)", 66);
        btnZoomReset.addActionListener(e -> resetZoom());

        controlsBox.add(btnZoomOut);
        controlsBox.add(lblZoomPercent);
        controlsBox.add(btnZoomIn);
        controlsBox.add(btnZoomReset);

        bar.add(controlsBox, BorderLayout.EAST);
        return bar;
    }

    private JButton createToolbarButton(String text, String tooltip, int width) {
        JButton b = new JButton(text);
        b.setFont(UiTheme.font(Font.BOLD, 12f));
        b.setForeground(UiTheme.ON_SURFACE);
        b.setBackground(UiTheme.SURFACE_CONTAINER_LOW);
        b.setPreferredSize(new Dimension(width, 32));
        b.setToolTipText(tooltip);
        b.setFocusPainted(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        b.putClientProperty(FlatClientProperties.STYLE, "arc: 8;");
        return b;
    }

    private JPanel createFooterBar() {
        JPanel footer = new JPanel(new BorderLayout(16, 0));
        footer.setBackground(Color.WHITE);
        footer.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UiTheme.CARD_BORDER),
                new EmptyBorder(12, 22, 12, 22)));

        JLabel lblHint = new JLabel("Pratinjau Laporan ");
        lblHint.setFont(UiTheme.font(Font.PLAIN, 12f));
        lblHint.setForeground(UiTheme.ON_SURFACE_VARIANT);
        lblHint.setIcon(UiTheme.icon("info", 15, UiTheme.ON_SURFACE_VARIANT));
        lblHint.setIconTextGap(6);
        footer.add(lblHint, BorderLayout.WEST);

        JPanel btnGroup = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        btnGroup.setOpaque(false);

        JButton btnClose = new JButton("Tutup / Ubah Filter");
        btnClose.setFont(UiTheme.font(Font.BOLD, 12f));
        btnClose.setForeground(UiTheme.ON_SURFACE);
        btnClose.setBackground(UiTheme.SURFACE_CONTAINER_HIGH);
        btnClose.setPreferredSize(new Dimension(155, 38));
        btnClose.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnClose.putClientProperty(FlatClientProperties.STYLE, "arc: 10;");
        btnClose.addActionListener(e -> dispose());
        btnGroup.add(btnClose);

        JButton btnExcel = null;
        if (excelExporter != null) {
            btnExcel = new JButton("Simpan Excel (.xlsx)");
            btnExcel.setFont(UiTheme.font(Font.BOLD, 12f));
            btnExcel.setForeground(Color.WHITE);
            btnExcel.setBackground(UiTheme.SUCCESS);
            btnExcel.setPreferredSize(new Dimension(170, 38));
            btnExcel.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            btnExcel.putClientProperty(FlatClientProperties.STYLE,
                    "arc: 10; background: #10B981; hoverBackground: #059669");
            btnExcel.addActionListener(e -> handleSaveExcel());
            btnGroup.add(btnExcel);
        }

        JButton btnPdf = new JButton("Simpan PDF (.pdf)");
        btnPdf.setFont(UiTheme.font(Font.BOLD, 12f));
        btnPdf.setForeground(Color.WHITE);
        btnPdf.setBackground(UiTheme.PRIMARY);
        btnPdf.setPreferredSize(new Dimension(190, 38));
        btnPdf.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnPdf.putClientProperty(FlatClientProperties.STYLE, "arc: 10; background: #4353FF; hoverBackground: #2333E7");
        btnPdf.addActionListener(e -> handleSavePdf());
        btnGroup.add(btnPdf);

        if (!preferPdf && btnExcel != null) {
            getRootPane().setDefaultButton(btnExcel);
        } else {
            getRootPane().setDefaultButton(btnPdf);
        }

        footer.add(btnGroup, BorderLayout.EAST);
        return footer;
    }

    private void registerShortcutsAndCleanup() {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosed(WindowEvent e) {
                cleanupTempFile();
            }
        });

        InputMap im = getRootPane().getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        ActionMap am = getRootPane().getActionMap();

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "closePreview");
        am.put("closePreview", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dispose();
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_EQUALS, KeyEvent.CTRL_DOWN_MASK), "zoomIn");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_ADD, KeyEvent.CTRL_DOWN_MASK), "zoomIn");
        am.put("zoomIn", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                changeZoom(1);
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_MINUS, KeyEvent.CTRL_DOWN_MASK), "zoomOut");
        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_SUBTRACT, KeyEvent.CTRL_DOWN_MASK), "zoomOut");
        am.put("zoomOut", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                changeZoom(-1);
            }
        });

        im.put(KeyStroke.getKeyStroke(KeyEvent.VK_0, KeyEvent.CTRL_DOWN_MASK), "zoomReset");
        am.put("zoomReset", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                resetZoom();
            }
        });
    }

    private void loadPagesSynchronously() {
        try {
            float dpi = BASE_DPI * (ZOOM_LEVELS[zoomIndex] / 100f);
            List<BufferedImage> images = renderPdfPages(previewPdfFile, dpi);
            displayRenderedPages(images);
        } catch (Exception ex) {
            showRenderError(ex.getMessage());
        }
    }

    private void rerenderPagesAsync() {
        final int targetZoomPercent = ZOOM_LEVELS[zoomIndex];
        final float dpi = BASE_DPI * (targetZoomPercent / 100f);
        lblZoomPercent.setText(targetZoomPercent + "%");
        btnZoomOut.setEnabled(zoomIndex > 0);
        btnZoomIn.setEnabled(zoomIndex < ZOOM_LEVELS.length - 1);

        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
        new SwingWorker<List<BufferedImage>, Void>() {
            @Override
            protected List<BufferedImage> doInBackground() throws Exception {
                return renderPdfPages(previewPdfFile, dpi);
            }

            @Override
            protected void done() {
                setCursor(Cursor.getDefaultCursor());
                try {
                    int keepPage = currentPageIndex;
                    displayRenderedPages(get());
                    goToPage(keepPage);
                } catch (Exception ex) {
                    showRenderError(ex.getMessage());
                }
            }
        }.execute();
    }

    private void displayRenderedPages(List<BufferedImage> images) {
        pagesContainer.removeAll();
        pageWrappers.clear();

        totalPages = images.size();
        lblPageBadge.setText(totalPages + " Halaman");
        lblZoomPercent.setText(ZOOM_LEVELS[zoomIndex] + "%");

        if (images.isEmpty()) {
            JLabel empty = new JLabel("Dokumen PDF tidak memiliki halaman untuk ditampilkan.", SwingConstants.CENTER);
            empty.setFont(UiTheme.font(Font.ITALIC, 13f));
            empty.setForeground(Color.LIGHT_GRAY);
            empty.setAlignmentX(Component.CENTER_ALIGNMENT);
            pagesContainer.add(empty);
            updateNavigationControls();
            pagesContainer.revalidate();
            pagesContainer.repaint();
            return;
        }

        for (int i = 0; i < images.size(); i++) {
            BufferedImage img = images.get(i);
            JPanel pageBlock = new JPanel();
            pageBlock.setLayout(new BoxLayout(pageBlock, BoxLayout.Y_AXIS));
            pageBlock.setOpaque(false);
            pageBlock.setAlignmentX(Component.CENTER_ALIGNMENT);

            PaperSheetPanel sheet = new PaperSheetPanel(img);
            sheet.setAlignmentX(Component.CENTER_ALIGNMENT);
            pageBlock.add(sheet);

            JLabel pageCaption = new JLabel("Halaman " + (i + 1) + " dari " + totalPages, SwingConstants.CENTER);
            pageCaption.setFont(UiTheme.font(Font.PLAIN, 11.5f));
            pageCaption.setForeground(UiTheme.hex("#CBD5E1"));
            pageCaption.setBorder(new EmptyBorder(6, 0, 18, 0));
            pageCaption.setAlignmentX(Component.CENTER_ALIGNMENT);
            pageBlock.add(pageCaption);

            pageWrappers.add(pageBlock);
            pagesContainer.add(pageBlock);
        }

        currentPageIndex = 0;
        updateNavigationControls();
        pagesContainer.revalidate();
        pagesContainer.repaint();
        SwingUtilities.invokeLater(() -> scrollPane.getVerticalScrollBar().setValue(0));
    }

    private void showRenderError(String message) {
        pagesContainer.removeAll();
        JLabel err = new JLabel("Gagal merender halaman PDF: " + message, SwingConstants.CENTER);
        err.setFont(UiTheme.font(Font.BOLD, 13f));
        err.setForeground(UiTheme.hex("#FCA5A5"));
        err.setAlignmentX(Component.CENTER_ALIGNMENT);
        pagesContainer.add(err);
        pagesContainer.revalidate();
        pagesContainer.repaint();
    }

    private void changeZoom(int delta) {
        int nextIdx = zoomIndex + delta;
        if (nextIdx < 0 || nextIdx >= ZOOM_LEVELS.length) {
            return;
        }
        zoomIndex = nextIdx;
        rerenderPagesAsync();
    }

    private void resetZoom() {
        if (zoomIndex == 2) {
            return;
        }
        zoomIndex = 2;
        rerenderPagesAsync();
    }

    private void goToPage(int targetIdx) {
        if (pageWrappers.isEmpty()) {
            return;
        }
        int clamped = Math.max(0, Math.min(targetIdx, pageWrappers.size() - 1));
        currentPageIndex = clamped;
        updateNavigationControls();

        JPanel targetPanel = pageWrappers.get(clamped);
        suppressScrollSync = true;
        SwingUtilities.invokeLater(() -> {
            Point p = targetPanel.getLocation();
            scrollPane.getViewport().setViewPosition(new Point(0, Math.max(0, p.y - 8)));
            suppressScrollSync = false;
        });
    }

    private void syncCurrentPageFromScroll() {
        if (suppressScrollSync || pageWrappers.isEmpty()) {
            return;
        }
        int viewCenterY = scrollPane.getViewport().getViewPosition().y + (scrollPane.getViewport().getHeight() / 3);
        int detected = 0;
        for (int i = 0; i < pageWrappers.size(); i++) {
            JPanel p = pageWrappers.get(i);
            if (viewCenterY >= p.getY()) {
                detected = i;
            } else {
                break;
            }
        }
        if (detected != currentPageIndex) {
            currentPageIndex = detected;
            updateNavigationControls();
        }
    }

    private void updateNavigationControls() {
        if (totalPages <= 0) {
            lblPageIndicator.setText("Hal. 0 / 0");
            btnPrevPage.setEnabled(false);
            btnNextPage.setEnabled(false);
        } else {
            lblPageIndicator.setText("Hal. " + (currentPageIndex + 1) + " / " + totalPages);
            btnPrevPage.setEnabled(currentPageIndex > 0);
            btnNextPage.setEnabled(currentPageIndex < totalPages - 1);
        }
        btnZoomOut.setEnabled(zoomIndex > 0);
        btnZoomIn.setEnabled(zoomIndex < ZOOM_LEVELS.length - 1);
    }

    private void handleSavePdf() {
        File target = chooseSaveTarget("pdf", "Simpan Laporan Resmi PDF", "Dokumen PDF (*.pdf)");
        if (target == null) {
            return;
        }
        try {
            Files.copy(previewPdfFile.toPath(), target.toPath(), StandardCopyOption.REPLACE_EXISTING);
            promptOpenSavedFile(target);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan berkas PDF: " + ex.getMessage(),
                    "Kesalahan Simpan PDF",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private void handleSaveExcel() {
        if (excelExporter == null) {
            return;
        }
        File target = chooseSaveTarget("xlsx", "Simpan Laporan Excel (.xlsx)", "Microsoft Excel (*.xlsx)");
        if (target == null) {
            return;
        }
        try {
            excelExporter.exportToFile(target);
            promptOpenSavedFile(target);
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Gagal menyimpan berkas Excel: " + ex.getMessage(),
                    "Kesalahan Simpan Excel",
                    JOptionPane.ERROR_MESSAGE);
        }
    }

    private File chooseSaveTarget(String ext, String dialogTitle, String filterDesc) {
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle(dialogTitle);
        chooser.setFileFilter(new FileNameExtensionFilter(filterDesc, ext));
        chooser.setSelectedFile(new File(defaultFileName + "." + ext));

        if (chooser.showSaveDialog(this) != JFileChooser.APPROVE_OPTION) {
            return null;
        }
        File f = chooser.getSelectedFile();
        if (!f.getName().toLowerCase().endsWith("." + ext)) {
            f = new File(f.getParentFile(), f.getName() + "." + ext);
        }
        return f;
    }

    private void promptOpenSavedFile(File file) {
        int res = JOptionPane.showConfirmDialog(
                this,
                "Berkas laporan berhasil disimpan:\n" + file.getAbsolutePath() + "\n\nBuka berkas sekarang?",
                "Unduh Laporan Berhasil",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE);
        if (res == JOptionPane.YES_OPTION && Desktop.isDesktopSupported()) {
            try {
                Desktop.getDesktop().open(file);
            } catch (Exception ignored) {
            }
        }
    }

    @Override
    public void dispose() {
        super.dispose();
        cleanupTempFile();
    }

    private void cleanupTempFile() {
        if (deleteTempOnClose && previewPdfFile != null && previewPdfFile.exists()) {
            try {
                Files.deleteIfExists(previewPdfFile.toPath());
            } catch (IOException ignored) {
            }
        }
    }

    /** Untuk kebutuhan unit test otomatis. */
    public int getTotalPages() {
        return totalPages;
    }

    /**
     * Panel lembar kertas putih dengan efek drop-shadow realistis di atas kanvas
     * gelap.
     */
    private static class PaperSheetPanel extends JPanel {
        private static final int SHADOW_PADDING = 10;
        private final BufferedImage pageImage;

        PaperSheetPanel(BufferedImage pageImage) {
            this.pageImage = pageImage;
            setOpaque(false);
            Dimension size = new Dimension(
                    pageImage.getWidth() + SHADOW_PADDING * 2,
                    pageImage.getHeight() + SHADOW_PADDING * 2);
            setPreferredSize(size);
            setMaximumSize(size);
            setMinimumSize(size);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);

            int w = pageImage.getWidth();
            int h = pageImage.getHeight();
            int x = SHADOW_PADDING;
            int y = SHADOW_PADDING;

            // Efek bayangan lembut bertingkat di belakang kertas
            for (int i = 6; i >= 1; i--) {
                g2.setColor(new Color(0, 0, 0, 14));
                g2.fillRoundRect(x - i + 2, y - i + 4, w + i * 2, h + i * 2, 6, 6);
            }

            // Gambar lembar PDF asli
            g2.setColor(Color.WHITE);
            g2.fillRect(x, y, w, h);
            g2.drawImage(pageImage, x, y, w, h, null);

            // Garis tepi halus kertas
            g2.setColor(new Color(15, 23, 42, 60));
            g2.drawRect(x, y, w - 1, h - 1);

            g2.dispose();
        }
    }
}
