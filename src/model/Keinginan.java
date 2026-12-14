package model;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public abstract class Keinginan implements DapatDilacak {
    private String id;
    private String nama;
    private Kategori kategori;
    private Prioritas prioritas;
    private double targetBiaya;
    private double danaTerkumpul;
    private String pathGambar;
    private LocalDate tanggalDibuat;
    private List<RiwayatTabungan> riwayatTabungan;

    public Keinginan(String id, String nama, Kategori kategori, Prioritas prioritas,
                     double targetBiaya, double danaAwal, String pathGambar) {
        this.id = id;
        this.nama = nama;
        this.kategori = kategori;
        this.prioritas = prioritas;
        this.targetBiaya = targetBiaya;
        this.danaTerkumpul = 0;
        this.pathGambar = pathGambar;
        this.tanggalDibuat = LocalDate.now();
        this.riwayatTabungan = new ArrayList<>();

        if (danaAwal > 0) {
            tambahTabungan(danaAwal, "Dana awal");
        }
    }

    public void tambahTabungan(double nominal, String catatan) {
        tambahTabungan(LocalDate.now(), nominal, catatan);
    }

    public void tambahTabungan(LocalDate tanggal, double nominal, String catatan) {
        if (nominal <= 0) {
            throw new IllegalArgumentException("Nominal setoran harus lebih dari 0.");
        }

        LocalDate tanggalFinal = (tanggal == null) ? LocalDate.now() : tanggal;
        String catatanFinal = (catatan == null || catatan.trim().isEmpty()) ? "-" : catatan;
        this.danaTerkumpul += nominal;
        String idRiwayat = "RWYT-" + (this.riwayatTabungan.size() + 1);
        this.riwayatTabungan.add(new RiwayatTabungan(idRiwayat, tanggalFinal, nominal, catatanFinal));
    }

    // Method abstrak untuk Polymorphism
    public abstract double hitungTotalTarget();
    public abstract String getDetailKhusus();
    public abstract String getLabelTipe();

    // Implementasi Interface DapatDilacak
    @Override
    public double hitungPersentaseProgress() {
        double total = hitungTotalTarget();
        if (total <= 0) 
            return 100.0;

        double persentase = (danaTerkumpul / total) * 100.0;
        return Math.min(100.0, persentase);
    }

    @Override
    public double hitungSisaKekurangan() {
        return Math.max(0, hitungTotalTarget() - danaTerkumpul);
    }

    public double hitungSurplus() {
        return Math.max(0, danaTerkumpul - hitungTotalTarget());
    }
    
    @Override
    public boolean isTercapai() {
        return danaTerkumpul >= hitungTotalTarget();
    }

    // Encapsulation: Getter & Setter
    public String getId() { 
        return id; 
    }

    public String getNama() { 
        return nama; 
    }

    public void setNama(String nama) { 
        this.nama = nama; 
    }

    public Kategori getKategori() { 
        return kategori; 
    }

    public void setKategori(Kategori kategori) { 
        this.kategori = kategori; 
    }

    public Prioritas getPrioritas() { 
        return prioritas; 
    }

    public void setPrioritas(Prioritas prioritas) { 
        this.prioritas = prioritas; 
    }

    public double getTargetBiaya() { 
        return targetBiaya; 
    }

    public void setTargetBiaya(double targetBiaya) { 
        this.targetBiaya = targetBiaya; 
    }

    public double getDanaTerkumpul() { 
        return danaTerkumpul; 
    }

    public String getPathGambar() { 
        return pathGambar; 
    }

    public void setPathGambar(String pathGambar) { 
        this.pathGambar = pathGambar; 
    }

    public LocalDate getTanggalDibuat() {
        return tanggalDibuat;
    }

    public void setTanggalDibuat(LocalDate tanggalDibuat) {
        this.tanggalDibuat = tanggalDibuat;
    }

    public List<RiwayatTabungan> getRiwayatTabungan() { 
        return new ArrayList<>(riwayatTabungan); 
    }
}