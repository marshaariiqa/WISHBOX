package service;

import exception.*;
import java.time.LocalDate;
import java.util.Locale;

/**
 * Validasi input. Dipisah dari WishManager (Single Responsibility) dan TIDAK menyentuh GUI.
 * GUI cukup memanggil lewat WishManager dan menangkap WishboxException.
 */
public final class Validator {
    /** Batas wajar agar salah ketik tertangkap. */
    public static final double MAX_AMOUNT = 1_000_000_000_000.0; // Rp 1 triliun

    private Validator() {}

    public static String requireText(String value, String fieldName) throws EmptyFieldException {
        if (value == null || value.trim().isEmpty()) throw new EmptyFieldException(fieldName);
        return value.trim();
    }

    public static <T> T requireSelected(T value, String fieldName) throws EmptyFieldException {
        if (value == null) throw new EmptyFieldException(fieldName);
        return value;
    }

    /** Nominal harus > 0 dan <= MAX_AMOUNT. */
    public static double requirePositiveAmount(double amount, String fieldName) throws InvalidAmountException {
        if (Double.isNaN(amount) || amount <= 0) throw new InvalidAmountException(fieldName + " harus lebih dari Rp 0.");
        if (amount > MAX_AMOUNT) throw new InvalidAmountException(fieldName + " terlalu besar.");
        return amount;
    }

    /** Nominal opsional (Estimasi Ongkir, Dana Awal): boleh 0, tidak boleh negatif. */
    public static double requireNonNegativeAmount(double amount, String fieldName) throws InvalidAmountException {
        if (Double.isNaN(amount) || amount < 0) throw new InvalidAmountException(fieldName + " tidak boleh negatif.");
        if (amount > MAX_AMOUNT) throw new InvalidAmountException(fieldName + " terlalu besar.");
        return amount;
    }

    /**
     * Mengubah teks dari kolom GUI (mis. "1.250.000" atau "Rp 1250000") menjadi angka.
     * Kosong -> EmptyFieldException; huruf -> InvalidAmountException.
     */
    public static double parseAmount(String text, String fieldName) throws WishboxException {
        String t = requireText(text, fieldName).replace("Rp", "").replace("rp", "")
                .replace(".", "").replace(" ", "");
        if (!t.matches("-?\\d+")) throw new InvalidAmountException(fieldName + " harus berupa angka.");
        try {
            return Double.parseDouble(t);
        } catch (NumberFormatException e) {
            throw new InvalidAmountException(fieldName + " bukan angka yang valid.");
        }
    }

    /** Gambar boleh kosong; bila diisi harus berakhiran jpg/jpeg/png. */
    public static String validateImage(String path) throws InvalidImageFormatException {
        if (path == null || path.trim().isEmpty()) return "";
        String p = path.trim();
        String lower = p.toLowerCase(Locale.ROOT);
        if (!(lower.endsWith(".jpg") || lower.endsWith(".jpeg") || lower.endsWith(".png")))
            throw new InvalidImageFormatException(p);
        return p;
    }

    /** Target Tanggal pencapaian wajib diisi dan tidak boleh sebelum hari ini. */
    public static LocalDate requireFutureDate(LocalDate date, String fieldName) throws WishboxException {
        if (date == null) throw new EmptyFieldException(fieldName);
        if (date.isBefore(LocalDate.now())) throw new InvalidDateException(fieldName + " tidak boleh sebelum hari ini.");
        return date;
    }
}
