package view;

import exception.StorageException;
import exception.WishNotFoundException;
import model.Keinginan;
import model.Pengguna;
import service.AuthService;
import service.WishManager;
import storage.CsvWishRepository;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicScrollBarUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.RoundRectangle2D;
import java.nio.file.Path;

/**
 * Jendela utama setelah masuk: header (logo dan menu profil) serta area halaman, keduanya bisa digulir.
 * Di halaman Profil, menu profil di header diganti tombol Keluar.
 */
public class MainFrame extends JFrame {
    private final AuthService authService;
    private final Path dataFolder;
    private final Pengguna pengguna;
    private final WishManager manager;
    private final JPanel areaHalaman = new JPanel(new BorderLayout());
    private JComponent menuProfil;     // kanan header di Dashboard dan Detail
    private JComponent tombolKeluar;   // kanan header di halaman Profil
    private final JScrollPane gulir;
    private final DashboardPanel dashboard;

    public MainFrame(AuthService authService, Path dataFolder, Pengguna pengguna) throws StorageException {
        super("WISHBOX");
        this.authService = authService;
        this.dataFolder = dataFolder;
        this.pengguna = pengguna;
        // setiap akun punya data wishlist sendiri
        this.manager = new WishManager(new CsvWishRepository(dataFolder, pengguna.getIdPengguna()));

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(960, 640));

        IsiGulir isi = new IsiGulir();
        isi.setBackground(TarotTheme.BG_MAIN);
        isi.add(buatHeader(), BorderLayout.NORTH);
        areaHalaman.setOpaque(false);
        isi.add(areaHalaman, BorderLayout.CENTER);
        gulir = buatGulir(isi, TarotTheme.BG_MAIN,
                ScrollPaneConstants.VERTICAL_SCROLLBAR_ALWAYS);   // lebar halaman tetap sama
        setContentPane(gulir);

        dashboard = new DashboardPanel(manager, this::tambahWishlist, this::bukaDetail);
        bukaDashboard();
    }

    private JPanel buatHeader() {
        JPanel header = new JPanel(new BorderLayout()) {
            @Override protected void paintComponent(Graphics g) {
                g.setColor(new Color(167, 139, 250, 51));
                g.fillRect(48, getHeight() - 1, getWidth() - 96, 1);
            }
        };
        header.setOpaque(false);
        header.setBorder(new EmptyBorder(12, 48, 13, 40));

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
        profil.addActionListener(e -> bukaMenuProfil(profil));

        menuProfil = profil;
        tombolKeluar = buatTombolKeluar();
        tombolKeluar.setVisible(false);

        JPanel kanan = new JPanel(new GridBagLayout());
        kanan.setOpaque(false);
        kanan.add(menuProfil);
        GridBagConstraints tepi = new GridBagConstraints();
        tepi.insets = new Insets(0, 0, 0, 8);   // menu profil sudah punya jarak dalam 8 px
        kanan.add(tombolKeluar, tepi);
        header.add(kanan, BorderLayout.EAST);
        return header;
    }

    /** Tombol "Keluar" bergaris merah; keluar setelah dikonfirmasi lewat dialog. */
    private JButton buatTombolKeluar() {
        JButton tombol = new JButton("Keluar") {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = Komponen.penaTeks(g);
                RoundRectangle2D bentuk = new RoundRectangle2D.Float(
                        0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f, 20, 20);
                boolean sorot = getModel().isRollover() || isFocusOwner();
                g2.setColor(new Color(76, 5, 25, sorot ? 210 : 115));
                g2.fill(bentuk);
                g2.setColor(TarotTheme.DANGER);
                g2.draw(bentuk);
                DialogKeluar.lukisKeluar(g2, 16, 10, 20, TarotTheme.TEXT_ERROR);
                KartuWishlist.tulis(g2, getText(), getFont(), TarotTheme.TEXT_ERROR, 44, 0, getHeight());
                g2.dispose();
            }
        };
        KolomForm.polos(tombol);
        tombol.setRolloverEnabled(true);
        tombol.setFont(TarotTheme.FONT_MEDIUM);
        tombol.setPreferredSize(new Dimension(
                Komponen.lebarTeks(tombol.getText(), tombol.getFont()) + 60, 40));
        tombol.addActionListener(e -> new DialogKeluar(this, this::keluar).tampilkan());
        return tombol;
    }

    // ==================== MENU PROFIL ====================
    private void bukaMenuProfil(JComponent tombol) {
        Komponen.Lapisan lapisan = new Komponen.Lapisan(this, null);
        Point bawah = SwingUtilities.convertPoint(tombol, 0, tombol.getHeight(), getRootPane());
        lapisan.setLayout(new FlowLayout(FlowLayout.RIGHT, 48, Math.max(8, bawah.y + 4)));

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

        Komponen.TombolBaris barisKeluar = barisMenu();
        barisKeluar.setBorder(new EmptyBorder(12, 16, 12, 12));
        JLabel ikon = new JLabel(ikonKeluar());
        JPanel isiKeluar = new JPanel(new BorderLayout(12, 0));
        isiKeluar.setOpaque(false);
        isiKeluar.add(ikon, BorderLayout.WEST);
        isiKeluar.add(new Komponen.Teks("Keluar", TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_SECONDARY, 20),
                BorderLayout.CENTER);
        barisKeluar.add(isiKeluar);
        barisKeluar.addActionListener(e -> {
            lapisan.tutup();
            keluar();
        });

        menu.add(akun);
        menu.add(pemisah);
        menu.add(barisKeluar);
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
                DialogKeluar.lukisKeluar(g2, x, y, 20, TarotTheme.TEXT_MUTED);
                g2.dispose();
            }
            @Override public int getIconWidth() { return 20; }
            @Override public int getIconHeight() { return 20; }
        };
    }

    // ==================== HALAMAN ====================
    /** Mengganti isi di bawah header dan menggulir kembali ke atas. */
    public void tampilkanHalaman(JComponent halaman) {
        KeyboardFocusManager fokus = KeyboardFocusManager.getCurrentKeyboardFocusManager();
        Component pemilik = fokus.getFocusOwner();
        if (pemilik != null && SwingUtilities.isDescendingFrom(pemilik, areaHalaman)) {
            fokus.clearFocusOwner();   // agar fokus tidak melompat ke tombol profil
        }
        boolean diProfil = halaman instanceof ProfilPanel;
        menuProfil.setVisible(!diProfil);
        tombolKeluar.setVisible(diProfil);
        areaHalaman.removeAll();
        areaHalaman.add(halaman, BorderLayout.CENTER);
        areaHalaman.revalidate();
        areaHalaman.repaint();
        areaHalaman.setFocusable(true);
        areaHalaman.requestFocusInWindow();   // setelah dialog ditutup, fokus tidak pindah ke tombol profil
        SwingUtilities.invokeLater(() -> gulir.getVerticalScrollBar().setValue(0));
    }

    public void bukaDashboard() {
        dashboard.segarkan();
        tampilkanHalaman(dashboard);
    }

    private void tambahWishlist() {
        new FormWishDialog(this, manager, dataFolder.resolve("gambar"), null, dashboard::segarkan).tampilkan();
    }

    private void bukaDetail(String id) {
        Keinginan wish = cari(id);
        if (wish == null) return;
        tampilkanHalaman(new DetailPanel(wish, this::bukaDashboard,
                () -> editWishlist(id), () -> hapusWishlist(id), () -> tambahTabungan(id)));
    }

    private void editWishlist(String id) {
        Keinginan wish = cari(id);
        if (wish == null) return;
        new FormWishDialog(this, manager, dataFolder.resolve("gambar"), wish, () -> {
            bukaDetail(id);
            Toast.tampilkan(this, "Perubahan wishlist berhasil disimpan.", false);
        }).tampilkan();
    }

    private void tambahTabungan(String id) {
        Keinginan wish = cari(id);
        if (wish == null) return;
        new DialogTabungan(this, manager, wish, pesan -> {
            bukaDetail(id);
            Toast.tampilkan(this, pesan, false);
        }).tampilkan();
    }

    private void hapusWishlist(String id) {
        Keinginan wish = cari(id);
        if (wish == null) return;
        new DialogHapus(this, manager, wish, () -> {
            bukaDashboard();
            Toast.tampilkan(this, "Wishlist berhasil dihapus.", true);
        }).tampilkan();
    }

    /** Wishlist dengan ID tersebut; bila sudah tidak ada, kembali ke Dashboard dan mengembalikan null. */
    private Keinginan cari(String id) {
        try {
            return manager.cariById(id);
        } catch (WishNotFoundException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "WISHBOX", JOptionPane.ERROR_MESSAGE);
            bukaDashboard();
            return null;
        }
    }

    public void bukaProfil() {
        tampilkanHalaman(new ProfilPanel(pengguna, manager, this::bukaDashboard));
    }

    // ==================== GULIR ====================
    /** Area gulir dengan batang tipis bergaya WISHBOX; dipakai halaman utama dan form. */
    static JScrollPane buatGulir(JComponent isi, Color latar, int kebijakan) {
        JScrollPane gulir = new JScrollPane(isi, kebijakan, ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        gulir.setBorder(null);
        gulir.getViewport().setBackground(latar);
        JScrollBar batang = gulir.getVerticalScrollBar();
        batang.setUnitIncrement(24);
        batang.setPreferredSize(new Dimension(10, 0));
        batang.setUI(new BasicScrollBarUI() {
            @Override protected void paintTrack(Graphics g, JComponent c, Rectangle r) {
                g.setColor(latar);
                g.fillRect(r.x, r.y, r.width, r.height);
            }
            @Override protected void paintThumb(Graphics g, JComponent c, Rectangle r) {
                Graphics2D g2 = TarotTheme.halus(g);
                g2.setColor(TarotTheme.BG_HOVER);
                g2.fillRoundRect(r.x + 2, r.y + 2, r.width - 4, r.height - 4, 6, 6);
                g2.dispose();
            }
            @Override protected JButton createDecreaseButton(int orientation) { return tanpaTombol(); }
            @Override protected JButton createIncreaseButton(int orientation) { return tanpaTombol(); }
        });
        return gulir;
    }

    private static JButton tanpaTombol() {
        JButton tombol = new JButton();
        tombol.setPreferredSize(new Dimension(0, 0));
        return tombol;
    }

    /** Panel yang selebar jendela dan hanya bisa digulir ke atas-bawah. */
    static class IsiGulir extends JPanel implements Scrollable {
        IsiGulir() { super(new BorderLayout()); }

        @Override public Dimension getPreferredScrollableViewportSize() { return getPreferredSize(); }
        @Override public int getScrollableUnitIncrement(Rectangle r, int arah, int tanda) { return 24; }
        @Override public int getScrollableBlockIncrement(Rectangle r, int arah, int tanda) { return r.height - 48; }
        @Override public boolean getScrollableTracksViewportWidth() { return true; }
        @Override public boolean getScrollableTracksViewportHeight() {
            return getParent() instanceof JViewport && getParent().getHeight() > getPreferredSize().height;
        }
    }

    private void keluar() {
        LoginFrame masuk = new LoginFrame(authService, dataFolder);
        masuk.setBounds(getBounds());
        masuk.setExtendedState(getExtendedState());
        masuk.setVisible(true);
        dispose();
    }
}
