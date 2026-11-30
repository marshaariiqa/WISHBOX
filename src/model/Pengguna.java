package model;

import java.util.ArrayList;
import java.util.List;

public class Pengguna {
    private String idPengguna;
    private String username;
    private String email;
    private String password;
    private String namaLengkap;
    private List<Keinginan> daftarKeinginan;

    // Constructor Login Reguler
    public Pengguna(String idPengguna, String username, String email, String password, String namaLengkap) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.email = email;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.daftarKeinginan = new ArrayList<>();
    }

    // Constructor Otomatis untuk "Masuk dengan Google"
    public Pengguna(String idPengguna, String email, String namaLengkap) {
        this(idPengguna, email.split("@")[0], email, "", namaLengkap);
    }

    public boolean validasiLogin(String identifier, String inputPass) {
        boolean cocokId = this.username.equalsIgnoreCase(identifier) || this.email.equalsIgnoreCase(identifier);
        return cocokId && this.password.equals(inputPass);
    }

    public void tambahKeinginan(Keinginan item) { 
        this.daftarKeinginan.add(item); 
    }

    public void hapusKeinginan(Keinginan item) { 
        this.daftarKeinginan.remove(item); 
    }

    public List<Keinginan> getDaftarKeinginan() { 
        return daftarKeinginan; 
    }

    public String getIdPengguna() { 
        return idPengguna; 
    }

    public String getUsername() { 
        return username; 
    }

    public String getEmail() { 
        return email; 
    }

    public String getNamaLengkap() { 
        return namaLengkap; 
    }
}