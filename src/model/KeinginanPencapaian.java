package model;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

public class KeinginanPencapaian extends Keinginan {
    private LocalDate targetTanggal;
    public static final int DEFAULT_BATAS_HARI = 7;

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

    public long hitungSisaHari() {
        if (targetTanggal == null) {
            return Long.MAX_VALUE;
        }
        return ChronoUnit.DAYS.between(LocalDate.now(), targetTanggal);
    }

    public boolean isTerlewat() {
        return !isTercapai() && targetTanggal != null && hitungSisaHari() < 0;
    }

    public boolean isMendekatiTarget(int batasHari) {
        if (isTercapai() || targetTanggal == null) {
            return false;
        }
        long sisa = hitungSisaHari();
        return sisa >= 0 && sisa <= batasHari;
    }

    public boolean isMendekatiTarget() {
        return isMendekatiTarget(DEFAULT_BATAS_HARI);
    }

    public String getLabelStatusWaktu(int batasHari) {
        if (isTercapai() || targetTanggal == null) {
            return "";
        }
        long sisa = hitungSisaHari();
        if (sisa < 0) {
            return "Terlewat " + Math.abs(sisa) + " hari";
        } else if (sisa == 0) {
            return "Target hari ini!";
        } else if (sisa <= batasHari) {
            return "H-" + sisa + " (mendekati target)";
        }
        return "";
    }

    public String getLabelStatusWaktu() {
        return getLabelStatusWaktu(DEFAULT_BATAS_HARI);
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