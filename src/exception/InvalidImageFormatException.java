package exception;


/** Berkas gambar bukan JPG/JPEG/PNG. */
public class InvalidImageFormatException extends WishboxException {
    public InvalidImageFormatException(String fileName) {
        super("Format gambar tidak didukung (" + fileName + "). Gunakan JPG, JPEG, atau PNG.");
    }
}
