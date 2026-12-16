# WISHBOX — Aplikasi Manajemen Wishlist & Target Tabungan

Proyek Ujian Akhir Semester (UAS) mata kuliah **Pemrograman Berorientasi Objek (PBO)** — UPN "Veteran".

WISHBOX adalah aplikasi desktop berbasis Java yang membantu pengguna mencatat daftar keinginan (*wishlist*), memprioritaskan barang atau tujuan impian, serta melacak progres tabungan secara terstruktur hingga target tercapai.

---

## Anggota Kelompok & Pembagian Tugas

| Peran | Nama | NPM | Tanggung Jawab |
|---|---|---|---|
| Anggota 1| Marsha | 2510511005 | Perancangan UML & package model |
| Anggota 2| Alicia Azzahra | 2510511031 | package service |
| Anggota 3 | Agni Nove Isni | 2510511018 | package view & Main.java |

---

## Cara Menjalankan

### Kebutuhan

- JDK 11 atau lebih baru. Cek dengan `javac -version`.
- Tidak perlu library tambahan.

### Menjalankan aplikasi

Buka Terminal di folder `WISHBOX` (folder yang berisi `src` dan `assets`), lalu jalankan:

```
javac -encoding UTF-8 -d out -sourcepath src src/Main.java src/TestRunner.java
java -cp out Main
```

Perintah harus dijalankan dari folder `WISHBOX`, karena aplikasi mencari `assets/` dan menyimpan `data/` di folder tempat perintah dijalankan.

Di VS Code: pilih **File > Open Folder**, buka folder `WISHBOX` (bukan `src`), lalu pilih **Terminal > New Terminal**.

### Masuk ke aplikasi

| Username atau email | Password |
|---|---|
| `raka` atau `raka@wishbox.id` | `raka123` |

- Akun demo dibuat otomatis saat aplikasi pertama kali dijalankan. Daftar wishlist-nya masih kosong.
- Tombol **Masuk dengan Google** hanya simulasi dan tidak terhubung ke Google.
- Belum ada fitur pendaftaran akun baru dengan password.

### Uji otomatis

Setelah perintah `javac` di atas:

```
java -cp out TestRunner
```

Hasil yang benar: `Lulus: 50  Gagal: 0`.

### Penyimpanan data

Data tersimpan di folder `data/`, yang dibuat otomatis dan tidak ikut masuk Git. Jadi tiap komputer punya data sendiri.

| Berkas | Isi |
|---|---|
| `data/users.csv` | Akun. Password disimpan sebagai hash bersalt |
| `data/wishlist_<id>.csv` | Daftar wishlist per akun |
| `data/savings_<id>.csv` | Riwayat tabungan per akun |
| `data/gambar/` | Salinan gambar yang diunggah |

Untuk mulai dari data kosong, tutup aplikasi lalu ganti nama folder `data` (misalnya menjadi `data_cadangan`).

### Kalau ada masalah

| Gejala | Yang perlu dicek |
|---|---|
| `javac` tidak dikenali | JDK belum terpasang atau belum masuk PATH |
| Logo hanya berupa tulisan dan ilustrasi tidak muncul | Perintah tidak dijalankan dari folder `WISHBOX`, atau folder `assets` tidak lengkap |
| Wishlist yang pernah dibuat tidak muncul | Masuk dengan akun yang berbeda, atau aplikasi dijalankan dari folder lain |
| Muncul pesan `Gagal memuat wishlist: ... rusak` | Berkas CSV pada baris yang disebut tidak valid. Aplikasi tidak menimpanya, jadi bisa diperbaiki |

---

## Struktur Direktori Proyek

```
WISHBOX/
├── assets/              # Logo, ikon Google, ilustrasi, dan font
└── src/
    ├── Main.java        # Entry point aplikasi
    ├── TestRunner.java  # Uji otomatis
    ├── model/           # Entitas data, enum, interface, dan inheritance (Keinginan, KeinginanBarang, KeinginanPencapaian, dll.)
    ├── service/         # Logika aplikasi, validasi, login, dan tabungan (WishManager, AuthService)
    ├── storage/         # Penyimpanan data CSV
    ├── exception/       # Exception khusus WISHBOX
    └── view/            # Tampilan antarmuka pengguna (GUI)
```