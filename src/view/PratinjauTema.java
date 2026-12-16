package view;

import model.Kategori;
import model.Prioritas;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/** Jendela uji untuk memeriksa font, gambar, dan komponen. Bukan bagian dari alur aplikasi. */
public class PratinjauTema {

    public static void main(String[] args) {
        try { UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName()); }
        catch (Exception e) { System.err.println("Look and feel tidak dipakai: " + e.getMessage()); }
        SwingUtilities.invokeLater(() -> {
            JFrame jendela = new JFrame("Pratinjau Tema WISHBOX");
            jendela.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            jendela.setContentPane(isi());
            jendela.pack();
            jendela.setLocationRelativeTo(null);
            jendela.setVisible(true);
        });
    }

    static JPanel isi() {
        JPanel panel = new JPanel();
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(TarotTheme.BG_MAIN);
        panel.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JComponent logoBesar = TarotTheme.createLogoComponent(true);
        logoBesar.setPreferredSize(new Dimension(200, 200));
        panel.add(baris(logoBesar, TarotTheme.createLogoComponent(false)));

        panel.add(baris(
                teks("Judul H1", TarotTheme.FONT_H1, TarotTheme.TEXT_WHITE),
                teks("Judul H2", TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE),
                teks("Teks biasa", TarotTheme.FONT_BODY, TarotTheme.TEXT_SECONDARY),
                teks(TarotTheme.formatRupiah(15_000_000), TarotTheme.FONT_STAT, TarotTheme.TEXT_WHITE)));

        panel.add(baris(
                TarotTheme.tombolUtama("Tambah Wishlist"),
                TarotTheme.tombolSekunder("Batal"),
                TarotTheme.tombolBahaya("Hapus")));

        panel.add(baris(
                TarotTheme.createTipeBadge("Barang"),
                TarotTheme.createKategoriBadge(Kategori.ELEKTRONIK),
                TarotTheme.createPriorityBadge(Prioritas.TINGGI),
                TarotTheme.createPriorityBadge(Prioritas.SEDANG),
                TarotTheme.createPriorityBadge(Prioritas.RENDAH),
                TarotTheme.createStatusBadge(false),
                TarotTheme.createStatusBadge(true)));

        TarotTheme.RoundedProgressBar progres = new TarotTheme.RoundedProgressBar();
        progres.setPreferredSize(new Dimension(580, 8));
        progres.setPercent(60);
        panel.add(baris(progres));

        String[] gambar = {TarotTheme.ILUSTRASI_LAPTOP, TarotTheme.ILUSTRASI_KAMERA, TarotTheme.ILUSTRASI_TABLET,
                TarotTheme.ILUSTRASI_BUKU, TarotTheme.ILUSTRASI_PERJALANAN};
        JPanel ilustrasi = baris();
        int gambarAda = TarotTheme.muatGambar(TarotTheme.LOGO) != null ? 1 : 0;
        for (String path : gambar) {
            ilustrasi.add(TarotTheme.createGambar(path, 112, 112));
            if (TarotTheme.muatGambar(path) != null) gambarAda++;
        }
        panel.add(ilustrasi);

        List<String> hilang = TarotTheme.fontBelumAda();
        panel.add(baris(teks("Gambar ditemukan: " + gambarAda + " dari 6", TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_ACCENT)));
        String statusFont = hilang.isEmpty() ? "Font: lengkap" : "Font belum ada: " + String.join(", ", hilang);
        panel.add(baris(teks("<html><div style='width:420px'>" + statusFont + "</div></html>",
                TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_ACCENT)));
        return panel;
    }

    private static JPanel baris(JComponent... komponen) {
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        baris.setOpaque(false);
        for (JComponent k : komponen) baris.add(k);
        return baris;
    }

    private static JLabel teks(String isi, Font font, Color warna) {
        JLabel label = new JLabel(isi);
        label.setFont(font);
        label.setForeground(warna);
        return label;
    }
}