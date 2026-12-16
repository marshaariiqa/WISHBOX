package view;

import model.Keinginan;
import model.Kategori;
import model.Prioritas;

import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.Border;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.text.NumberFormat;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Identitas visual WISHBOX mengikuti Figma "WISHBOX FINAL": warna, font, gambar, dan komponen dasar.
 * Semua layar mengambil gaya dari sini agar seragam.
 */
public final class TarotTheme {
    private TarotTheme() {}

    // ==================== WARNA (token Figma) ====================
    public static final Color BG_MAIN        = new Color(0x0F0C29);
    public static final Color BG_CARD        = new Color(0x1E163B);
    public static final Color BG_CARD_ALT    = new Color(0x2A2150);
    public static final Color BG_HOVER       = new Color(0x342A63);
    public static final Color BG_INPUT       = new Color(0x1E163B);

    public static final Color BORDER_SUBTLE  = new Color(0x3B2F6B);
    public static final Color BORDER_DEFAULT = new Color(0x7A6EB5);
    public static final Color BORDER_ERROR   = new Color(0xFB7185);

    public static final Color VIOLET_PRIMARY = new Color(0x7C3AED);
    public static final Color LAVENDER       = new Color(0xA78BFA);
    public static final Color GOLD           = new Color(0xF59E0B);
    public static final Color TRACK_BAR      = new Color(0x342A63);
    public static final Color DANGER         = new Color(0xBE123C);

    public static final Color TEXT_WHITE     = new Color(0xF8FAFC);
    public static final Color TEXT_SECONDARY = new Color(0xE2E8F0);
    public static final Color TEXT_MUTED     = new Color(0xA9A3CF);
    public static final Color TEXT_DIM       = new Color(0xA9A3CF);
    public static final Color TEXT_ACCENT    = new Color(0xC4B5FD);
    public static final Color TEXT_ERROR     = new Color(0xFDA4AF);

    public static final Color PRIO_HIGH_FG   = new Color(0xFECDD3);
    public static final Color PRIO_HIGH_BG   = new Color(0x4C0519);
    public static final Color PRIO_MED_FG    = new Color(0xFDE68A);
    public static final Color PRIO_MED_BG    = new Color(0x451A03);
    public static final Color PRIO_LOW_FG    = new Color(0x99F6E4);
    public static final Color PRIO_LOW_BG    = new Color(0x042F2E);
    public static final Color DANGER_BG      = new Color(0x4C0519);

    public static final Color STATUS_PROSES_FG   = new Color(0xDDD6FE);
    public static final Color STATUS_PROSES_BG   = new Color(0x2E1A66);
    public static final Color STATUS_TERCAPAI_FG = new Color(0xFCD34D);
    public static final Color STATUS_TERCAPAI_BG = new Color(0x2E2208);

    // ==================== LENGKUNG SUDUT ====================
    // Nilai "arc" di Java = 2 x radius di Figma.
    public static final int ARC_MEDIUM = 20;
    public static final int ARC_LARGE  = 24;
    public static final int ARC_CARD   = 32;
    public static final int ARC_FULL   = 999;

    // ==================== FONT ====================
    private static final Map<String, Font> FONT_DASAR = new HashMap<>();
    private static final List<String> FONT_HILANG = new ArrayList<>();

    public static Font fontRegular(float ukuran)    { return font("PlusJakartaSans", "Regular", ukuran); }
    public static Font fontMedium(float ukuran)     { return font("PlusJakartaSans", "Medium", ukuran); }
    public static Font fontSemiBold(float ukuran)   { return font("PlusJakartaSans", "SemiBold", ukuran); }
    public static Font fontBold(float ukuran)       { return font("PlusJakartaSans", "Bold", ukuran); }
    public static Font angkaMedium(float ukuran)    { return font("Inter", "Medium", ukuran); }
    public static Font angkaSemiBold(float ukuran)  { return font("Inter", "SemiBold", ukuran); }

    public static final Font FONT_H1          = fontBold(32);
    public static final Font FONT_H2          = fontSemiBold(24);
    public static final Font FONT_H3          = fontSemiBold(20);
    public static final Font FONT_STAT        = angkaSemiBold(32);
    public static final Font FONT_ANGKA_BESAR = angkaSemiBold(24);
    public static final Font FONT_ANGKA       = angkaMedium(14);
    public static final Font FONT_ANGKA_KECIL = angkaMedium(12);
    public static final Font FONT_BODY_LARGE  = fontRegular(16);
    public static final Font FONT_BODY        = fontRegular(14);
    public static final Font FONT_MEDIUM      = fontMedium(14);
    public static final Font FONT_BOLD        = fontSemiBold(14);
    public static final Font FONT_SMALL       = fontRegular(12);
    public static final Font FONT_BADGE       = fontSemiBold(11);

    private static Font font(String keluarga, String bobot, float ukuran) {
        return FONT_DASAR.computeIfAbsent(keluarga + "-" + bobot, k -> cariFont(keluarga, bobot)).deriveFont(ukuran);
    }

    /** Mencari berkas di assets/fonts, mis. "Inter-Medium.ttf" atau "Inter_18pt-Medium.ttf". */
    private static Font cariFont(String keluarga, String bobot) {
        String pola = keluarga.toLowerCase(Locale.ROOT) + "(\\d+pt)?-" + bobot.toLowerCase(Locale.ROOT) + "\\.(ttf|otf)";
        File[] berkas = new File("assets/fonts").listFiles();
        if (berkas != null) {
            Arrays.sort(berkas);
            for (File f : berkas) {
                if (!f.getName().toLowerCase(Locale.ROOT).replace("_", "").matches(pola)) continue;
                try {
                    return Font.createFont(Font.TRUETYPE_FONT, f);
                } catch (FontFormatException | IOException e) {
                    System.err.println("Font tidak bisa dibaca: " + f.getName());
                }
            }
        }
        FONT_HILANG.add(keluarga + "-" + bobot);
        return new Font("SansSerif", bobot.endsWith("Bold") ? Font.BOLD : Font.PLAIN, 1);
    }

    /** Font yang belum ada di assets/fonts (aplikasi tetap jalan dengan font cadangan). */
    public static List<String> fontBelumAda() { return Collections.unmodifiableList(FONT_HILANG); }

    // ==================== FORMAT ====================
    private static final Locale INDONESIA = Locale.forLanguageTag("id-ID");
    private static final NumberFormat RUPIAH = NumberFormat.getCurrencyInstance(INDONESIA);
    private static final DateTimeFormatter TANGGAL_FMT = DateTimeFormatter.ofPattern("d MMMM yyyy", INDONESIA);

    static { RUPIAH.setMaximumFractionDigits(0); }

    public static String formatRupiah(double nominal) {
        return RUPIAH.format(Math.round(nominal)).replace("Rp ", "Rp").replace("Rp\u00A0", "Rp");
    }

    public static String formatTanggal(LocalDate tanggal) {
        return tanggal == null ? "-" : tanggal.format(TANGGAL_FMT);
    }

    // ==================== GAMBAR ====================
    public static final String LOGO                 = "assets/logo-wishbox.png";
    public static final String ILUSTRASI_LAPTOP     = "assets/illustrations/laptop.png";
    public static final String ILUSTRASI_KAMERA     = "assets/illustrations/kamera.png";
    public static final String ILUSTRASI_TABLET     = "assets/illustrations/tablet.png";
    public static final String ILUSTRASI_BUKU       = "assets/illustrations/buku.png";
    public static final String ILUSTRASI_PERJALANAN = "assets/illustrations/perjalanan.png";

    /** Nilai pathGambar setelah pengguna menekan "Hapus Gambar": tampil tanpa gambar. */
    public static final String TANPA_GAMBAR         = "tanpa-gambar.png";

    private static final int SISI_MAKS = 900;   // foto besar diperkecil agar ringan digambar
    private static final Map<String, BufferedImage> GAMBAR = new HashMap<>();

    /** Memuat gambar; null bila path kosong, berkas tidak ada, atau bukan gambar. */
    public static BufferedImage muatGambar(String path) {
        if (path == null || path.trim().isEmpty()) return null;
        BufferedImage img = GAMBAR.get(path);
        if (img == null && new File(path).isFile()) {
            try {
                img = ImageIO.read(new File(path));
                if (img != null) {
                    double skala = SISI_MAKS / (double) Math.max(img.getWidth(), img.getHeight());
                    if (skala < 1) {
                        img = perkecil(img, (int) Math.round(img.getWidth() * skala), (int) Math.round(img.getHeight() * skala));
                    }
                    GAMBAR.put(path, img);
                }
            } catch (IOException e) {
                System.err.println("Gambar tidak bisa dibaca: " + path);
            }
        }
        return img;
    }

    /** Memperkecil bertahap (setengah demi setengah) supaya hasilnya tetap halus. */
    private static BufferedImage perkecil(BufferedImage asal, int lebar, int tinggi) {
        BufferedImage hasil = asal;
        do {
            int w = Math.max(lebar, hasil.getWidth() / 2), h = Math.max(tinggi, hasil.getHeight() / 2);
            BufferedImage langkah = new BufferedImage(Math.max(1, w), Math.max(1, h), BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = langkah.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            g.drawImage(hasil, 0, 0, langkah.getWidth(), langkah.getHeight(), null);
            g.dispose();
            hasil = langkah;
        } while (hasil.getWidth() > lebar || hasil.getHeight() > tinggi);
        return hasil;
    }

    public static BufferedImage getLogoImage() {
        BufferedImage logo = muatGambar(LOGO);
        return logo != null ? logo : muatGambar("assets/logo.png");
    }

    // ==================== ALAT GAMBAR ====================
    public static Graphics2D halus(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.setRenderingHint(RenderingHints.KEY_RENDERING, RenderingHints.VALUE_RENDER_QUALITY);
        return g2;
    }

    /** Bintang empat sudut khas WISHBOX, berpusat di (cx, cy). */
    public static void lukisBintang(Graphics2D g2, int cx, int cy, int r, Color warna) {
        Path2D bintang = new Path2D.Float();
        bintang.moveTo(cx, cy - r);
        bintang.quadTo(cx, cy, cx + r, cy);
        bintang.quadTo(cx, cy, cx, cy + r);
        bintang.quadTo(cx, cy, cx - r, cy);
        bintang.quadTo(cx, cy, cx, cy - r);
        g2.setColor(warna);
        g2.fill(bintang);
    }

    // ==================== KOMPONEN ====================
    public static class RoundedPanel extends JPanel {
        private final int radius;
        private Color fillColor, borderColor;

        public RoundedPanel(int radius, Color fillColor, Color borderColor) {
            this.radius = radius; this.fillColor = fillColor; this.borderColor = borderColor;
            setOpaque(false);
        }

        public void setBorderColor(Color c) { this.borderColor = c; repaint(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            int w = getWidth(), h = getHeight();
            int arc = Math.min(radius, Math.min(w, h));   // ARC_FULL menjadi bentuk kapsul, bukan elips
            if (fillColor != null) {
                g2.setColor(fillColor);
                g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));
            }
            if (borderColor != null) {
                g2.setColor(borderColor);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, arc, arc));
            }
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
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            setBorder(BorderFactory.createEmptyBorder(9, 18, 9, 18));
        }

        public void setColors(Color bg, Color fg, Color border) {
            this.bg = bg; setForeground(fg); this.border = border; repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            if (!isEnabled()) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            int arc = Math.min(radius, Math.min(getWidth(), getHeight()));
            Shape bentuk = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, arc, arc);
            if (bg != null) { g2.setColor(bg); g2.fill(bentuk); }
            if (isEnabled() && getModel().isRollover()) { g2.setColor(new Color(255, 255, 255, 24)); g2.fill(bentuk); }
            if (border != null) { g2.setColor(border); g2.draw(bentuk); }
            g2.dispose();
            super.paintComponent(g);
        }
    }

    public static RoundedButton tombolUtama(String teks)    { return tombol(teks, VIOLET_PRIMARY, TEXT_WHITE, null); }
    public static RoundedButton tombolSekunder(String teks) { return tombol(teks, null, TEXT_ACCENT, BORDER_DEFAULT); }
    public static RoundedButton tombolBahaya(String teks)   { return tombol(teks, DANGER, TEXT_WHITE, null); }

    private static RoundedButton tombol(String teks, Color bg, Color fg, Color border) {
        RoundedButton b = new RoundedButton(teks, ARC_LARGE, bg, fg, border);
        b.setBorder(BorderFactory.createEmptyBorder(14, 24, 14, 24));
        return b;
    }

    public static class RoundedProgressBar extends JComponent {
        private int percent = 0;

        public void setPercent(double value) {
            this.percent = (int) Math.max(0, Math.min(100, Math.round(value)));
            repaint();
        }

        @Override public Dimension getPreferredSize() { return isPreferredSizeSet() ? super.getPreferredSize() : new Dimension(200, 8); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = halus(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(TRACK_BAR);
            g2.fill(new RoundRectangle2D.Float(0, 0, w, h, h, h));
            if (percent > 0) {
                int isi = Math.max(h, (int) Math.round(w * (percent / 100.0)));
                g2.setColor(GOLD);
                g2.fill(new RoundRectangle2D.Float(0, 0, Math.min(w, isi), h, h, h));
            }
            g2.dispose();
        }
    }

    public static JComponent createPillBadge(String text, Color bg, Color fg, Color border) {
        JLabel lbl = new JLabel(text);
        lbl.setFont(FONT_BADGE); lbl.setForeground(fg);
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 2, 0, 3));   // ruang agar huruf tidak terpotong di layar HiDPI
        RoundedPanel pill = new RoundedPanel(ARC_FULL, bg, border);
        pill.setLayout(new GridBagLayout());
        pill.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        pill.add(lbl);
        return pill;
    }

    public static JComponent createPriorityBadge(Prioritas p) {
        if (p == Prioritas.TINGGI) return createPillBadge("Tinggi", PRIO_HIGH_BG, PRIO_HIGH_FG, null);
        if (p == Prioritas.SEDANG) return createPillBadge("Sedang", PRIO_MED_BG, PRIO_MED_FG, null);
        return createPillBadge("Rendah", PRIO_LOW_BG, PRIO_LOW_FG, null);
    }

    public static JComponent createTipeBadge(String tipe) {
        return createPillBadge(tipe, BG_CARD_ALT, TEXT_SECONDARY, null);
    }

    public static JComponent createKategoriBadge(Kategori kategori) {
        return createPillBadge(kategori.toString(), null, TEXT_ACCENT, LAVENDER);
    }

    public static JComponent createStatusBadge(boolean tercapai) {
        return tercapai
                ? createPillBadge("Tercapai", STATUS_TERCAPAI_BG, STATUS_TERCAPAI_FG, null)
                : createPillBadge("Dalam Proses", STATUS_PROSES_BG, STATUS_PROSES_FG, null);
    }

    /** large = logo utuh untuk Login; selain itu versi ringkas untuk header. */
    public static JComponent createLogoComponent(boolean large) {
        BufferedImage img = getLogoImage();
        Dimension ukuran = large ? new Dimension(400, 400) : new Dimension(125, 79);
        JComponent logo = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = halus(g);
                int w = getWidth(), h = getHeight();
                if (img == null) {
                    g2.setColor(GOLD); g2.setFont(FONT_H3);
                    FontMetrics fm = g2.getFontMetrics();
                    g2.drawString("WISHBOX", (w - fm.stringWidth("WISHBOX")) / 2, (h + fm.getAscent()) / 2);
                } else {
                    // Gambar logo berbentuk persegi; di header ruang kosong atas-bawah terpotong seperti di Figma.
                    int sisi = large ? Math.min(w, h) : w;
                    double s = Math.min(sisi / (double) img.getWidth(), sisi / (double) img.getHeight());
                    int lw = (int) Math.round(img.getWidth() * s), lh = (int) Math.round(img.getHeight() * s);
                    double layar = g2.getTransform().getScaleX();   // 2.0 pada layar Retina
                    BufferedImage tampil = img.getWidth() > 2 * lw * layar
                            ? perkecil(img, (int) Math.ceil(lw * layar), (int) Math.ceil(lh * layar)) : img;
                    g2.drawImage(tampil, (w - lw) / 2, (h - lh) / 2, lw, lh, null);
                }
                g2.dispose();
            }
        };
        logo.setPreferredSize(ukuran);
        logo.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return logo;
    }

    /** Gambar bersudut bulat yang memenuhi kotaknya. Bila berkas tidak ada, tampil bintang. */
    public static JComponent createGambar(String path, int width, int height) {
        BufferedImage img = muatGambar(path);
        JComponent kotak = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = halus(g);
                int w = getWidth(), h = getHeight();
                double layar = g2.getTransform().getScaleX();
                BufferedImage lapis = new BufferedImage(Math.max(1, (int) Math.ceil(w * layar)),
                        Math.max(1, (int) Math.ceil(h * layar)), BufferedImage.TYPE_INT_ARGB);
                Graphics2D l = halus(lapis.getGraphics());
                l.scale(layar, layar);
                l.setColor(BG_CARD_ALT);
                l.fill(new RoundRectangle2D.Float(0, 0, w, h, ARC_CARD, ARC_CARD));
                if (img != null) {
                    l.setComposite(AlphaComposite.SrcAtop);   // gambar ikut bentuk sudut bulat
                    double s = Math.max(w / (double) img.getWidth(), h / (double) img.getHeight());
                    int lw = (int) Math.ceil(img.getWidth() * s), lh = (int) Math.ceil(img.getHeight() * s);
                    l.drawImage(img, (w - lw) / 2, (h - lh) / 2, lw, lh, null);
                } else {
                    lukisBintang(l, w / 2, h / 2, Math.min(w, h) / 8, GOLD);
                }
                l.dispose();
                g2.drawImage(lapis, 0, 0, w, h, null);
                g2.dispose();
            }
        };
        Dimension d = new Dimension(width, height);
        kotak.setPreferredSize(d); kotak.setMinimumSize(d); kotak.setMaximumSize(d);
        return kotak;
    }

    /** Gambar sebuah wishlist: foto/ilustrasi pilihan pengguna, atau ilustrasi bawaan kategori. */
    public static JComponent createWishIllustration(Keinginan item, int width, int height) {
        return createGambar(jalurGambar(item), width, height);
    }

    /** Jalur gambar yang ditampilkan untuk sebuah wishlist; null bila tidak ada yang cocok. */
    public static String jalurGambar(Keinginan item) {
        if (TANPA_GAMBAR.equals(item.getPathGambar())) return null;
        if (muatGambar(item.getPathGambar()) != null) return item.getPathGambar();
        String nama = item.getNama().toLowerCase(Locale.ROOT);
        if (nama.contains("kamera") || nama.contains("camera")) return ILUSTRASI_KAMERA;
        if (nama.contains("ipad") || nama.contains("tablet")) return ILUSTRASI_TABLET;
        switch (item.getKategori()) {
            case ELEKTRONIK: return ILUSTRASI_LAPTOP;
            case PENDIDIKAN: return ILUSTRASI_BUKU;
            case TRAVEL:     return ILUSTRASI_PERJALANAN;
            default:         return null;
        }
    }

    public static void styleTextField(JTextField field) {
        field.setFont(FONT_BODY); field.setBackground(BG_INPUT); field.setForeground(TEXT_WHITE); field.setCaretColor(GOLD);
        Border garis = BorderFactory.createLineBorder(BORDER_DEFAULT, 1, true);
        field.setBorder(BorderFactory.createCompoundBorder(garis, BorderFactory.createEmptyBorder(11, 15, 11, 15)));
    }

    public static void styleComboBox(JComboBox<?> combo) {
        combo.setFont(FONT_BODY); combo.setBackground(BG_CARD); combo.setForeground(TEXT_WHITE);
        combo.setBorder(BorderFactory.createLineBorder(BORDER_DEFAULT, 1, true));
    }
}
