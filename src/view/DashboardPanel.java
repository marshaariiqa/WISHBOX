package view;

import model.Kategori;
import model.Keinginan;
import model.Prioritas;
import service.WishManager;
import service.WishQuery;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ComponentAdapter;
import java.awt.event.ComponentEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/** Halaman "My Wishlist": statistik, pencarian, filter, urutan, dan kartu wishlist. */
public class DashboardPanel extends JPanel {
    private static final String[] NAMA_TAB = {"Semua", "Barang", "Pencapaian", "Sudah Tercapai"};
    private static final int LEBAR_DUA_KOLOM = 1064;

    private final WishManager manager;
    private final Consumer<String> bukaDetail;

    private final KartuStatistik statTotal = new KartuStatistik(0, "Total Wishlist", "Semua keinginan");
    private final KartuStatistik statProses = new KartuStatistik(1, "Sedang Diusahakan", "Dalam progres");
    private final KartuStatistik statTercapai = new KartuStatistik(2, "Sudah Tercapai", "Wishlist terwujud");

    private final KontrolFilter.KolomCari kolomCari;
    private final KontrolFilter.Chip[] tab = new KontrolFilter.Chip[NAMA_TAB.length];
    private final KontrolFilter.Pilihan pilihKategori;
    private final KontrolFilter.Pilihan pilihPrioritas;
    private final KontrolFilter.Pilihan pilihUrutan;

    private final JPanel kisi = new JPanel();
    private int tabAktif = 0;
    private int jumlahKolom = 2;

    public DashboardPanel(WishManager manager, Runnable tambahWishlist, Consumer<String> bukaDetail) {
        this.manager = manager;
        this.bukaDetail = bukaDetail;
        this.kolomCari = new KontrolFilter.KolomCari(this::tampilkanHasil);

        List<String> kategori = new ArrayList<>();
        kategori.add("Semua Kategori");
        for (Kategori k : Kategori.values()) kategori.add(k.toString());
        List<String> prioritas = new ArrayList<>();
        prioritas.add("Semua Prioritas");
        for (Prioritas p : Prioritas.values()) prioritas.add(p.toString());

        pilihKategori = new KontrolFilter.Pilihan("", kategori.toArray(new String[0]), this::tampilkanHasil);
        pilihPrioritas = new KontrolFilter.Pilihan("", prioritas.toArray(new String[0]), this::tampilkanHasil);
        pilihUrutan = new KontrolFilter.Pilihan("Urutkan: ",
                new String[]{"Terbaru", "Prioritas Tertinggi", "Prioritas Terendah"}, this::tampilkanHasil);

        setOpaque(false);
        setLayout(new GridBagLayout());
        setBorder(new EmptyBorder(24, 48, 48, 48));

        tambahBaris(baris(statTotal, statProses, statTercapai), 0);
        tambahBaris(buatJudul(tambahWishlist), 24);
        tambahBaris(kolomCari, 24);
        tambahBaris(buatBarisTab(), 16);
        tambahBaris(baris(pilihKategori, pilihPrioritas, pilihUrutan), 16);
        tambahBaris(new Komponen.Teks("Your Wishes", TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE, 32), 24);
        kisi.setOpaque(false);
        tambahBaris(kisi, 24);

        GridBagConstraints sisa = new GridBagConstraints();   // mendorong isi ke atas
        sisa.gridx = 0;
        sisa.gridy = getComponentCount();
        sisa.weighty = 1;
        add(Box.createGlue(), sisa);

        // jendela sempit: kartu satu kolom agar isinya tidak terpotong
        addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) {
                int kolom = getWidth() - 96 >= LEBAR_DUA_KOLOM ? 2 : 1;
                if (kolom != jumlahKolom) {
                    jumlahKolom = kolom;
                    tampilkanHasil();
                }
            }
        });
    }

    /** Memuat ulang angka statistik dan daftar kartu dari data terbaru. */
    public void segarkan() {
        int total = manager.totalWishlist();
        int tercapai = manager.totalTercapai();
        statTotal.setNilai(total);
        statProses.setNilai(total - tercapai);
        statTercapai.setNilai(tercapai);
        tampilkanHasil();
    }

    /** Menerapkan pencarian, tab, filter, dan urutan secara bersamaan. */
    private void tampilkanHasil() {
        WishQuery q = new WishQuery().keyword(kolomCari.getText());
        if (tabAktif == 1) q.type("Barang");
        if (tabAktif == 2) q.type("Pencapaian");
        if (tabAktif == 3) q.achievedOnly(true);
        if (pilihKategori.getIndeks() > 0) q.kategori(Kategori.values()[pilihKategori.getIndeks() - 1]);

        List<Keinginan> hasil = new ArrayList<>(manager.query(q));
        Collections.reverse(hasil);   // yang terakhir ditambahkan tampil paling depan ("Terbaru")

        if (pilihPrioritas.getIndeks() > 0) {
            Prioritas dipilih = Prioritas.values()[pilihPrioritas.getIndeks() - 1];
            hasil.removeIf(w -> w.getPrioritas() != dipilih);
        }
        Comparator<Keinginan> tingkat = Comparator.comparingInt(w -> w.getPrioritas().getTingkat());
        if (pilihUrutan.getIndeks() == 1) hasil.sort(tingkat);
        if (pilihUrutan.getIndeks() == 2) hasil.sort(tingkat.reversed());

        kisi.removeAll();
        if (hasil.isEmpty()) {
            kisi.setLayout(new GridLayout(1, 1));
            kisi.add(manager.totalWishlist() == 0
                    ? new PanelKosong("Belum ada wishlist", "Klik Tambah Wishlist untuk menambahkan keinginan pertamamu.")
                    : new PanelKosong("Wishlist tidak ditemukan", "Coba kata kunci lain atau ubah filter."));
        } else {
            kisi.setLayout(new GridLayout(0, jumlahKolom, 24, 24));
            for (Keinginan w : hasil) {
                KartuWishlist kartu = new KartuWishlist(w);
                kartu.addActionListener(e -> bukaDetail.accept(w.getId()));
                kisi.add(kartu);
            }
        }
        kisi.revalidate();
        kisi.repaint();
    }

    private JPanel buatJudul(Runnable tambahWishlist) {
        JPanel judul = new JPanel();
        judul.setOpaque(false);
        judul.setLayout(new BoxLayout(judul, BoxLayout.Y_AXIS));
        Komponen.Teks sapaan = new Komponen.Teks("Welcome back!", TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_ACCENT, 20);
        Komponen.Teks utama = new Komponen.Teks("My Wishlist", TarotTheme.FONT_H1, TarotTheme.TEXT_WHITE, 40);
        Komponen.Teks ajakan = new Komponen.Teks("Kelola keinginanmu dan wujudkan satu per satu.",
                TarotTheme.FONT_BODY, TarotTheme.TEXT_SECONDARY, 20);
        for (Komponen.Teks t : new Komponen.Teks[]{sapaan, utama, ajakan}) t.setAlignmentX(Component.LEFT_ALIGNMENT);
        judul.add(sapaan);
        judul.add(Box.createVerticalStrut(4));
        judul.add(utama);
        judul.add(Box.createVerticalStrut(4));
        judul.add(ajakan);

        TarotTheme.RoundedButton tambah = TarotTheme.tombolUtama("Tambah Wishlist");
        tambah.setFont(TarotTheme.fontMedium(16));
        tambah.addActionListener(e -> tambahWishlist.run());
        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        kanan.add(tambah);

        JPanel panel = new JPanel(new BorderLayout());
        panel.setOpaque(false);
        panel.add(judul, BorderLayout.WEST);
        panel.add(kanan, BorderLayout.EAST);
        return panel;
    }

    private JPanel buatBarisTab() {
        JPanel panel = new JPanel();
        panel.setOpaque(false);
        panel.setLayout(new BoxLayout(panel, BoxLayout.X_AXIS));
        for (int i = 0; i < NAMA_TAB.length; i++) {
            final int nomor = i;
            tab[i] = new KontrolFilter.Chip(NAMA_TAB[i]);
            tab[i].setAktif(i == tabAktif);
            tab[i].addActionListener(e -> {
                tabAktif = nomor;
                for (int j = 0; j < tab.length; j++) tab[j].setAktif(j == tabAktif);
                tampilkanHasil();
            });
            if (i > 0) panel.add(Box.createHorizontalStrut(8));
            panel.add(tab[i]);
        }
        panel.add(Box.createHorizontalGlue());
        return panel;
    }

    private static JPanel baris(JComponent... isi) {
        JPanel panel = new JPanel(new GridLayout(1, isi.length, 24, 0));
        panel.setOpaque(false);
        for (JComponent c : isi) panel.add(c);
        return panel;
    }

    private void tambahBaris(JComponent komponen, int jarakAtas) {
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.gridy = getComponentCount();
        k.weightx = 1;
        k.fill = GridBagConstraints.HORIZONTAL;
        k.insets = new Insets(jarakAtas, 0, 0, 0);
        add(komponen, k);
    }

    // ==================== KARTU STATISTIK ====================
    /** Kartu angka ringkasan; dipakai Dashboard dan halaman Profil. */
    static class KartuStatistik extends JPanel {
        private final int ikon;
        private final String label;
        private final String keterangan;   // null: tanpa baris keterangan (halaman Profil)
        private String nilai = "0";

        KartuStatistik(int ikon, String label, String keterangan) {
            this.ikon = ikon;
            this.label = label;
            this.keterangan = keterangan;
            setOpaque(false);
        }

        void setNilai(int nilai) {
            setNilai(String.valueOf(nilai));
        }

        void setNilai(String nilai) {
            this.nilai = nilai;
            getAccessibleContext().setAccessibleDescription(label + " " + nilai);
            repaint();
        }

        @Override public Dimension getPreferredSize() {
            return new Dimension(240, keterangan == null ? 158 : 176);
        }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            RoundRectangle2D kotak = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f,
                    TarotTheme.ARC_CARD, TarotTheme.ARC_CARD);
            g2.setColor(TarotTheme.BG_CARD);
            g2.fill(kotak);
            g2.setColor(TarotTheme.BORDER_SUBTLE);
            g2.draw(kotak);

            g2.setColor(TarotTheme.BG_CARD_ALT);
            g2.fillRoundRect(21, 21, 40, 40, TarotTheme.ARC_MEDIUM, TarotTheme.ARC_MEDIUM);
            lukisIkon(g2, 31, 31);

            g2.setFont(TarotTheme.FONT_MEDIUM);
            g2.setColor(TarotTheme.TEXT_SECONDARY);
            g2.drawString(label, 21, 88);
            Font huruf = TarotTheme.FONT_STAT;   // mengecil bila angkanya tidak muat
            while (huruf.getSize() > 16 && Komponen.lebarTeks(nilai, huruf) > getWidth() - 42) {
                huruf = huruf.deriveFont(huruf.getSize2D() - 1f);
            }
            g2.setFont(huruf);
            g2.setColor(TarotTheme.TEXT_WHITE);
            g2.drawString(nilai, 21, 128);
            if (keterangan != null) {
                g2.setFont(TarotTheme.FONT_SMALL);
                g2.setColor(TarotTheme.TEXT_MUTED);
                g2.drawString(keterangan, 21, 153);
            }
            g2.dispose();
        }

        /** Ikon garis 20 px: 0 = hadiah, 1 = grafik naik, 2 = centang, 3 = dompet. */
        private void lukisIkon(Graphics2D asal, int x, int y) {
            Graphics2D g2 = (Graphics2D) asal.create();
            g2.translate(x, y);
            g2.setColor(TarotTheme.TEXT_ACCENT);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D p = new Path2D.Float();
            if (ikon == 0) {
                g2.drawRect(3, 9, 14, 8);
                g2.drawRect(2, 6, 16, 3);
                g2.drawLine(10, 6, 10, 17);
                p.moveTo(10, 6); p.curveTo(3, 5, 6, -1, 10, 6); p.curveTo(14, -1, 17, 5, 10, 6);
            } else if (ikon == 1) {
                p.moveTo(3, 14); p.lineTo(8, 9); p.lineTo(11, 12); p.lineTo(17, 6);
                p.moveTo(12, 6); p.lineTo(17, 6); p.lineTo(17, 11);
            } else if (ikon == 2) {
                g2.drawOval(2, 2, 16, 16);
                p.moveTo(6.5, 10); p.lineTo(9, 12.5); p.lineTo(13.5, 7.5);
            } else {
                g2.drawRoundRect(2, 4, 16, 13, 5, 5);
                p.moveTo(18, 8.5); p.lineTo(13, 8.5); p.curveTo(10.5, 8.5, 10.5, 12.5, 13, 12.5);
                p.lineTo(18, 12.5);
                p.moveTo(13.5, 10.5); p.lineTo(13.6, 10.5);
            }
            g2.draw(p);
            g2.dispose();
        }
    }

    // ==================== KEADAAN KOSONG ====================
    private static class PanelKosong extends JComponent {
        private final String judul;
        private final String saran;

        PanelKosong(String judul, String saran) {
            this.judul = judul;
            this.saran = saran;
        }

        @Override public Dimension getPreferredSize() { return new Dimension(480, 260); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int w = getWidth(), h = getHeight();
            RoundRectangle2D kotak = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f,
                    TarotTheme.ARC_CARD, TarotTheme.ARC_CARD);
            g2.setColor(TarotTheme.BG_CARD);
            g2.fill(kotak);
            g2.setColor(TarotTheme.BORDER_SUBTLE);
            g2.draw(kotak);
            g2.setFont(TarotTheme.FONT_H3);
            g2.setColor(TarotTheme.TEXT_WHITE);
            g2.drawString(judul, (w - Komponen.lebarTeks(judul, g2.getFont())) / 2f, h / 2f - 4);
            g2.setFont(TarotTheme.FONT_BODY);
            g2.setColor(TarotTheme.TEXT_SECONDARY);
            g2.drawString(saran, (w - Komponen.lebarTeks(saran, g2.getFont())) / 2f, h / 2f + 28);
            g2.dispose();
        }
    }
}
