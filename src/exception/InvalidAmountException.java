package exception;


/** Nominal tidak valid: nol, negatif, bukan angka, atau melebihi batas wajar. */
public class InvalidAmountException extends WishboxException {
    public InvalidAmountException(String message) { super(message); }
}
