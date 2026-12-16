package view;

import exception.WishboxException;
import model.Keinginan;
import service.WishManager;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/** Konfirmasi "Hapus Wishlist?". Data baru dihapus setelah tombol Hapus ditekan. */
class DialogHapus extends Modal {
    private final TarotTheme.RoundedButton hapus = TarotTheme.tombolBahaya("Hapus");
    private final Komponen.Teks galat =
            new Komponen.Teks("", TarotTheme.FONT_SMALL, TarotTheme.TEXT_ERROR, 16, 416, false);
    private JPanel aksi;

    DialogHapus(JFrame jendela, WishManager manager, Keinginan wish, Runnable setelahHapus) {
        super(jendela, 480);

        JComponent ikon = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(48, 48); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = TarotTheme.halus(g);
                g2.setColor(TarotTheme.DANGER_BG);
                g2.fillOval(0, 0, 48, 48);
                lukisSampah(g2, 12, 12, 24, TarotTheme.TEXT_ERROR);
                g2.dispose();
            }
        };
        JPanel tutupWadah = new JPanel(new BorderLayout());
        tutupWadah.setOpaque(false);
        tutupWadah.add(FormWishDialog.tombolTutup(36, this::tutup), BorderLayout.NORTH);
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(ikon, BorderLayout.WEST);
        kepala.add(tutupWadah, BorderLayout.EAST);

        tambah(kepala, 0);
        tambah(new Komponen.Teks("Hapus Wishlist?", TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE, 32), 24);
        tambah(new Komponen.Teks("Apakah kamu yakin ingin menghapus wishlist ini? "
                + "Data yang sudah dihapus tidak dapat dikembalikan.",
                TarotTheme.FONT_BODY, TarotTheme.TEXT_SECONDARY, 20, 416, false), 4);
        tambah(new Ringkasan(new String[]{"Wishlist"}, new String[]{wish.getNama()},
                new Font[]{TarotTheme.FONT_MEDIUM}), 24);
        galat.setVisible(false);
        tambah(galat, 12);
        aksi = barisAksi(hapus);
        tambah(aksi, 24);

        hapus.addActionListener(e -> {
            try {
                manager.hapus(wish.getId());
            } catch (WishboxException ex) {
                galat.setTeks(ex.getMessage());
                galat.setVisible(true);
                susunUlang();
                return;
            }
            tutup();
            setelahHapus.run();
        });
    }

    /** Fokus awal di tombol Batal agar tidak terhapus tanpa sengaja. */
    void tampilkan() {
        tampilkan((JComponent) aksi.getComponent(0));
    }

    /** Ikon tempat sampah bergaris, digambar di kotak bersisi "sisi". */
    static void lukisSampah(Graphics2D asal, int x, int y, int sisi, Color warna) {
        Graphics2D g2 = (Graphics2D) asal.create();
        g2.translate(x, y);
        g2.scale(sisi / 24.0, sisi / 24.0);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D p = new Path2D.Float();
        p.moveTo(4, 7); p.lineTo(20, 7);
        p.moveTo(9, 7); p.lineTo(9, 4); p.lineTo(15, 4); p.lineTo(15, 7);
        p.moveTo(6, 7); p.lineTo(7, 20); p.lineTo(17, 20); p.lineTo(18, 7);
        p.moveTo(10, 11); p.lineTo(10, 16);
        p.moveTo(14, 11); p.lineTo(14, 16);
        g2.draw(p);
        g2.dispose();
    }
}
