package view;

import exception.WishboxException;
import model.*;
import service.Validator;
import service.WishManager;

import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.*;
import java.io.File;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

public class FormWishDialog extends JDialog {
    private final WishManager manager;
    private final Keinginan existing;
    private boolean saved = false;

    private String selectedTipe = "Barang";
    private Prioritas selectedPrioritas = Prioritas.TINGGI;

    private final TarotTheme.RoundedButton btnBarang = new TarotTheme.RoundedButton(
            "Barang", 20, TarotTheme.VIOLET_PRIMARY, TarotTheme.TEXT_WHITE, TarotTheme.VIOLET_PRIMARY);
    private final TarotTheme.RoundedButton btnPencapaian = new TarotTheme.RoundedButton(
            "Pencapaian", 20, TarotTheme.BG_INPUT, TarotTheme.TEXT_MUTED, TarotTheme.BORDER_SUBTLE);

    private final JTextField tfNama = new JTextField();
    private final JComboBox<Kategori> cbKategori = new JComboBox<>(Kategori.values());
    private final JTextField tfTarget = new JTextField();
    private final JTextField tfDanaAwal = new JTextField("0");
    private final JTextField tfOngkir = new JTextField("0");
    private final JTextField tfTanggal = new JTextField(LocalDate.now().plusMonths(3).toString());
    private final JTextField tfGambar = new JTextField();

    private final TarotTheme.RoundedButton btnPrioTinggi = new TarotTheme.RoundedButton(
            "Tinggi", 20, TarotTheme.PRIO_HIGH_BG, TarotTheme.PRIO_HIGH_FG, TarotTheme.PRIO_HIGH_FG);
    private final TarotTheme.RoundedButton btnPrioSedang = new TarotTheme.RoundedButton(
            "Sedang", 20, TarotTheme.BG_INPUT, TarotTheme.TEXT_MUTED, TarotTheme.BORDER_SUBTLE);
    private final TarotTheme.RoundedButton btnPrioRendah = new TarotTheme.RoundedButton(
            "Rendah", 20, TarotTheme.BG_INPUT, TarotTheme.TEXT_MUTED, TarotTheme.BORDER_SUBTLE);

    private final JPanel panelKhusus = new JPanel(new CardLayout());

    public FormWishDialog(Frame owner, WishManager manager, Keinginan existing) {
        super(owner, existing == null ? "Tambah Wishlist" : "Edit Wishlist", true);
        this.manager = manager;
        this.existing = existing;

        setSize(520, 650);
        setLocationRelativeTo(owner);

        JPanel outer = new JPanel(new BorderLayout());
        outer.setBackground(TarotTheme.BG_MAIN);
        outer.setBorder(BorderFactory.createEmptyBorder(16, 16, 16, 16));

        TarotTheme.RoundedPanel modal = new TarotTheme.RoundedPanel(20, TarotTheme.BG_CARD, TarotTheme.BORDER_SUBTLE);
        modal.setLayout(new BorderLayout(0, 14));
        modal.setBorder(BorderFactory.createEmptyBorder(22, 24, 22, 24));

        JPanel header = new JPanel(new BorderLayout());
        header.setOpaque(false);
        JLabel title = new JLabel(existing == null ? "Tambah Wishlist" : "Edit Wishlist");
        title.setFont(TarotTheme.FONT_H2);
        title.setForeground(TarotTheme.TEXT_WHITE);
        header.add(title, BorderLayout.WEST);
        modal.add(header, BorderLayout.NORTH);

        JPanel form = new JPanel();
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setOpaque(false);

        JPanel tipeRow = new JPanel(new GridLayout(1, 2, 10, 0));
        tipeRow.setOpaque(false);
        tipeRow.add(btnBarang);
        tipeRow.add(btnPencapaian);
        addFormBlock(form, "Tipe Wishlist", tipeRow);

        TarotTheme.styleTextField(tfNama);
        TarotTheme.styleComboBox(cbKategori);
        TarotTheme.styleTextField(tfTarget);
        TarotTheme.styleTextField(tfDanaAwal);
        TarotTheme.styleTextField(tfOngkir);
        TarotTheme.styleTextField(tfTanggal);
        TarotTheme.styleTextField(tfGambar);

        addFormBlock(form, "Nama Wishlist", tfNama);
        addFormBlock(form, "Kategori", cbKategori);

        JPanel prioRow = new JPanel(new GridLayout(1, 3, 10, 0));
        prioRow.setOpaque(false);
        prioRow.add(btnPrioTinggi);
        prioRow.add(btnPrioSedang);
        prioRow.add(btnPrioRendah);
        addFormBlock(form, "Prioritas", prioRow);

        JPanel biayaRow = new JPanel(new GridLayout(1, 2, 12, 0));
        biayaRow.setOpaque(false);
        biayaRow.add(wrapLabel("Target Biaya (Rp)", tfTarget));
        biayaRow.add(wrapLabel("Dana Awal (Rp)", tfDanaAwal));
        biayaRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        form.add(biayaRow);
        form.add(Box.createVerticalStrut(12));

        panelKhusus.setOpaque(false);
        panelKhusus.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        panelKhusus.add(wrapLabel("Estimasi Ongkir (Rp)", tfOngkir), "Barang");
        panelKhusus.add(wrapLabel("Target Tanggal (YYYY-MM-DD)", tfTanggal), "Pencapaian");
        form.add(panelKhusus);
        form.add(Box.createVerticalStrut(12));

        JPanel imgRow = new JPanel(new BorderLayout(8, 0));
        imgRow.setOpaque(false);
        imgRow.add(tfGambar, BorderLayout.CENTER);
        TarotTheme.RoundedButton btnBrowse = new TarotTheme.RoundedButton(
                "Pilih Gambar", 10, TarotTheme.BG_CARD_ALT, TarotTheme.LAVENDER, TarotTheme.BORDER_SUBTLE);
        btnBrowse.addActionListener(e -> pilihGambar());
        imgRow.add(btnBrowse, BorderLayout.EAST);
        addFormBlock(form, "Gambar Ilustrasi (JPG / PNG, opsional)", imgRow);

        JScrollPane formScroll = new JScrollPane(form);
        formScroll.setBorder(null);
        formScroll.setOpaque(false);
        formScroll.getViewport().setOpaque(false);
        formScroll.getVerticalScrollBar().setUnitIncrement(14);
        modal.add(formScroll, BorderLayout.CENTER);

        JPanel footer = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        footer.setOpaque(false);
        TarotTheme.RoundedButton btnBatal = new TarotTheme.RoundedButton(
                "Batal", 12, TarotTheme.BG_INPUT, TarotTheme.TEXT_WHITE, TarotTheme.BORDER_SUBTLE);
        TarotTheme.RoundedButton btnSimpan = new TarotTheme.RoundedButton(
                existing == null ? "Simpan Wishlist" : "Simpan Perubahan", 12, TarotTheme.VIOLET_PRIMARY, TarotTheme.TEXT_WHITE, null);
        footer.add(btnBatal);
        footer.add(btnSimpan);
        modal.add(footer, BorderLayout.SOUTH);

        outer.add(modal, BorderLayout.CENTER);
        setContentPane(outer);

        btnBarang.addActionListener(e -> setTipe("Barang"));
        btnPencapaian.addActionListener(e -> setTipe("Pencapaian"));
        btnPrioTinggi.addActionListener(e -> setPrioritas(Prioritas.TINGGI));
        btnPrioSedang.addActionListener(e -> setPrioritas(Prioritas.SEDANG));
        btnPrioRendah.addActionListener(e -> setPrioritas(Prioritas.RENDAH));
        btnBatal.addActionListener(e -> dispose());
        btnSimpan.addActionListener(e -> simpan());

        if (existing != null) isiDataEdit();
        else {
            setTipe("Barang");
            setPrioritas(Prioritas.TINGGI);
        }
    }

    private void setTipe(String tipe) {
        this.selectedTipe = tipe;
        if ("Barang".equals(tipe)) {
            btnBarang.setColors(TarotTheme.VIOLET_PRIMARY, TarotTheme.TEXT_WHITE, TarotTheme.VIOLET_PRIMARY);
            btnPencapaian.setColors(TarotTheme.BG_INPUT, TarotTheme.TEXT_MUTED, TarotTheme.BORDER_SUBTLE);
        } else {
            btnPencapaian.setColors(TarotTheme.VIOLET_PRIMARY, TarotTheme.TEXT_WHITE, TarotTheme.VIOLET_PRIMARY);
            btnBarang.setColors(TarotTheme.BG_INPUT, TarotTheme.TEXT_MUTED, TarotTheme.BORDER_SUBTLE);
        }
        CardLayout cl = (CardLayout) panelKhusus.getLayout();
        cl.show(panelKhusus, tipe);
    }

    private void setPrioritas(Prioritas p) {
        this.selectedPrioritas = p;
        btnPrioTinggi.setColors(TarotTheme.BG_INPUT, TarotTheme.TEXT_MUTED, TarotTheme.BORDER_SUBTLE);
        btnPrioSedang.setColors(TarotTheme.BG_INPUT, TarotTheme.TEXT_MUTED, TarotTheme.BORDER_SUBTLE);
        btnPrioRendah.setColors(TarotTheme.BG_INPUT, TarotTheme.TEXT_MUTED, TarotTheme.BORDER_SUBTLE);

        if (p == Prioritas.TINGGI) btnPrioTinggi.setColors(TarotTheme.PRIO_HIGH_BG, TarotTheme.PRIO_HIGH_FG, TarotTheme.PRIO_HIGH_FG);
        else if (p == Prioritas.SEDANG) btnPrioSedang.setColors(TarotTheme.PRIO_MED_BG, TarotTheme.PRIO_MED_FG, TarotTheme.PRIO_MED_FG);
        else btnPrioRendah.setColors(TarotTheme.PRIO_LOW_BG, TarotTheme.PRIO_LOW_FG, TarotTheme.PRIO_LOW_FG);
    }

    private void isiDataEdit() {
        setTipe(existing.getLabelTipe());
        btnBarang.setEnabled(false);
        btnPencapaian.setEnabled(false);
        tfNama.setText(existing.getNama());
        cbKategori.setSelectedItem(existing.getKategori());
        setPrioritas(existing.getPrioritas());
        tfTarget.setText(String.format("%.0f", existing.getTargetBiaya()));
        tfDanaAwal.setText(String.format("%.0f", existing.getDanaTerkumpul()));
        tfDanaAwal.setEnabled(false);
        tfGambar.setText(existing.getPathGambar() == null ? "" : existing.getPathGambar());

        if (existing instanceof KeinginanBarang) {
            tfOngkir.setText(String.format("%.0f", ((KeinginanBarang) existing).getEstimasiOngkir()));
        } else if (existing instanceof KeinginanPencapaian) {
            LocalDate tgl = ((KeinginanPencapaian) existing).getTargetTanggal();
            tfTanggal.setText(tgl == null ? "" : tgl.toString());
        }
    }

    private void pilihGambar() {
        JFileChooser fc = new JFileChooser();
        fc.setFileFilter(new FileNameExtensionFilter("Gambar (JPG, JPEG, PNG)", "jpg", "jpeg", "png"));
        if (fc.showOpenDialog(this) == JFileChooser.APPROVE_OPTION) {
            File f = fc.getSelectedFile();
            tfGambar.setText(f.getAbsolutePath());
        }
    }

    private void simpan() {
        try {
            String nama = tfNama.getText();
            Kategori kat = (Kategori) cbKategori.getSelectedItem();
            double target = Validator.parseAmount(tfTarget.getText(), "Target Biaya");
            String gambar = tfGambar.getText().trim();

            if (existing == null) {
                double danaAwal = tfDanaAwal.getText().trim().isEmpty()
                        ? 0 : Validator.parseAmount(tfDanaAwal.getText(), "Dana Awal");
                if ("Barang".equals(selectedTipe)) {
                    double ongkir = tfOngkir.getText().trim().isEmpty()
                            ? 0 : Validator.parseAmount(tfOngkir.getText(), "Estimasi Ongkir");
                    manager.tambahBarang(nama, kat, selectedPrioritas, target, ongkir, danaAwal, gambar);
                } else {
                    LocalDate tgl = parseTanggal(tfTanggal.getText());
                    manager.tambahPencapaian(nama, kat, selectedPrioritas, target, tgl, danaAwal, gambar);
                }
            } else {
                manager.ubah(existing.getId(), nama, kat, selectedPrioritas, target, gambar);
                if (existing instanceof KeinginanBarang) {
                    double ongkir = tfOngkir.getText().trim().isEmpty()
                            ? 0 : Validator.parseAmount(tfOngkir.getText(), "Estimasi Ongkir");
                    manager.ubahOngkir(existing.getId(), ongkir);
                } else if (existing instanceof KeinginanPencapaian) {
                    LocalDate tgl = parseTanggal(tfTanggal.getText());
                    manager.ubahTargetTanggal(existing.getId(), tgl);
                }
            }
            saved = true;
            dispose();
        } catch (WishboxException ex) {
            JOptionPane.showMessageDialog(this, ex.getMessage(), "Periksa Isian", JOptionPane.WARNING_MESSAGE);
        }
    }

    private LocalDate parseTanggal(String teks) throws WishboxException {
        String s = Validator.requireText(teks, "Target Tanggal");
        try {
            return LocalDate.parse(s);
        } catch (DateTimeParseException e) {
            throw new WishboxException("Format Target Tanggal harus YYYY-MM-DD (contoh: 2027-05-20).");
        }
    }

    private void addFormBlock(JPanel parent, String label, JComponent comp) {
        JPanel p = wrapLabel(label, comp);
        p.setMaximumSize(new Dimension(Integer.MAX_VALUE, 66));
        parent.add(p);
        parent.add(Box.createVerticalStrut(12));
    }

    private JPanel wrapLabel(String label, JComponent comp) {
        JPanel p = new JPanel(new BorderLayout(0, 6));
        p.setOpaque(false);
        JLabel lbl = new JLabel(label);
        lbl.setFont(TarotTheme.FONT_BOLD);
        lbl.setForeground(TarotTheme.TEXT_WHITE);
        p.add(lbl, BorderLayout.NORTH);
        p.add(comp, BorderLayout.CENTER);
        return p;
    }

    public boolean isSaved() { return saved; }
}
