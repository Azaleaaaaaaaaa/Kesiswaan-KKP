
package id.sch.smktanjungpriok2.kesiswaan.ui.component;

import com.formdev.flatlaf.FlatClientProperties;
import com.formdev.flatlaf.extras.FlatSVGIcon;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.io.InputStream;
import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Token desain dan utilitas komponen antarmuka yang diselaraskan dengan spesifikasi:
 * "Design Reference/DESIGN.md" dan "Design Reference/app-styles.css".
 */
public final class UiTheme {

    private static final Logger LOGGER = Logger.getLogger(UiTheme.class.getName());

    // ===== Warna Utama (Design Reference / app-styles.css) =====
    public static final Color SIDEBAR_BG = hex("#0F174A");                  // Deep Midnight Navy
    public static final Color SIDEBAR_TEXT_MUTED = hex("#9AA5D4");          // Teks sidebar nonaktif
    public static final Color PRIMARY = hex("#4353FF");                     // Royal Cobalt / Electric Indigo
    public static final Color PRIMARY_CONTAINER = hex("#4353FF");           // Tombol utama
    public static final Color PRIMARY_DARK = hex("#2333E7");                // Hover / Active
    public static final Color TERTIARY = hex("#3341C6");
    public static final Color SECONDARY = hex("#535B90");
    public static final Color SECONDARY_FIXED = hex("#DFE0FF");
    public static final Color ON_TERTIARY_FIXED = hex("#000766");

    // ===== Latar & Kanvas =====
    public static final Color CANVAS_BG = hex("#EEF1FA");                   // Cool periwinkle canvas
    public static final Color SURFACE_CARD = hex("#FFFFFF");                // Elevated card
    public static final Color SURFACE_CONTAINER_LOWEST = hex("#FFFFFF");
    public static final Color SURFACE_CONTAINER_LOW = hex("#F0F3FC");
    public static final Color SURFACE_CONTAINER = hex("#EBEEF7");
    public static final Color SURFACE_CONTAINER_HIGH = hex("#E5E8F1");      // Status bar footer
    public static final Color SURFACE_CONTAINER_HIGHEST = hex("#DFE2EB");
    public static final Color CARD_BORDER = hex("#E2E7F5");                 // 1px stroke card outline

    // ===== Tipografi & Teks =====
    public static final Color ON_SURFACE = hex("#181C22");                  // Primary text
    public static final Color ON_SURFACE_VARIANT = hex("#454556");          // Secondary muted text
    public static final Color OUTLINE = hex("#757688");
    public static final Color OUTLINE_VARIANT = hex("#C5C5D9");

    // ===== Warna Semantik Fungsional =====
    public static final Color SUCCESS = hex("#10B981");                     // Emerald (Hadir / Aktif)
    public static final Color SUCCESS_BG = hex("#ECFDF5");
    public static final Color WARNING = hex("#F59E0B");                     // Amber (Izin / Sakit / SP1)
    public static final Color WARNING_BG = hex("#FFFBEB");
    public static final Color DANGER = hex("#EF4444");                      // Rose / Red (Alpa / Pelanggaran)
    public static final Color DANGER_BG = hex("#FEF2F2");
    public static final Color INFO = hex("#3B82F6");                        // Blue
    public static final Color INFO_BG = hex("#EFF6FF");
    public static final Color INDIGO = hex("#6366F1");
    public static final Color INDIGO_BG = hex("#EEF2FF");

    public static final Color COLOR_ERROR = DANGER;
    public static final Color EMERALD_400 = hex("#34D399");
    public static final Color EMERALD_500 = SUCCESS;

    // ===== Font =====
    private static final String FALLBACK_FAMILY = "Segoe UI";
    private static String fontFamily = null;

    private UiTheme() {
    }

    public static Color hex(String hex) {
        return Color.decode(hex);
    }

    public static Color alpha(Color c, double opacity) {
        return new Color(c.getRed(), c.getGreen(), c.getBlue(), (int) Math.round(255 * opacity));
    }

    public static synchronized void registerFonts() {
        if (fontFamily != null) return;
        try (InputStream is = UiTheme.class.getResourceAsStream("/fonts/PlusJakartaSans.ttf")) {
            if (is != null) {
                Font font = Font.createFont(Font.TRUETYPE_FONT, is);
                GraphicsEnvironment.getLocalGraphicsEnvironment().registerFont(font);
                fontFamily = font.getFamily();
                return;
            }
        } catch (Exception e) {
            LOGGER.log(Level.WARNING, "Gagal memuat font Plus Jakarta Sans, memakai fallback.", e);
        }
        fontFamily = FALLBACK_FAMILY;
    }

    public static Font font(int style, float size) {
        if (fontFamily == null) registerFonts();
        return new Font(fontFamily, style, Math.round(size)).deriveFont(size);
    }

    public static FlatSVGIcon icon(String name, int size, Color color) {
        FlatSVGIcon icon = new FlatSVGIcon("icons/" + name + ".svg", size, size);
        icon.setColorFilter(new FlatSVGIcon.ColorFilter(c -> color));
        return icon;
    }

    /**
     * Terapkan styling modern pada JTable:
     * Tinggi baris 38px, font Plus Jakarta Sans, alternating zebra stripes,
     * header berlatar lembut #F0F3FC dengan pembatas halus.
     */
    public static void styleTable(JTable table) {
        table.setRowHeight(38);
        table.setFont(font(Font.PLAIN, 12.5f));
        table.setForeground(ON_SURFACE);
        table.setSelectionBackground(hex("#E0E7FF"));
        table.setSelectionForeground(ON_SURFACE);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(hex("#F1F5F9"));
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setFillsViewportHeight(true);

        // Header Styling - pertahankan default renderer bawaan FlatLaf agar panah sorting tampil lancar
        JTableHeader header = table.getTableHeader();
        header.setFont(font(Font.BOLD, 12f));
        header.setForeground(ON_SURFACE);
        header.setBackground(SURFACE_CONTAINER_LOW);
        header.setPreferredSize(new Dimension(10, 38));
        header.setReorderingAllowed(false);

        // Alternating row renderer
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object val, boolean isSel, boolean hasFocus, int r, int c) {
                JLabel l = (JLabel) super.getTableCellRendererComponent(tbl, val, isSel, hasFocus, r, c);
                l.setFont(font(Font.PLAIN, 12.5f));
                l.setBorder(new EmptyBorder(0, 12, 0, 12));
                if (!isSel) {
                    l.setBackground(r % 2 == 0 ? Color.WHITE : hex("#F8FAFC"));
                }
                return l;
            }
        };

        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }
    }

    /**
     * Label berwujud Pill/Badge status membulat (misal: "AKTIF", "LULUS").
     */
    public static JLabel createBadge(String text, Color fg, Color bg) {
        JLabel badge = new JLabel(text, SwingConstants.CENTER) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(getBackground());
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 16, 16);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        badge.setFont(font(Font.BOLD, 11f));
        badge.setForeground(fg);
        badge.setBackground(bg);
        badge.setOpaque(false);
        badge.setBorder(new EmptyBorder(3, 10, 3, 10));
        return badge;
    }

    /**
     * Renderer sel berkinerja tinggi (Flyweight pattern) untuk Badge/Pill status,
     * mencegah pembuatan ribuan objek JLabel/JPanel baru saat perenderan tabel atau pengurutan (sorting).
     */
    public static class BadgeCellRenderer extends DefaultTableCellRenderer {
        private Color badgeFg = ON_SURFACE;
        private Color badgeBg = hex("#F1F5F9");

        public BadgeCellRenderer() {
            setOpaque(false);
            setHorizontalAlignment(SwingConstants.CENTER);
            setFont(font(Font.BOLD, 11f));
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
            super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);

            if (value instanceof id.sch.smktanjungpriok2.kesiswaan.model.SeverityLevel sev) {
                setText(sev.getDisplayName());
                badgeFg = Color.decode(sev.getHexColor());
                badgeBg = Color.decode(sev.getBgHexColor());
            } else if (value instanceof id.sch.smktanjungpriok2.kesiswaan.model.SanctionLevel sl) {
                setText(sl.getDisplayName());
                badgeFg = Color.decode(sl.getHexColor());
                badgeBg = Color.decode(sl.getBgHexColor());
            } else if (value instanceof id.sch.smktanjungpriok2.kesiswaan.model.SanctionStatus ss) {
                setText(ss.getDisplayName());
                badgeFg = Color.decode(ss.getHexColor());
                badgeBg = (ss == id.sch.smktanjungpriok2.kesiswaan.model.SanctionStatus.SELESAI) ? hex("#D1FAE5") : hex("#FEF3C7");
            } else if (value instanceof id.sch.smktanjungpriok2.kesiswaan.model.CounselingStatus cs) {
                setText(cs.getDisplayName());
                badgeFg = Color.decode(cs.getHexColor());
                badgeBg = (cs == id.sch.smktanjungpriok2.kesiswaan.model.CounselingStatus.SELESAI) ? hex("#D1FAE5") : hex("#FEF3C7");
            } else if (value instanceof id.sch.smktanjungpriok2.kesiswaan.model.FeedbackStatus fs) {
                setText(fs.getDisplayName());
                badgeFg = Color.decode(fs.getHexColor());
                badgeBg = Color.decode(fs.getBgHexColor());
            } else if (value != null) {
                String str = value.toString();
                setText(str);
                String upper = str.toUpperCase();
                if (upper.contains("AKTIF") || upper.contains("HADIR") || upper.contains("SELESAI") || upper.contains("AMAN")) {
                    badgeFg = SUCCESS;
                    badgeBg = SUCCESS_BG;
                } else if (upper.contains("NONAKTIF") || upper.contains("ALPA") || upper.contains("DROP") || upper.contains("BERAT") || upper.contains("SP 3") || upper.contains("PANGGIL")) {
                    badgeFg = DANGER;
                    badgeBg = DANGER_BG;
                } else if (upper.contains("IZIN") || upper.contains("SAKIT") || upper.contains("SEDANG") || upper.contains("SP 1") || upper.contains("SP 2") || upper.contains("BK")) {
                    badgeFg = WARNING;
                    badgeBg = WARNING_BG;
                } else if (upper.contains("KEPALA") || upper.contains("KEPSEK")) {
                    badgeFg = hex("#4F46E5");
                    badgeBg = hex("#EEF2FF");
                } else if (upper.contains("ADMIN") || upper.contains("PROSES") || upper.contains("PIKET")) {
                    badgeFg = PRIMARY;
                    badgeBg = hex("#EEF2FF");
                } else {
                    badgeFg = ON_SURFACE_VARIANT;
                    badgeBg = hex("#F1F5F9");
                }
            } else {
                setText("-");
                badgeFg = ON_SURFACE_VARIANT;
                badgeBg = hex("#F1F5F9");
            }

            setForeground(badgeFg);
            return this;
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(badgeBg);
            int badgeW = Math.min(getWidth() - 12, Math.max(70, getFontMetrics(getFont()).stringWidth(getText()) + 20));
            int badgeH = 24;
            int x = (getWidth() - badgeW) / 2;
            int y = (getHeight() - badgeH) / 2;
            g2.fillRoundRect(x, y, badgeW, badgeH, 14, 14);
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static String toHex(Color c) {
        if (c == null) return "#000000";
        if (c.getAlpha() < 255) {
            return String.format("#%02x%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue(), c.getAlpha());
        }
        return String.format("#%02x%02x%02x", c.getRed(), c.getGreen(), c.getBlue());
    }
}
