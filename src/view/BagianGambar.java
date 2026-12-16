package view;

import model.Keinginan;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

/**
 * Kotak "Upload Gambar" di form, beserta jendela "Pilih Gambar".
 * Gambar dari komputer baru disalin ke folder data saat form disimpan.
 */
final class BagianGambar extends JPanel {
    private static final String[] NAMA = {"Laptop", "Kamera", "Tablet", "Buku"};
    private static final String[] BERKAS = {TarotTheme.ILUSTRASI_LAPTOP, TarotTheme.ILUSTRASI_KAMERA,
            TarotTheme.ILUSTRASI_TABLET, TarotTheme.ILUSTRASI_BUKU};

    private final boolean modeUbah;
    private final Runnable bukaPemilih;
    private String nilai;          // yang disimpan ke data
    private String tampil;         // gambar yang ditampilkan di kotak; null = belum ada
    private File berkasBaru;       // berkas dari komputer yang belum disalin

    BagianGambar(Keinginan lama, Runnable bukaPemilih) {
        this.modeUbah = lama != null;
        this.bukaPemilih = bukaPemilih;
        this.nilai = lama == null || lama.getPathGambar() == null ? "" : lama.getPathGambar();
        this.tampil = lama == null ? null : TarotTheme.jalurGambar(lama);
        setOpaque(false);
        susun();
    }

    String getTampil() { return tampil; }

    void pilihIlustrasi(String jalur) {
        nilai = jalur;
        tampil = jalur;
        berkasBaru = null;
        susun();
    }

    /** Memakai gambar dari komputer. Mengembalikan false bila berkasnya bukan gambar JPG/PNG. */
    boolean pilihBerkas(File berkas) {
        String nama = berkas.getName().toLowerCase(Locale.ROOT);
        if (!(nama.endsWith(".jpg") || nama.endsWith(".jpeg") || nama.endsWith(".png"))) return false;
        if (TarotTheme.muatGambar(berkas.getAbsolutePath()) == null) return false;
        berkasBaru = berkas;
        tampil = berkas.getAbsolutePath();
        susun();
        return true;
    }

    private void hapus() {
        berkasBaru = null;
        tampil = null;
        // saat mengubah: kartu benar-benar tanpa gambar (sesuai Figma), bukan kembali ke ilustrasi otomatis
        nilai = modeUbah ? TarotTheme.TANPA_GAMBAR : "";
        susun();
    }

    /** Nilai pathGambar yang akan disimpan. Berkas baru disalin dulu ke folder tujuan. */
    String simpan(Path folder) throws IOException {
        if (berkasBaru == null) return nilai;
        Files.createDirectories(folder);
        String stempel = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd-HHmmss"));
        String bersih = berkasBaru.getName().replaceAll("[^A-Za-z0-9._ -]", "_");
        Path tujuan = folder.resolve(stempel + "-" + bersih);
        for (int n = 2; Files.exists(tujuan); n++) tujuan = folder.resolve(stempel + "-" + n + "-" + bersih);
        Files.copy(berkasBaru.toPath(), tujuan);
        nilai = tujuan.toString().replace('\\', '/');
        berkasBaru = null;
        return nilai;
    }

    @Override public Dimension getPreferredSize() { return new Dimension(400, 72); }
    @Override public Dimension getMinimumSize() { return getPreferredSize(); }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = TarotTheme.halus(g);
        g2.setColor(TarotTheme.BORDER_DEFAULT);
        g2.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_ROUND, 10f, new float[]{5, 4}, 0f));
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 20, 20));
        g2.dispose();
    }

    private void susun() {
        removeAll();
        if (tampil == null) {
            setLayout(new BorderLayout());
            setBorder(new EmptyBorder(1, 1, 1, 1));
            add(tombolKosong(), BorderLayout.CENTER);
        } else {
            setLayout(new BorderLayout(16, 0));
            setBorder(new EmptyBorder(8, 20, 8, 20));
            add(tengah(gambarKecil(tampil)), BorderLayout.WEST);

            JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
            teks.setOpaque(false);
            teks.add(new Komponen.Teks(KartuWishlist.potong(namaGambar(), TarotTheme.FONT_MEDIUM, 220),
                    TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_WHITE, 18));
            teks.add(new Komponen.Teks("Gambar dipilih", TarotTheme.FONT_SMALL, TarotTheme.TEXT_MUTED, 16));
            JPanel kiri = new JPanel(new GridBagLayout());
            kiri.setOpaque(false);
            GridBagConstraints k = new GridBagConstraints();
            k.anchor = GridBagConstraints.WEST;
            k.weightx = 1;
            kiri.add(teks, k);
            add(kiri, BorderLayout.CENTER);

            TarotTheme.RoundedButton ganti = tombolKecil("Ganti Gambar", TarotTheme.TEXT_WHITE);
            ganti.addActionListener(e -> bukaPemilih.run());
            TarotTheme.RoundedButton hapus = tombolKecil("Hapus Gambar", TarotTheme.LAVENDER);
            hapus.addActionListener(e -> hapus());
            JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
            aksi.setOpaque(false);
            aksi.add(ganti);
            aksi.add(hapus);
            add(tengah(aksi), BorderLayout.EAST);
        }
        revalidate();
        repaint();
    }

    private static JPanel tengah(JComponent isi) {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setOpaque(false);
        panel.add(isi);
        return panel;
    }

    private static TarotTheme.RoundedButton tombolKecil(String teks, Color warna) {
        TarotTheme.RoundedButton tombol = new TarotTheme.RoundedButton(teks, TarotTheme.ARC_MEDIUM,
                null, warna, TarotTheme.BORDER_DEFAULT);
        tombol.setFont(TarotTheme.fontMedium(12));
        tombol.setBorder(new EmptyBorder(9, 14, 9, 14));
        return tombol;
    }

    private JButton tombolKosong() {
        JButton tombol = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Komponen.penaTeks(g);
                if (getModel().isRollover() || isFocusOwner()) {
                    g2.setColor(TarotTheme.BG_CARD_ALT);
                    g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
                }
                int y = getHeight() / 2;
                g2.setColor(TarotTheme.TEXT_ACCENT);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D p = new Path2D.Float();   // ikon unggah
                p.moveTo(29, y + 3); p.lineTo(29, y - 7);
                p.moveTo(25, y - 3); p.lineTo(29, y - 7); p.lineTo(33, y - 3);
                p.moveTo(22, y + 3); p.lineTo(22, y + 7); p.lineTo(36, y + 7); p.lineTo(36, y + 3);
                g2.draw(p);
                g2.setFont(TarotTheme.FONT_MEDIUM);
                g2.setColor(TarotTheme.TEXT_WHITE);
                g2.drawString("Upload Gambar", 55, y - 4);
                g2.setFont(TarotTheme.FONT_SMALL);
                g2.setColor(TarotTheme.TEXT_MUTED);
                g2.drawString("Tambahkan gambar untuk wishlist ini (JPG atau PNG).", 55, y + 15);
                g2.dispose();
            }
        };
        KolomForm.polos(tombol);
        tombol.getAccessibleContext().setAccessibleName("Upload Gambar");
        tombol.addActionListener(e -> bukaPemilih.run());
        return tombol;
    }

    private String namaGambar() {
        for (int i = 0; i < BERKAS.length; i++) {
            if (BERKAS[i].equals(tampil)) return NAMA[i];
        }
        if (TarotTheme.ILUSTRASI_PERJALANAN.equals(tampil)) return "Perjalanan";
        // buang awalan tanggal-jam yang ditambahkan saat menyalin
        return new File(tampil).getName().replaceFirst("^\\d{8}-\\d{6}-(\\d+-)?", "");
    }

    private static JComponent gambarKecil(String jalur) {
        JComponent kotak = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                lukisGambar(TarotTheme.halus(g), jalur, 0, 0, getWidth());
            }
        };
        kotak.setPreferredSize(new Dimension(56, 56));
        return kotak;
    }

    /** Menggambar ilustrasi/foto di dalam persegi bersudut bulat (foto dipotong agar memenuhi). */
    private static void lukisGambar(Graphics2D g2, String jalur, int x, int y, int sisi) {
        Shape bentuk = new RoundRectangle2D.Float(x, y, sisi, sisi, 20, 20);
        g2.setColor(TarotTheme.BG_CARD_ALT);
        g2.fill(bentuk);
        BufferedImage gambar = TarotTheme.muatGambar(jalur);
        if (gambar == null) return;
        g2.clip(bentuk);
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        double s = Math.max(sisi / (double) gambar.getWidth(), sisi / (double) gambar.getHeight());
        int w = (int) Math.ceil(gambar.getWidth() * s), h = (int) Math.ceil(gambar.getHeight() * s);
        g2.drawImage(gambar, x + (sisi - w) / 2, y + (sisi - h) / 2, w, h, null);
    }

    // ==================== JENDELA "PILIH GAMBAR" ====================
    static JComponent pemilih(String terpilih, Consumer<String> saatIlustrasi,
                              Runnable dariKomputer, Runnable tutup) {
        TarotTheme.RoundedPanel panel = new TarotTheme.RoundedPanel(
                TarotTheme.ARC_CARD, TarotTheme.BG_CARD, TarotTheme.BORDER_DEFAULT);
        panel.setLayout(new BorderLayout(0, 16));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(new Komponen.Teks("Pilih Gambar", TarotTheme.fontSemiBold(18),
                TarotTheme.TEXT_WHITE, 34), BorderLayout.WEST);
        kepala.add(FormWishDialog.tombolTutup(34, tutup), BorderLayout.EAST);
        panel.add(kepala, BorderLayout.NORTH);

        JPanel ubin = new JPanel(new GridLayout(1, NAMA.length, 16, 0));
        ubin.setOpaque(false);
        for (int i = 0; i < NAMA.length; i++) {
            ubin.add(ubin(NAMA[i], BERKAS[i], BERKAS[i].equals(terpilih), saatIlustrasi));
        }
        panel.add(ubin, BorderLayout.CENTER);

        TarotTheme.RoundedButton komputer = TarotTheme.tombolSekunder("Pilih dari komputer");
        komputer.setFont(TarotTheme.FONT_MEDIUM);
        komputer.setBorder(new EmptyBorder(12, 20, 12, 20));
        komputer.addActionListener(e -> dariKomputer.run());
        panel.add(tengah(komputer), BorderLayout.SOUTH);
        return panel;
    }

    private static JButton ubin(String nama, String jalur, boolean dipilih, Consumer<String> saatDipilih) {
        JButton tombol = new JButton() {
            @Override public Dimension getPreferredSize() { return new Dimension(140, 160); }

            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Komponen.penaTeks(g);
                boolean disorot = dipilih || getModel().isRollover() || isFocusOwner();
                g2.setColor(disorot ? TarotTheme.LAVENDER : TarotTheme.BORDER_DEFAULT);
                g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 24, 24));
                int sisi = Math.min(getWidth() - 30, getHeight() - 48);
                Graphics2D gambar = (Graphics2D) g2.create();
                lukisGambar(gambar, jalur, (getWidth() - sisi) / 2, 13, sisi);
                gambar.dispose();
                g2.setFont(TarotTheme.fontMedium(12));
                g2.setColor(TarotTheme.TEXT_WHITE);
                g2.drawString(nama, (getWidth() - Komponen.lebarTeks(nama, g2.getFont())) / 2f, getHeight() - 14);
                g2.dispose();
            }
        };
        KolomForm.polos(tombol);
        tombol.getAccessibleContext().setAccessibleName(nama);
        tombol.addActionListener(e -> saatDipilih.accept(jalur));
        return tombol;
    }

    /** Dialog berkas bawaan sistem (Finder di macOS). Mengembalikan null bila dibatalkan. */
    static File pilihDariKomputer(Frame jendela) {
        FileDialog dialog = new FileDialog(jendela, "Pilih gambar (JPG atau PNG)", FileDialog.LOAD);
        dialog.setFilenameFilter((folder, nama) -> {
            String n = nama.toLowerCase(Locale.ROOT);
            return n.endsWith(".jpg") || n.endsWith(".jpeg") || n.endsWith(".png");
        });
        dialog.setVisible(true);
        return dialog.getFile() == null ? null : new File(dialog.getDirectory(), dialog.getFile());
    }
}
