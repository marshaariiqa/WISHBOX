package service;

import model.Kategori;

/**
 * Objek parameter untuk Search + Filter + Sort yang aktif bersamaan (opsi D).
 * Semua field opsional; null berarti "tidak dipakai".
 */
public class WishQuery {
    /** Pilihan urutan di UI. */
    public enum Sort { TANPA_URUTAN, PRIORITAS_TERTINGGI, PROGRESS_TERDEKAT }

    private String keyword;          // Search
    private String type;             // Filter sidebar: "Barang" / "Pencapaian"
    private Kategori category;       // Filter kategori
    private boolean achievedOnly;    // Filter sidebar: "Sudah Tercapai"
    private Sort sort = Sort.TANPA_URUTAN;

    public String getKeyword() { return keyword; }
    public WishQuery keyword(String k) { this.keyword = k; return this; }
    public String getType() { return type; }
    public WishQuery type(String t) { this.type = t; return this; }
    public Kategori getKategori() { return category; }
    public WishQuery kategori(Kategori c) { this.category = c; return this; }
    public boolean isAchievedOnly() { return achievedOnly; }
    public WishQuery achievedOnly(boolean b) { this.achievedOnly = b; return this; }
    public Sort getSort() { return sort; }
    public WishQuery sort(Sort s) { this.sort = s == null ? Sort.TANPA_URUTAN : s; return this; }

    /** True bila ada Search/filter aktif; dipakai untuk "penanda aktif (x)" dan pesan hasil kosong. */
    public boolean hasActiveFilter() {
        return (keyword != null && !keyword.trim().isEmpty()) || type != null || category != null || achievedOnly;
    }
}
