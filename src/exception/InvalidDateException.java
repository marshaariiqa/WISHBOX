package exception;


/** Target Tanggal pada tipe Pencapaian kosong atau sudah lewat. */
public class InvalidDateException extends WishboxException {
    public InvalidDateException(String message) { super(message); }
}
