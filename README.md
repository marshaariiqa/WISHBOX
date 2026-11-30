# WISHBOX — Aplikasi Manajemen Wishlist & Target Tabungan

Proyek Ujian Akhir Semester (UAS) mata kuliah **Pemrograman Berorientasi Objek (PBO)** — UPN "Veteran".

WISHBOX adalah aplikasi desktop berbasis Java yang membantu pengguna mencatat daftar keinginan (*wishlist*), memprioritaskan barang atau tujuan impian, serta melacak progres tabungan secara terstruktur hingga target tercapai.

---

## Anggota Kelompok & Pembagian Tugas

| Peran | Nama | NPM | Tanggung Jawab |
| Anggota 1| Marsha | 2510511005 | Perancangan UML & package model |
| Anggota 2| Alicia Azzahra | 2510511031 | package service |
| Anggota 3 | Agni Nove Isni | 2510511018 | package view & Main.java |

---

## Struktur Direktori Proyek

WISHBOX/
├── assets/               # Ikon dan gambar default aplikasi
└── src/
    ├── Main.java         # Entry point aplikasi
    ├── model/            # Entitas data, enum, interface, dan inheritance (WishItem, ProductWish, GoalWish, dll.)
    ├── service/          # Pengelola logika aplikasi & transaksi tabungan (WishManager)
    └── view/             # Tampilan antarmuka pengguna (GUI)