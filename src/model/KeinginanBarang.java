package model;

public class KeinginanBarang extends Keinginan {
    private double estimasiOngkir;

    public KeinginanBarang(String id, String nama, Kategori kategori, Prioritas prioritas,
                           double targetBiaya, double danaAwal, String pathGambar, double estimasiOngkir) {
        super(id, nama, kategori, prioritas, targetBiaya, danaAwal, pathGambar);
        this.estimasiOngkir = estimasiOngkir;
    }

    public double getEstimasiOngkir() { 
        return estimasiOngkir; 
    }

    public void setEstimasiOngkir(double estimasiOngkir) { 
        this.estimasiOngkir = estimasiOngkir; 
    }

    /** Estimasi ongkir hanya informasi, tidak menambah target (mengikuti desain Figma). */
    @Override
    public double hitungTotalTarget() {
        return getTargetBiaya();
    }

    @Override
    public String getDetailKhusus() {
        return String.format("Estimasi Ongkir: Rp %,.0f", estimasiOngkir);
    }

    @Override
    public String getLabelTipe() {
        return "Barang";
    }
}