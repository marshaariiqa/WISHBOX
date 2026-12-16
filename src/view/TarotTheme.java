package view;

import model.Kategori;
import model.Keinginan;
import model.Prioritas;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

public final class TarotTheme {
    private TarotTheme() {}

    public static final Color BG_MAIN          = new Color(0x0F, 0x0C, 0x29);
    public static final Color BG_CARD          = new Color(0x1E, 0x16, 0x3B);
    public static final Color BG_CARD_ALT      = new Color(0x25, 0x1C, 0x47);
    public static final Color BG_INPUT         = new Color(0x16, 0x11, 0x30);
    public static final Color BORDER_SUBTLE    = new Color(0x34, 0x28, 0x61);

    public static final Color VIOLET_PRIMARY   = new Color(0x7C, 0x3A, 0xED);
    public static final Color LAVENDER         = new Color(0xA7, 0x8B, 0xFA);
    public static final Color GOLD             = new Color(0xF5, 0x9E, 0x0B);
    public static final Color TRACK_BAR        = new Color(0x2E, 0x24, 0x59);

    public static final Color TEXT_WHITE       = new Color(0xF8, 0xFA, 0xFC);
    public static final Color TEXT_MUTED       = new Color(0x94, 0x8D, 0xB8);
    public static final Color TEXT_DIM         = new Color(0x6E, 0x67, 0x94);

    public static final Color PRIO_HIGH_FG     = new Color(0xF8, 0x71, 0x71);
    public static final Color PRIO_HIGH_BG     = new Color(0x45, 0x1A, 0x2B);
    public static final Color PRIO_MED_FG      = new Color(0xFB, 0xBF, 0x24);
    public static final Color PRIO_MED_BG      = new Color(0x42, 0x28, 0x17);
    public static final Color PRIO_LOW_FG      = new Color(0x34, 0xD3, 0x99);
    public static final Color PRIO_LOW_BG      = new Color(0x13, 0x38, 0x2C);
    public static final Color DANGER_BG        = new Color(0x3B, 0x15, 0x28);

    public static final Font FONT_H1           = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_H2           = new Font("SansSerif", Font.BOLD, 20);
    public static final Font FONT_H3           = new Font("SansSerif", Font.BOLD, 17);
    public static final Font FONT_STAT         = new Font("SansSerif", Font.BOLD, 28);
    public static final Font FONT_BODY         = new Font("SansSerif", Font.PLAIN, 13);
    public static final Font FONT_BOLD         = new Font("SansSerif", Font.BOLD, 13);
    public static final Font FONT_SMALL        = new Font("SansSerif", Font.PLAIN, 12);
    public static final Font FONT_BADGE        = new Font("SansSerif", Font.BOLD, 11);

    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
    private static final DateTimeFormatter TANGGAL_FMT = DateTimeFormatter.ofPattern("d MMMM yyyy", new Locale("id", "ID"));
    private static BufferedImage cachedLogo;
    private static boolean logoChecked = false;

    static { RUPIAH.setMaximumFractionDigits(0); }

    public static String formatRupiah(double nominal) {
        return RUPIAH.format(Math.round(nominal)).replace("Rp ", "Rp").replace("Rp\u00A0", "Rp");
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(TANGGAL_FMT);
    }

    public static BufferedImage getLogoImage() {
        if (!logoChecked) {
            logoChecked = true;
            for (String path : new String[]{"assets/logo.png", "assets/Logo.png", "logo.png", "Logo.png"}) {
                File f = new File(path);
                if (f.exists()) {
                    try { cachedLogo = ImageIO.read(f); break; } catch (Exception ignored) {}
                }
            }
        }
        return cachedLogo;
    }

    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color fillColor, borderColor;
        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius; this.fillColor = fillColor; this.borderColor = borderColor;
            setOpaque(false);
        }
        public void setBorderColor(Color c) { this.borderColor = c; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            if (fillColor != null) { g2.setColor(fillColor); g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius)); }
            if (borderColor != null) { g2.setColor(borderColor); g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 2f, h - 2f, radius, radius)); }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedButton extends JButton {
        private final int radius;
        private Color bg, border;
        public RoundedButton(String text, int radius, Color bg, Color fg, Color border) {
            super(text);
            this.radius = radius; this.bg = bg; this.border = border;
            setForeground(fg); setFont(FONT_BOLD);
            setFocusPainted(false); setContentAreaFilled(false); setBorderPainted(false); setOpaque(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        }
        public void setColors(Color bg, Color fg, Color border) { this.bg = bg; setForeground(fg); this.border = border; repaint(); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(getModel().isRollover() ? bg.brighter() : bg);
            g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, radius, radius));
            if (border != null) { g2.setColor(border); g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 2f, h - 2f, radius, radius)); }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static class RoundedProgressBar extends JComponent {
        private int percent = 0;
        public void setPercent(double value) { this.percent = (int) Math.max(0, Math.min(100, Math.round(value))); repaint(); }
        @Override public Dimension getPreferredSize() { return new Dimension(200, 8); }
        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            int w = getWidth(), h = getHeight();
            g2.setColor(TRACK_BAR); g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
            if (percent > 0) {
                int fillW = Math.max(h, (int) Math.round(w * (percent / 100.0)));
                g2.setColor(GOLD); g2.fill(new RoundRectangle2D.Float(0, 0, Math.min(w, fillW), h, h, h));
            }
            g2.dispose();
        }
    }

    public static JComponent createPillBadge(String text, Color bg, Color fg, Color border) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BADGE); lbl.setForeground(fg);
        RoundedPanel pill = new RoundedPanel(20, bg, border);
        pill.setLayout(new GridBagLayout());
        pill.setBorder(BorderFactory.createEmptyBorder(3, 11, 3, 11));
        pill.add(lbl);
        return pill;
    }

    public static JComponent createPriorityBadge(Prioritas p) {
        if (p == Prioritas.TINGGI) return createPillBadge("Tinggi", PRIO_HIGH_BG, PRIO_HIGH_FG, null);
        if (p == Prioritas.SEDANG) return createPillBadge("Sedang", PRIO_MED_BG, PRIO_MED_FG, null);
        return createPillBadge("Rendah", PRIO_LOW_BG, PRIO_LOW_FG, null);
    }

    public static JComponent createLogoComponent(boolean large) {
        BufferedImage img = getLogoImage();
        if (img != null) {
            int targetH = large ? 130 : 44;
            int targetW = (int) Math.round((double) img.getWidth() / img.getHeight() * targetH);
            JLabel lbl = new JLabel(new ImageIcon(img.getScaledInstance(targetW, targetH, Image.SCALE_SMOOTH)));
            lbl.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            return lbl;
        }
        JPanel canvas = new JPanel() {
            @Override public Dimension getPreferredSize() { return large ? new Dimension(170, 130) : new Dimension(72, 48); }
            @Override protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth();
                g2.setColor(GOLD);
                g2.setFont(new Font("Serif", Font.BOLD, large ? 18 : 9));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("WISHBOX", (w - fm.stringWidth("WISHBOX")) / 2, large ? 22 : 10);
                int bx = (int) (w * 0.22), bw = (int) (w * 0.56), by = large ? 36 : 15, bh = large ? 74 : 28;
                g2.setColor(BG_CARD_ALT); g2.fillRoundRect(bx, by, bw, bh, 8, 8);
                g2.setColor(LAVENDER); g2.setStroke(new BasicStroke(large ? 2f : 1.2f));
                g2.drawRoundRect(bx, by, bw, bh, 8, 8);
                g2.drawLine(bx, by + bh / 2, bx + bw, by + bh / 2);
                g2.setColor(GOLD);
                int mx = w / 2 - (large ? 6 : 3), my = by + bh / 4 - (large ? 6 : 3), ms = large ? 14 : 6;
                g2.fill(new Arc2D.Float(mx, my, ms, ms, 45, 270, Arc2D.PIE));
                g2.dispose();
            }
        };
        canvas.setOpaque(false);
        canvas.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return canvas;
    }

    public static JComponent createWishIllustration(Keinginan item, int width, int height) {
        return new JPanel() {
            private BufferedImage customImg;
            private boolean loaded = false;
            { setOpaque(false); setPreferredSize(new Dimension(width, height)); setMinimumSize(new Dimension(width, height)); setMaximumSize(new Dimension(width, height)); }
            private BufferedImage getCustomImage() {
                if (!loaded) {
                    loaded = true;
                    String p = item.getPathGambar();
                    if (p != null && !p.isBlank()) {
                        File f = new File(p);
                        if (f.exists()) { try { customImg = ImageIO.read(f); } catch (Exception ignored) {} }
                    }
                }
                return customImg;
            }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                int w = getWidth(), h = getHeight();
                g2.setColor(BG_CARD_ALT);
                g2.fill(new RoundRectangle2D.Float(0, 0, w - 1, h - 1, 16, 16));
                BufferedImage img = getCustomImage();
                if (img != null) {
                    g2.setClip(new RoundRectangle2D.Float(4, 4, w - 8, h - 8, 12, 12));
                    g2.drawImage(img, 4, 4, w - 8, h - 8, null);
                    g2.dispose();
                    return;
                }
                int cx = w / 2, cy = h / 2;
                float stroke = width > 200 ? 2.4f : 1.7f;
                g2.setStroke(new BasicStroke(stroke, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.setColor(LAVENDER);
                String namaLower = item.getNama().toLowerCase(Locale.ROOT);
                Kategori kat = item.getKategori();
                if (namaLower.contains("kamera") || namaLower.contains("camera")) {
                    int cw = (int) (w * 0.48), ch = (int) (h * 0.42);
                    g2.drawRoundRect(cx - cw / 2, cy - ch / 2 + 4, cw, ch, 10, 10);
                    g2.drawRoundRect(cx - cw / 5, cy - ch / 2 - 4, cw * 2 / 5, 8, 4, 4);
                    int r = (int) (ch * 0.56);
                    g2.drawOval(cx - r / 2, cy - r / 2 + 4, r, r);
                    g2.drawOval(cx - r / 4, cy - r / 4 + 4, r / 2, r / 2);
                } else if (kat == Kategori.TRAVEL) {
                    int mw = (int) (w * 0.52), mh = (int) (h * 0.42);
                    g2.drawPolygon(new int[]{cx - mw / 2, cx - mw / 8, cx + mw / 2}, new int[]{cy + mh / 2, cy - mh / 2, cy + mh / 2}, 3);
                    g2.setColor(GOLD);
                    int sr = width > 200 ? 24 : 14;
                    g2.drawOval(cx + mw / 5, cy - mh / 2 - 2, sr, sr);
                } else if (kat == Kategori.PENDIDIKAN && namaLower.contains("sertifikasi")) {
                    int sw = (int) (w * 0.46), sh = (int) (h * 0.44);
                    g2.drawRoundRect(cx - sw / 2, cy - sh / 2, sw, sh, 8, 8);
                    g2.drawLine(cx - sw / 3, cy - sh / 5, cx + sw / 6, cy - sh / 5);
                    g2.drawLine(cx - sw / 3, cy, cx + sw / 8, cy);
                    g2.setColor(GOLD);
                    int br = width > 200 ? 22 : 12;
                    g2.fillOval(cx + sw / 6, cy + sh / 10, br, br);
                } else if (kat == Kategori.PENDIDIKAN) {
                    int bw = (int) (w * 0.48), bh = (int) (h * 0.44);
                    g2.drawRect(cx - bw / 2, cy - bh / 2, bw / 2, bh);
                    g2.drawRect(cx, cy - bh / 2, bw / 2, bh);
                    g2.setColor(GOLD);
                    int br = width > 200 ? 20 : 11;
                    g2.fillOval(cx + bw / 6, cy - br / 2, br, br);
                } else {
                    int lw = (int) (w * 0.48), lh = (int) (h * 0.40);
                    g2.drawRoundRect(cx - lw / 2, cy - lh / 2, lw, lh, 8, 8);
                    g2.drawRoundRect(cx - lw / 2 + 5, cy - lh / 2 + 5, lw - 10, lh - 10, 4, 4);
                    g2.drawLine(cx - lw / 2 - 8, cy + lh / 2 + 5, cx + lw / 2 + 8, cy + lh / 2 + 5);
                    g2.setColor(GOLD);
                    int star = width > 200 ? 14 : 8;
                    int[] sx = {cx, cx + star / 3, cx + star, cx + star / 3, cx, cx - star / 3, cx - star, cx - star / 3};
                    int[] sy = {cy - star, cy - star / 3, cy, cy + star / 3, cy + star, cy + star / 3, cy, cy - star / 3};
                    g2.fillPolygon(sx, sy, 8);
                }
                g2.dispose();
            }
        };
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY); field.setBackground(BG_INPUT); field.setForeground(TEXT_WHITE); field.setCaretColor(GOLD);
        Border line = BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true);
        field.setBorder(BorderFactory.createCompoundBorder(line, BorderFactory.createEmptyBorder(9, 12, 9, 12)));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY); combo.setBackground(BG_CARD); combo.setForeground(TEXT_WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_SUBTLE, 1, true));
    }
}
