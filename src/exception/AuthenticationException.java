package exception;


/** Username/Email atau Password salah (login). */
public class AuthenticationException extends WishboxException {
    public AuthenticationException() { super("Username/Email atau Password salah."); }
}
