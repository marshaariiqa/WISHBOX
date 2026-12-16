package view;

import model.Pengguna;
import service.WishManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.RoundRectangle2D;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Halaman Profil: data akun yang sedang masuk dan ringkasan wishlist miliknya.
 * Tombol Keluar berada di header (lihat MainFrame).
 */
class ProfilPanel extends JPanel {
    private static final int LEBAR_ISI = 960;
    private static final DateTimeFormatter BULAN_TAHUN =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"));

    private final JPanel kolom = new JPanel(new GridBagLayout());

    ProfilPanel(Pengguna pengguna, WishManager manager, Runnable kembali) {
        super(null);
        setOpaque(false);
        kolom.setOpaque(false);
        kolom.setBorder(new EmptyBorder(72, 0, 48, 0));

        tambah(new Komponen.Teks("Profil", TarotTheme.FONT_H1, TarotTheme.TEXT_WHITE, 40), 0);
        tambah(judulBagian("Informasi Pengguna"), 36);
        tambah(new KartuPengguna(pengguna), 16);
        tambah(judulBagian("Ringkasan Wishlist"), 36);
        tambah(barisStatistik(manager), 16);
        tambah(new KartuBergabung(pengguna.getTanggalBergabung().format(BULAN_TAHUN)), 36);
        tambah(barisKembali(kembali), 36);
        add(kolom);
    }

    private void tambah(JComponent bagian, int jarakAtas) {
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.gridy = kolom.getComponentCount();
        k.weightx = 1;
        k.fill = GridBagConstraints.HORIZONTAL;
        k.insets = new Insets(jarakAtas, 0, 0, 0);
        kolom.add(bagian, k);
    }

    private static JComponent judulBagian(String teks) {
        return new Komponen.Teks(teks, TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE, 32);
    }

    /** Angka diambil langsung dari WishManager milik akun ini. */
    private static JComponent barisStatistik(WishManager manager) {
        DashboardPanel.KartuStatistik total = new DashboardPanel.KartuStatistik(0, "Total wishlist", null);
        DashboardPanel.KartuStatistik tercapai = new DashboardPanel.KartuStatistik(2, "Wishlist tercapai", null);
        DashboardPanel.KartuStatistik nilai = new DashboardPanel.KartuStatistik(3, "Total nilai wishlist", null);
        total.setNilai(manager.totalWishlist());
        tercapai.setNilai(manager.totalTercapai());
        // jumlah target biaya semua wishlist, bukan dana yang sudah terkumpul
        nilai.setNilai(TarotTheme.formatRupiah(manager.totalNilai()));

        JPanel baris = new JPanel(new GridLayout(1, 3, 24, 0));
        baris.setOpaque(false);
        baris.add(total);
        baris.add(tercapai);
        baris.add(nilai);
        return baris;
    }

    /** Garis pemisah lalu tombol kembali di sisi kiri. */
    private static JComponent barisKembali(Runnable kembali) {
        JPanel baris = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0)) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(167, 139, 250, 51));
                g.fillRect(0, 0, getWidth(), 1);
            }
        };
        baris.setOpaque(false);
        baris.setBorder(new EmptyBorder(25, 0, 0, 0));

        TarotTheme.RoundedButton tombol = TarotTheme.tombolUtama("Kembali ke My Wishlist");
        tombol.setFont(TarotTheme.fontMedium(16));
        // lebar dihitung tombolnya sendiri agar teks tidak terpotong "..."
        tombol.setPreferredSize(new Dimension(tombol.getPreferredSize().width, 48));
        tombol.addActionListener(e -> kembali.run());
        baris.add(tombol);
        return baris;
    }

    // Lebar isi 960 px di tengah; menyempit bila jendela kecil.
    @Override public Dimension getPreferredSize() {
        return new Dimension(LEBAR_ISI + 96, kolom.getPreferredSize().height);
    }

    @Override public void doLayout() {
        int lebar = Math.min(LEBAR_ISI, getWidth() - 96);
        kolom.setBounds((getWidth() - lebar) / 2, 0, lebar, kolom.getPreferredSize().height);
    }

    /** Latar kartu bersudut bulat dengan garis tipis. */
    private static void lukisKartu(Graphics2D g2, int lebar, int tinggi) {
        RoundRectangle2D kotak = new RoundRectangle2D.Float(0.5f, 0.5f, lebar - 1f, tinggi - 1f,
                TarotTheme.ARC_CARD, TarotTheme.ARC_CARD);
        g2.setColor(TarotTheme.BG_CARD);
        g2.fill(kotak);
        g2.setColor(TarotTheme.BORDER_SUBTLE);
        g2.draw(kotak);
    }

    // ==================== KARTU PENGGUNA ====================
    private static class KartuPengguna extends JPanel {
        private static final int TINGGI = 122;
        private static final int LEBAR_CARA_MASUK = 243;
        private final Pengguna pengguna;

        KartuPengguna(Pengguna pengguna) {
            this.pengguna = pengguna;
            setOpaque(false);
            getAccessibleContext().setAccessibleName(pengguna.getNamaLengkap() + ", "
                    + pengguna.getEmail() + ", cara masuk " + pengguna.getMetodeLogin());
        }

        @Override public Dimension getPreferredSize() { return new Dimension(600, TINGGI); }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            lukisKartu(g2, getWidth(), getHeight());

            String nama = pengguna.getNamaLengkap().trim();
            String huruf = nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase();
            g2.setColor(TarotTheme.VIOLET_PRIMARY);
            g2.fillOval(25, 25, 72, 72);
            KartuWishlist.tulis(g2, huruf, TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE,
                    25 + (72 - Komponen.lebarTeks(huruf, TarotTheme.FONT_H2)) / 2, 25, 72);

            int garis = getWidth() - 25 - LEBAR_CARA_MASUK;
            int lebarNama = garis - 24 - 121;
            KartuWishlist.tulis(g2, KartuWishlist.potong(nama, TarotTheme.FONT_H2, lebarNama),
                    TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE, 121, 33, 32);
            KartuWishlist.tulis(g2, KartuWishlist.potong(pengguna.getEmail(), TarotTheme.FONT_BODY, lebarNama),
                    TarotTheme.FONT_BODY, TarotTheme.TEXT_MUTED, 121, 69, 20);

            g2.setColor(TarotTheme.BORDER_SUBTLE);
            g2.fillRect(garis, 37, 1, 48);
            KartuWishlist.tulis(g2, "Cara masuk", TarotTheme.FONT_BODY, TarotTheme.TEXT_MUTED,
                    garis + 25, 41, 20);
            KartuWishlist.tulis(g2, pengguna.getMetodeLogin(), TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_WHITE,
                    garis + 25, 65, 20);
            g2.dispose();
        }
    }

    // ==================== KARTU TANGGAL BERGABUNG ====================
    private static class KartuBergabung extends JPanel {
        private final String bulan;

        KartuBergabung(String bulan) {
            this.bulan = bulan;
            setOpaque(false);
            getAccessibleContext().setAccessibleName("Bergabung dengan WISHBOX " + bulan);
        }

        @Override public Dimension getPreferredSize() { return new Dimension(600, 70); }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            lukisKartu(g2, getWidth(), getHeight());
            KartuWishlist.tulis(g2, "Bergabung dengan WISHBOX", TarotTheme.FONT_BODY,
                    TarotTheme.TEXT_SECONDARY, 25, 25, 20);
            KartuWishlist.tulis(g2, bulan, TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_WHITE,
                    getWidth() - 25 - Komponen.lebarTeks(bulan, TarotTheme.FONT_MEDIUM), 25, 20);
            g2.dispose();
        }
    }
}
