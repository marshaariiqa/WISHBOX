package service;

import exception.*;
import model.Pengguna;
import storage.AccountRepository;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.LocalDate;
import java.util.*;

/**
 * Login Username/Email + Password, Daftar akun baru, dan Masuk dengan Google (disimulasikan).
 * Bagian Anggota 2.
 * Akun disimpan di users.csv lewat AccountRepository. Password TIDAK disimpan polos:
 * disimpan sebagai "salt:hash" (SHA-256). Akun Google tidak punya password dan dibuat
 * otomatis saat pertama masuk (tanpa form daftar). Hasil login berupa objek Pengguna (data akun).
 */
public class AuthService {
    private final Map<String, String> passwordHashes = new HashMap<>();   // idPengguna -> hash ("" untuk Google)
    private final Map<String, Pengguna> akun = new LinkedHashMap<>();     // idPengguna -> data akun
    private final AccountRepository repository;                           // boleh null (tanpa penyimpanan)
    private int nextNumber = 1;

    /** Tanpa penyimpanan (uji cepat). */
    public AuthService() {
        this.repository = null;
        seedDemo();
    }

    /** Dengan penyimpanan: memuat users.csv. Kalau CSV kosong, seed akun demo. */
    public AuthService(AccountRepository repository) throws StorageException {
        this.repository = repository;
        List<AccountRepository.Record> rows = repository.loadAll();
        for (AccountRepository.Record r : rows) {
            try {
                Pengguna p = r.metodeLogin.equals("Google")
                        ? new Pengguna(r.idPengguna, r.email, r.namaLengkap)
                        : new Pengguna(r.idPengguna, r.username, r.email, r.namaLengkap);
                p.setTanggalBergabung(LocalDate.parse(r.tanggalBergabung));
                akun.put(r.idPengguna, p);
            } catch (java.time.format.DateTimeParseException e) {
                throw new StorageException("users.csv berisi tanggal bergabung tidak valid untuk " + r.username + ".");
            }
            passwordHashes.put(r.idPengguna, r.passwordHash);
            nextNumber = Math.max(nextNumber, Integer.parseInt(r.idPengguna.replaceAll("\\D", "0")) + 1);
        }
        if (akun.isEmpty()) { seedDemo(); persist(); }
    }

    /** Login dengan Username ATAU Email + Password. */
    public Pengguna login(String usernameOrEmail, String password) throws WishboxException {
        String u = Validator.requireText(usernameOrEmail, "Username/Email");
        Validator.requireText(password, "Password");
        for (Pengguna p : akun.values()) {
            if (p.getUsername().equals(u) || p.getEmail().equalsIgnoreCase(u)) {
                String stored = passwordHashes.get(p.getIdPengguna());
                // akun Google (hash kosong) tidak bisa masuk lewat password
                if (stored == null || stored.isEmpty() || !verify(password, stored)) throw new AuthenticationException();
                return p;
            }
        }
        throw new AuthenticationException();
    }

    /** Daftar akun baru dengan username, email, nama lengkap, dan password. */
    public Pengguna register(String username, String email, String namaLengkap,
                             String password, String konfirmasi) throws WishboxException {
        String u = Validator.requireText(username, "Username");
        String e = Validator.requireText(email, "Email");
        String n = Validator.requireText(namaLengkap, "Nama Lengkap");
        String p = Validator.requireText(password, "Password");
        String k = Validator.requireText(konfirmasi, "Konfirmasi Password");

        if (u.length() < 3) throw new WishboxException("Username minimal 3 karakter.");
        if (!e.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new WishboxException("Format email tidak valid.");
        if (p.length() < 6) throw new WishboxException("Password minimal 6 karakter.");
        if (!p.equals(k)) throw new WishboxException("Password dan konfirmasi tidak cocok.");

        for (Pengguna ada : akun.values()) {
            if (ada.getUsername().equalsIgnoreCase(u))
                throw new WishboxException("Username \"" + u + "\" sudah digunakan.");
            if (ada.getEmail().equalsIgnoreCase(e))
                throw new WishboxException("Email \"" + e + "\" sudah terdaftar.");
        }

        String id = newId();
        Pengguna baru = new Pengguna(id, u, e, n);
        akun.put(id, baru);
        passwordHashes.put(id, hash(p));
        persist();
        return baru;
    }

    /** Simulasi pilih akun Google: akun baru dibuat otomatis bila belum ada, tanpa form daftar. */
    public Pengguna loginWithGoogle(String googleEmail, String displayName) throws WishboxException {
        String e = Validator.requireText(googleEmail, "Akun Google");
        if (!e.matches("[^@\\s]+@[^@\\s]+\\.[^@\\s]+")) throw new WishboxException("Akun Google tidak valid.");
        for (Pengguna p : akun.values()) if (p.getEmail().equalsIgnoreCase(e)) return p;
        String name = (displayName == null || displayName.trim().isEmpty()) ? e : displayName.trim();
        String id = newId();
        Pengguna baru = new Pengguna(id, e, name);
        akun.put(id, baru);
        passwordHashes.put(id, "");
        persist();
        return baru;
    }

    // ---------- akun demo ----------
    private void seedDemo() {
        String id = newId();
        Pengguna p = new Pengguna(id, "raka", "raka.pratama@gmail.com", "Raka Pratama");
        akun.put(id, p);
        passwordHashes.put(id, hash("raka123"));
    }

    // ---------- penyimpanan ----------
    private void persist() throws StorageException {
        if (repository == null) return;
        List<AccountRepository.Record> rows = new ArrayList<>();
        for (Pengguna p : akun.values())
            rows.add(new AccountRepository.Record(p.getIdPengguna(), p.getUsername(), p.getEmail(),
                    passwordHashes.get(p.getIdPengguna()), p.getNamaLengkap(), p.getMetodeLogin(),
                    p.getTanggalBergabung().toString()));
        repository.saveAll(rows);
    }

    private String newId() { return String.format("U%03d", nextNumber++); }

    // ---------- hash password ----------
    private static String hash(String password) {
        byte[] salt = new byte[8];
        new SecureRandom().nextBytes(salt);
        return toHex(salt) + ":" + toHex(sha256(salt, password));
    }

    private static boolean verify(String password, String stored) {
        String[] p = stored.split(":");
        if (p.length != 2) return false;
        return MessageDigest.isEqual(toHex(sha256(fromHex(p[0]), password)).getBytes(StandardCharsets.UTF_8),
                p[1].getBytes(StandardCharsets.UTF_8));
    }

    private static byte[] sha256(byte[] salt, String password) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            md.update(salt);
            return md.digest(password.getBytes(StandardCharsets.UTF_8));
        } catch (NoSuchAlgorithmException e) { throw new IllegalStateException(e); }
    }

    private static String toHex(byte[] b) {
        StringBuilder sb = new StringBuilder();
        for (byte x : b) sb.append(String.format("%02x", x));
        return sb.toString();
    }

    private static byte[] fromHex(String s) {
        byte[] out = new byte[s.length() / 2];
        for (int i = 0; i < out.length; i++) out[i] = (byte) Integer.parseInt(s.substring(2 * i, 2 * i + 2), 16);
        return out;
    }
}
