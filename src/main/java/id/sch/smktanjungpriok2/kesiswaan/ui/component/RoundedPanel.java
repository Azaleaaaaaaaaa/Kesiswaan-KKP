package id.sch.smktanjungpriok2.kesiswaan.ui.component;

import javax.swing.JPanel;
import javax.swing.border.EmptyBorder;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.LayoutManager;
import java.awt.RenderingHints;
import java.awt.geom.RoundRectangle2D;

/**
 * Panel dengan sudut melengkung, warna latar (boleh transparan), border tipis,
 * dan bayangan lembut opsional. Pengganti utilitas Tailwind seperti
 * "rounded-xl bg-... border border-... shadow-xl".
 */
public class RoundedPanel extends JPanel {

    private final int arc;
    private Color fillColor;
    private Color borderColor;
    private int shadowSize;

    public RoundedPanel(LayoutManager layout, int arc, Color fillColor, Color borderColor) {
        super(layout);
        this.arc = arc;
        this.fillColor = fillColor;
        this.borderColor = borderColor;
        setOpaque(false);
    }

    /** Mengaktifkan bayangan lembut di sekeliling panel (konten otomatis diberi jarak). */
    public RoundedPanel withShadow(int size) {
        this.shadowSize = size;
        setBorder(new EmptyBorder(size, size, size + size / 2, size));
        return this;
    }

    public void setFillColor(Color fillColor) {
        this.fillColor = fillColor;
        repaint();
    }

    public int getShadowSize() {
        return shadowSize;
    }

    public int getArc() {
        return arc;
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int s = shadowSize;
        int w = getWidth() - s * 2;
        int h = getHeight() - s * 2 - s / 2;

        if (s > 0) {
            for (int i = s; i > 0; i--) {
                float a = 0.05f * (1f - (float) i / s);
                g2.setColor(new Color(15, 20, 60, Math.round(255 * a)));
                g2.fill(new RoundRectangle2D.Float(s - i, s - i + s / 2f, w + i * 2, h + i * 2, arc + i * 2, arc + i * 2));
            }
        }

        RoundRectangle2D shape = new RoundRectangle2D.Float(s, s, w - 1, h - 1, arc, arc);
        if (fillColor != null) {
            g2.setColor(fillColor);
            g2.fill(shape);
        }
        if (borderColor != null) {
            g2.setColor(borderColor);
            g2.setStroke(new BasicStroke(1f));
            g2.draw(shape);
        }
        g2.dispose();
        super.paintComponent(g);
    }
}
