package view;

import exception.WishboxException;
import model.*;
import service.Validator;
import service.WishManager;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Form Tambah/Edit Wishlist sesuai Figma: tampil di atas jendela utama dengan latar diredupkan.
 * Daftar kategori, kalender, dan "Pilih Gambar" muncul sebagai popup di dalam form ini.
 */
public class FormWishDialog extends JPanel {
    private static final Color REDUP = new Color(15, 12, 41, 204);
    private static final int LEBAR = 720;

    private final JFrame jendela;
    private final WishManager manager;
    private final Path folderGambar;
    private final Keinginan lama;              // null = menambah wishlist baru
    private final Runnable setelahSimpan;

    private String tipe = "Barang";
    private Kategori kategori;                 // null = belum dipilih
    private Prioritas prioritas;               // null = belum dipilih
    private LocalDate tanggal;                 // null = belum dipilih
    private boolean sudahDicoba;               // setelah gagal simpan, pesan salah diperbarui langsung

    private final KolomForm.KartuTipe kartuBarang = new KolomForm.KartuTipe("Barang", "Product", false);
    private final KolomForm.KartuTipe kartuPencapaian = new KolomForm.KartuTipe("Pencapaian", "Goal", true);
    private final KolomForm.KolomNama kolomNama = new KolomForm.KolomNama();
    private final KolomForm.KolomPilih kolomKategori = new KolomForm.KolomPilih("Pilih kategori", true);
    private final KolomForm.TombolPrioritas[] tombolPrioritas = {
            new KolomForm.TombolPrioritas(Prioritas.TINGGI),
            new KolomForm.TombolPrioritas(Prioritas.SEDANG),
            new KolomForm.TombolPrioritas(Prioritas.RENDAH)};
    private final KolomForm.KolomRupiah kolomTarget = new KolomForm.KolomRupiah("Masukkan target biaya");
    private final KolomForm.KolomRupiah kolomOngkir = new KolomForm.KolomRupiah("Masukkan estimasi ongkir");
    private final KolomForm.KolomRupiah kolomDana =
            new KolomForm.KolomRupiah("Masukkan dana yang sudah tersedia");
    private final KolomForm.KolomPilih kolomTanggal = new KolomForm.KolomPilih("Pilih target tanggal", false);
    private final BagianGambar bagianGambar;

    private final KolomForm.Blok blokNama = new KolomForm.Blok("Nama Barang", kolomNama, 8);
    private final KolomForm.Blok blokKategori = new KolomForm.Blok("Kategori", kolomKategori, 8);
    private final KolomForm.Blok blokPrioritas;
    private final KolomForm.Blok blokTarget = new KolomForm.Blok("Target Biaya", kolomTarget, 8);
    private final KolomForm.Blok blokOngkir = new KolomForm.Blok("Estimasi Ongkir", kolomOngkir, 8);
    private final KolomForm.Blok blokTanggal = new KolomForm.Blok("Target Tanggal", kolomTanggal, 8);
    private final KolomForm.Blok blokDana = new KolomForm.Blok("Dana Awal (Opsional)", kolomDana, 8);
    private final Komponen.Teks galatUmum =
            new Komponen.Teks("", TarotTheme.FONT_SMALL, TarotTheme.TEXT_ERROR, 16, 640, false);

    private final JPanel barisKedua = new JPanel(new GridLayout(1, 2, 16, 0));
    private final TarotTheme.RoundedButton tombolSimpan;
    private final JPanel isiForm = new JPanel(new GridBagLayout());
    private final JPanel atas = new JPanel(new BorderLayout(0, 24));
    private final JPanel modal;

    private JPanel popup;                      // popup yang sedang terbuka
    private Component pemicuPopup;
    private Component kacaLama;
    private Component fokusLama;

    public FormWishDialog(JFrame jendela, WishManager manager, Path folderGambar,
                          Keinginan lama, Runnable setelahSimpan) {
        super(null);
        this.jendela = jendela;
        this.manager = manager;
        this.folderGambar = folderGambar;
        this.lama = lama;
        this.setelahSimpan = setelahSimpan;
        this.bagianGambar = new BagianGambar(lama, this::bukaPemilihGambar);
        this.tombolSimpan = TarotTheme.tombolUtama(lama == null ? "Simpan Wishlist" : "Simpan Perubahan");

        JPanel prioritasRow = new JPanel(new GridLayout(1, 3, 8, 0));
        prioritasRow.setOpaque(false);
        for (KolomForm.TombolPrioritas t : tombolPrioritas) prioritasRow.add(t);
        prioritasRow.setPreferredSize(new Dimension(300, 44));
        this.blokPrioritas = new KolomForm.Blok("Prioritas", prioritasRow, 6);

        modal = new TarotTheme.RoundedPanel(TarotTheme.ARC_CARD, TarotTheme.BG_CARD, TarotTheme.BORDER_DEFAULT);
        modal.setLayout(new BorderLayout(0, 24));
        modal.setBorder(new EmptyBorder(32, 32, 32, 32));
        susunKepala();
        susunIsi();
        modal.add(atas, BorderLayout.NORTH);
        MainFrame.IsiGulir wadah = new MainFrame.IsiGulir();
        wadah.setOpaque(true);
        wadah.setBackground(TarotTheme.BG_CARD);
        wadah.add(isiForm, BorderLayout.NORTH);
        modal.add(MainFrame.buatGulir(wadah, TarotTheme.BG_CARD,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_AS_NEEDED), BorderLayout.CENTER);
        modal.addMouseListener(new MouseAdapter() {});
        add(modal);

        setOpaque(false);
        setFocusCycleRoot(true);
        addMouseListener(new MouseAdapter() {});      // klik di luar form tidak menutup, agar isian tidak hilang
        addMouseWheelListener(e -> { });              // halaman di belakang tidak ikut tergulir
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "batal");
        getActionMap().put("batal", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) {
                if (popup != null) tutupPopup();
                else tutup();
            }
        });

        pasangAksi();
        if (lama == null) setTipe("Barang");
        else isiDataLama();
    }

    // ==================== SUSUNAN ====================
    private void susunKepala() {
        JPanel judul = new JPanel(new GridLayout(2, 1, 0, 4));
        judul.setOpaque(false);
        judul.add(new Komponen.Teks(lama == null ? "Tambah Wishlist" : "Edit Wishlist",
                TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE, 26));
        judul.add(new Komponen.Teks(lama == null
                ? "Simpan keinginanmu dan mulai wujudkan satu per satu."
                : "Perbarui informasi wishlist. Jenis wishlist tidak dapat diubah.",
                TarotTheme.FONT_BODY, TarotTheme.TEXT_SECONDARY, 20));

        JPanel tutupWadah = new JPanel(new BorderLayout());
        tutupWadah.setOpaque(false);
        tutupWadah.add(tombolTutup(36, this::tutup), BorderLayout.NORTH);

        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(judul, BorderLayout.WEST);
        kepala.add(tutupWadah, BorderLayout.EAST);

        JPanel tipeRow = new JPanel(new GridLayout(1, 2, 16, 0));
        tipeRow.setOpaque(false);
        tipeRow.add(kartuBarang);
        tipeRow.add(kartuPencapaian);

        atas.setOpaque(false);
        atas.add(kepala, BorderLayout.NORTH);
        atas.add(tipeRow, BorderLayout.CENTER);
    }

    private void susunIsi() {
        isiForm.setOpaque(false);
        tambahBaris(blokNama, 0);
        tambahBaris(baris(blokKategori, blokPrioritas), 24);
        barisKedua.setOpaque(false);
        barisKedua.add(blokTarget);
        barisKedua.add(blokOngkir);
        tambahBaris(barisKedua, 24);
        if (lama == null) tambahBaris(blokDana, 24);   // dana awal tidak bisa diubah setelah dibuat
        tambahBaris(bagianGambar, 24);

        galatUmum.setVisible(false);
        tambahBaris(galatUmum, 12);

        TarotTheme.RoundedButton batal = TarotTheme.tombolSekunder("Batal");
        batal.setFont(TarotTheme.fontMedium(16));
        batal.addActionListener(e -> tutup());
        tombolSimpan.setFont(TarotTheme.fontMedium(16));
        tombolSimpan.addActionListener(e -> simpan());
        JPanel aksi = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        aksi.setOpaque(false);
        aksi.add(batal);
        aksi.add(Box.createHorizontalStrut(12));
        aksi.add(tombolSimpan);
        tambahBaris(aksi, 24);
    }

    private void tambahBaris(JComponent komponen, int jarakAtas) {
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.gridy = isiForm.getComponentCount();
        k.weightx = 1;
        k.fill = GridBagConstraints.HORIZONTAL;
        k.insets = new Insets(jarakAtas, 0, 0, 0);
        isiForm.add(komponen, k);
    }

    private static JPanel baris(JComponent kiri, JComponent kanan) {
        JPanel panel = new JPanel(new GridLayout(1, 2, 16, 0));
        panel.setOpaque(false);
        panel.add(kiri);
        panel.add(kanan);
        return panel;
    }

    /** Tombol bulat bertanda silang. */
    static JButton tombolTutup(int sisi, Runnable aksi) {
        JButton tombol = new JButton() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = TarotTheme.halus(g);
                if (getModel().isRollover() || isFocusOwner()) {
                    g2.setColor(TarotTheme.BG_CARD_ALT);
                    g2.fillOval(0, 0, getWidth() - 1, getHeight() - 1);
                }
                g2.setColor(TarotTheme.BORDER_DEFAULT);
                g2.drawOval(0, 0, getWidth() - 1, getHeight() - 1);
                g2.setColor(TarotTheme.TEXT_WHITE);
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                int c = getWidth() / 2;
                g2.drawLine(c - 5, c - 5, c + 5, c + 5);
                g2.drawLine(c + 5, c - 5, c - 5, c + 5);
                g2.dispose();
            }
        };
        KolomForm.polos(tombol);
        tombol.setPreferredSize(new Dimension(sisi, sisi));
        tombol.getAccessibleContext().setAccessibleName("Tutup");
        tombol.addActionListener(e -> aksi.run());
        return tombol;
    }

    // ==================== INTERAKSI ====================
    private void pasangAksi() {
        kartuBarang.addActionListener(e -> setTipe("Barang"));
        kartuPencapaian.addActionListener(e -> setTipe("Pencapaian"));
        for (KolomForm.TombolPrioritas t : tombolPrioritas) {
            t.addActionListener(e -> setPrioritas(t.getPrioritas()));
        }
        kolomKategori.addActionListener(e -> bukaDaftarKategori());
        kolomTanggal.addActionListener(e -> bukaKalender());

        DocumentListener saatKetik = new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { perbaruiPesan(); }
            @Override public void removeUpdate(DocumentEvent e) { perbaruiPesan(); }
            @Override public void changedUpdate(DocumentEvent e) { perbaruiPesan(); }
        };
        for (JTextField kolom : new JTextField[]{kolomNama, kolomTarget, kolomOngkir, kolomDana}) {
            kolom.getDocument().addDocumentListener(saatKetik);
            kolom.addActionListener(e -> simpan());      // Enter = simpan
        }
    }

    private void setTipe(String baru) {
        tipe = baru;
        boolean barang = "Barang".equals(tipe);
        kartuBarang.setDipilih(barang);
        kartuPencapaian.setDipilih(!barang);
        blokNama.setJudul(barang ? "Nama Barang" : "Nama Pencapaian");
        kolomNama.setContoh(barang ? "Contoh: MacBook Air" : "Contoh: Belajar Bahasa Jepang");
        barisKedua.remove(1);
        barisKedua.add(barang ? blokOngkir : blokTanggal);
        barisKedua.revalidate();
        barisKedua.repaint();
        perbaruiPesan();
    }

    private void setPrioritas(Prioritas baru) {
        prioritas = baru;
        for (KolomForm.TombolPrioritas t : tombolPrioritas) t.setDipilih(t.getPrioritas() == baru);
        perbaruiPesan();
    }

    private void isiDataLama() {
        setTipe(lama.getLabelTipe());
        kartuBarang.setEnabled("Barang".equals(tipe));
        kartuPencapaian.setEnabled("Pencapaian".equals(tipe));
        kolomNama.setText(lama.getNama());
        kategori = lama.getKategori();
        kolomKategori.setNilai(kategori.toString());
        setPrioritas(lama.getPrioritas());
        kolomTarget.setNilai(lama.getTargetBiaya());
        if (lama instanceof KeinginanBarang) {
            kolomOngkir.setNilai(((KeinginanBarang) lama).getEstimasiOngkir());
        } else if (lama instanceof KeinginanPencapaian) {
            tanggal = ((KeinginanPencapaian) lama).getTargetTanggal();
            if (tanggal != null) kolomTanggal.setNilai(TarotTheme.formatTanggal(tanggal));
        }
    }

    // ==================== VALIDASI DAN SIMPAN ====================
    private boolean periksa() {
        boolean sah = blokNama.setGalat(kolomNama.getText().trim().isEmpty() ? "Nama wishlist wajib diisi." : null);
        sah &= blokKategori.setGalat(kategori == null ? "Kategori wajib dipilih." : null);
        sah &= blokPrioritas.setGalat(prioritas == null ? "Prioritas wajib dipilih." : null);

        String target = null;
        if (kolomTarget.getAngka().isEmpty()) target = "Target biaya wajib diisi.";
        else if (kolomTarget.getNilai() <= 0) target = "Target biaya harus lebih dari Rp0.";
        else if (kolomTarget.getNilai() > Validator.MAX_AMOUNT) target = "Target biaya terlalu besar.";
        sah &= blokTarget.setGalat(target);

        boolean barang = "Barang".equals(tipe);
        sah &= blokOngkir.setGalat(barang && kolomOngkir.getNilai() > Validator.MAX_AMOUNT
                ? "Estimasi ongkir terlalu besar." : null);

        String pesanTanggal = null;
        if (!barang) {
            if (tanggal == null) pesanTanggal = "Target tanggal wajib diisi.";
            else if (tanggalDiubah() && tanggal.isBefore(LocalDate.now())) {
                pesanTanggal = "Target tanggal tidak boleh sebelum hari ini.";
            }
        }
        sah &= blokTanggal.setGalat(pesanTanggal);
        sah &= blokDana.setGalat(lama == null && kolomDana.getNilai() > Validator.MAX_AMOUNT
                ? "Dana awal terlalu besar." : null);
        return sah;
    }

    private boolean tanggalDiubah() {
        return !(lama instanceof KeinginanPencapaian)
                || !tanggal.equals(((KeinginanPencapaian) lama).getTargetTanggal());
    }

    /** Sesudah percobaan simpan yang gagal, pesan salah dan tombol Simpan mengikuti isian terbaru. */
    private void perbaruiPesan() {
        setGalatUmum(null);
        if (!sudahDicoba) return;
        tombolSimpan.setEnabled(periksa());
        susunUlang();
    }

    private void simpan() {
        if (!periksa()) {
            sudahDicoba = true;
            tombolSimpan.setEnabled(false);
            susunUlang();
            gulirKeGalat();
            return;
        }
        try {
            String nama = kolomNama.getText();
            double target = kolomTarget.getNilai();
            // seluruh isian sudah diperiksa di atas, sehingga data tidak tersimpan setengah-setengah
            String gambar = bagianGambar.simpan(folderGambar);
            if (lama == null) {
                if ("Barang".equals(tipe)) {
                    manager.tambahBarang(nama, kategori, prioritas, target,
                            kolomOngkir.getNilai(), kolomDana.getNilai(), gambar);
                } else {
                    manager.tambahPencapaian(nama, kategori, prioritas, target,
                            tanggal, kolomDana.getNilai(), gambar);
                }
            } else {
                manager.ubah(lama.getId(), nama, kategori, prioritas, target, gambar);
                if (lama instanceof KeinginanBarang) {
                    manager.ubahOngkir(lama.getId(), kolomOngkir.getNilai());
                } else if (tanggalDiubah()) {
                    // tanggal lama yang sudah lewat tetap boleh dipertahankan saat mengubah data lain
                    manager.ubahTargetTanggal(lama.getId(), tanggal);
                }
            }
            tutup();
            setelahSimpan.run();
        } catch (IOException ex) {
            setGalatUmum("Gambar gagal disalin. Pilih gambar lain lalu coba lagi.");
        } catch (WishboxException ex) {
            setGalatUmum(ex.getMessage());
        }
    }

    private void setGalatUmum(String teks) {
        if (teks != null) galatUmum.setTeks(teks);
        galatUmum.setVisible(teks != null);
        susunUlang();
    }

    private void gulirKeGalat() {
        KolomForm.Blok[] semua = {blokNama, blokKategori, blokPrioritas, blokTarget, blokOngkir,
                blokTanggal, blokDana};
        SwingUtilities.invokeLater(() -> {
            for (KolomForm.Blok blok : semua) {
                if (blok.getParent() != null && blok.adaGalat()) {
                    blok.scrollRectToVisible(new Rectangle(0, 0, blok.getWidth(), blok.getHeight()));
                    blok.fokus(this);
                    return;
                }
            }
        });
    }

    // ==================== POPUP ====================
    private void bukaDaftarKategori() {
        TarotTheme.RoundedPanel menu = new TarotTheme.RoundedPanel(
                TarotTheme.ARC_MEDIUM, TarotTheme.BG_CARD_ALT, TarotTheme.BORDER_DEFAULT);
        menu.setLayout(new GridLayout(0, 1));
        menu.setBorder(new EmptyBorder(7, 8, 7, 8));
        for (Kategori k : Kategori.values()) {
            Komponen.TombolBaris baris = new Komponen.TombolBaris(null, TarotTheme.BG_HOVER);
            baris.setBorder(new EmptyBorder(8, 12, 8, 12));
            baris.add(new Komponen.Teks(k.toString(), TarotTheme.FONT_BODY, TarotTheme.TEXT_WHITE, 20),
                    BorderLayout.WEST);
            baris.getAccessibleContext().setAccessibleName(k.toString());
            baris.addActionListener(e -> {
                kategori = k;
                kolomKategori.setNilai(k.toString());
                tutupPopup();
                perbaruiPesan();
            });
            menu.add(baris);
        }
        bukaPopupDekat(menu, kolomKategori, kolomKategori.getWidth(), menu.getPreferredSize().height);
    }

    private void bukaKalender() {
        Kalender kalender = new Kalender(tanggal, dipilih -> {
            tanggal = dipilih;
            kolomTanggal.setNilai(TarotTheme.formatTanggal(dipilih));
            tutupPopup();
            perbaruiPesan();
        });
        Dimension ukuran = kalender.getPreferredSize();
        bukaPopupDekat(kalender, kolomTanggal, ukuran.width, ukuran.height);
    }

    private void bukaPemilihGambar() {
        JComponent pemilih = BagianGambar.pemilih(bagianGambar.getTampil(),
                jalur -> {
                    bagianGambar.pilihIlustrasi(jalur);
                    tutupPopup();
                    perbaruiPesan();
                },
                () -> {
                    tutupPopup();
                    File berkas = BagianGambar.pilihDariKomputer(jendela);
                    if (berkas == null) return;
                    perbaruiPesan();
                    if (!bagianGambar.pilihBerkas(berkas)) {
                        setGalatUmum("Berkas itu bukan gambar JPG atau PNG yang bisa dibaca.");
                    }
                    susunUlang();
                },
                this::tutupPopup);
        int lebar = modal.getWidth() - 66;
        int tinggi = pemilih.getPreferredSize().height;
        Rectangle kotak = SwingUtilities.convertRectangle(bagianGambar.getParent(), bagianGambar.getBounds(), this);
        int y = Math.max(8, Math.min(kotak.y, getHeight() - tinggi - 8));
        bukaPopup(pemilih, new Rectangle((getWidth() - lebar) / 2, y, lebar, tinggi), kotak);
    }

    /** Popup tepat di bawah sebuah isian; bila tidak muat, di atasnya. */
    private void bukaPopupDekat(JComponent isi, JComponent acuan, int lebar, int tinggi) {
        acuan.scrollRectToVisible(new Rectangle(0, 0, acuan.getWidth(), acuan.getHeight()));
        Rectangle r = SwingUtilities.convertRectangle(acuan.getParent(), acuan.getBounds(), this);
        int y = r.y + r.height + 4;
        if (y + tinggi > getHeight() - 8) y = r.y - tinggi - 4;
        if (y < 8) y = Math.max(8, getHeight() - tinggi - 8);
        int x = Math.max(8, Math.min(r.x, getWidth() - lebar - 8));
        bukaPopup(isi, new Rectangle(x, y, lebar, tinggi), r);
    }

    private void bukaPopup(JComponent isi, Rectangle kotak, Rectangle acuan) {
        tutupPopup();
        pemicuPopup = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        JPanel penangkap = new JPanel(null);        // klik di luar popup menutupnya
        penangkap.setOpaque(false);
        penangkap.setFocusCycleRoot(true);
        penangkap.addMouseListener(new MouseAdapter() {
            @Override public void mousePressed(MouseEvent e) { tutupPopup(); }
        });
        isi.addMouseListener(new MouseAdapter() {});
        isi.setBounds(kotak);
        penangkap.add(isi);
        penangkap.setBounds(0, 0, getWidth(), getHeight());
        add(penangkap, 0);                          // paling atas
        popup = penangkap;
        penangkap.validate();
        revalidate();
        repaint();
        SwingUtilities.invokeLater(isi::transferFocus);   // fokus ke pilihan pertama di popup
    }

    private void tutupPopup() {
        if (popup == null) return;
        remove(popup);
        popup = null;
        repaint();
        if (pemicuPopup != null) pemicuPopup.requestFocusInWindow();
    }

    // ==================== TAMPIL DAN TUTUP ====================
    public void tampilkan() {
        JRootPane akar = jendela.getRootPane();
        fokusLama = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        kacaLama = akar.getGlassPane();
        akar.setGlassPane(this);
        setVisible(true);
        akar.revalidate();
        SwingUtilities.invokeLater(kolomNama::requestFocusInWindow);
    }

    public void tutup() {
        tutupPopup();
        setVisible(false);
        jendela.getRootPane().setGlassPane(kacaLama);
        if (fokusLama != null) fokusLama.requestFocusInWindow();
    }

    private void susunUlang() {
        modal.invalidate();
        revalidate();
        repaint();
    }

    @Override public void doLayout() {
        int lebar = Math.min(LEBAR, getWidth() - 32);
        // tinggi mengikuti isi; bila jendela tidak cukup, bagian isian digulir
        int alami = 64 + atas.getPreferredSize().height + 24 + isiForm.getPreferredSize().height + 2;
        int tinggi = Math.min(alami, getHeight() - 48);
        Rectangle baru = new Rectangle((getWidth() - lebar) / 2, (getHeight() - tinggi) / 2, lebar, tinggi);
        boolean berubah = !baru.equals(modal.getBounds());
        modal.setBounds(baru);
        modal.validate();
        if (popup != null) {
            boolean ukuranBerubah = popup.getWidth() != getWidth() || popup.getHeight() != getHeight();
            if (ukuranBerubah && berubah) SwingUtilities.invokeLater(this::tutupPopup);
        }
    }

    @Override public boolean isOptimizedDrawingEnabled() { return false; }   // popup menumpuk di atas form

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = TarotTheme.halus(g);
        g2.setColor(REDUP);
        g2.fillRect(0, 0, getWidth(), getHeight());
        Rectangle m = modal.getBounds();
        g2.setColor(new Color(0, 0, 0, 22));         // bayangan lembut di bawah form
        for (int i = 1; i <= 5; i++) {
            g2.fillRoundRect(m.x - i * 3, m.y - i * 3 + 12, m.width + i * 6, m.height + i * 6, 40 + i * 6, 40 + i * 6);
        }
        g2.dispose();
    }
}
