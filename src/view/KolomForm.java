package view;

import model.Prioritas;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.geom.Path2D;
import java.awt.geom.RoundRectangle2D;

/** Komponen isian khusus untuk form Tambah/Edit Wishlist. */
final class KolomForm {
    private KolomForm() {}

    private static final int BULAT_PILIHAN = 20;   // radius 10 di Figma

    // ==================== BLOK: LABEL + ISIAN + PESAN SALAH ====================
    static class Blok extends JPanel {
        private final Komponen.Teks label;
        private final Komponen.Teks pesan;
        private final JComponent isian;
        private final int jarak;

        Blok(String judul, JComponent isian, int jarak) {
            super(null);
            this.isian = isian;
            this.jarak = jarak;
            this.label = new Komponen.Teks(judul, TarotTheme.FONT_MEDIUM, TarotTheme.TEXT_SECONDARY, 20);
            this.pesan = new Komponen.Teks("", TarotTheme.FONT_SMALL, TarotTheme.TEXT_ERROR, 16);
            setOpaque(false);
            pesan.setVisible(false);
            add(label);
            add(isian);
            add(pesan);
        }

        void setJudul(String judul) { label.setTeks(judul); }

        boolean adaGalat() { return pesan.isVisible(); }

        /** Memindahkan kursor ke isian ini; bila bukan kolom, ke cadangan agar tidak melompat ke tombol lain. */
        void fokus(JComponent cadangan) {
            boolean kolom = isian instanceof Komponen.KolomTeks || isian instanceof KolomPilih;
            (kolom ? isian : cadangan).requestFocusInWindow();
        }

        /** Menampilkan pesan salah (null untuk menghapus). Mengembalikan true bila tidak ada masalah. */
        boolean setGalat(String teks) {
            if (teks != null) pesan.setTeks(teks);
            pesan.setVisible(teks != null);
            if (isian instanceof Komponen.KolomTeks) ((Komponen.KolomTeks) isian).setGalat(teks != null);
            if (isian instanceof KolomPilih) ((KolomPilih) isian).setGalat(teks != null);
            revalidate();
            repaint();
            return teks == null;
        }

        @Override public Dimension getPreferredSize() {
            int tinggi = 20 + jarak + isian.getPreferredSize().height + (pesan.isVisible() ? 24 : 0);
            return new Dimension(100, tinggi);
        }

        @Override public Dimension getMinimumSize() { return getPreferredSize(); }

        @Override public void doLayout() {
            int y = 20 + jarak;
            int tinggi = isian.getPreferredSize().height;
            label.setBounds(0, 0, getWidth(), 20);
            isian.setBounds(0, y, getWidth(), tinggi);
            pesan.setBounds(0, y + tinggi + 8, getWidth(), 16);
        }
    }

    // ==================== KOLOM NAMA ====================
    static class KolomNama extends Komponen.KolomTeks {
        private String contoh = "";

        KolomNama() { super(""); }

        void setContoh(String contoh) {
            this.contoh = contoh;
            repaint();
        }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            if (getDocument().getLength() == 0) tulisPetunjuk(g, this, contoh, 16, TarotTheme.FONT_BODY);
        }
    }

    // ==================== KOLOM RUPIAH ====================
    /** Kolom nominal: awalan "Rp", hanya menerima angka, dan memberi titik ribuan otomatis. */
    static class KolomRupiah extends Komponen.KolomTeks {
        private final String petunjuk;
        private final int awalTeks;

        KolomRupiah(String petunjuk) {
            super("");
            this.petunjuk = petunjuk;
            setFont(TarotTheme.FONT_ANGKA);
            awalTeks = 16 + Komponen.lebarTeks("Rp", TarotTheme.FONT_ANGKA) + 25;
            setBorder(new EmptyBorder(12, awalTeks, 12, 16));
            ((AbstractDocument) getDocument()).setDocumentFilter(new FormatRibuan(this));
        }

        /** Angka tanpa titik; string kosong bila belum diisi. */
        String getAngka() { return hanyaAngka(getText()); }

        /** Nilai nominal; 0 bila belum diisi. */
        double getNilai() {
            String angka = getAngka();
            return angka.isEmpty() ? 0 : Double.parseDouble(angka);
        }

        void setNilai(double nilai) { setText(String.valueOf(Math.round(nilai))); }

        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            tulisPetunjuk(g, this, "Rp", 16, TarotTheme.FONT_ANGKA, TarotTheme.TEXT_SECONDARY);
            g.setColor(TarotTheme.BORDER_SUBTLE);
            g.fillRect(awalTeks - 13, (getHeight() - 20) / 2, 1, 20);
            if (getDocument().getLength() == 0) tulisPetunjuk(g, this, petunjuk, awalTeks, TarotTheme.FONT_ANGKA);
        }
    }

    static String hanyaAngka(String teks) { return teks.replaceAll("\\D", ""); }

    /** Menambahkan titik setiap tiga angka: 15000000 menjadi 15.000.000. */
    static String beriTitik(String angka) {
        StringBuilder sb = new StringBuilder(angka);
        for (int i = sb.length() - 3; i > 0; i -= 3) sb.insert(i, '.');
        return sb.toString();
    }

    private static class FormatRibuan extends DocumentFilter {
        private static final int ANGKA_MAKS = 13;   // batas service: Rp1 triliun
        private final JTextField kolom;

        FormatRibuan(JTextField kolom) { this.kolom = kolom; }

        @Override public void insertString(FilterBypass fb, int offset, String teks, AttributeSet a)
                throws BadLocationException {
            replace(fb, offset, 0, teks, a);
        }

        @Override public void remove(FilterBypass fb, int offset, int panjang) throws BadLocationException {
            String lama = fb.getDocument().getText(0, fb.getDocument().getLength());
            // menghapus titik saja = ikut menghapus angka di depannya
            if (offset > 0 && hanyaAngka(lama.substring(offset, offset + panjang)).isEmpty()) {
                offset--;
                panjang++;
            }
            replace(fb, offset, panjang, "", null);
        }

        @Override public void replace(FilterBypass fb, int offset, int panjang, String teks, AttributeSet a)
                throws BadLocationException {
            String lama = fb.getDocument().getText(0, fb.getDocument().getLength());
            String sisipan = teks == null ? "" : teks.trim().replaceAll(",\\d{1,2}$", "");   // buang ",00"
            String kiri = hanyaAngka(lama.substring(0, offset) + sisipan);
            String semua = kiri + hanyaAngka(lama.substring(offset + panjang));
            if (semua.length() > ANGKA_MAKS) {
                Toolkit.getDefaultToolkit().beep();
                return;
            }
            int posisi = kiri.length();
            while (semua.length() > 1 && semua.charAt(0) == '0') {   // "007" menjadi "7"
                semua = semua.substring(1);
                posisi = Math.max(0, posisi - 1);
            }
            String hasil = beriTitik(semua);
            fb.replace(0, fb.getDocument().getLength(), hasil, a);

            int kursor = 0;
            for (int dihitung = 0; kursor < hasil.length() && dihitung < posisi; kursor++) {
                if (Character.isDigit(hasil.charAt(kursor))) dihitung++;
            }
            kolom.setCaretPosition(kursor);
        }
    }

    // ==================== KOLOM PILIH (KATEGORI DAN TANGGAL) ====================
    /** Tampak seperti kolom isian, tetapi diklik untuk membuka daftar atau kalender. */
    static class KolomPilih extends JButton {
        private final String petunjuk;
        private final boolean panah;
        private String nilai;
        private boolean galat;

        KolomPilih(String petunjuk, boolean panah) {
            this.petunjuk = petunjuk;
            this.panah = panah;
            polos(this);
            getAccessibleContext().setAccessibleName(petunjuk);
        }

        void setNilai(String nilai) {
            this.nilai = nilai;
            getAccessibleContext().setAccessibleName(nilai == null ? petunjuk : nilai);
            repaint();
        }

        void setGalat(boolean galat) {
            this.galat = galat;
            repaint();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(200, 44); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int w = getWidth(), h = getHeight();
            RoundRectangle2D kotak = new RoundRectangle2D.Float(0.5f, 0.5f, w - 1f, h - 1f,
                    TarotTheme.ARC_LARGE, TarotTheme.ARC_LARGE);
            g2.setColor(TarotTheme.BG_INPUT);
            g2.fill(kotak);
            g2.setColor(galat ? TarotTheme.BORDER_ERROR
                    : isFocusOwner() || getModel().isRollover() ? TarotTheme.LAVENDER : TarotTheme.BORDER_DEFAULT);
            g2.draw(kotak);
            g2.dispose();
            tulisPetunjuk(g, this, nilai == null ? petunjuk : nilai, 16, TarotTheme.FONT_BODY,
                    nilai == null ? TarotTheme.TEXT_MUTED : TarotTheme.TEXT_WHITE);
            if (panah) {
                Graphics2D p = TarotTheme.halus(g);
                p.setColor(TarotTheme.TEXT_WHITE);
                p.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                Path2D bentuk = new Path2D.Float();
                bentuk.moveTo(w - 31, h / 2f - 2);
                bentuk.lineTo(w - 26, h / 2f + 3);
                bentuk.lineTo(w - 21, h / 2f - 2);
                p.draw(bentuk);
                p.dispose();
            }
        }
    }

    // ==================== PILIHAN TIPE ====================
    static class KartuTipe extends JButton {
        private final String judul;
        private final String keterangan;
        private final boolean piala;
        private boolean dipilih;

        KartuTipe(String judul, String keterangan, boolean piala) {
            this.judul = judul;
            this.keterangan = keterangan;
            this.piala = piala;
            polos(this);
            getAccessibleContext().setAccessibleName(judul);
        }

        void setDipilih(boolean dipilih) {
            this.dipilih = dipilih;
            repaint();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(200, 64); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            if (!isEnabled()) g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.45f));
            latarPilihan(g2, this, dipilih);

            Graphics2D ikon = (Graphics2D) g2.create();
            ikon.translate(19, 22);
            ikon.setColor(dipilih ? TarotTheme.TEXT_WHITE : TarotTheme.TEXT_ACCENT);
            ikon.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            Path2D p = new Path2D.Float();
            if (piala) {
                p.moveTo(6, 3); p.lineTo(14, 3); p.lineTo(14, 8);
                p.curveTo(14, 11, 12, 12.5, 10, 12.5); p.curveTo(8, 12.5, 6, 11, 6, 8); p.closePath();
                p.moveTo(6, 5); p.curveTo(2.5, 4.5, 2.5, 9, 6.5, 9.5);
                p.moveTo(14, 5); p.curveTo(17.5, 4.5, 17.5, 9, 13.5, 9.5);
                p.moveTo(10, 12.5); p.lineTo(10, 16.5);
                p.moveTo(6.5, 17); p.lineTo(13.5, 17);
            } else {
                ikon.drawRect(3, 9, 14, 8);
                ikon.drawRect(2, 6, 16, 3);
                ikon.drawLine(10, 6, 10, 17);
                p.moveTo(10, 6); p.curveTo(3, 5, 6, -1, 10, 6); p.curveTo(14, -1, 17, 5, 10, 6);
            }
            ikon.draw(p);
            ikon.dispose();

            g2.setFont(TarotTheme.FONT_MEDIUM);
            g2.setColor(dipilih ? TarotTheme.TEXT_WHITE : TarotTheme.TEXT_SECONDARY);
            g2.drawString(judul, 51, 29);
            g2.setFont(TarotTheme.FONT_SMALL);
            g2.setColor(TarotTheme.TEXT_MUTED);
            g2.drawString(keterangan, 51, 47);
            g2.dispose();
        }
    }

    // ==================== PILIHAN PRIORITAS ====================
    static class TombolPrioritas extends JButton {
        private final Prioritas prioritas;
        private boolean dipilih;

        TombolPrioritas(Prioritas prioritas) {
            this.prioritas = prioritas;
            polos(this);
            getAccessibleContext().setAccessibleName(prioritas.toString());
        }

        Prioritas getPrioritas() { return prioritas; }

        void setDipilih(boolean dipilih) {
            this.dipilih = dipilih;
            repaint();
        }

        @Override public Dimension getPreferredSize() { return new Dimension(80, 44); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            latarPilihan(g2, this, dipilih);
            String teks = prioritas.toString();
            int lebar = Komponen.lebarTeks(teks, TarotTheme.FONT_BADGE) + 24;
            int x = (getWidth() - lebar) / 2, y = (getHeight() - 24) / 2;
            g2.setColor(prioritas == Prioritas.TINGGI ? TarotTheme.PRIO_HIGH_BG
                    : prioritas == Prioritas.SEDANG ? TarotTheme.PRIO_MED_BG : TarotTheme.PRIO_LOW_BG);
            g2.fillRoundRect(x, y, lebar, 24, 24, 24);
            g2.setColor(prioritas == Prioritas.TINGGI ? TarotTheme.PRIO_HIGH_FG
                    : prioritas == Prioritas.SEDANG ? TarotTheme.PRIO_MED_FG : TarotTheme.PRIO_LOW_FG);
            g2.setFont(TarotTheme.FONT_BADGE);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, x + 12, y + (24 - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());
            g2.dispose();
        }
    }

    // ==================== BANTUAN ====================
    private static void latarPilihan(Graphics2D g2, JButton tombol, boolean dipilih) {
        RoundRectangle2D kotak = new RoundRectangle2D.Float(1, 1, tombol.getWidth() - 2f, tombol.getHeight() - 2f,
                BULAT_PILIHAN, BULAT_PILIHAN);
        if (dipilih) {
            g2.setColor(TarotTheme.BG_CARD_ALT);
            g2.fill(kotak);
        }
        boolean disorot = tombol.isEnabled() && (tombol.getModel().isRollover() || tombol.isFocusOwner());
        g2.setColor(dipilih || disorot ? TarotTheme.LAVENDER : TarotTheme.BORDER_DEFAULT);
        Stroke lama = g2.getStroke();
        g2.setStroke(new BasicStroke(dipilih ? 1.5f : 1f));
        g2.draw(kotak);
        g2.setStroke(lama);
    }

    static void polos(JButton tombol) {
        tombol.setContentAreaFilled(false);
        tombol.setBorderPainted(false);
        tombol.setFocusPainted(false);
        tombol.setOpaque(false);
        tombol.setRolloverEnabled(true);
        tombol.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tombol.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) { tombol.repaint(); }
            @Override public void focusLost(FocusEvent e) { tombol.repaint(); }
        });
    }

    private static void tulisPetunjuk(Graphics g, JComponent c, String teks, int x, Font font) {
        tulisPetunjuk(g, c, teks, x, font, TarotTheme.TEXT_MUTED);
    }

    private static void tulisPetunjuk(Graphics g, JComponent c, String teks, int x, Font font, Color warna) {
        Graphics2D g2 = Komponen.penaTeks(g);
        g2.setFont(font);
        g2.setColor(warna);
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(teks, x, (c.getHeight() - fm.getAscent() - fm.getDescent()) / 2 + fm.getAscent());
        g2.dispose();
    }
}
