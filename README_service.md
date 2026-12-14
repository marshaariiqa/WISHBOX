# Package service, exception, storage (Anggota 2)

Dikerjakan di `branch-service`. Tidak mengubah satu pun file di `src/model` (milik Anggota 1).

| Package | Isi |
|---|---|
| `service` | `WishManager` (CRUD, Search+Filter+Sort, statistik), `Validator`, `WishQuery`, `AuthService` (login + Google) |
| `exception` | `WishboxException` (induk) + `EmptyFieldException`, `InvalidAmountException`, `InvalidImageFormatException`, `InvalidDateException`, `WishNotFoundException`, `AuthenticationException`, `StorageException` |
| `storage` | `WishRepository` / `AccountRepository` (interface) + implementasi CSV |
| `test` | `TestRunner` (49 pemeriksaan otomatis) |

## Menjalankan uji
```
javac -d out src/model/*.java src/exception/*.java src/storage/*.java src/service/*.java test/TestRunner.java
java -cp out TestRunner      # harus tampil: Lulus: 49  Gagal: 0
```

## Memakai dari GUI (untuk Anggota 3)
```java
Path folder = Paths.get("data");                       // dibuat otomatis
AuthService auth = new AuthService(new CsvAccountRepository(folder));
Pengguna akun = auth.login(tfUser.getText(), new String(pfPass.getPassword()));   // username ATAU email
// atau: auth.loginWithGoogle(email, nama)  -> akun baru dibuat otomatis
WishManager manager = new WishManager(new CsvWishRepository(folder, akun.getIdPengguna()));
```
Akun demo: `raka` / `raka123`. `WishManager` memuat data lama saat dibuat dan menyimpan otomatis tiap perubahan.

```java
try {
    double target = Validator.parseAmount(tfTarget.getText(), "Target Biaya");
    double ongkir = tfOngkir.getText().isBlank() ? 0 : Validator.parseAmount(tfOngkir.getText(), "Estimasi Ongkir");
    manager.tambahBarang(tfNama.getText(), (Kategori) cbKategori.getSelectedItem(),
            (Prioritas) cbPrioritas.getSelectedItem(), target, ongkir, 0, tfGambar.getText());
    refreshMyWishlist();
} catch (WishboxException ex) {
    JOptionPane.showMessageDialog(frame, ex.getMessage(), "Periksa isian", JOptionPane.WARNING_MESSAGE);
}

WishQuery query = new WishQuery().keyword(tfSearch.getText()).type(filterTipe) /* null/"Barang"/"Pencapaian" */
        .sort(WishQuery.Sort.PRIORITAS_TERTINGGI);
List<Keinginan> tampil = manager.query(query);
boolean kosongKarenaFilter = tampil.isEmpty() && query.hasActiveFilter();   // tampilkan "Cari di Semua Wishlist"
```
Penting untuk GUI: selalu lewat `WishManager` (bukan memanggil `Keinginan.tambahTabungan` langsung), karena validasi dan penyimpanan CSV ada di sana.
Statistik kartu: `totalWishlist()`, `totalTerkumpul()`, `totalTercapai()`.

## Penyimpanan CSV
`data/users.csv`, `data/wishlist_<idPengguna>.csv`, `data/savings_<idPengguna>.csv`. Password disimpan sebagai hash bersalt. Folder `data/` sebaiknya masuk `.gitignore`.

## Catatan untuk Anggota 1 (model)
1. Tanggal riwayat tabungan: `Keinginan` belum punya cara memulihkan tanggal asli saat dimuat dari CSV, jadi tanggalnya jadi tanggal pemuatan. Usulan satu method di `Keinginan`:
   `public void tambahTabungan(LocalDate tanggal, double nominal, String catatan)` (isi sama seperti `tambahTabungan` sekarang, tetapi memakai `tanggal`). Setelah ada, cukup ganti satu baris di `CsvWishRepository`.
2. `Kategori` berbeda dengan IMK (panduan dan Figma: Elektronik, Pendidikan, Travel, Fashion, Hobi). Kode service tidak bergantung pada isi enum, jadi aman diganti.
3. `Pengguna` menyimpan `password` teks asli. Service tidak memakainya (hash disimpan terpisah, objek dibuat dengan password kosong). Boleh dihapus agar tidak menyesatkan.
