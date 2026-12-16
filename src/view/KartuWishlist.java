package view;

import model.Keinginan;
import model.Prioritas;

import javax.swing.*;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;

/** Satu kartu wishlist di Dashboard (gambar, badge, nama, target biaya, progress). Bisa diklik. */
public class KartuWishlist extends JButton {
    private static final int SISI_GAMBAR = 216;
    private static final Color LAVENDER = TarotTheme.LAVENDER;

    private final Keinginan wish;
    private boolean fokusKeyboard;

    public KartuWishlist(Keinginan wish) {
        this.wish = wish;
        setContentAreaFilled(false);
        setBorderPainted(false);
        setFocusPainted(false);
        setOpaque(false);
        setRolloverEnabled(true);
        setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        getAccessibleContext().setAccessibleName(wish.getNama());
        addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                fokusKeyboard = e.getCause().name().startsWith("TRAVERSAL");
                if (fokusKeyboard) scrollRectToVisible(new Rectangle(0, 0, getWidth(), getHeight()));
                repaint();
            }
            @Override public void focusLost(FocusEvent e) {
                fokusKeyboard = false;
                repaint();
            }
        });
    }

    @Override public Dimension getPreferredSize() { return new Dimension(520, SISI_GAMBAR); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Komponen.penaTeks(g);
        int w = getWidth(), h = getHeight();
        RoundRectangle2D kartu = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f,
                TarotTheme.ARC_CARD, TarotTheme.ARC_CARD);
        g2.setColor(TarotTheme.BG_CARD);
        g2.fill(kartu);

        lukisGambar(g2, h);

        int x = SISI_GAMBAR + 20;
        int lebar = w - x - 20;

        // badge: tipe, kategori, prioritas
        int bx = x;
        bx += lencana(g2, wish.getLabelTipe(), bx, 20, TarotTheme.BG_CARD_ALT,
                TarotTheme.TEXT_ACCENT, TarotTheme.BORDER_SUBTLE) + 8;
        bx += lencana(g2, wish.getKategori().toString(), bx, 20, null, LAVENDER, LAVENDER) + 8;
        Prioritas p = wish.getPrioritas();
        lencana(g2, p.toString(), bx, 20,
                p == Prioritas.TINGGI ? TarotTheme.PRIO_HIGH_BG
                        : p == Prioritas.SEDANG ? TarotTheme.PRIO_MED_BG : TarotTheme.PRIO_LOW_BG,
                p == Prioritas.TINGGI ? TarotTheme.PRIO_HIGH_FG
                        : p == Prioritas.SEDANG ? TarotTheme.PRIO_MED_FG : TarotTheme.PRIO_LOW_FG,
                null);

        tulis(g2, potong(wish.getNama(), TarotTheme.FONT_H3, lebar), TarotTheme.FONT_H3,
                TarotTheme.TEXT_WHITE, x, 56, 28);
        tulis(g2, "Target biaya", TarotTheme.FONT_SMALL, TarotTheme.TEXT_MUTED, x, 96, 16);
        tulis(g2, TarotTheme.formatRupiah(wish.hitungTotalTarget()), TarotTheme.FONT_ANGKA_BESAR,
                TarotTheme.TEXT_WHITE, x, 114, 32);

        // progress
        double persen = wish.hitungPersentaseProgress();
        g2.setColor(TarotTheme.TRACK_BAR);
        g2.fillRoundRect(x, 158, lebar, 8, 8, 8);
        if (persen > 0) {
            g2.setColor(TarotTheme.GOLD);
            g2.fillRoundRect(x, 158, Math.max(8, (int) Math.round(lebar * persen / 100)), 8, 8, 8);
        }
        tulis(g2, TarotTheme.formatRupiah(wish.getDanaTerkumpul()) + " terkumpul", TarotTheme.FONT_ANGKA_KECIL,
                TarotTheme.TEXT_SECONDARY, x, 178, 16);
        String angka = persenTampil(wish) + "%";
        tulis(g2, angka, TarotTheme.FONT_ANGKA_KECIL, TarotTheme.TEXT_WHITE,
                x + lebar - Komponen.lebarTeks(angka, TarotTheme.FONT_ANGKA_KECIL), 178, 16);

        g2.setColor(getModel().isRollover() || fokusKeyboard ? LAVENDER : TarotTheme.BORDER_SUBTLE);
        g2.draw(kartu);
        g2.dispose();
    }

    /** Persentase yang ditulis di layar: dibulatkan, tetapi 100 hanya bila benar-benar tercapai. */
    static int persenTampil(Keinginan wish) {
        if (wish.isTercapai()) return 100;
        return (int) Math.min(99, Math.round(wish.hitungPersentaseProgress()));
    }

    /** Gambar di sisi kiri; hanya sudut kirinya yang bulat mengikuti kartu. */
    private void lukisGambar(Graphics2D g2, int tinggi) {
        double skala = g2.getTransform().getScaleX();   // 2.0 pada layar Retina
        int sisi = (int) Math.ceil(SISI_GAMBAR * skala);
        BufferedImage lapis = new BufferedImage(sisi, (int) Math.ceil(tinggi * skala), BufferedImage.TYPE_INT_ARGB);
        Graphics2D l = TarotTheme.halus(lapis.getGraphics());
        l.scale(skala, skala);
        l.setColor(TarotTheme.BG_CARD_ALT);
        l.fill(new RoundRectangle2D.Float(0, 0, SISI_GAMBAR + TarotTheme.ARC_CARD, tinggi,
                TarotTheme.ARC_CARD, TarotTheme.ARC_CARD));
        BufferedImage gambar = TarotTheme.muatGambar(TarotTheme.jalurGambar(wish));
        if (gambar != null) {
            l.setComposite(AlphaComposite.SrcAtop);
            double s = Math.max(SISI_GAMBAR / (double) gambar.getWidth(), tinggi / (double) gambar.getHeight());
            int lw = (int) Math.ceil(gambar.getWidth() * s), lh = (int) Math.ceil(gambar.getHeight() * s);
            l.drawImage(gambar, (SISI_GAMBAR - lw) / 2, (tinggi - lh) / 2, lw, lh, null);
        } else if (!TarotTheme.TANPA_GAMBAR.equals(wish.getPathGambar())) {
            TarotTheme.lukisBintang(l, SISI_GAMBAR / 2, tinggi / 2, 26, TarotTheme.GOLD);
        }
        l.dispose();
        g2.drawImage(lapis, 0, 0, SISI_GAMBAR, tinggi, null);
    }

    /** Menggambar badge berbentuk kapsul dan mengembalikan lebarnya. */
    static int lencana(Graphics2D g2, String teks, int x, int y, Color latar, Color warna, Color garis) {
        int lebar = Komponen.lebarTeks(teks, TarotTheme.FONT_BADGE) + 24;
        RoundRectangle2D kapsul = new RoundRectangle2D.Float(x + 0.5f, y + 0.5f, lebar - 1f, 23f, 23f, 23f);
        if (latar != null) {
            g2.setColor(latar);
            g2.fill(kapsul);
        }
        if (garis != null) {
            g2.setColor(garis);
            g2.draw(kapsul);
        }
        tulis(g2, teks, TarotTheme.FONT_BADGE, warna, x + 12, y, 24);
        return lebar;
    }

    /** Menulis teks di dalam baris setinggi tinggiBaris yang dimulai pada koordinat atas. */
    static void tulis(Graphics2D g2, String teks, Font font, Color warna, int x, int atas, int tinggiBaris) {
        g2.setFont(font);
        g2.setColor(warna);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(teks, x, atas + (tinggiBaris - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());
    }

    /** Memendekkan teks dengan "..." bila melebihi lebar. */
    static String potong(String teks, Font font, int lebarMaks) {
        if (Komponen.lebarTeks(teks, font) <= lebarMaks) return teks;
        int n = teks.length();
        while (n > 0 && Komponen.lebarTeks(teks.substring(0, n) + "...", font) > lebarMaks) n--;
        return teks.substring(0, n).trim() + "...";
    }
}
