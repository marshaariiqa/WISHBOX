package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;

/**
 * Dasar dialog kecil di tengah jendela (Tambah Tabungan dan Hapus Wishlist): halaman di belakang
 * diredupkan, tombol Esc menutup, dan klik di luar dialog tidak melakukan apa-apa.
 */
abstract class Modal extends JPanel {
    private static final Color REDUP = new Color(15, 12, 41, 204);

    private final JFrame jendela;
    private final int lebar;
    private final JPanel kotak = new TarotTheme.RoundedPanel(
            TarotTheme.ARC_CARD, TarotTheme.BG_CARD, TarotTheme.BORDER_DEFAULT);
    private Component kacaLama;
    private Component fokusLama;

    Modal(JFrame jendela, int lebar) {
        super(null);
        this.jendela = jendela;
        this.lebar = lebar;
        setOpaque(false);
        setFocusCycleRoot(true);
        kotak.setLayout(new GridBagLayout());
        kotak.setBorder(new EmptyBorder(32, 32, 32, 32));
        kotak.addMouseListener(new MouseAdapter() {});
        add(kotak);
        addMouseListener(new MouseAdapter() {});
        addMouseWheelListener(e -> { });   // halaman di belakang tidak ikut tergulir
        getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "batal");
        getActionMap().put("batal", new AbstractAction() {
            @Override public void actionPerformed(ActionEvent e) { tutup(); }
        });
    }

    /** Menambahkan satu bagian di bawah bagian sebelumnya. */
    protected void tambah(JComponent bagian, int jarakAtas) {
        GridBagConstraints k = new GridBagConstraints();
        k.gridx = 0;
        k.gridy = kotak.getComponentCount();
        k.weightx = 1;
        k.fill = GridBagConstraints.HORIZONTAL;
        k.insets = new Insets(jarakAtas, 0, 0, 0);
        kotak.add(bagian, k);
    }

    /** Baris tombol rata kanan: Batal di kiri tombol aksi. */
    protected JPanel barisAksi(JButton aksi) {
        TarotTheme.RoundedButton batal = TarotTheme.tombolSekunder("Batal");
        batal.addActionListener(e -> tutup());
        return susunAksi(batal, aksi);
    }

    private static JPanel susunAksi(JButton batal, JButton aksi) {
        JPanel baris = new JPanel();
        baris.setLayout(new BoxLayout(baris, BoxLayout.X_AXIS));
        baris.setOpaque(false);
        baris.add(Box.createHorizontalGlue());   // dorong tombol ke kanan
        for (JButton tombol : new JButton[]{batal, aksi}) {
            tombol.setFont(TarotTheme.fontMedium(16));
            Dimension d = new Dimension(140, 48);
            tombol.setPreferredSize(d);
            tombol.setMinimumSize(d);
            tombol.setMaximumSize(d);
        }
        baris.add(batal);
        baris.add(Box.createHorizontalStrut(12));
        baris.add(aksi);
        return baris;
    }

    void tampilkan(JComponent fokusAwal) {
        JRootPane akar = jendela.getRootPane();
        fokusLama = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
        kacaLama = akar.getGlassPane();
        akar.setGlassPane(this);
        setVisible(true);
        akar.revalidate();
        SwingUtilities.invokeLater(fokusAwal::requestFocusInWindow);
    }

    void tutup() {
        setVisible(false);
        jendela.getRootPane().setGlassPane(kacaLama);
        if (fokusLama != null) fokusLama.requestFocusInWindow();
    }

    /** Dipanggil bila tinggi isi berubah, mis. pesan salah muncul. */
    protected void susunUlang() {
        kotak.invalidate();
        revalidate();
        repaint();
    }

    @Override public void doLayout() {
        int w = Math.min(lebar, getWidth() - 32);
        int h = Math.min(kotak.getPreferredSize().height, getHeight() - 32);
        kotak.setBounds((getWidth() - w) / 2, (getHeight() - h) / 2, w, h);
        kotak.validate();
    }

    @Override protected void paintComponent(Graphics g) {
        Graphics2D g2 = TarotTheme.halus(g);
        g2.setColor(REDUP);
        g2.fillRect(0, 0, getWidth(), getHeight());
        Rectangle m = kotak.getBounds();
        g2.setColor(new Color(0, 0, 0, 22));   // bayangan lembut di bawah dialog
        for (int i = 1; i <= 5; i++) {
            g2.fillRoundRect(m.x - i * 3, m.y - i * 3 + 12, m.width + i * 6, m.height + i * 6,
                    40 + i * 6, 40 + i * 6);
        }
        g2.dispose();
    }

    /** Kotak ringkasan: beberapa kolom berisi keterangan kecil di atas nilainya. */
    static class Ringkasan extends JComponent {
        private final String[] label;
        private final String[] nilai;
        private final Font[] huruf;

        Ringkasan(String[] label, String[] nilai, Font[] huruf) {
            this.label = label;
            this.nilai = nilai;
            this.huruf = huruf;
        }

        @Override public Dimension getPreferredSize() { return new Dimension(100, 70); }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            g2.setColor(TarotTheme.BG_CARD_ALT);
            g2.fillRoundRect(0, 0, getWidth(), getHeight(), 20, 20);
            int kolom = (getWidth() - 40 - 16 * (label.length - 1)) / label.length;
            for (int i = 0; i < label.length; i++) {
                int x = 20 + i * (kolom + 16);
                KartuWishlist.tulis(g2, label[i], TarotTheme.FONT_SMALL, TarotTheme.TEXT_MUTED, x, 16, 16);
                KartuWishlist.tulis(g2, KartuWishlist.potong(nilai[i], huruf[i], kolom), huruf[i],
                        TarotTheme.TEXT_WHITE, x, 34, 20);
            }
            g2.dispose();
        }
    }
}
