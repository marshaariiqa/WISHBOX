import exception.*;
import model.*;
import service.*;
import storage.*;

import java.nio.file.*;
import java.time.LocalDate;
import java.util.List;

/** Uji tanpa JUnit: java -cp out TestRunner. Memeriksa skenario HTA 2-4, Edit, Hapus, exception, CSV, login, dan registrasi. */
public class TestRunner {
    static int pass = 0, fail = 0;

    static void check(String name, boolean ok) {
        if (ok) pass++; else fail++;
        System.out.println((ok ? "[OK]    " : "[GAGAL] ") + name);
    }

    interface Action { void run() throws Exception; }

    static void expect(String name, Class<? extends Exception> type, Action a) {
        try { a.run(); check(name + " (harus exception)", false); }
        catch (Exception e) { check(name + " -> " + e.getMessage(), type.isInstance(e)); }
    }

    public static void main(String[] args) throws Exception {
        WishManager m = new WishManager();
        // data dummy sesuai panduan IMK (ongkir 0 agar persentase persis seperti panduan)
        m.tambahBarang("iPad Air M2", Kategori.ELEKTRONIK, Prioritas.TINGGI, 9_550_000, 0, 6_685_000, "ipad.png");
        m.tambahPencapaian("Sertifikasi AWS Cloud", Kategori.PENDIDIKAN, Prioritas.TINGGI, 2_500_000, LocalDate.now().plusMonths(3), 1_250_000, "");
        m.tambahPencapaian("Liburan ke Yogyakarta", Kategori.TRAVEL, Prioritas.RENDAH, 3_000_000, LocalDate.now().plusMonths(8), 600_000, null);
        m.tambahBarang("Sepatu Lari Ortuseight", Kategori.FASHION, Prioritas.SEDANG, 620_000, 0, 620_000, "sepatu.jpg");

        check("Total Wishlist = 4", m.totalWishlist() == 4);
        check("Total terkumpul = Rp 9.155.000", m.totalTerkumpul() == 9_155_000);
        check("Total nilai = jumlah target = Rp 15.670.000", m.totalNilai() == 15_670_000);
        check("Tercapai = 1, Sepatu 100%", m.totalTercapai() == 1 && m.cariById("W004").hitungPersentaseProgress() == 100);
        check("iPad 70%, AWS 50%, Yogya 20%",
                Math.round(m.cariById("W001").hitungPersentaseProgress()) == 70
                && m.cariById("W002").hitungPersentaseProgress() == 50
                && m.cariById("W003").hitungPersentaseProgress() == 20);

        // Ongkir hanya informasi, tidak ikut total target (mengikuti desain Figma)
        KeinginanBarang kb = m.tambahBarang("Monitor", Kategori.ELEKTRONIK, Prioritas.RENDAH, 1_000_000, 100_000, 0, "");
        check("Barang: ongkir tidak ikut total target",
                kb.hitungTotalTarget() == 1_000_000 && kb.hitungSisaKekurangan() == 1_000_000 && kb.getEstimasiOngkir() == 100_000);
        m.tambahTabungan(kb.getId(), 1_000_000, "");
        check("Barang tercapai saat target biaya terpenuhi", kb.isTercapai() && kb.hitungSurplus() == 0);
        m.hapus(kb.getId());

        // Skenario 2
        check("Filter Barang = iPad + Sepatu", m.query(new WishQuery().type("Barang")).size() == 2);
        List<Keinginan> sorted = m.query(new WishQuery().sort(WishQuery.Sort.PRIORITAS_TERTINGGI));
        check("Urut prioritas: iPad, AWS, Sepatu, Yogyakarta",
                sorted.get(0).getNama().startsWith("iPad") && sorted.get(1).getNama().startsWith("Sertifikasi")
                        && sorted.get(2).getNama().startsWith("Sepatu") && sorted.get(3).getNama().startsWith("Liburan"));
        check("Barang + 'aws' = 0 hasil (kasus uji Cognitive Walkthrough)", m.query(new WishQuery().type("Barang").keyword("aws")).isEmpty());
        check("Semua + 'AWS' = 1 hasil", m.query(new WishQuery().keyword("AWS")).size() == 1);
        check("Progress terdekat: iPad (70%) paling awal",
                m.query(new WishQuery().sort(WishQuery.Sort.PROGRESS_TERDEKAT)).get(0).getNama().startsWith("iPad"));
        check("Filter kategori Liburan = 1", m.filterByKategori(Kategori.TRAVEL).size() == 1);
        check("hasActiveFilter benar", new WishQuery().type("Barang").hasActiveFilter() && !new WishQuery().hasActiveFilter());

        // Skenario 3
        m.tambahTabungan("W002", 1_250_000, "");
        check("AWS 100% + Tercapai jadi 2", m.cariById("W002").hitungPersentaseProgress() == 100 && m.totalTercapai() == 2);
        m.tambahTabungan("W003", 100_000, null);
        check("Riwayat tabungan Yogyakarta = 2 baris", m.cariById("W003").getRiwayatTabungan().size() == 2);

        // Edit & Hapus
        m.ubah("W003", "Liburan Jogja", Kategori.TRAVEL, Prioritas.SEDANG, 6_000_000, "jogja.jpeg");
        check("Edit berhasil, dana tidak berubah", m.cariById("W003").getNama().equals("Liburan Jogja") && m.cariById("W003").getDanaTerkumpul() == 700_000);
        m.hapus("W004");
        check("Hapus: total jadi 3", m.totalWishlist() == 3);

        // Exception
        expect("Nama kosong", EmptyFieldException.class, () -> m.tambahBarang("  ", Kategori.HOBI, Prioritas.RENDAH, 1000, 0, 0, ""));
        expect("Kategori belum dipilih", EmptyFieldException.class, () -> m.tambahBarang("X", null, Prioritas.RENDAH, 1000, 0, 0, ""));
        expect("Target biaya 0", InvalidAmountException.class, () -> m.tambahBarang("X", Kategori.HOBI, Prioritas.RENDAH, 0, 0, 0, ""));
        expect("Target biaya negatif", InvalidAmountException.class, () -> m.tambahBarang("X", Kategori.HOBI, Prioritas.RENDAH, -5, 0, 0, ""));
        expect("Ongkir negatif", InvalidAmountException.class, () -> m.tambahBarang("X", Kategori.HOBI, Prioritas.RENDAH, 1000, -1, 0, ""));
        expect("Gambar .gif", InvalidImageFormatException.class, () -> m.tambahBarang("X", Kategori.HOBI, Prioritas.RENDAH, 1000, 0, 0, "a.gif"));
        expect("Gambar .pdf", InvalidImageFormatException.class, () -> m.tambahBarang("X", Kategori.HOBI, Prioritas.RENDAH, 1000, 0, 0, "a.pdf"));
        expect("Target tanggal kosong", EmptyFieldException.class, () -> m.tambahPencapaian("X", Kategori.HOBI, Prioritas.RENDAH, 1000, null, 0, ""));
        expect("Target tanggal lampau", InvalidDateException.class, () -> m.tambahPencapaian("X", Kategori.HOBI, Prioritas.RENDAH, 1000, LocalDate.now().minusDays(1), 0, ""));
        expect("Setoran 0", InvalidAmountException.class, () -> m.tambahTabungan("W001", 0, ""));
        expect("Setoran ke ID tak ada", WishNotFoundException.class, () -> m.tambahTabungan("W999", 1000, ""));
        expect("Hapus ID tak ada", WishNotFoundException.class, () -> m.hapus("W999"));
        expect("Parse 'abc'", InvalidAmountException.class, () -> Validator.parseAmount("abc", "Nominal"));
        expect("Parse kosong", EmptyFieldException.class, () -> Validator.parseAmount("", "Nominal"));
        check("Parse 'Rp 1.250.000' = 1250000", Validator.parseAmount("Rp 1.250.000", "Nominal") == 1_250_000);
        expect("Ongkir pada Pencapaian", WishboxException.class, () -> m.ubahOngkir("W002", 1000));
        check("Gagal tambah tidak menambah item", m.totalWishlist() == 3);

        // ===== Penyimpanan CSV =====
        Path dir = Files.createTempDirectory("wishbox");
        WishManager p = new WishManager(new CsvWishRepository(dir, "raka"));
        p.tambahBarang("Mouse, \"Gaming\"", Kategori.ELEKTRONIK, Prioritas.TINGGI, 500_000, 10_000, 100_000, "m.png");
        p.tambahPencapaian("Kursus Java", Kategori.PENDIDIKAN, Prioritas.SEDANG, 1_000_000, LocalDate.now().plusDays(30), 0, "");
        p.tambahTabungan("W002", 250_000, "cicil 1, ok");
        p.hapus("W001");
        p.tambahBarang("Keyboard", Kategori.HOBI, Prioritas.RENDAH, 300_000, 0, 0, "");
        WishManager q = new WishManager(new CsvWishRepository(dir, "raka"));   // seolah program dibuka ulang
        check("CSV: jumlah item sama setelah dimuat ulang", q.totalWishlist() == 2);
        check("CSV: tabungan & catatan kembali", q.cariById("W002").getDanaTerkumpul() == 250_000 && q.cariById("W002").getRiwayatTabungan().get(0).getCatatan().equals("cicil 1, ok"));
        check("CSV: ID lanjut, tidak bentrok (W004)", q.tambahBarang("Baru", Kategori.HOBI, Prioritas.RENDAH, 1000, 0, 0, "").getId().equals("W004"));
        check("CSV: data per akun terpisah", new WishManager(new CsvWishRepository(dir, "budi")).totalWishlist() == 0);
        m.tambahBarang("Koma, di nama", Kategori.HOBI, Prioritas.RENDAH, 1000, 250.5, 0, "");
        new CsvWishRepository(dir, "tes").saveAll(m.getSemua());
        List<Keinginan> back = new CsvWishRepository(dir, "tes").loadAll();
        check("CSV: nama berkoma & ongkir desimal aman", back.stream().anyMatch(w -> w.getNama().equals("Koma, di nama")
                && ((KeinginanBarang) w).getEstimasiOngkir() == 250.5 && w.hitungTotalTarget() == 1000));
        Files.writeString(dir.resolve("wishlist_rusak.csv"), "id,type,name,category,priority,targetCost,imagePath,extra\nW001,Barang,X,BUKAN_KATEGORI,TINGGI,1000,,0\n");
        expect("CSV rusak -> StorageException", StorageException.class, () -> new CsvWishRepository(dir, "rusak").loadAll());

        // ===== Registrasi & Login =====
        AccountRepository ar = new CsvAccountRepository(dir);
        AuthService a1 = new AuthService(ar);   // seed demo "raka" otomatis (CSV kosong)
        // Daftar akun baru lewat register()
        a1.register("agni", "agni@gmail.com", "Agni Nove", "agni123", "agni123");
        a1.loginWithGoogle("baru2@gmail.com", "Siti");
        AuthService a2 = new AuthService(ar);   // dibuka ulang
        // Login akun demo
        check("Login demo pakai username", a2.login("raka", "raka123").getNamaLengkap().equals("Raka Pratama"));
        check("Login demo pakai email", a2.login("raka.pratama@gmail.com", "raka123").getUsername().equals("raka"));
        // Login akun hasil register
        check("Login register pakai username", a2.login("agni", "agni123").getNamaLengkap().equals("Agni Nove"));
        check("Login register pakai email", a2.login("agni@gmail.com", "agni123").getUsername().equals("agni"));
        expect("Password salah", AuthenticationException.class, () -> a2.login("raka", "salah"));
        expect("Username tidak ada", AuthenticationException.class, () -> a2.login("hantu", "x"));
        expect("Login kosong", EmptyFieldException.class, () -> a2.login("", "x"));
        check("Akun Google tersimpan dan metode = Google", a2.loginWithGoogle("baru2@gmail.com", null).getMetodeLogin().equals("Google"));
        expect("Akun Google tidak bisa login dengan password", AuthenticationException.class, () -> a2.login("baru2@gmail.com", "apasaja"));
        expect("Google email tidak valid", WishboxException.class, () -> a2.loginWithGoogle("bukanemail", null));
        check("users.csv tidak memuat password polos",
                !Files.readString(dir.resolve("users.csv")).contains("raka123")
                && !Files.readString(dir.resolve("users.csv")).contains("agni123"));

        // Validasi registrasi
        expect("Register username pendek", WishboxException.class, () -> a2.register("ab", "x@x.com", "X", "123456", "123456"));
        expect("Register email tidak valid", WishboxException.class, () -> a2.register("baru", "bukanemail", "X", "123456", "123456"));
        expect("Register password pendek", WishboxException.class, () -> a2.register("baru", "b@b.com", "X", "12345", "12345"));
        expect("Register password tidak cocok", WishboxException.class, () -> a2.register("baru", "b@b.com", "X", "123456", "654321"));
        expect("Register username duplikat", WishboxException.class, () -> a2.register("raka", "lain@x.com", "X", "123456", "123456"));
        expect("Register email duplikat", WishboxException.class, () -> a2.register("lain", "raka.pratama@gmail.com", "X", "123456", "123456"));

        System.out.println("\nLulus: " + pass + "  Gagal: " + fail);
        System.exit(fail == 0 ? 0 : 1);
    }
}
