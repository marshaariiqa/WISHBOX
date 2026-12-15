package exception;


/** Induk semua exception WISHBOX (checked), sehingga GUI cukup menangkap satu tipe untuk menampilkan pesan. */
public class WishboxException extends Exception {
    public WishboxException(String message) { super(message); }
}
