package storage;

import exception.StorageException;
import java.util.List;

/** Penyimpanan akun (users.csv). */
public interface AccountRepository {
    /** Satu baris akun mentah. passwordHash kosong untuk akun Google. */
    final class Record {
        public final String idPengguna, username, email, passwordHash, namaLengkap, metodeLogin, tanggalBergabung;
        public Record(String idPengguna, String username, String email, String passwordHash,
                      String namaLengkap, String metodeLogin, String tanggalBergabung) {
            this.idPengguna = idPengguna; this.username = username; this.email = email;
            this.passwordHash = passwordHash; this.namaLengkap = namaLengkap;
            this.metodeLogin = metodeLogin; this.tanggalBergabung = tanggalBergabung;
        }
    }
    void saveAll(List<Record> records) throws StorageException;
    List<Record> loadAll() throws StorageException;
}
