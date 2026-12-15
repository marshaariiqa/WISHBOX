package exception;


/** ID wishlist tidak ada di penyimpanan. */
public class WishNotFoundException extends WishboxException {
    public WishNotFoundException(String id) { super("Wishlist dengan ID " + id + " tidak ditemukan."); }
}
