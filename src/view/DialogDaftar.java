package view;

import exception.WishboxException;
import model.Pengguna;
import service.AuthService;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.function.Consumer;

/**
 * Dialog registrasi akun baru. Muncul ketika pengguna menekan "Daftar" di halaman login.
 * Semua validasi dilakukan oleh AuthService.register().
 */
public final class DialogDaftar {
    private DialogDaftar() {}

    public static void tampilkan(JFrame jendela, AuthService authService, Consumer<Pengguna> saatBerhasil) {
        Komponen.Lapisan lapisan = new Komponen.Lapisan(jendela, new Color(15, 12, 41, 204));
        lapisan.setLayout(new GridBagLayout());

        TarotTheme.RoundedPanel kartu = new TarotTheme.RoundedPanel(24, TarotTheme.BG_CARD, null);
        kartu.setLayout(new GridBagLayout());
        kartu.setBorder(new EmptyBorder(32, 36, 32, 36));

        int baris = 0;

        // Judul
        baris = tambahKomponen(kartu, baris,
                new Komponen.Teks("Buat Akun Baru", TarotTheme.FONT_H2, TarotTheme.TEXT_WHITE, 28), 0);
        baris = tambahKomponen(kartu, baris,
                new Komponen.Teks("Isi data berikut untuk mendaftar.",
                        TarotTheme.FONT_BODY, TarotTheme.TEXT_SECONDARY, 18, 380, false), 8);

        // Kolom input
        Komponen.KolomTeks kolomUsername = new Komponen.KolomTeks("Username");
        Komponen.KolomTeks kolomEmail = new Komponen.KolomTeks("Email");
        Komponen.KolomTeks kolomNama = new Komponen.KolomTeks("Nama Lengkap");
        Komponen.KolomPassword kolomPassword = new Komponen.KolomPassword("Password (min. 6 karakter)");
        Komponen.KolomPassword kolomKonfirmasi = new Komponen.KolomPassword("Ulangi password");

        baris = tambahLabel(kartu, baris, "Username", 20);
        baris = tambahKomponen(kartu, baris, kolomUsername, 6);

        baris = tambahLabel(kartu, baris, "Email", 16);
        baris = tambahKomponen(kartu, baris, kolomEmail, 6);

        baris = tambahLabel(kartu, baris, "Nama Lengkap", 16);
        baris = tambahKomponen(kartu, baris, kolomNama, 6);

        baris = tambahLabel(kartu, baris, "Password", 16);
        baris = tambahKomponen(kartu, baris, kolomPassword, 6);

        baris = tambahLabel(kartu, baris, "Konfirmasi Password", 16);
        baris = tambahKomponen(kartu, baris, kolomKonfirmasi, 6);

        // Pesan galat
        Komponen.Teks teksGalat = new Komponen.Teks("", TarotTheme.FONT_SMALL, TarotTheme.TEXT_ERROR, 16);
        teksGalat.setVisible(false);
        baris = tambahKomponen(kartu, baris, teksGalat, 12);

        // Tombol
        JPanel barisBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        barisBtn.setOpaque(false);

        TarotTheme.RoundedButton btnBatal = TarotTheme.tombolSekunder("Batal");
        btnBatal.setFont(TarotTheme.fontMedium(14));
        btnBatal.setPreferredSize(new Dimension(100, 40));
        btnBatal.addActionListener(e -> lapisan.tutup());

        TarotTheme.RoundedButton btnDaftar = TarotTheme.tombolUtama("Daftar");
        btnDaftar.setFont(TarotTheme.fontMedium(14));
        btnDaftar.setPreferredSize(new Dimension(120, 40));
        btnDaftar.addActionListener(e -> {
            teksGalat.setVisible(false);
            try {
                Pengguna baru = authService.register(
                        kolomUsername.getText().trim(),
                        kolomEmail.getText().trim(),
                        kolomNama.getText().trim(),
                        new String(kolomPassword.getPassword()),
                        new String(kolomKonfirmasi.getPassword()));
                lapisan.tutup();
                saatBerhasil.accept(baru);
            } catch (WishboxException ex) {
                teksGalat.setTeks(ex.getMessage());
                teksGalat.setVisible(true);
            }
        });

        barisBtn.add(btnBatal);
        barisBtn.add(btnDaftar);
        tambahKomponen(kartu, baris, barisBtn, 20);

        lapisan.tambahIsi(kartu);
        lapisan.tampilkan(lapisan);
    }

    private static int tambahLabel(JPanel panel, int baris, String teks, int jarakAtas) {
        return tambahKomponen(panel, baris,
                new Komponen.Teks(teks, TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_SECONDARY, 18), jarakAtas);
    }

    private static int tambahKomponen(JPanel panel, int baris, JComponent komponen, int jarakAtas) {
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.gridy = baris;
        k.weightx = 1;
        k.fill = GridBagConstraints.HORIZONTAL;
        k.anchor = GridBagConstraints.WEST;
        k.insets = new Insets(jarakAtas, 0, 0, 0);
        panel.add(komponen, k);
        return baris + 1;
    }
}
