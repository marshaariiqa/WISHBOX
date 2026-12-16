package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Kontrol pencarian dan filter di Dashboard: kolom cari, tab, dan dropdown. */
public final class KontrolFilter {
    private KontrolFilter() {}

    // ==================== KOLOM CARI ====================
    public static class KolomCari extends Komponen.KolomTeks {
        public KolomCari(Runnable saatBerubah) {
            super("");
            setBorder(new EmptyBorder(12, 48, 12, 16));   // ruang untuk ikon
            getDocument().addDocumentListener(new DocumentListener() {
                @Override public void insertUpdate(DocumentEvent e) { saatBerubah.run(); }
                @Override public void removeUpdate(DocumentEvent e) { saatBerubah.run(); }
                @Override public void changedUpdate(DocumentEvent e) { saatBerubah.run(); }
            });
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = Komponen.penaTeks(g);
            g2.setColor(TarotTheme.TEXT_MUTED);
            g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            int atas = (getHeight() - 20) / 2;
            g2.drawOval(19, atas + 3, 11, 11);
            g2.drawLine(28, atas + 12, 33, atas + 17);
            if (getDocument().getLength() == 0) {
                g2.setFont(TarotTheme.FONT_BODY);
                FontMetrics fm = g2.getFontMetrics();
                g2.drawString("Cari wishlist...", 48,
                        (getHeight() - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());
            }
            g2.dispose();
        }
    }

    // ==================== TAB (CHIP) ====================
    public static class Chip extends JButton {
        private boolean aktif;
        private boolean fokusKeyboard;

        public Chip(String teks) {
            super(teks);
            polos(this);
            setFont(TarotTheme.FONT_MEDIUM);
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

        public void setAktif(boolean aktif) {
            this.aktif = aktif;
            revalidate();
            repaint();
        }

        @Override public Dimension getPreferredSize() {
            int titik = aktif ? 14 : 0;
            return new Dimension(32 + titik + Komponen.lebarTeks(getText(), getFont()), 36);
        }

        @Override public Dimension getMaximumSize() { return getPreferredSize(); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int w = getWidth(), h = getHeight();
            Shape kapsul = new RoundRectangle2D.Float(1, 1, w - 2f, h - 2f, h - 2f, h - 2f);
            if (aktif) {
                g2.setColor(TarotTheme.BG_CARD_ALT);
                g2.fill(kapsul);
            } else if (getModel().isRollover()) {
                g2.setColor(TarotTheme.BG_CARD);
                g2.fill(kapsul);
            }
            g2.setColor(aktif || fokusKeyboard ? TarotTheme.LAVENDER : TarotTheme.BORDER_DEFAULT);
            g2.setStroke(new BasicStroke(aktif ? 1.5f : 1f));
            g2.draw(kapsul);

            int x = 16;
            if (aktif) {
                g2.setColor(TarotTheme.LAVENDER);
                g2.fillOval(x, h / 2 - 3, 6, 6);
                x += 14;
            }
            g2.setFont(getFont());
            g2.setColor(aktif ? TarotTheme.TEXT_WHITE : TarotTheme.TEXT_SECONDARY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(getText(), x, (h - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // ==================== DROPDOWN ====================
    public static class Pilihan extends JButton {
        private final String awalan;
        private final String[] opsi;
        private final Runnable saatUbah;
        private int indeks;
        private boolean fokusKeyboard;

        /** awalan tampil di depan pilihan aktif, mis. "Urutkan: ". */
        public Pilihan(String awalan, String[] opsi, Runnable saatUbah) {
            this.awalan = awalan;
            this.opsi = opsi;
            this.saatUbah = saatUbah;
            polos(this);
            addActionListener(e -> bukaMenu());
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

        /** Posisi pilihan aktif; 0 adalah pilihan pertama. */
        public int getIndeks() { return indeks; }

        @Override public Dimension getPreferredSize() { return new Dimension(240, 44); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int w = getWidth(), h = getHeight();
            Shape kotak = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f,
                    TarotTheme.ARC_LARGE, TarotTheme.ARC_LARGE);
            g2.setColor(TarotTheme.BG_CARD);
            g2.fill(kotak);
            g2.setColor(fokusKeyboard || getModel().isRollover() ? TarotTheme.LAVENDER : TarotTheme.BORDER_DEFAULT);
            g2.draw(kotak);

            g2.setFont(TarotTheme.FONT_BODY);
            g2.setColor(TarotTheme.TEXT_WHITE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(awalan + opsi[indeks], 16, (h - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());

            Path2D panah = new Path2D.Float();
            panah.moveTo(w - 31, h / 2f - 2);
            panah.lineTo(w - 26, h / 2f + 3);
            panah.lineTo(w - 21, h / 2f - 2);
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.draw(panah);
            g2.dispose();
        }

        private void bukaMenu() {
            JFrame jendela = (JFrame) SwingUtilities.getWindowAncestor(this);
            Komponen.Lapisan lapisan = new Komponen.Lapisan(jendela, null);
            lapisan.setLayout(null);

            TarotTheme.RoundedPanel menu = new TarotTheme.RoundedPanel(
                    TarotTheme.ARC_MEDIUM, TarotTheme.BG_CARD_ALT, TarotTheme.BORDER_DEFAULT);
            menu.setLayout(new GridLayout(0, 1));
            menu.setBorder(new EmptyBorder(7, 8, 7, 8));
            for (int i = 0; i < opsi.length; i++) {
                final int pilihan = i;
                Komponen.TombolBaris baris = new Komponen.TombolBaris(null, TarotTheme.BG_HOVER);
                baris.setBorder(new EmptyBorder(12, 12, 12, 12));
                baris.add(new Komponen.Teks(opsi[i], TarotTheme.FONT_BODY, TarotTheme.TEXT_WHITE, 20),
                        BorderLayout.WEST);
                baris.getAccessibleContext().setAccessibleName(opsi[i]);
                baris.addActionListener(e -> {
                    lapisan.tutup();
                    if (pilihan == indeks) return;
                    indeks = pilihan;
                    repaint();
                    saatUbah.run();
                });
                menu.add(baris);
            }

            Point posisi = SwingUtilities.convertPoint(this, 0, 0, jendela.getRootPane());
            int tinggi = menu.getPreferredSize().height;
            int y = posisi.y + getHeight() + 4;
            if (y + tinggi > jendela.getRootPane().getHeight() - 8) {   // tidak muat di bawah: buka ke atas
                y = Math.max(8, posisi.y - tinggi - 4);
            }
            menu.setBounds(posisi.x, y, getWidth(), tinggi);
            lapisan.tambahIsi(menu);
            lapisan.tampilkan(lapisan);
        }
    }

    private static void polos(JButton tombol) {
        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setOpaque(false);
        tombol.setRolloverEnabled(true);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }
}
