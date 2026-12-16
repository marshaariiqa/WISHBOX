package view;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;

/** Konfirmasi "Keluar dari Akun?" untuk tombol Keluar di halaman Profil. */
class DialogKeluar extends Modal {
    private final JPanel aksi;

    DialogKeluar(JFrame jendela, Runnable keluar) {
        super(jendela, 480);

        JComponent ikon = new JComponent() {
            @Override public Dimension getPreferredSize() { return new Dimension(48, 48); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = TarotTheme.halus(g);
                g2.setColor(TarotTheme.DANGER_BG);
                g2.fillOval(0, 0, 48, 48);
                lukisKeluar(g2, 12, 12, 24, TarotTheme.TEXT_ERROR);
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
        tambah(new Komponen.Teks("Keluar dari Akun?", TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE, 32), 24);
        tambah(new Komponen.Teks("Apakah kamu yakin ingin keluar dari akun WISHBOX?",
                TarotTheme.FONT_BODY, TarotTheme.TEXT_SECONDARY, 20, 416, false), 4);

        TarotTheme.RoundedButton ya = TarotTheme.tombolBahaya("Ya, Keluar");
        ya.addActionListener(e -> {
            tutup();
            keluar.run();
        });
        aksi = barisAksi(ya);
        tambah(aksi, 24);
    }

    /** Fokus awal di tombol Batal agar tidak keluar tanpa sengaja. */
    void tampilkan() {
        tampilkan((JComponent) aksi.getComponent(0));
    }

    /** Ikon pintu keluar bergaris, digambar di kotak bersisi "sisi". */
    static void lukisKeluar(Graphics2D asal, int x, int y, int sisi, Color warna) {
        Graphics2D g2 = (Graphics2D) asal.create();
        g2.translate(x, y);
        g2.scale(sisi / 20.0, sisi / 20.0);
        g2.setColor(warna);
        g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        Path2D garis = new Path2D.Float();
        garis.moveTo(8, 3); garis.lineTo(4, 3); garis.lineTo(4, 17); garis.lineTo(8, 17);
        garis.moveTo(8, 10); garis.lineTo(17, 10);
        garis.moveTo(13, 6); garis.lineTo(17, 10); garis.lineTo(13, 14);
        g2.draw(garis);
        g2.dispose();
    }
}
