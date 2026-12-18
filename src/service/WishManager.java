package service;

import exception.*;
import model.*;
import storage.WishRepository;

import java.time.LocalDate;
import java.util.*;

/**
 * Pengelola wishlist (Anggota 2). Seluruh logika bisnis ada di sini, bukan di event handler GUI.
 *
 * Collection Framework yang dipakai:
 *  - ArrayList<Keinginan>      : daftar utama; urutan tampil = urutan input; mudah diurutkan.
 *  - HashMap<String,Keinginan> : indeks id -> item, agar cari/ubah/hapus lewat ID cepat (O(1)).
 * Keduanya selalu diubah bersamaan lewat register/unregister agar konsisten.
 */
public class WishManager {
    private final List<Keinginan> items = new ArrayList<>();
    private final Map<String, Keinginan> index = new HashMap<>();
    private int nextNumber = 1;
    private WishRepository repository;   // opsional; bila ada, setiap perubahan disimpan otomatis

    public WishManager() {}

    /** Manager dengan penyimpanan: data lama dimuat, perubahan berikutnya disimpan otomatis. */
    public WishManager(WishRepository repository) throws StorageException {
        this.repository = repository;
        for (Keinginan w : repository.loadAll()) {
            register(w);
            nextNumber = Math.max(nextNumber, parseNumber(w.getId()) + 1);
        }
    }

    /** Simpan manual (mis. saat jendela ditutup). Tidak berbuat apa-apa bila tanpa repository. */
    public void save() throws StorageException {
        if (repository != null) repository.saveAll(items);
    }

    // ======================= CREATE =======================

    /** Tambah wishlist bertipe Barang. Dana Awal opsional (0 = tidak ada). */
    public KeinginanBarang tambahBarang(String nama, Kategori kategori, Prioritas prioritas, double targetBiaya,
                                        double estimasiOngkir, double danaAwal, String pathGambar) throws WishboxException {
        String n = Validator.requireText(nama, "Nama keinginan");
        Validator.requireSelected(kategori, "Kategori");
        Validator.requireSelected(prioritas, "Prioritas");
        Validator.requirePositiveAmount(targetBiaya, "Target Biaya");
        Validator.requireNonNegativeAmount(estimasiOngkir, "Estimasi Ongkir");
        Validator.requireNonNegativeAmount(danaAwal, "Dana Awal");
        String img = Validator.validateImage(pathGambar);

        KeinginanBarang w = new KeinginanBarang(newId(), n, kategori, prioritas, targetBiaya, danaAwal, img, estimasiOngkir);
        register(w);
        save();
        return w;
    }

    /** Tambah wishlist bertipe Pencapaian. */
    public KeinginanPencapaian tambahPencapaian(String nama, Kategori kategori, Prioritas prioritas, double targetBiaya,
                                                LocalDate targetTanggal, double danaAwal, String pathGambar) throws WishboxException {
        String n = Validator.requireText(nama, "Nama keinginan");
        Validator.requireSelected(kategori, "Kategori");
        Validator.requireSelected(prioritas, "Prioritas");
        Validator.requirePositiveAmount(targetBiaya, "Target Biaya");
        Validator.requireFutureDate(targetTanggal, "Target Tanggal");
        Validator.requireNonNegativeAmount(danaAwal, "Dana Awal");
        String img = Validator.validateImage(pathGambar);

        KeinginanPencapaian w = new KeinginanPencapaian(newId(), n, kategori, prioritas, targetBiaya, danaAwal, img, targetTanggal);
        register(w);
        save();
        return w;
    }

    // ======================= READ =======================

    public Keinginan cariById(String id) throws WishNotFoundException {
        Keinginan w = index.get(id);
        if (w == null) throw new WishNotFoundException(id);
        return w;
    }

    /** Tampilan read-only agar GUI tidak bisa mengubah koleksi langsung. */
    public List<Keinginan> getSemua() { return Collections.unmodifiableList(items); }

    /**
     * Search + Filter + Sort bersamaan (opsi D). Mengembalikan list baru; koleksi asli tidak berubah.
     * Search mencocokkan nama tanpa peduli huruf besar/kecil.
     */
    public List<Keinginan> query(WishQuery q) {
        List<Keinginan> hasil = new ArrayList<>();
        String kw = q.getKeyword() == null ? "" : q.getKeyword().trim().toLowerCase(Locale.ROOT);
        for (Keinginan w : items) {
            if (!kw.isEmpty() && !w.getNama().toLowerCase(Locale.ROOT).contains(kw)) continue;
            if (q.getType() != null && !w.getLabelTipe().equalsIgnoreCase(q.getType())) continue;
            if (q.getKategori() != null && w.getKategori() != q.getKategori()) continue;
            if (q.isAchievedOnly() && !w.isTercapai()) continue;
            hasil.add(w);
        }
        switch (q.getSort()) {
            case PRIORITAS_TERTINGGI:
                // List.sort stabil: prioritas sama tetap berurutan sesuai input
                hasil.sort(Comparator.comparingInt((Keinginan w) -> w.getPrioritas().getTingkat()));
                break;
            case PROGRESS_TERDEKAT:
                // yang belum tercapai dulu, progress terbesar lebih dulu
                hasil.sort(Comparator.comparing(Keinginan::isTercapai)
                        .thenComparing(Comparator.comparingDouble(Keinginan::hitungPersentaseProgress).reversed()));
                break;
            default:
                break;
        }
        return hasil;
    }

    public List<Keinginan> filterByKategori(Kategori k) { return query(new WishQuery().kategori(k)); }

    public List<Keinginan> urutkanByPrioritas() { return query(new WishQuery().sort(WishQuery.Sort.PRIORITAS_TERTINGGI)); }

    // ======================= UPDATE =======================

    /** Ubah data umum. Dana Awal & riwayat tabungan tidak diubah (asumsi di dokumen IMK). */
    public void ubah(String id, String nama, Kategori kategori, Prioritas prioritas,
                     double targetBiaya, String pathGambar) throws WishboxException {
        Keinginan w = cariById(id);
        String n = Validator.requireText(nama, "Nama keinginan");
        Validator.requireSelected(kategori, "Kategori");
        Validator.requireSelected(prioritas, "Prioritas");
        Validator.requirePositiveAmount(targetBiaya, "Target Biaya");
        String img = Validator.validateImage(pathGambar);
        w.setNama(n); w.setKategori(kategori); w.setPrioritas(prioritas);
        w.setTargetBiaya(targetBiaya); w.setPathGambar(img);
        save();
    }

    public void ubahOngkir(String id, double estimasiOngkir) throws WishboxException {
        Keinginan w = cariById(id);
        if (!(w instanceof KeinginanBarang)) throw new WishboxException("Estimasi Ongkir hanya untuk tipe Barang.");
        ((KeinginanBarang) w).setEstimasiOngkir(Validator.requireNonNegativeAmount(estimasiOngkir, "Estimasi Ongkir"));
        save();
    }

    public void ubahTargetTanggal(String id, LocalDate tanggal) throws WishboxException {
        Keinginan w = cariById(id);
        if (!(w instanceof KeinginanPencapaian)) throw new WishboxException("Target Tanggal hanya untuk tipe Pencapaian.");
        ((KeinginanPencapaian) w).setTargetTanggal(Validator.requireFutureDate(tanggal, "Target Tanggal"));
        save();
    }

    /** Skenario 3: tambah tabungan. Progress dibatasi 100%. Catatan boleh kosong. */
    public void tambahTabungan(String id, double nominal, String catatan) throws WishboxException {
        Keinginan w = cariById(id);
        Validator.requirePositiveAmount(nominal, "Nominal Setoran");
        w.tambahTabungan(nominal, catatan);
        save();
    }

    // ======================= DELETE =======================

    /** Menghapus item; riwayat tabungannya ikut hilang bersama objeknya. */
    public void hapus(String id) throws WishboxException {
        Keinginan w = cariById(id);
        unregister(w);
        save();
    }

    // ======================= STATISTIK =======================

    public int totalWishlist() { return items.size(); }

    /** Total nilai wishlist: jumlah target semua item, berapa pun dana yang sudah terkumpul. */
    public double totalNilai() {
        double sum = 0;
        for (Keinginan w : items) sum += w.hitungTotalTarget();
        return sum;
    }

    /** Total dana yang sudah ditabung untuk semua item. */
    public double totalTerkumpul() {
        double sum = 0;
        for (Keinginan w : items) sum += w.getDanaTerkumpul();
        return sum;
    }

    public int totalTercapai() {
        int c = 0;
        for (Keinginan w : items) if (w.isTercapai()) c++;
        return c;
    }

    // ======================= PRIVATE =======================

    private static int parseNumber(String id) {
        try { return Integer.parseInt(id.replaceAll("\\D", "")); } catch (NumberFormatException e) { return 0; }
    }

    private String newId() { return String.format("W%03d", nextNumber++); }

    private void register(Keinginan w) { items.add(w); index.put(w.getId(), w); }

    private void unregister(Keinginan w) { items.remove(w); index.remove(w.getId()); }

    // ======================= PERINGATAN TENGGAT =======================

    public int jumlahMendekatiTenggat() {
        int c = 0;
        for (Keinginan w : items)
            if (w instanceof KeinginanPencapaian && ((KeinginanPencapaian) w).isMendekatiTarget()) c++;
        return c;
    }

    public int jumlahTerlewat() {
        int c = 0;
        for (Keinginan w : items)
            if (w instanceof KeinginanPencapaian && ((KeinginanPencapaian) w).isTerlewat()) c++;
        return c;
    }

    public String pesanPeringatanTenggat() {
        int dekat = jumlahMendekatiTenggat(), lewat = jumlahTerlewat();
        if (dekat == 0 && lewat == 0) return "";
        String isi;
        if (dekat > 0 && lewat > 0) isi = dekat + " pencapaian mendekati tenggat dan " + lewat + " sudah terlewat";
        else if (dekat > 0) isi = dekat + " pencapaian mendekati tenggat";
        else isi = lewat + " pencapaian sudah terlewat";
        return "Perhatian: " + isi + ".";
    }
}
