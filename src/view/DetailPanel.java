package view;

import model.Keinginan;
import model.KeinginanPencapaian;
import model.Prioritas;
import model.RiwayatTabungan;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

/**
 * Halaman Detail Wishlist: informasi, progress tabungan, riwayat setoran, serta tombol
 * Kembali, Edit, Hapus, dan Tambah Tabungan. Data hanya ditampilkan; perubahan dilakukan
 * lewat dialog yang dipanggil dari MainFrame.
 */
class DetailPanel extends JPanel {
    static final int LEBAR_ISI = 1104;   // lebar isi halaman di Figma
    private static final int TINGGI_GAMBAR = 320;
    private static final int TINGGI_PROGRES = 208;
    private static final int TINGGI_BARIS = 55;
    private static final String[] URUTAN = {"pertama", "kedua", "ketiga", "keempat", "kelima",
            "keenam", "ketujuh", "kedelapan", "kesembilan", "kesepuluh"};

    private final Tombol kembali;
    private final Komponen.Teks judul =
            new Komponen.Teks("Detail Wishlist", TarotTheme.FONT_H1, TarotTheme.TEXT_WHITE, 40);
    private final JComponent gambar;     // null bila tidak ditampilkan
    private final JComponent lencana;
    private final NamaWish nama;
    private final Komponen.Teks dibuat;
    private final Komponen.Teks target;  // hanya untuk Pencapaian
    private final Tombol edit;
    private final Tombol hapus;
    private final Progres progres;
    private final Komponen.Teks judulRiwayat =
            new Komponen.Teks("Riwayat Tabungan", TarotTheme.FONT_H3, TarotTheme.TEXT_WHITE, 28);
    private final List<JComponent> baris = new ArrayList<>();
    private int tinggiTerakhir;

    DetailPanel(Keinginan wish, Runnable aksiKembali, Runnable aksiEdit, Runnable aksiHapus, Runnable aksiTambah) {
        super(null);
        setOpaque(false);

        kembali = new Tombol("Kembali ke My Wishlist", TarotTheme.TEXT_SECONDARY, Tombol.PANAH, true);
        kembali.addActionListener(e -> aksiKembali.run());
        edit = new Tombol("Edit", TarotTheme.TEXT_ACCENT, Tombol.PENSIL, false);
        edit.addActionListener(e -> aksiEdit.run());
        hapus = new Tombol("Hapus", TarotTheme.TEXT_ERROR, Tombol.SAMPAH, false);
        hapus.addActionListener(e -> aksiHapus.run());

        // Figma: Barang selalu punya bingkai gambar; Pencapaian hanya bila pengguna memilih gambar.
        boolean pencapaian = wish instanceof KeinginanPencapaian;
        boolean adaPilihan = TarotTheme.muatGambar(wish.getPathGambar()) != null;
        gambar = !pencapaian || adaPilihan ? new Bingkai(wish) : null;

        lencana = baris4Lencana(wish);
        nama = new NamaWish(wish.getNama());
        dibuat = new Komponen.Teks("Ditambahkan pada " + TarotTheme.formatTanggal(wish.getTanggalDibuat()),
                TarotTheme.FONT_BODY, TarotTheme.TEXT_MUTED, 20);
        target = pencapaian
                ? new Komponen.Teks("Target tanggal: " + TarotTheme.formatTanggal(
                        ((KeinginanPencapaian) wish).getTargetTanggal()),
                        TarotTheme.FONT_BODY, TarotTheme.TEXT_MUTED, 20)
                : null;
        progres = new Progres(wish, aksiTambah);

        for (JComponent c : new JComponent[]{kembali, judul, gambar, lencana, nama, dibuat, target,
                edit, hapus, progres, judulRiwayat}) {
            if (c != null) add(c);
        }

        List<RiwayatTabungan> riwayat = wish.getRiwayatTabungan();
        for (int i = riwayat.size() - 1; i >= 0; i--) {   // setoran terbaru di atas
            baris.add(new Baris(riwayat.get(i), i + 1));
        }
        if (baris.isEmpty()) {
            baris.add(new Komponen.Teks("Belum ada riwayat tabungan.",
                    TarotTheme.FONT_BODY, TarotTheme.TEXT_MUTED, 40));
        }
        for (JComponent b : baris) add(b);
    }

    // ==================== TATA LETAK ====================
    @Override public Dimension getPreferredSize() {
        tinggiTerakhir = susun(getWidth() > 0 ? getWidth() : 1440, false);
        return new Dimension(800, tinggiTerakhir);
    }

    @Override public void doLayout() {
        if (susun(getWidth(), true) != tinggiTerakhir) {
            SwingUtilities.invokeLater(this::revalidate);   // nama terbungkus berbeda setelah lebar berubah
        }
    }

    /** Menghitung (dan bila pasang = true, menerapkan) posisi semua bagian. Mengembalikan tinggi halaman. */
    private int susun(int lebarHalaman, boolean pasang) {
        int w = Math.min(LEBAR_ISI, lebarHalaman - 96);
        int x = (lebarHalaman - w) / 2;
        int y = 40;

        taruh(pasang, kembali, x, y, kembali.getPreferredSize().width, 36);
        y += 36 + 12;
        taruh(pasang, judul, x, y, w, 40);
        y += 40 + 20;

        int xInfo = x, lebarInfo = w;
        if (gambar != null) {
            int lebarGambar = Math.min(460, (int) Math.round(w * 0.42));
            taruh(pasang, gambar, x, y, lebarGambar, TINGGI_GAMBAR);
            xInfo = x + lebarGambar + 48;
            lebarInfo = w - lebarGambar - 48;
        }
        int yy = y;
        taruh(pasang, lencana, xInfo, yy, lebarInfo, 24);
        yy += 24 + 16;
        int tinggiNama = nama.tinggiUntuk(lebarInfo);
        taruh(pasang, nama, xInfo, yy, lebarInfo, tinggiNama);
        yy += tinggiNama + 16;
        taruh(pasang, dibuat, xInfo, yy, lebarInfo, 20);
        yy += 20 + 16;
        if (target != null) {
            taruh(pasang, target, xInfo, yy, lebarInfo, 20);
            yy += 20 + 16;
        }
        int lebarEdit = edit.getPreferredSize().width;
        taruh(pasang, edit, xInfo, yy, lebarEdit, 40);
        taruh(pasang, hapus, xInfo + lebarEdit + 12, yy, hapus.getPreferredSize().width, 40);
        yy += 40;
        y = gambar != null ? Math.max(y + TINGGI_GAMBAR, yy) : yy;
        y += 20;

        taruh(pasang, progres, x, y, w, TINGGI_PROGRES);
        y += TINGGI_PROGRES + 20;
        taruh(pasang, judulRiwayat, x, y, w, 28);
        y += 28 + 8;
        for (JComponent b : baris) {
            int tinggi = b.getPreferredSize().height;
            taruh(pasang, b, x, y, w, tinggi);
            y += tinggi;
        }
        return y + 40;
    }

    private static void taruh(boolean pasang, Component c, int x, int y, int w, int h) {
        if (pasang) c.setBounds(x, y, w, h);
    }

    // ==================== BAGIAN HALAMAN ====================
    private static JComponent baris4Lencana(Keinginan wish) {
        Prioritas p = wish.getPrioritas();
        boolean tercapai = wish.isTercapai();
        return new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Komponen.penaTeks(g);
                int x = 0;
                x += KartuWishlist.lencana(g2, wish.getLabelTipe(), x, 0, TarotTheme.BG_CARD_ALT,
                        TarotTheme.TEXT_ACCENT, TarotTheme.BORDER_SUBTLE) + 8;
                x += KartuWishlist.lencana(g2, wish.getKategori().toString(), x, 0, TarotTheme.BG_CARD_ALT,
                        TarotTheme.TEXT_ACCENT, TarotTheme.BORDER_SUBTLE) + 8;
                x += KartuWishlist.lencana(g2, p.toString(), x, 0,
                        p == Prioritas.TINGGI ? TarotTheme.PRIO_HIGH_BG
                                : p == Prioritas.SEDANG ? TarotTheme.PRIO_MED_BG : TarotTheme.PRIO_LOW_BG,
                        p == Prioritas.TINGGI ? TarotTheme.PRIO_HIGH_FG
                                : p == Prioritas.SEDANG ? TarotTheme.PRIO_MED_FG : TarotTheme.PRIO_LOW_FG,
                        null) + 8;
                KartuWishlist.lencana(g2, tercapai ? "Tercapai" : "Dalam Proses", x, 0,
                        tercapai ? TarotTheme.STATUS_TERCAPAI_BG : TarotTheme.STATUS_PROSES_BG,
                        tercapai ? TarotTheme.STATUS_TERCAPAI_FG : TarotTheme.STATUS_PROSES_FG, null);
                g2.dispose();
            }
        };
    }

    /** Nama wishlist berukuran besar; nama panjang turun ke baris berikutnya. */
    private static class NamaWish extends JComponent {
        private final String teks;

        NamaWish(String teks) {
            this.teks = teks;
            setToolTipText(teks.length() > 40 ? teks : null);
        }

        int tinggiUntuk(int lebar) { return bungkus(lebar).size() * 40; }

        private List<String> bungkus(int lebar) {
            List<String> hasil = new ArrayList<>();
            String isi = "";
            for (String kata : teks.trim().split("\\s+")) {
                String coba = isi.isEmpty() ? kata : isi + " " + kata;
                if (!isi.isEmpty() && Komponen.lebarTeks(coba, TarotTheme.FONT_H1) > lebar) {
                    hasil.add(isi);
                    isi = kata;
                } else {
                    isi = coba;
                }
            }
            hasil.add(isi);
            if (hasil.size() > 3) {   // paling banyak tiga baris
                hasil = new ArrayList<>(hasil.subList(0, 3));
                hasil.set(2, hasil.get(2) + "...");
            }
            hasil.replaceAll(b -> KartuWishlist.potong(b, TarotTheme.FONT_H1, lebar));
            return hasil;
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int y = 0;
            for (String b : bungkus(getWidth())) {
                KartuWishlist.tulis(g2, b, TarotTheme.FONT_H1, TarotTheme.TEXT_WHITE, 0, y, 40);
                y += 40;
            }
            g2.dispose();
        }
    }

    /** Bingkai gambar: ilustrasi di tengah, foto sendiri memenuhi bingkai, atau kosong. */
    private static class Bingkai extends JComponent {
        private final Keinginan wish;

        Bingkai(Keinginan wish) { this.wish = wish; }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = TarotTheme.halus(g);
            int w = getWidth(), h = getHeight();
            RoundRectangle2D kotak = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f,
                    TarotTheme.ARC_CARD, TarotTheme.ARC_CARD);
            g2.setColor(TarotTheme.BG_CARD_ALT);
            g2.fill(kotak);
            String jalur = TarotTheme.jalurGambar(wish);
            BufferedImage img = TarotTheme.muatGambar(jalur);
            if (img != null) {
                if (jalur.startsWith("assets/illustrations/")) {
                    int sisi = (int) Math.round(Math.min(w, h) * 0.88);
                    g2.drawImage(img, (w - sisi) / 2, (h - sisi) / 2, sisi, sisi, null);
                } else {
                    lukisFoto(g2, img, w, h);
                }
            } else if (!TarotTheme.TANPA_GAMBAR.equals(wish.getPathGambar())) {
                TarotTheme.lukisBintang(g2, w / 2, h / 2, 40, TarotTheme.GOLD);
            }
            g2.setColor(TarotTheme.BORDER_SUBTLE);
            g2.draw(kotak);
            g2.dispose();
        }

        /** Foto dipotong tengah agar memenuhi bingkai, dengan sudut membulat yang halus. */
        private void lukisFoto(Graphics2D g2, BufferedImage foto, int w, int h) {
            double layar = g2.getTransform().getScaleX();   // 2.0 pada layar Retina
            BufferedImage lapis = new BufferedImage((int) Math.ceil(w * layar), (int) Math.ceil(h * layar),
                    BufferedImage.TYPE_INT_ARGB);
            Graphics2D l = TarotTheme.halus(lapis.getGraphics());
            l.scale(layar, layar);
            l.fill(new RoundRectangle2D.Float(0, 0, w, h, TarotTheme.ARC_CARD, TarotTheme.ARC_CARD));
            l.setComposite(AlphaComposite.SrcIn);
            double s = Math.max(w / (double) foto.getWidth(), h / (double) foto.getHeight());
            int lw = (int) Math.ceil(foto.getWidth() * s), lh = (int) Math.ceil(foto.getHeight() * s);
            l.drawImage(foto, (w - lw) / 2, (h - lh) / 2, lw, lh, null);
            l.dispose();
            g2.drawImage(lapis, 0, 0, w, h, null);
        }
    }

    /** Kartu "Progress Tabungan": empat angka, batang progress, dan tombol Tambah Tabungan. */
    private static class Progres extends TarotTheme.RoundedPanel {
        private final Keinginan wish;
        private final Tombol tambah = new Tombol("+ Tambah Tabungan", TarotTheme.TEXT_WHITE, Tombol.TANPA_IKON, false);

        Progres(Keinginan wish, Runnable aksiTambah) {
            super(TarotTheme.ARC_CARD, TarotTheme.BG_CARD, TarotTheme.BORDER_SUBTLE);
            this.wish = wish;
            setLayout(null);
            tambah.utama = true;
            tambah.setEnabled(!wish.isTercapai());   // sesuai Figma: nonaktif setelah tercapai
            tambah.addActionListener(e -> aksiTambah.run());
            add(tambah);
        }

        @Override public void doLayout() {
            int lebar = tambah.getPreferredSize().width;
            tambah.setBounds(getWidth() - 32 - lebar, 24, lebar, 40);
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Komponen.penaTeks(g);
            KartuWishlist.tulis(g2, "Progress Tabungan", TarotTheme.FONT_H3, TarotTheme.TEXT_WHITE, 32, 30, 28);

            String[] label = {"Target Biaya", "Dana Terkumpul", "Sisa Kekurangan", "Progress"};
            String[] nilai = {TarotTheme.formatRupiah(wish.hitungTotalTarget()),
                    TarotTheme.formatRupiah(wish.getDanaTerkumpul()),
                    TarotTheme.formatRupiah(wish.hitungSisaKekurangan()),
                    KartuWishlist.persenTampil(wish) + "%"};
            Color[] warna = {TarotTheme.TEXT_WHITE, TarotTheme.TEXT_ACCENT, TarotTheme.TEXT_WHITE, TarotTheme.GOLD};
            int dalam = getWidth() - 64;
            int kolom = (dalam - 3 - 6 * 24) / 4;
            int atas = 24 + 40 + 24;
            for (int i = 0; i < 4; i++) {
                int x = 32 + i * (kolom + 49);
                KartuWishlist.tulis(g2, label[i], TarotTheme.FONT_BODY, TarotTheme.TEXT_MUTED, x, atas, 20);
                Font huruf = TarotTheme.FONT_ANGKA_BESAR;   // diperkecil bila angkanya sangat panjang
                while (huruf.getSize() > 14 && Komponen.lebarTeks(nilai[i], huruf) > kolom + 12) {
                    huruf = huruf.deriveFont(huruf.getSize() - 1f);
                }
                KartuWishlist.tulis(g2, nilai[i], huruf, warna[i], x, atas + 24, 32);
                if (i < 3) {
                    g2.setColor(TarotTheme.BORDER_SUBTLE);
                    g2.fillRect(x + kolom + 24, atas + 4, 1, 48);
                }
            }

            int yBatang = atas + 56 + 24;
            g2.setColor(TarotTheme.TRACK_BAR);
            g2.fillRoundRect(32, yBatang, dalam, 16, 16, 16);
            double persen = wish.hitungPersentaseProgress();
            if (persen > 0) {
                g2.setColor(TarotTheme.GOLD);
                g2.fillRoundRect(32, yBatang, Math.max(16, (int) Math.round(dalam * persen / 100)), 16, 16, 16);
            }
            g2.dispose();
        }
    }

    /** Satu baris riwayat: "Tabungan ke-n", tanggal dan catatan, serta nominal di kanan. */
    private static class Baris extends JComponent {
        private final String judul;
        private final String keterangan;
        private final String nominal;

        Baris(RiwayatTabungan r, int ke) {
            judul = "Tabungan " + (ke <= URUTAN.length ? URUTAN[ke - 1] : "ke-" + ke);
            String catatan = r.getCatatan() == null || r.getCatatan().equals("-") ? "" : " \u00B7 " + r.getCatatan();
            keterangan = TarotTheme.formatTanggal(r.getTanggal()) + catatan;
            nominal = TarotTheme.formatRupiah(r.getNominal());
            setToolTipText(catatan.length() > 60 ? r.getCatatan() : null);
        }

        @Override public Dimension getPreferredSize() { return new Dimension(100, TINGGI_BARIS); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int lebarNominal = Komponen.lebarTeks(nominal, TarotTheme.FONT_ANGKA);
            int sisa = getWidth() - lebarNominal - 24;
            KartuWishlist.tulis(g2, judul, TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_WHITE, 0, 8, 20);
            KartuWishlist.tulis(g2, KartuWishlist.potong(keterangan, TarotTheme.FONT_SMALL, sisa),
                    TarotTheme.FONT_SMALL, TarotTheme.TEXT_MUTED, 0, 30, 16);
            KartuWishlist.tulis(g2, nominal, TarotTheme.FONT_ANGKA, TarotTheme.TEXT_WHITE,
                    getWidth() - lebarNominal, 17, 20);
            g2.setColor(TarotTheme.BORDER_SUBTLE);
            g2.fillRect(0, getHeight() - 1, getWidth(), 1);
            g2.dispose();
        }
    }

    // ==================== TOMBOL ====================
    /** Tombol bergaris (Kembali, Edit, Hapus) atau tombol utama violet (Tambah Tabungan). */
    private static class Tombol extends JButton {
        static final int TANPA_IKON = 0, PANAH = 1, PENSIL = 2, SAMPAH = 3;
        private final Color warna;
        private final int ikon;
        private final boolean kapsul;
        boolean utama;

        Tombol(String teks, Color warna, int ikon, boolean kapsul) {
            super(teks);
            this.warna = warna;
            this.ikon = ikon;
            this.kapsul = kapsul;
            KolomForm.polos(this);
            setFont(kapsul ? TarotTheme.FONT_MEDIUM : TarotTheme.FONT_BOLD);
        }

        @Override public Dimension getPreferredSize() {
            int lebarIkon = ikon == TANPA_IKON ? 0 : (ikon == PANAH ? 20 : 16) + 8;
            int tepi = ikon == TANPA_IKON ? 32 : ikon == PANAH ? 28 : 32;
            return new Dimension(Komponen.lebarTeks(getText(), getFont()) + lebarIkon + tepi, kapsul ? 36 : 40);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int w = getWidth(), h = getHeight();
            int lengkung = kapsul ? h : 20;
            RoundRectangle2D bentuk = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f, lengkung, lengkung);
            boolean disorot = isEnabled() && (getModel().isRollover() || isFocusOwner());
            Color teks = warna;
            if (utama) {
                g2.setColor(!isEnabled() ? TarotTheme.BG_CARD_ALT
                        : disorot ? TarotTheme.VIOLET_PRIMARY.brighter() : TarotTheme.VIOLET_PRIMARY);
                g2.fill(bentuk);
                if (!isEnabled()) teks = new Color(0x8A84AE);
            } else {
                if (disorot) {
                    g2.setColor(TarotTheme.BG_CARD_ALT);
                    g2.fill(bentuk);
                }
                g2.setColor(isFocusOwner() ? TarotTheme.LAVENDER : TarotTheme.BORDER_DEFAULT);
                g2.draw(bentuk);
            }
            int x = ikon == TANPA_IKON ? 16 : ikon == PANAH ? 12 : 16;
            if (ikon == SAMPAH) {
                DialogHapus.lukisSampah(g2, x, (h - 16) / 2, 16, warna);
                x += 24;
            } else if (ikon != TANPA_IKON) {
                x += lukisIkon(g2, x, h / 2) + 8;
            }
            KartuWishlist.tulis(g2, getText(), getFont(), teks, x, (h - 20) / 2, 20);
            g2.dispose();
        }

        private int lukisIkon(Graphics2D g2, int x, int tengah) {
            g2.setColor(warna);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D p = new Path2D.Float();
            if (ikon == PANAH) {
                p.moveTo(x + 16, tengah); p.lineTo(x + 4, tengah);
                p.moveTo(x + 9, tengah - 5); p.lineTo(x + 4, tengah); p.lineTo(x + 9, tengah + 5);
            } else {
                p.moveTo(x + 2, tengah + 6); p.lineTo(x + 3, tengah + 2); p.lineTo(x + 11, tengah - 6);
                p.lineTo(x + 14, tengah - 3); p.lineTo(x + 6, tengah + 5); p.closePath();
                p.moveTo(x + 9, tengah - 4); p.lineTo(x + 12, tengah - 1);
            }
            g2.draw(p);
            return ikon == PANAH ? 20 : 16;
        }
    }
}
