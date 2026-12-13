package model;

import java.time.LocalDate;

public class Pengguna {
    private String idPengguna;
    private String username;
    private String email;
    private String password;
    private String namaLengkap;
    private String metodeLogin;
    private LocalDate tanggalBergabung;

    // Constructor 1: Registrasi / Login Email & Password
    public Pengguna(String idPengguna, String username, String email, String password, String namaLengkap) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.email = email;
        this.password = password;
        this.namaLengkap = namaLengkap;
        this.metodeLogin = "Email";
        this.tanggalBergabung = LocalDate.now();
    }

    // Constructor 2: Login dengan Google
    public Pengguna(String idPengguna, String email, String namaLengkap) {
        this(idPengguna, email.split("@")[0], email, "", namaLengkap);
        this.metodeLogin = "Google";
    }

    // Getters & Setters
    public String getIdPengguna() {
        return idPengguna;
    }

    public String getUsername() {
        return username;
    }

    public String getEmail() {
        return email;
    }

    public String getPassword() {
        return password;
    }

    public String getNamaLengkap() {
        return namaLengkap;
    }

    public String getMetodeLogin() {
        return metodeLogin;
    }

    public LocalDate getTanggalBergabung() {
        return tanggalBergabung;
    }

    public void setTanggalBergabung(LocalDate tanggalBergabung) {
        this.tanggalBergabung = tanggalBergabung;
    }
}