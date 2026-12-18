package view;

import exception.AuthenticationException;
import exception.StorageException;
import exception.WishboxException;
import model.Pengguna;
import service.AuthService;

import javax.swing.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.Path;

/** Layar masuk: panel merek di kiri, form di kanan. Pemeriksaan akun dilakukan AuthService. */
public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final Path dataFolder;

    private final Komponen.KolomTeks kolomEmail = new Komponen.KolomTeks("Masukkan email kamu");
    private final Komponen.KolomPassword kolomPassword = new Komponen.KolomPassword("Masukkan password kamu");
    private final Komponen.Teks galatEmail = teksGalat();
    private final Komponen.Teks galatPassword = teksGalat();

    public LoginFrame(AuthService authService, Path dataFolder) {
        super("WISHBOX");
        this.authService = authService;
        this.dataFolder = dataFolder;
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel isi = new JPanel(new GridLayout(1, 2));
        isi.add(new PanelMerek());
        isi.add(buatPanelForm());
        setContentPane(isi);
        aturUkuran();
    }

    /** Mengikuti ukuran desain 1440 x 1024, tetapi tidak melebihi layar. */
    private void aturUkuran() {
        Rectangle layar = GraphicsEnvironment.getLocalGraphicsEnvironment().getMaximumWindowBounds();
        int lebar = Math.min(1440, layar.width);
        int tinggi = Math.min(1024, layar.height);
        setMinimumSize(new Dimension(Math.min(960, lebar), Math.min(640, tinggi)));
        setBounds(layar.x + (layar.width - lebar) / 2, layar.y + (layar.height - tinggi) / 2, lebar, tinggi);
    }

    private JPanel buatPanelForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        tambah(form, new Komponen.Teks("Welcome Back!", TarotTheme.FONT_H1, TarotTheme.TEXT_WHITE, 40), 0);
        tambah(form, new Komponen.Teks("Masuk ke akun WISHBOX untuk melanjutkan perjalanan wishlist-mu.",
                TarotTheme.FONT_BODY, TarotTheme.TEXT_SECONDARY, 20, 400, false), 8);

        tambah(form, label("Email"), 32);
        tambah(form, kolomEmail, 8);
        tambah(form, galatEmail, 8);
        tambah(form, label("Password"), 20);
        tambah(form, kolomPassword, 8);
        tambah(form, galatPassword, 8);

        TarotTheme.RoundedButton tombolMasuk = TarotTheme.tombolUtama("Masuk");
        tombolMasuk.setFont(TarotTheme.fontMedium(16));
        tombolMasuk.setPreferredSize(new Dimension(400, 48));
        tombolMasuk.addActionListener(e -> masuk());
        tambah(form, tombolMasuk, 32);

        tambah(form, new PemisahAtau(), 24);

        TarotTheme.RoundedButton tombolGoogle = TarotTheme.tombolSekunder("Masuk dengan Google");
        tombolGoogle.setFont(TarotTheme.fontMedium(16));
        tombolGoogle.setPreferredSize(new Dimension(400, 48));
        tombolGoogle.setIcon(PemilihAkunGoogle.ikonGoogle(20));
        tombolGoogle.setIconTextGap(12);
        tombolGoogle.addActionListener(e -> masukDenganGoogle());
        tambah(form, tombolGoogle, 24);

        // Link daftar akun baru
        JPanel linkDaftar = new JPanel(new FlowLayout(FlowLayout.CENTER, 4, 0));
        linkDaftar.setOpaque(false);
        linkDaftar.add(new Komponen.Teks("Belum punya akun?",
                TarotTheme.FONT_BODY, TarotTheme.TEXT_MUTED, 16));
        JLabel labelDaftar = new JLabel("Daftar");
        labelDaftar.setFont(TarotTheme.fontMedium(14));
        labelDaftar.setForeground(TarotTheme.VIOLET_PRIMARY);
        labelDaftar.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        labelDaftar.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) { bukaDaftar(); }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                labelDaftar.setText("<html><u>Daftar</u></html>");
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                labelDaftar.setText("Daftar");
            }
        });
        linkDaftar.add(labelDaftar);
        tambah(form, linkDaftar, 20);

        kolomEmail.addActionListener(e -> masuk());      // tombol Enter
        kolomPassword.addActionListener(e -> masuk());

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(TarotTheme.BG_MAIN);
        panel.add(form);
        return panel;
    }

    private static void tambah(JPanel panel, JComponent komponen, int jarakAtas) {
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.gridy = panel.getComponentCount();
        k.fill = GridBagConstraints.HORIZONTAL;
        k.anchor = GridBagConstraints.WEST;
        k.insets = new Insets(jarakAtas, 0, 0, 0);
        panel.add(komponen, k);
    }

    private static Komponen.Teks label(String teks) {
        return new Komponen.Teks(teks, TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_SECONDARY, 20);
    }

    private static Komponen.Teks teksGalat() {
        Komponen.Teks galat = new Komponen.Teks("", TarotTheme.FONT_SMALL, TarotTheme.TEXT_ERROR, 16);
        galat.setVisible(false);
        return galat;
    }

    private void tampilkanGalat(Komponen.Teks galat, String pesan) {
        galat.setTeks(pesan);
        galat.setVisible(true);
    }

    private void hapusGalat() {
        kolomEmail.setGalat(false);
        kolomPassword.setGalat(false);
        galatEmail.setVisible(false);
        galatPassword.setVisible(false);
    }

    private void masuk() {
        hapusGalat();
        String email = kolomEmail.getText().trim();
        String password = new String(kolomPassword.getPassword());

        if (email.isEmpty()) {
            kolomEmail.setGalat(true);
            tampilkanGalat(galatEmail, "Email wajib diisi.");
        }
        if (password.trim().isEmpty()) {
            kolomPassword.setGalat(true);
            tampilkanGalat(galatPassword, "Password wajib diisi.");
        }
        if (email.isEmpty() || password.trim().isEmpty()) return;

        try {
            bukaAplikasi(authService.login(email, password));
        } catch (AuthenticationException ex) {
            kolomEmail.setGalat(true);
            kolomPassword.setGalat(true);
            tampilkanGalat(galatPassword, "Email atau password tidak sesuai.");
        } catch (WishboxException ex) {
            pesanKesalahan(ex.getMessage());
        }
    }

    private void masukDenganGoogle() {
        hapusGalat();
        PemilihAkunGoogle.tampilkan(this, (email, nama) -> {
            try {
                bukaAplikasi(authService.loginWithGoogle(email, nama));
            } catch (WishboxException ex) {
                pesanKesalahan(ex.getMessage());
            }
        });
    }

    private void bukaDaftar() {
        hapusGalat();
        DialogDaftar.tampilkan(this, authService, pengguna -> bukaAplikasi(pengguna));
    }

    private void bukaAplikasi(Pengguna pengguna) {
        try {
            MainFrame utama = new MainFrame(authService, dataFolder, pengguna);
            utama.setBounds(getBounds());
            utama.setExtendedState(getExtendedState());
            utama.setVisible(true);
            dispose();
        } catch (StorageException ex) {
            pesanKesalahan("Gagal memuat wishlist: " + ex.getMessage());
        }
    }

    private void pesanKesalahan(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "WISHBOX", JOptionPane.ERROR_MESSAGE);
    }

    /** Garis pemisah dengan tulisan "atau" di tengah. */
    private static class PemisahAtau extends JComponent {
        @Override public Dimension getPreferredSize() { return new Dimension(400, 16); }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            g2.setFont(TarotTheme.FONT_SMALL);
            int lebar = Komponen.lebarTeks("atau", g2.getFont());
            int kiri = (getWidth() - lebar) / 2;
            g2.setColor(TarotTheme.BORDER_SUBTLE);
            g2.fillRect(0, 8, kiri - 16, 1);
            g2.fillRect(kiri + lebar + 16, 8, getWidth() - kiri - lebar - 16, 1);
            g2.setColor(TarotTheme.TEXT_MUTED);
            g2.drawString("atau", kiri, 12);
            g2.dispose();
        }
    }

    /** Panel kiri: logo, slogan, bintang, dan hak cipta, posisinya mengikuti Figma (720 x 1024). */
    private static class PanelMerek extends JPanel {
        private static final int[][] BINTANG = {   // x, y, ukuran
                {96, 150, 14}, {612, 228, 10}, {112, 790, 10}, {604, 712, 16}, {360, 96, 8}};
        private static final int[] WARNA_BINTANG = {0x71669C, 0xC07C17, 0x605588, 0x685E92, 0x55497B};

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int w = getWidth(), h = getHeight();
            g2.setColor(TarotTheme.BG_CARD);
            g2.fillRect(0, 0, w, h);

            // cahaya violet lembut di tengah
            g2.setPaint(new RadialGradientPaint(w / 2f, h / 2f, 310f,
                    new float[]{0f, 0.26f, 0.52f, 0.77f, 1f},
                    new Color[]{new Color(124, 58, 237, 77), new Color(124, 58, 237, 56),
                            new Color(124, 58, 237, 26), new Color(124, 58, 237, 10),
                            new Color(124, 58, 237, 0)}));
            g2.fillRect(0, 0, w, h);

            int sisi = Math.min(400, Math.min(w - 80, (int) (h * 0.42)));   // ukuran logo
            int tumpang = sisi * 64 / 400;                                  // slogan naik menutup ruang kosong logo
            int tinggiIsi = sisi - tumpang + 100;
            int atas = (h - tinggiIsi) / 2;

            Rectangle isi = new Rectangle((w - 440) / 2, atas, 440, tinggiIsi);
            for (int i = 0; i < BINTANG.length; i++) {
                int r = BINTANG[i][2] / 2;
                int x = (BINTANG[i][0] + r) * w / 720, y = (BINTANG[i][1] + r) * h / 1024;
                // di jendela kecil, bintang yang menimpa logo atau slogan dilewati
                if (!isi.contains(x, y)) TarotTheme.lukisBintang(g2, x, y, r, new Color(WARNA_BINTANG[i]));
            }

            BufferedImage logo = TarotTheme.getLogoImage();
            if (logo != null) {
                g2.drawImage(logo, (w - sisi) / 2, atas, sisi, sisi, null);
            } else {
                tulisTengah(g2, "WISHBOX", TarotTheme.FONT_H1, TarotTheme.GOLD, atas + sisi / 2);
            }

            int y = atas + sisi - tumpang;
            tulisTengah(g2, "Your Wishes, One Place.", TarotTheme.FONT_H1, TarotTheme.TEXT_WHITE, y + 32);
            y += 40 + 12;
            for (String baris : Komponen.bungkus("Simpan keinginanmu, atur prioritas, dan wujudkan satu per satu.",
                    TarotTheme.FONT_BODY_LARGE, 400)) {
                tulisTengah(g2, baris, TarotTheme.FONT_BODY_LARGE, TarotTheme.TEXT_SECONDARY, y + 18);
                y += 24;
            }

            g2.setFont(TarotTheme.FONT_SMALL);
            g2.setColor(TarotTheme.TEXT_MUTED);
            g2.drawString("© 2026 WISHBOX", 64, h - 64);
            g2.dispose();
        }

        private void tulisTengah(Graphics2D g2, String teks, Font font, Color warna, int garisDasar) {
            g2.setFont(font);
            g2.setColor(warna);
            g2.drawString(teks, (getWidth() - Komponen.lebarTeks(teks, font)) / 2f, garisDasar);
        }
    }
}
