package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.function.BiConsumer;

/**
 * Jendela "Masuk dengan Google" sesuai Figma. Hanya SIMULASI: tidak menghubungi Google sama sekali.
 * Menampilkan akun demo (raka) yang bisa langsung diklik, plus opsi "Gunakan akun Google lain"
 * agar pengguna bisa memasukkan email sendiri.
 */
public final class PemilihAkunGoogle {
    private PemilihAkunGoogle() {}

    private static final String BERKAS_IKON = "assets/google.png";

    // Akun demo untuk dosen langsung masuk
    private static final String DEMO_EMAIL = "raka.pratama@gmail.com";
    private static final String DEMO_NAMA  = "Raka Pratama";

    private static final Color HITAM = new Color(0x202124);
    private static final Color ABU   = new Color(0x5F6368);
    private static final Color GARIS = new Color(0xDADCE0);
    private static final Color BIRU  = new Color(0x1A73E8);
    private static final Color HOVER = new Color(0xF1F3F4);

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
            @Override public int getIconWidth()  { return sisi; }
            @Override public int getIconHeight() { return sisi; }
        };
    }

    public static void tampilkan(JFrame jendela, BiConsumer<String, String> saatDipilih) {
        Komponen.Lapisan lapisan = new Komponen.Lapisan(jendela, new Color(15, 12, 41, 204));
        lapisan.setLayout(new GridBagLayout());

        TarotTheme.RoundedPanel kartu = new TarotTheme.RoundedPanel(56, Color.WHITE, null);
        kartu.setLayout(new GridBagLayout());
        kartu.setBorder(new EmptyBorder(36, 40, 28, 40));

        int baris = 0;

        Icon logo = ikonGoogle(24);
        if (logo != null) {
            baris = tambah(kartu, baris, new JLabel(logo, SwingConstants.LEFT), 0);
        }

        baris = tambah(kartu, baris,
                new Komponen.Teks("Masuk dengan Google", TarotTheme.fontRegular(26), HITAM, 32),
                20);
        baris = tambah(kartu, baris,
                new Komponen.Teks("Pilih akun untuk melanjutkan ke WISHBOX",
                        TarotTheme.fontRegular(14), ABU, 20, 370, false),
                8);

        // ===== Kartu akun demo (langsung klik) =====
        JPanel kartuAkun = buatKartuAkun(DEMO_EMAIL, DEMO_NAMA);
        kartuAkun.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        kartuAkun.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                lapisan.tutup();
                saatDipilih.accept(DEMO_EMAIL, DEMO_NAMA);
            }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                kartuAkun.setBackground(HOVER);
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                kartuAkun.setBackground(Color.WHITE);
            }
        });
        baris = tambah(kartu, baris, kartuAkun, 20);

        // ===== Pemisah =====
        JSeparator garis = new JSeparator();
        garis.setForeground(GARIS);
        baris = tambah(kartu, baris, garis, 12);

        // ===== Link "Gunakan akun Google lain" =====
        JLabel linkLain = new JLabel("Gunakan akun Google lain");
        linkLain.setFont(TarotTheme.fontMedium(14));
        linkLain.setForeground(BIRU);
        linkLain.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        linkLain.setBorder(new EmptyBorder(8, 12, 8, 12));
        linkLain.addMouseListener(new java.awt.event.MouseAdapter() {
            @Override public void mouseClicked(java.awt.event.MouseEvent e) {
                lapisan.tutup();
                tampilkanFormEmail(jendela, saatDipilih);
            }
            @Override public void mouseEntered(java.awt.event.MouseEvent e) {
                linkLain.setText("<html><u>Gunakan akun Google lain</u></html>");
            }
            @Override public void mouseExited(java.awt.event.MouseEvent e) {
                linkLain.setText("Gunakan akun Google lain");
            }
        });
        baris = tambah(kartu, baris, linkLain, 4);

        // Catatan simulasi
        baris = tambah(kartu, baris,
                new Komponen.Teks("Simulasi prototype. Ini bukan autentikasi Google sungguhan.",
                        TarotTheme.fontRegular(12), ABU, 16, 370, false),
                16);

        // Tombol Batal
        JPanel barisBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        barisBtn.setOpaque(false);
        TarotTheme.RoundedButton batal = new TarotTheme.RoundedButton("Batal", 40, null, BIRU, GARIS);
        batal.setFont(TarotTheme.angkaMedium(14));
        batal.setBorder(new EmptyBorder(10, 24, 10, 24));
        batal.addActionListener(e -> lapisan.tutup());
        barisBtn.add(batal);
        tambah(kartu, baris, barisBtn, 12);

        lapisan.tambahIsi(kartu);
        lapisan.tampilkan(lapisan);
    }

    /** Dialog kedua: form email untuk "Gunakan akun Google lain". */
    private static void tampilkanFormEmail(JFrame jendela, BiConsumer<String, String> saatDipilih) {
        Komponen.Lapisan lapisan = new Komponen.Lapisan(jendela, new Color(15, 12, 41, 204));
        lapisan.setLayout(new GridBagLayout());

        TarotTheme.RoundedPanel kartu = new TarotTheme.RoundedPanel(56, Color.WHITE, null);
        kartu.setLayout(new GridBagLayout());
        kartu.setBorder(new EmptyBorder(36, 40, 28, 40));

        int baris = 0;

        Icon logo = ikonGoogle(24);
        if (logo != null) {
            baris = tambah(kartu, baris, new JLabel(logo, SwingConstants.LEFT), 0);
        }

        baris = tambah(kartu, baris,
                new Komponen.Teks("Masuk dengan Google", TarotTheme.fontRegular(26), HITAM, 32),
                20);
        baris = tambah(kartu, baris,
                new Komponen.Teks("Masukkan akun Google untuk melanjutkan ke WISHBOX",
                        TarotTheme.fontRegular(14), ABU, 20, 370, false),
                8);

        // Kolom email
        baris = tambah(kartu, baris, labelGoogle("Email"), 20);
        JTextField kolomEmail = kolomGoogle("contoh@gmail.com");
        baris = tambah(kartu, baris, kolomEmail, 6);

        // Kolom nama
        baris = tambah(kartu, baris, labelGoogle("Nama Lengkap"), 14);
        JTextField kolomNama = kolomGoogle("Nama kamu");
        baris = tambah(kartu, baris, kolomNama, 6);

        // Pesan galat
        JLabel galat = new JLabel(" ");
        galat.setFont(TarotTheme.fontRegular(12));
        galat.setForeground(new Color(0xD93025));
        baris = tambah(kartu, baris, galat, 8);

        // Catatan simulasi
        baris = tambah(kartu, baris,
                new Komponen.Teks("Simulasi prototype. Ini bukan autentikasi Google sungguhan.",
                        TarotTheme.fontRegular(12), ABU, 16, 370, false),
                12);

        // Tombol
        JPanel barisBtn = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        barisBtn.setOpaque(false);

        TarotTheme.RoundedButton btnBatal = new TarotTheme.RoundedButton("Batal", 40, null, BIRU, GARIS);
        btnBatal.setFont(TarotTheme.angkaMedium(14));
        btnBatal.setBorder(new EmptyBorder(10, 24, 10, 24));
        btnBatal.addActionListener(e -> lapisan.tutup());

        TarotTheme.RoundedButton btnMasuk = new TarotTheme.RoundedButton("Masuk", 40, BIRU, Color.WHITE, BIRU);
        btnMasuk.setFont(TarotTheme.angkaMedium(14));
        btnMasuk.setBorder(new EmptyBorder(10, 24, 10, 24));
        btnMasuk.addActionListener(e -> {
            String email = kolomEmail.getText().trim();
            String nama  = kolomNama.getText().trim();
            if (email.isEmpty() || email.equals("contoh@gmail.com")) {
                galat.setText("Email wajib diisi.");
                return;
            }
            if (!email.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) {
                galat.setText("Format email tidak valid.");
                return;
            }
            galat.setText(" ");
            lapisan.tutup();
            saatDipilih.accept(email, nama.isEmpty() || nama.equals("Nama kamu") ? email : nama);
        });

        barisBtn.add(btnBatal);
        barisBtn.add(btnMasuk);
        tambah(kartu, baris, barisBtn, 20);

        kolomEmail.addActionListener(e -> kolomNama.requestFocusInWindow());
        kolomNama.addActionListener(e -> btnMasuk.doClick());

        lapisan.tambahIsi(kartu);
        lapisan.tampilkan(lapisan);
    }

    /** Kartu akun yang bisa diklik: avatar inisial + nama + email. */
    private static JPanel buatKartuAkun(String email, String nama) {
        JPanel panel = new JPanel(new BorderLayout(14, 0));
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS, 1, true),
                new EmptyBorder(12, 16, 12, 16)));

        // Avatar inisial
        String inisial = nama.isEmpty() ? "?" : nama.substring(0, 1).toUpperCase();
        JLabel avatar = new JLabel(inisial, SwingConstants.CENTER) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = TarotTheme.halus(g);
                g2.setColor(new Color(0x1A73E8));
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setColor(Color.WHITE);
                g2.setFont(TarotTheme.fontMedium(16));
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(inisial,
                        (getWidth() - fm.stringWidth(inisial)) / 2,
                        (getHeight() + fm.getAscent() - fm.getDescent()) / 2);
                g2.dispose();
            }
        };
        avatar.setPreferredSize(new Dimension(40, 40));
        avatar.setOpaque(false);
        panel.add(avatar, BorderLayout.WEST);

        // Nama + email
        JPanel teks = new JPanel(new GridLayout(2, 1, 0, 2));
        teks.setOpaque(false);
        JLabel labelNama = new JLabel(nama);
        labelNama.setFont(TarotTheme.fontMedium(14));
        labelNama.setForeground(HITAM);
        JLabel labelEmail = new JLabel(email);
        labelEmail.setFont(TarotTheme.fontRegular(13));
        labelEmail.setForeground(ABU);
        teks.add(labelNama);
        teks.add(labelEmail);
        panel.add(teks, BorderLayout.CENTER);

        return panel;
    }

    private static JLabel labelGoogle(String teks) {
        JLabel label = new JLabel(teks);
        label.setFont(TarotTheme.fontRegular(13));
        label.setForeground(ABU);
        return label;
    }

    private static JTextField kolomGoogle(String placeholder) {
        JTextField kolom = new JTextField();
        kolom.setFont(TarotTheme.fontRegular(15));
        kolom.setForeground(HITAM);
        kolom.setBackground(Color.WHITE);
        kolom.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(GARIS, 1, true),
                new EmptyBorder(10, 14, 10, 14)));
        kolom.setPreferredSize(new Dimension(370, 42));

        // placeholder
        kolom.setForeground(new Color(0x9AA0A6));
        kolom.setText(placeholder);
        kolom.addFocusListener(new java.awt.event.FocusAdapter() {
            @Override public void focusGained(java.awt.event.FocusEvent e) {
                if (kolom.getText().equals(placeholder)) {
                    kolom.setText("");
                    kolom.setForeground(HITAM);
                }
            }
            @Override public void focusLost(java.awt.event.FocusEvent e) {
                if (kolom.getText().trim().isEmpty()) {
                    kolom.setForeground(new Color(0x9AA0A6));
                    kolom.setText(placeholder);
                }
            }
        });
        return kolom;
    }

    private static int tambah(JPanel panel, int baris, JComponent komponen, int jarakAtas) {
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
