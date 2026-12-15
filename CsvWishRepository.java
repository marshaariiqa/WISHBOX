package storage;

import exception.StorageException;
import model.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.*;

/**
 * Menyimpan wishlist ke dua berkas CSV (bisa dibuka di Excel/Notepad):
 *   wishlist_<pemilik>.csv : id,type,name,category,priority,targetCost,imagePath,extra
 *                            (extra = ongkir untuk Barang, tanggal target untuk Pencapaian)
 *   savings_<pemilik>.csv  : wishId,date,amount,note
 * Setiap akun punya berkas sendiri sehingga data tidak tercampur.
 * Penulisan lewat berkas sementara lalu dipindah, supaya data lama tidak rusak bila program mati di tengah menyimpan.
 */
public class CsvWishRepository implements WishRepository {
    private static final String WISH_HEADER = "id,type,name,category,priority,targetCost,imagePath,extra,tanggalDibuat";
    private static final String SAVING_HEADER = "wishId,date,amount,note";

    private final Path wishFile;
    private final Path savingFile;

    public CsvWishRepository(Path folder, String owner) {
        String safe = owner == null ? "user" : owner.replaceAll("[^A-Za-z0-9._-]", "_");
        this.wishFile = folder.resolve("wishlist_" + safe + ".csv");
        this.savingFile = folder.resolve("savings_" + safe + ".csv");
    }

    @Override
    public void saveAll(List<Keinginan> items) throws StorageException {
        List<String> w = new ArrayList<>(), s = new ArrayList<>();
        w.add(WISH_HEADER); s.add(SAVING_HEADER);
        for (Keinginan it : items) {
            String extra = it instanceof KeinginanBarang ? num(((KeinginanBarang) it).getEstimasiOngkir())
                    : String.valueOf(((KeinginanPencapaian) it).getTargetTanggal());
            w.add(CsvUtil.join(it.getId(), it.getLabelTipe(), it.getNama(), it.getKategori().name(),
                    it.getPrioritas().name(), num(it.getTargetBiaya()), it.getPathGambar(), extra,
                    String.valueOf(it.getTanggalDibuat())));
            for (RiwayatTabungan sv : it.getRiwayatTabungan())
                s.add(CsvUtil.join(it.getId(), sv.getTanggal().toString(), num(sv.getNominal()),
                        sv.getCatatan().replace('\n', ' ').replace('\r', ' ')));
        }
        writeAtomic(wishFile, w);
        writeAtomic(savingFile, s);
    }

    @Override
    public List<Keinginan> loadAll() throws StorageException {
        List<Keinginan> result = new ArrayList<>();
        if (!Files.exists(wishFile)) return result;
        Map<String, Keinginan> byId = new LinkedHashMap<>();
        List<String> lines = read(wishFile);
        for (int i = 1; i < lines.size(); i++) {           // baris 0 = header
            if (lines.get(i).trim().isEmpty()) continue;
            List<String> f = CsvUtil.split(lines.get(i));
            try {
                if (f.size() < 9) throw new IllegalArgumentException("kolom kurang");
                String id = f.get(0), type = f.get(1), name = f.get(2);
                Kategori cat = Kategori.valueOf(f.get(3));
                Prioritas pri = Prioritas.valueOf(f.get(4));
                double target = Double.parseDouble(f.get(5));
                String img = f.get(6), extra = f.get(7);
                Keinginan w;
                if (type.equals("Barang")) w = new KeinginanBarang(id, name, cat, pri, target, 0, img, Double.parseDouble(extra));
                else if (type.equals("Pencapaian")) w = new KeinginanPencapaian(id, name, cat, pri, target, 0, img, LocalDate.parse(extra));
                else throw new IllegalArgumentException("tipe tidak dikenal: " + type);
                w.setTanggalDibuat(LocalDate.parse(f.get(8)));
                byId.put(id, w);
            } catch (IllegalArgumentException | DateTimeParseException e) {
                throw new StorageException("Berkas " + wishFile.getFileName() + " baris " + (i + 1) + " rusak (" + e.getMessage() + ").");
            }
        }
        if (Files.exists(savingFile)) {
            List<String> sl = read(savingFile);
            for (int i = 1; i < sl.size(); i++) {
                if (sl.get(i).trim().isEmpty()) continue;
                List<String> f = CsvUtil.split(sl.get(i));
                try {
                    Keinginan w = byId.get(f.get(0));
                    if (w == null) throw new IllegalArgumentException("ID " + f.get(0) + " tidak ada di wishlist");
                    // CATATAN: model belum punya tambahTabungan(LocalDate, ...), jadi tanggal riwayat tercatat sebagai tanggal
                // pemuatan. Lihat README (usulan tambahan untuk Anggota 1).
                LocalDate.parse(f.get(1));   // tetap divalidasi agar berkas rusak terdeteksi
                w.tambahTabungan(Double.parseDouble(f.get(2)), f.size() > 3 ? f.get(3) : "");
                } catch (IllegalArgumentException | IndexOutOfBoundsException | DateTimeParseException e) {
                    throw new StorageException("Berkas " + savingFile.getFileName() + " baris " + (i + 1) + " rusak (" + e.getMessage() + ").");
                }
            }
        }
        result.addAll(byId.values());
        return result;
    }

    // ---------- helper ----------
    /** Angka tanpa ".0" bila bulat (500000, bukan 500000.0). */
    private static String num(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }

    private static List<String> read(Path p) throws StorageException {
        try { return Files.readAllLines(p, StandardCharsets.UTF_8); }
        catch (IOException e) { throw new StorageException("Gagal membaca " + p.getFileName() + ": " + e.getMessage()); }
    }

    static void writeAtomic(Path target, List<String> lines) throws StorageException {
        try {
            Path dir = target.toAbsolutePath().getParent();
            Files.createDirectories(dir);
            Path tmp = Files.createTempFile(dir, "wishbox", ".tmp");
            Files.write(tmp, lines, StandardCharsets.UTF_8);
            Files.move(tmp, target, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            throw new StorageException("Gagal menyimpan " + target.getFileName() + ": " + e.getMessage());
        }
    }
}
