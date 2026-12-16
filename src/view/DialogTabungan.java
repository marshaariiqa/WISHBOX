package view;

import exception.WishboxException;
import model.Keinginan;
import service.Validator;
import service.WishManager;

import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.util.function.Consumer;

/** Dialog "Tambah Tabungan": nominal setoran dan catatan untuk satu wishlist. */
class DialogTabungan extends Modal {
    private final WishManager manager;
    private final Keinginan wish;
    private final Consumer<String> setelahSimpan;
    private final KolomForm.KolomRupiah nominal = new KolomForm.KolomRupiah("0");
    private final Komponen.KolomTeks catatan = new Komponen.KolomTeks("Contoh: Menabung dari uang saku");
    private final KolomForm.Blok blokNominal = new KolomForm.Blok("Nominal Setoran", nominal, 8);
    private final KolomForm.Blok blokCatatan = new KolomForm.Blok("Catatan (Opsional)", catatan, 8);
    private final Komponen.Teks galatSimpan =
            new Komponen.Teks("", TarotTheme.FONT_SMALL, TarotTheme.TEXT_ERROR, 16, 496, false);

    /** setelahSimpan menerima pesan pemberitahuan yang perlu ditampilkan. */
    DialogTabungan(JFrame jendela, WishManager manager, Keinginan wish, Consumer<String> setelahSimpan) {
        super(jendela, 560);
        this.manager = manager;
        this.wish = wish;
        this.setelahSimpan = setelahSimpan;

        JPanel judul = new JPanel(new BorderLayout(0, 4));
        judul.setOpaque(false);
        judul.add(new Komponen.Teks("Tambah Tabungan", TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE, 32),
                BorderLayout.NORTH);
        judul.add(new Komponen.Teks("Catat tabunganmu untuk mewujudkan keinginan ini.",
                TarotTheme.FONT_BODY, TarotTheme.TEXT_SECONDARY, 20), BorderLayout.SOUTH);
        JPanel tutupWadah = new JPanel(new BorderLayout());
        tutupWadah.setOpaque(false);
        tutupWadah.add(FormWishDialog.tombolTutup(36, this::tutup), BorderLayout.NORTH);
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(judul, BorderLayout.WEST);
        kepala.add(tutupWadah, BorderLayout.EAST);

        tambah(kepala, 0);
        tambah(new Ringkasan(
                new String[]{"Wishlist", "Target Biaya", "Dana Terkumpul"},
                new String[]{wish.getNama(), TarotTheme.formatRupiah(wish.hitungTotalTarget()),
                        TarotTheme.formatRupiah(wish.getDanaTerkumpul())},
                new Font[]{TarotTheme.FONT_MEDIUM, TarotTheme.FONT_ANGKA, TarotTheme.FONT_ANGKA}), 24);
        tambah(blokNominal, 24);
        tambah(blokCatatan, 24);
        galatSimpan.setVisible(false);
        tambah(galatSimpan, 12);

        TarotTheme.RoundedButton konfirmasi = TarotTheme.tombolUtama("Konfirmasi");
        konfirmasi.addActionListener(e -> simpan());
        tambah(barisAksi(konfirmasi), 24);

        nominal.addActionListener(e -> simpan());   // Enter = Konfirmasi
        catatan.addActionListener(e -> simpan());
        nominal.getDocument().addDocumentListener(new DocumentListener() {
            private void cek() {
                if (blokNominal.adaGalat() && nominal.getNilai() > 0) {
                    blokNominal.setGalat(null);
                    susunUlang();
                }
            }
            @Override public void insertUpdate(DocumentEvent e) { cek(); }
            @Override public void removeUpdate(DocumentEvent e) { cek(); }
            @Override public void changedUpdate(DocumentEvent e) { }
        });
    }

    void tampilkan() {
        tampilkan(nominal);
    }

    private void simpan() {
        double nilai = nominal.getNilai();
        String galat = null;
        if (nilai <= 0) galat = "Nominal setoran harus lebih dari Rp0.";
        else if (nilai > Validator.MAX_AMOUNT) galat = "Nominal setoran terlalu besar.";
        if (!blokNominal.setGalat(galat)) {
            nominal.requestFocusInWindow();
            susunUlang();
            return;
        }
        try {
            manager.tambahTabungan(wish.getId(), nilai, catatan.getText().trim());
        } catch (WishboxException ex) {
            galatSimpan.setTeks(ex.getMessage());
            galatSimpan.setVisible(true);
            susunUlang();
            return;
        }
        tutup();
        setelahSimpan.accept(wish.isTercapai()
                ? "Tabungan berhasil ditambahkan. Wishlist tercapai!"
                : "Tabungan " + TarotTheme.formatRupiah(nilai) + " berhasil ditambahkan.");
    }
}
