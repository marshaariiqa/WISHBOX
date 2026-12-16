package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.function.BiConsumer;

/**
 * Jendela "Pilih akun" sesuai Figma. Hanya SIMULASI: tidak menghubungi Google sama sekali.
 * Akun yang dipilih diteruskan ke AuthService.loginWithGoogle.
 */
public final class PemilihAkunGoogle {
    private PemilihAkunGoogle() {}

    private static final String EMAIL = "raka.pratama@email.com";
    private static final String NAMA = "Raka Pratama";

    private static final String BERKAS_IKON = "assets/google.png";

    private static final Color HITAM = new Color(0x202124);
    private static final Color ABU = new Color(0x5F6368);
    private static final Color GARIS = new Color(0xDADCE0);
    private static final Color SOROT = new Color(0xF1F3F4);
    private static final Color BIRU = new Color(0x1A73E8);

    /** Ikon Google dari assets; null bila berkasnya belum ada. */
    static Icon ikonGoogle(int sisi) {
        BufferedImage gambar = TarotTheme.muatGambar(BERKAS_IKON);
        if (gambar == null) return null;
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = TarotTheme.halus(g);
                g2.drawImage(gambar, x, y, sisi, sisi, null);
                g2.dispose();
            }
            @Override public int getIconWidth() { return sisi; }
            @Override public int getIconHeight() { return sisi; }
        };
    }

    public static void tampilkan(JFrame jendela, BiConsumer<String, String> saatDipilih) {
        Komponen.Lapisan lapisan = new Komponen.Lapisan(jendela, new Color(15, 12, 41, 204));
        lapisan.setLayout(new GridBagLayout());

        TarotTheme.RoundedPanel kartu = new TarotTheme.RoundedPanel(56, Color.WHITE, null);
        kartu.setLayout(new GridBagLayout());
        kartu.setBorder(new EmptyBorder(36, 40, 28, 40));

        Icon logo = ikonGoogle(24);
        if (logo != null) tambah(kartu, new JLabel(logo, SwingConstants.LEFT), 0, GridBagConstraints.WEST);

        tambah(kartu, new Komponen.Teks("Pilih akun", TarotTheme.fontRegular(26), HITAM, 32),
                20, GridBagConstraints.WEST);
        tambah(kartu, new Komponen.Teks("untuk melanjutkan ke WISHBOX", TarotTheme.fontRegular(16), ABU, 20),
                8, GridBagConstraints.WEST);

        Komponen.TombolBaris akun = new Komponen.TombolBaris(GARIS, SOROT);
        akun.setBorder(new EmptyBorder(12, 16, 12, 16));
        akun.add(barisAkun(), BorderLayout.WEST);
        akun.addActionListener(e -> {
            lapisan.tutup();
            saatDipilih.accept(EMAIL, NAMA);
        });
        tambah(kartu, akun, 20, GridBagConstraints.WEST);

        tambah(kartu, new Komponen.Teks("Simulasi prototype. Ini bukan autentikasi Google sungguhan.",
                TarotTheme.fontRegular(12), ABU, 16, 370, false), 20, GridBagConstraints.WEST);

        TarotTheme.RoundedButton batal = new TarotTheme.RoundedButton("Batal", 40, null, BIRU, GARIS);
        batal.setFont(TarotTheme.angkaMedium(14));
        batal.setBorder(new EmptyBorder(10, 24, 10, 24));
        batal.addActionListener(e -> lapisan.tutup());
        GridBagConstraints kanan = aturan(kartu, 20, GridBagConstraints.EAST);
        kanan.fill = GridBagConstraints.NONE;
        kartu.add(batal, kanan);

        lapisan.tambahIsi(kartu);
        lapisan.tampilkan(lapisan);
    }

    private static JPanel barisAkun() {
        JPanel baris = new JPanel(new BorderLayout(16, 0));
        baris.setOpaque(false);
        baris.add(Komponen.avatar(NAMA), BorderLayout.WEST);

        JPanel info = new JPanel(new GridLayout(2, 1, 0, 2));
        info.setOpaque(false);
        info.add(new Komponen.Teks(NAMA, TarotTheme.angkaMedium(15), HITAM, 19));
        info.add(new Komponen.Teks(EMAIL, TarotTheme.fontRegular(14), ABU, 19));
        baris.add(info, BorderLayout.CENTER);
        return baris;
    }

    private static GridBagConstraints aturan(JPanel panel, int jarakAtas, int posisi) {
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.gridy = panel.getComponentCount();
        k.weightx = 1;
        k.fill = GridBagConstraints.HORIZONTAL;
        k.anchor = posisi;
        k.insets = new Insets(jarakAtas, 0, 0, 0);
        return k;
    }

    private static void tambah(JPanel panel, JComponent komponen, int jarakAtas, int posisi) {
        panel.add(komponen, aturan(panel, jarakAtas, posisi));
    }
}
