package model;

import java.time.LocalDate;

public class RiwayatTabungan {
    private String idRiwayat;
    private LocalDate tanggal;
    private double nominal;
    private String catatan;

    public RiwayatTabungan(String idRiwayat, LocalDate tanggal, double nominal, String catatan) {
        this.idRiwayat = idRiwayat;
        this.tanggal = tanggal;
        this.nominal = nominal;
        this.catatan = catatan;
    }

    public String getIdRiwayat() { 
        return idRiwayat; 
    }

    public LocalDate getTanggal() { 
        return tanggal; 
    }

    public double getNominal() { 
        return nominal; 
    }

    public String getCatatan() { 
        return catatan; 
    }
}