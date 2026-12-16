package view;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.geom.Path2D;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.function.Consumer;

/** Kalender untuk memilih Target Tanggal. Tanggal sebelum hari ini tidak bisa dipilih. */
final class Kalender extends TarotTheme.RoundedPanel {
    private static final String[] HARI = {"Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min"};
    private static final DateTimeFormatter JUDUL_FMT =
            DateTimeFormatter.ofPattern("MMMM yyyy", Locale.forLanguageTag("id-ID"));

    private final LocalDate hariIni = LocalDate.now();
    private final LocalDate terpilih;
    private final Consumer<LocalDate> saatDipilih;
    private final Komponen.Teks judul =
            new Komponen.Teks("", TarotTheme.FONT_BOLD, TarotTheme.TEXT_WHITE, 32, 140, true);
    private final JPanel kisi = new JPanel(new GridLayout(7, 7, 2, 2));
    private final Panah tahunMundur = new Panah(-1, true);
    private final Panah bulanMundur = new Panah(-1, false);
    private YearMonth bulan;

    Kalender(LocalDate terpilih, Consumer<LocalDate> saatDipilih) {
        super(TarotTheme.ARC_CARD, TarotTheme.BG_CARD_ALT, TarotTheme.BORDER_DEFAULT);
        this.terpilih = terpilih;
        this.saatDipilih = saatDipilih;
        this.bulan = YearMonth.from(terpilih != null && !terpilih.isBefore(hariIni) ? terpilih : hariIni);

        setLayout(new BorderLayout(0, 8));
        setBorder(new EmptyBorder(12, 12, 12, 12));

        JPanel kiri = new JPanel(new GridLayout(1, 2));
        kiri.setOpaque(false);
        kiri.add(tahunMundur);
        kiri.add(bulanMundur);
        JPanel kanan = new JPanel(new GridLayout(1, 2));
        kanan.setOpaque(false);
        kanan.add(new Panah(1, false));
        kanan.add(new Panah(1, true));
        JPanel kepala = new JPanel(new BorderLayout());
        kepala.setOpaque(false);
        kepala.add(kiri, BorderLayout.WEST);
        kepala.add(judul, BorderLayout.CENTER);
        kepala.add(kanan, BorderLayout.EAST);
        add(kepala, BorderLayout.NORTH);

        kisi.setOpaque(false);
        add(kisi, BorderLayout.CENTER);
        isi();
    }

    @Override public Dimension getPreferredSize() { return new Dimension(304, 318); }

    private void geser(long jumlahBulan) {
        YearMonth tujuan = bulan.plusMonths(jumlahBulan);
        YearMonth sekarang = YearMonth.from(hariIni);
        bulan = tujuan.isBefore(sekarang) ? sekarang : tujuan;
        isi();
    }

    private void isi() {
        String teks = bulan.atDay(1).format(JUDUL_FMT);
        judul.setTeks(teks);
        boolean bisaMundur = bulan.isAfter(YearMonth.from(hariIni));
        tahunMundur.setEnabled(bisaMundur);
        bulanMundur.setEnabled(bisaMundur);

        kisi.removeAll();
        for (String h : HARI) {
            kisi.add(new Komponen.Teks(h, TarotTheme.FONT_BADGE, TarotTheme.TEXT_MUTED, 32, 36, true));
        }
        int kosong = bulan.atDay(1).getDayOfWeek().getValue() - 1;   // Senin = kolom pertama
        for (int sel = 0; sel < 42; sel++) {
            int tanggal = sel - kosong + 1;
            if (tanggal < 1 || tanggal > bulan.lengthOfMonth()) {
                JPanel celah = new JPanel();
                celah.setOpaque(false);
                kisi.add(celah);
            } else {
                kisi.add(new Hari(bulan.atDay(tanggal)));
            }
        }
        kisi.revalidate();
        kisi.repaint();
    }

    /** Satu tanggal di kalender. */
    private class Hari extends JButton {
        private final LocalDate tanggal;

        Hari(LocalDate tanggal) {
            this.tanggal = tanggal;
            KolomForm.polos(this);
            setEnabled(!tanggal.isBefore(hariIni));
            getAccessibleContext().setAccessibleName(tanggal.toString());
            addActionListener(e -> saatDipilih.accept(tanggal));
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = Komponen.penaTeks(g);
            int sisi = Math.min(getWidth(), getHeight()) - 2;
            int x = (getWidth() - sisi) / 2, y = (getHeight() - sisi) / 2;
            boolean dipilih = tanggal.equals(terpilih);
            if (dipilih) {
                g2.setColor(TarotTheme.VIOLET_PRIMARY);
                g2.fillOval(x, y, sisi, sisi);
            } else if (isEnabled() && (getModel().isRollover() || isFocusOwner())) {
                g2.setColor(TarotTheme.BG_HOVER);
                g2.fillOval(x, y, sisi, sisi);
            }
            if (tanggal.equals(hariIni)) {
                g2.setColor(TarotTheme.LAVENDER);
                g2.drawOval(x, y, sisi - 1, sisi - 1);
            }
            String teks = String.valueOf(tanggal.getDayOfMonth());
            g2.setFont(TarotTheme.FONT_ANGKA_KECIL);
            g2.setColor(!isEnabled() ? new Color(0xA9, 0xA3, 0xCF, 90)
                    : dipilih ? TarotTheme.TEXT_WHITE : TarotTheme.TEXT_SECONDARY);
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(teks, (getWidth() - Komponen.lebarTeks(teks, g2.getFont())) / 2f,
                    (getHeight() - fm.getAscent() - fm.getDescent()) / 2f + fm.getAscent());
            g2.dispose();
        }
    }

    /** Tombol panah: satu garis = pindah bulan, dua garis = pindah tahun. */
    private class Panah extends JButton {
        private final int arah;
        private final boolean tahun;

        Panah(int arah, boolean tahun) {
            this.arah = arah;
            this.tahun = tahun;
            KolomForm.polos(this);
            getAccessibleContext().setAccessibleName(
                    (tahun ? "Tahun " : "Bulan ") + (arah > 0 ? "berikutnya" : "sebelumnya"));
            addActionListener(e -> geser(arah * (tahun ? 12 : 1)));
        }

        @Override public Dimension getPreferredSize() { return new Dimension(32, 32); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = TarotTheme.halus(g);
            if (isEnabled() && (getModel().isRollover() || isFocusOwner())) {
                g2.setColor(TarotTheme.BG_HOVER);
                g2.fillOval(2, 2, getWidth() - 4, getHeight() - 4);
            }
            g2.setColor(isEnabled() ? TarotTheme.TEXT_WHITE : new Color(0xA9, 0xA3, 0xCF, 90));
            g2.setStroke(new BasicStroke(1.7f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            float cx = getWidth() / 2f, cy = getHeight() / 2f;
            Path2D p = new Path2D.Float();
            float[] geser = tahun ? new float[]{-3, 3} : new float[]{0};
            for (float dx : geser) {
                p.moveTo(cx + dx - arah * 2, cy - 5);
                p.lineTo(cx + dx + arah * 2, cy);
                p.lineTo(cx + dx - arah * 2, cy + 5);
            }
            g2.draw(p);
            g2.dispose();
        }
    }
}
