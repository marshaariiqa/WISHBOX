package view;

import javax.swing.*;
import java.awt.*;

/** Pemberitahuan singkat di atas halaman yang hilang sendiri setelah beberapa detik. */
class Toast extends JPanel {
    private static final String KUNCI = "wishbox.toast";
    private static final int LAMA_TAMPIL = 3500;   // milidetik
    private final String pesan;

    private Toast(String pesan) {
        this.pesan = pesan;
        setOpaque(false);
        getAccessibleContext().setAccessibleName(pesan);
    }

    /** diBawah: pojok kanan bawah (Dashboard); selain itu di kanan atas halaman (Detail). */
    static void tampilkan(JFrame jendela, String pesan, boolean diBawah) {
        JLayeredPane lapis = jendela.getLayeredPane();
        hilangkan(lapis, (Toast) lapis.getClientProperty(KUNCI));   // hanya satu pemberitahuan

        Toast toast = new Toast(pesan);
        int lebar = Komponen.lebarTeks(pesan, TarotTheme.FONT_MEDIUM) + 16 + 20 + 8 + 16 + 2;
        int tinggi = 44;
        int x, y;
        if (diBawah) {
            x = lapis.getWidth() - lebar - 58;
            y = lapis.getHeight() - tinggi - 32;
        } else {
            int ruang = lapis.getWidth() - 10;                      // dikurangi batang gulir
            int isi = Math.min(DetailPanel.LEBAR_ISI, ruang - 96);
            x = (ruang + isi) / 2 - lebar;
            y = 152;
        }
        toast.setBounds(Math.max(16, x), y, lebar, tinggi);
        lapis.add(toast, JLayeredPane.POPUP_LAYER);
        lapis.putClientProperty(KUNCI, toast);
        lapis.repaint(toast.getBounds());

        Timer waktu = new Timer(LAMA_TAMPIL, e -> hilangkan(lapis, toast));
        waktu.setRepeats(false);
        waktu.start();
    }

    private static void hilangkan(JLayeredPane lapis, Toast toast) {
        if (toast == null || toast.getParent() != lapis) return;
        lapis.remove(toast);
        lapis.repaint(toast.getBounds());
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = Komponen.penaTeks(g);
        g2.setColor(TarotTheme.BG_CARD_ALT);
        g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g2.setColor(TarotTheme.STATUS_TERCAPAI_FG);
        g2.drawRoundRect(0, 0, getWidth() - 1, getHeight() - 1, 20, 20);
        g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        g2.drawOval(18, 14, 16, 16);                                  // lingkaran centang
        g2.drawPolyline(new int[]{22, 25, 30}, new int[]{22, 25, 19}, 3);
        KartuWishlist.tulis(g2, pesan, TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_WHITE, 44, 12, 20);
        g2.dispose();
    }
}
