package exception;


/** Gagal membaca/menulis berkas data (txt/csv): berkas rusak, folder tidak bisa ditulis, dst. */
public class StorageException extends WishboxException {
    public StorageException(String message) { super(message); }
}
