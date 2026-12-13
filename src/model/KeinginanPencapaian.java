package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class KeinginanPencapaian extends Keinginan {
    private LocalDate targetTanggal;

    public KeinginanPencapaian(String id, String nama, Kategori kategori, Prioritas prioritas,
                               double targetBiaya, double danaAwal, String pathGambar, LocalDate targetTanggal) {
        super(id, nama, kategori, prioritas, targetBiaya, danaAwal, pathGambar);
        this.targetTanggal = targetTanggal;
    }

    public LocalDate getTargetTanggal() { 
        return targetTanggal; 
    }

    public void setTargetTanggal(LocalDate targetTanggal) { 
        this.targetTanggal = targetTanggal; 
    }

    @Override
    public double hitungTotalTarget() {
        return getTargetBiaya();
    }

    @Override
    public String getDetailKhusus() {
        if (targetTanggal == null) {
            return "Target Tanggal: -";
        }

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd MMM yyyy");
        return "Target Tanggal: " + targetTanggal.format(fmt);
    }

    @Override
    public String getLabelTipe() {
        return "Pencapaian";
    }
}