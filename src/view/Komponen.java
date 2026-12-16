package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.DefaultEditorKit;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.KeyEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.font.FontRenderContext;
import java.awt.geom.RoundRectangle2D;
import java.util.ArrayList;
import java.util.List;

/**
 * Komponen dasar tambahan yang dipakai lintas layar: teks, kolom isian,
 * avatar, baris yang bisa diklik, dan lapisan di atas jendela.
 */
public final class Komponen {
    private Komponen() {}

    // ==================== TEKS ====================
    private static final FontRenderContext PENGUKUR = new FontRenderContext(null, true, true);

    public static int lebarTeks(String teks, Font font) {
        return (int) Math.ceil(font.getStringBounds(teks, PENGUKUR).getWidth());
    }

    /** Graphics untuk menulis teks, agar ukurannya sama di layar biasa maupun Retina. */
    public static Graphics2D penaTeks(Graphics g) {
        Graphics2D g2 = TarotTheme.halus(g);
        g2.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        return g2;
    }

    /** Pengganti JLabel: huruf terakhir tidak terpotong di Retina, dan bisa dibungkus beberapa baris. */
    public static class Teks extends JComponent {
        private final int tinggiBaris;
        private final int lebarMaks;
        private final boolean rataTengah;
        private String teks;

        public Teks(String teks, Font font, Color warna, int tinggiBaris) {
            this(teks, font, warna, tinggiBaris, 0, false);
        }

        /** lebarMaks 0 berarti satu baris. */
        public Teks(String teks, Font font, Color warna, int tinggiBaris, int lebarMaks, boolean rataTengah) {
            this.teks = teks;
            this.tinggiBaris = tinggiBaris;
            this.lebarMaks = lebarMaks;
            this.rataTengah = rataTengah;
            setFont(font);
            setForeground(warna);
        }

        public void setTeks(String teksBaru) {
            teks = teksBaru;
            revalidate();
            repaint();
        }

        @Override public Dimension getPreferredSize() {
            int lebar = lebarMaks > 0 ? lebarMaks : lebarTeks(teks, getFont()) + 2;
            return new Dimension(lebar, bungkus(teks, getFont(), lebarMaks).size() * tinggiBaris);
        }

        @Override public Dimension getMinimumSize() { return getPreferredSize(); }
        @Override public Dimension getMaximumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = penaTeks(g);
            g2.setFont(getFont());
            g2.setColor(getForeground());
            FontMetrics fm = g2.getFontMetrics();
            int y = (tinggiBaris - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent();
            for (String baris : bungkus(teks, getFont(), lebarMaks)) {
                float x = rataTengah ? (getWidth() - lebarTeks(baris, getFont())) / 2f : 0;
                g2.drawString(baris, x, y);
                y += tinggiBaris;
            }
            g2.dispose();
        }
    }

    /** Memecah teks per kata agar muat dalam lebarMaks. */
    static List<String> bungkus(String teks, Font font, int lebarMaks) {
        List<String> hasil = new ArrayList<>();
        if (lebarMaks <= 0) {
            hasil.add(teks);
            return hasil;
        }
        String baris = "";
        for (String kata : teks.split(" ")) {
            String coba = baris.isEmpty() ? kata : baris + " " + kata;
            if (!baris.isEmpty() && lebarTeks(coba, font) > lebarMaks) {
                hasil.add(baris);
                baris = kata;
            } else {
                baris = coba;
            }
        }
        hasil.add(baris);
        return hasil;
    }

    // ==================== KOLOM ISIAN ====================
    public static class KolomTeks extends JTextField {
        private final String petunjuk;
        private boolean galat;

        public KolomTeks(String petunjuk) {
            this.petunjuk = petunjuk;
            aturKolom(this);
        }

        public void setGalat(boolean galat) {
            this.galat = galat;
            repaint();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(400, 44); }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            lukisLatar(g, this);
            super.paintComponent(g);
            if (getDocument().getLength() == 0) lukisPetunjuk(g, this, petunjuk);
        }

        @Override protected void paintBorder(Graphics g) { lukisGaris(g, this, galat); }
    }

    public static class KolomPassword extends JPasswordField {
        private final String petunjuk;
        private boolean galat;

        public KolomPassword(String petunjuk) {
            this.petunjuk = petunjuk;
            aturKolom(this);
            setEchoChar(getFont().canDisplay('\u2022') ? '\u2022' : '*');
        }

        public void setGalat(boolean galat) {
            this.galat = galat;
            repaint();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(400, 44); }
        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            lukisLatar(g, this);
            super.paintComponent(g);
            if (getDocument().getLength() == 0) lukisPetunjuk(g, this, petunjuk);
        }

        @Override protected void paintBorder(Graphics g) { lukisGaris(g, this, galat); }
    }

    private static void aturKolom(JTextField kolom) {
        kolom.setOpaque(false);
        kolom.setFont(TarotTheme.FONT_BODY);
        kolom.setForeground(TarotTheme.TEXT_WHITE);
        kolom.setCaretColor(TarotTheme.GOLD);
        kolom.setSelectionColor(TarotTheme.VIOLET_PRIMARY);
        kolom.setSelectedTextColor(TarotTheme.TEXT_WHITE);
        kolom.setBorder(new EmptyBorder(12, 16, 12, 16));
        kolom.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { kolom.repaint(); }
            @Override public void focusLost(FocusEvent e) { kolom.repaint(); }
        });
        // Di macOS, salin/tempel memakai tombol Command.
        int tombol = Toolkit.getDefaultToolkit().getMenuShortcutKeyMaskEx();
        InputMap peta = kolom.getInputMap();
        peta.put(KeyStroke.getKeyStroke(KeyEvent.VK_C, tombol), DefaultEditorKit.copyAction);
        peta.put(KeyStroke.getKeyStroke(KeyEvent.VK_V, tombol), DefaultEditorKit.pasteAction);
        peta.put(KeyStroke.getKeyStroke(KeyEvent.VK_X, tombol), DefaultEditorKit.cutAction);
        peta.put(KeyStroke.getKeyStroke(KeyEvent.VK_A, tombol), DefaultEditorKit.selectAllAction);
    }

    private static void lukisLatar(Graphics g, JComponent kolom) {
        Graphics2D g2 = TarotTheme.halus(g);
        g2.setColor(TarotTheme.BG_INPUT);
        g2.fill(new RoundRectangle2D.Float(0, 0, kolom.getWidth(), kolom.getHeight(),
                TarotTheme.ARC_LARGE, TarotTheme.ARC_LARGE));
        g2.dispose();
    }

    private static void lukisPetunjuk(Graphics g, JComponent kolom, String petunjuk) {
        Graphics2D g2 = penaTeks(g);
        g2.setFont(TarotTheme.FONT_BODY);
        g2.setColor(TarotTheme.TEXT_MUTED);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(petunjuk, 16, (kolom.getHeight() - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());
        g2.dispose();
    }

    private static void lukisGaris(Graphics g, JComponent kolom, boolean galat) {
        Graphics2D g2 = TarotTheme.halus(g);
        g2.setColor(galat ? TarotTheme.BORDER_ERROR
                : kolom.hasFocus() ? TarotTheme.LAVENDER : TarotTheme.BORDER_DEFAULT);
        g2.draw(new RoundRectangle2D.Float(0.5f, 0.5f, kolom.getWidth() - 1f, kolom.getHeight() - 1f,
                TarotTheme.ARC_LARGE, TarotTheme.ARC_LARGE));
        g2.dispose();
    }

    // ==================== AVATAR ====================
    /** Lingkaran violet 40 px berisi huruf awal nama. */
    public static JComponent avatar(String nama) {
        String bersih = nama.trim();
        String huruf = bersih.isEmpty() ? "?" : bersih.substring(0, 1).toUpperCase();
        JComponent lingkaran = new JComponent() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = penaTeks(g);
                g2.setColor(TarotTheme.VIOLET_PRIMARY);
                g2.fillOval(0, 0, getWidth(), getHeight());
                g2.setFont(TarotTheme.FONT_BOLD);
                g2.setColor(TarotTheme.TEXT_WHITE);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString(huruf, (getWidth() - lebarTeks(huruf, g2.getFont())) / 2f,
                        (getHeight() - fm.getAscent() - fm.getDescent()) / 2f + fm.getAscent());
                g2.dispose();
            }
        };
        Dimension ukuran = new Dimension(40, 40);
        lingkaran.setPreferredSize(ukuran);
        lingkaran.setMinimumSize(ukuran);
        lingkaran.setMaximumSize(ukuran);
        return lingkaran;
    }

    // ==================== BARIS YANG BISA DIKLIK ====================
    /** Tombol berisi komponen bebas, dengan sorotan saat kursor atau fokus berada di atasnya. */
    public static class TombolBaris extends JButton {
        private final Color garis;
        private final Color sorot;
        private boolean fokusKeyboard;   // sorotan fokus hanya saat berpindah dengan tombol Tab

        public TombolBaris(Color garis, Color sorot) {
            this.garis = garis;
            this.sorot = sorot;
            setLayout(new BorderLayout());
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setOpaque(false);
            setRolloverEnabled(true);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addFocusListener(new FocusAdapter() {
                @Override public void focusGained(FocusEvent e) {
                    fokusKeyboard = e.getCause().name().startsWith("TRAVERSAL");
                    repaint();
                }
                @Override public void focusLost(FocusEvent e) {
                    fokusKeyboard = false;
                    repaint();
                }
            });
        }

        @Override public Dimension getPreferredSize() { return getLayout().preferredLayoutSize(this); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = TarotTheme.halus(g);
            RoundRectangle2D bentuk = new RoundRectangle2D.Float(0.5f, 0.5f, getWidth() - 1f, getHeight() - 1f,
                    TarotTheme.ARC_LARGE, TarotTheme.ARC_LARGE);
            if (getModel().isRollover() || fokusKeyboard) {
                g2.setColor(sorot);
                g2.fill(bentuk);
            }
            if (garis != null) {
                g2.setColor(garis);
                g2.draw(bentuk);
            }
            g2.dispose();
        }
    }

    // ==================== LAPISAN (DIALOG DAN MENU) ====================
    /** Lapisan di atas jendela untuk dialog atau menu. Klik di luar isi atau tombol Esc menutupnya. */
    public static class Lapisan extends JPanel {
        private final JRootPane akar;
        private final Color redup;
        private Component kacaLama;
        private Component fokusLama;

        public Lapisan(JFrame jendela, Color redup) {
            this.akar = jendela.getRootPane();
            this.redup = redup;
            setOpaque(false);
            setFocusCycleRoot(true);
            addMouseListener(new MouseAdapter() {
                @Override public void mousePressed(MouseEvent e) { tutup(); }
            });
            getInputMap(WHEN_IN_FOCUSED_WINDOW).put(KeyStroke.getKeyStroke(KeyEvent.VK_ESCAPE, 0), "tutup");
            getActionMap().put("tutup", new AbstractAction() {
                @Override public void actionPerformed(ActionEvent e) { tutup(); }
            });
        }

        public void tambahIsi(JComponent isi) {
            isi.addMouseListener(new MouseAdapter() {});   // klik pada isi tidak menutup lapisan
            add(isi);
        }

        public void tampilkan(JComponent fokusAwal) {
            fokusLama = KeyboardFocusManager.getCurrentKeyboardFocusManager().getFocusOwner();
            kacaLama = akar.getGlassPane();
            akar.setGlassPane(this);
            setVisible(true);
            akar.revalidate();
            fokusAwal.requestFocusInWindow();
        }

        public void tutup() {
            setVisible(false);
            akar.setGlassPane(kacaLama);
            if (fokusLama != null) fokusLama.requestFocusInWindow();
        }

        @Override protected void paintComponent(Graphics g) {
            if (redup == null) return;
            g.setColor(redup);
            g.fillRect(0, 0, getWidth(), getHeight());
        }
    }
}
