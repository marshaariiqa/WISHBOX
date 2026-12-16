package view;

import exception.StorageException;
import model.Pengguna;
import service.AuthService;
import service.WishManager;
import storage.CsvWishRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.Path2D;
import java.nio.file.Path;

/**
 * Jendela utama setelah masuk: header (logo dan menu profil) serta area halaman.
 * Halaman Dashboard dan Profil masih sementara sampai tahap berikutnya.
 */
public class MainFrame extends JFrame {
    private final AuthService authService;
    private final Path dataFolder;
    private final Pengguna pengguna;
    private final WishManager manager;
    private final JPanel areaHalaman = new JPanel(new BorderLayout());

    public MainFrame(AuthService authService, Path dataFolder, Pengguna pengguna) throws StorageException {
        super("WISHBOX");
        this.authService = authService;
        this.dataFolder = dataFolder;
        this.pengguna = pengguna;
        // setiap akun punya data wishlist sendiri
        this.manager = new WishManager(new CsvWishRepository(dataFolder, pengguna.getIdPengguna()));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 640));

        JPanel isi = new JPanel(new BorderLayout());
        isi.setBackground(TarotTheme.BG_MAIN);
        isi.add(buatHeader(), BorderLayout.NORTH);
        areaHalaman.setOpaque(false);
        isi.add(areaHalaman, BorderLayout.CENTER);
        setContentPane(isi);

        bukaDashboard();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        header.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, TarotTheme.BORDER_SUBTLE),
                new EmptyBorder(12, 48, 12, 40)));

        JComponent logo = TarotTheme.createLogoComponent(false);
        logo.addMouseListener(new MouseAdapter() {
            @Override public void mouseClicked(MouseEvent e) { bukaDashboard(); }
        });
        header.add(logo, BorderLayout.WEST);

        Komponen.TombolBaris profil = new Komponen.TombolBaris(null, TarotTheme.BG_CARD);
        profil.setBorder(new EmptyBorder(6, 8, 6, 8));
        JPanel baris = new JPanel(new BorderLayout(12, 0));
        baris.setOpaque(false);
        baris.add(Komponen.avatar(pengguna.getNamaLengkap()), BorderLayout.WEST);
        baris.add(new Komponen.Teks(pengguna.getNamaLengkap(), TarotTheme.FONT_MEDIUM,
                TarotTheme.TEXT_WHITE, 40), BorderLayout.CENTER);
        profil.add(baris);
        profil.addActionListener(e -> bukaMenuProfil());

        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        kanan.add(profil);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    // ==================== MENU PROFIL ====================
    private void bukaMenuProfil() {
        Komponen.Lapisan lapisan = new Komponen.Lapisan(this, null);
        lapisan.setLayout(new FlowLayout(FlowLayout.RIGHT, 48, 80));

        TarotTheme.RoundedPanel menu = new TarotTheme.RoundedPanel(
                TarotTheme.ARC_MEDIUM, TarotTheme.BG_CARD_ALT, TarotTheme.BORDER_DEFAULT) {
            @Override public Dimension getPreferredSize() {
                return new Dimension(280, super.getPreferredSize().height);
            }
        };
        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBorder(new EmptyBorder(12, 12, 8, 12));

        Komponen.TombolBaris akun = barisMenu();
        akun.setBorder(new EmptyBorder(4, 4, 4, 4));
        JPanel isiAkun = new JPanel(new BorderLayout(12, 0));
        isiAkun.setOpaque(false);
        isiAkun.add(Komponen.avatar(pengguna.getNamaLengkap()), BorderLayout.WEST);
        JPanel info = new JPanel(new GridLayout(2, 1));
        info.setOpaque(false);
        info.add(new Komponen.Teks(pengguna.getNamaLengkap(), TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_WHITE, 20));
        info.add(new Komponen.Teks(pengguna.getEmail(), TarotTheme.FONT_SMALL, TarotTheme.TEXT_MUTED, 18));
        isiAkun.add(info, BorderLayout.CENTER);
        akun.add(isiAkun);
        akun.addActionListener(e -> {
            lapisan.tutup();
            bukaProfil();
        });

        JComponent pemisah = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(167, 139, 250, 51));
                g.fillRect(4, getHeight() / 2, getWidth() - 8, 1);
            }
        };
        pemisah.setAlignmentX(Component.LEFT_ALIGNMENT);
        pemisah.setPreferredSize(new Dimension(256, 17));
        pemisah.setMaximumSize(new Dimension(Integer.MAX_VALUE, 17));

        Komponen.TombolBaris tombolKeluar = barisMenu();
        tombolKeluar.setBorder(new EmptyBorder(12, 16, 12, 12));
        JLabel ikon = new JLabel(ikonKeluar());
        JPanel isiKeluar = new JPanel(new BorderLayout(12, 0));
        isiKeluar.setOpaque(false);
        isiKeluar.add(ikon, BorderLayout.WEST);
        isiKeluar.add(new Komponen.Teks("Keluar", TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_SECONDARY, 20),
                BorderLayout.CENTER);
        tombolKeluar.add(isiKeluar);
        tombolKeluar.addActionListener(e -> {
            lapisan.tutup();
            keluar();
        });

        menu.add(akun);
        menu.add(pemisah);
        menu.add(tombolKeluar);
        lapisan.tambahIsi(menu);
        lapisan.tampilkan(lapisan);
    }

    private static Komponen.TombolBaris barisMenu() {
        Komponen.TombolBaris baris = new Komponen.TombolBaris(null, TarotTheme.BG_HOVER) {
            @Override public Dimension getMaximumSize() {
                return new Dimension(Integer.MAX_VALUE, getPreferredSize().height);
            }
        };
        baris.setAlignmentX(Component.LEFT_ALIGNMENT);
        return baris;
    }

    private static Icon ikonKeluar() {
        return new Icon() {
            @Override public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = TarotTheme.halus(g);
                g2.translate(x, y);
                g2.setColor(TarotTheme.TEXT_MUTED);
                g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D garis = new Path2D.Float();
                garis.moveTo(8, 3); garis.lineTo(4, 3); garis.lineTo(4, 17); garis.lineTo(8, 17);
                garis.moveTo(8, 10); garis.lineTo(17, 10);
                garis.moveTo(13, 6); garis.lineTo(17, 10); garis.lineTo(13, 14);
                g2.draw(garis);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 20; }
            @Override public int getIconHeight() { return 20; }
        };
    }

    // ==================== HALAMAN ====================
    /** Mengganti isi di bawah header. */
    public void tampilkanHalaman(JComponent halaman) {
        areaHalaman.removeAll();
        areaHalaman.add(halaman, BorderLayout.CENTER);
        areaHalaman.revalidate();
        areaHalaman.repaint();
    }

    public void bukaDashboard() {
        tampilkanHalaman(halamanSementara("My Wishlist",
                "Akun ini menyimpan " + manager.totalWishlist() + " wishlist. Dashboard dibuat di Tahap 3."));
    }

    public void bukaProfil() {
        tampilkanHalaman(halamanSementara("Profil",
                "Halaman Profil dibuat di Tahap 6. Klik logo untuk kembali."));
    }

    private static JPanel halamanSementara(String judul, String keterangan) {
        JPanel halaman = new JPanel();
        halaman.setOpaque(false);
        halaman.setLayout(new BoxLayout(halaman, BoxLayout.Y_AXIS));
        halaman.setBorder(new EmptyBorder(40, 48, 40, 48));
        Komponen.Teks atas = new Komponen.Teks(judul, TarotTheme.FONT_H1, TarotTheme.TEXT_WHITE, 40);
        Komponen.Teks bawah = new Komponen.Teks(keterangan, TarotTheme.FONT_BODY, TarotTheme.TEXT_MUTED, 20);
        atas.setAlignmentX(Component.LEFT_ALIGNMENT);
        bawah.setAlignmentX(Component.LEFT_ALIGNMENT);
        halaman.add(atas);
        halaman.add(Box.createVerticalStrut(8));
        halaman.add(bawah);
        return halaman;
    }

    private void keluar() {
        LoginFrame masuk = new LoginFrame(authService, dataFolder);
        masuk.setBounds(getBounds());
        masuk.setExtendedState(getExtendedState());
        masuk.setVisible(true);
        dispose();
    }
}
