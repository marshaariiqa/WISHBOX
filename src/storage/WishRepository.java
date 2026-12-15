package storage;

import exception.StorageException;
import model.Keinginan;
import java.util.List;

/** Kontrak penyimpanan wishlist. WishManager hanya tahu interface ini (Dependency Inversion); bisa diganti txt/csv/database. */
public interface WishRepository {
    /** Menyimpan seluruh daftar (menimpa data lama secara aman). */
    void saveAll(List<Keinginan> items) throws StorageException;

    /** Memuat seluruh daftar; berkas belum ada = daftar kosong. */
    List<Keinginan> loadAll() throws StorageException;
}
