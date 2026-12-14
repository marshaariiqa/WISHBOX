package storage;

import exception.StorageException;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/** users.csv: idPengguna,username,email,passwordHash,namaLengkap,metodeLogin,tanggalBergabung */
public class CsvAccountRepository implements AccountRepository {
    private static final String HEADER = "idPengguna,username,email,passwordHash,namaLengkap,metodeLogin,tanggalBergabung";
    private final Path file;

    public CsvAccountRepository(Path folder) { this.file = folder.resolve("users.csv"); }

    @Override
    public void saveAll(List<Record> records) throws StorageException {
        List<String> lines = new ArrayList<>();
        lines.add(HEADER);
        for (Record r : records)
            lines.add(CsvUtil.join(r.idPengguna, r.username, r.email, r.passwordHash, r.namaLengkap, r.metodeLogin, r.tanggalBergabung));
        CsvWishRepository.writeAtomic(file, lines);
    }

    @Override
    public List<Record> loadAll() throws StorageException {
        List<Record> out = new ArrayList<>();
        if (!Files.exists(file)) return out;
        List<String> lines;
        try { lines = Files.readAllLines(file, StandardCharsets.UTF_8); }
        catch (IOException e) { throw new StorageException("Gagal membaca users.csv: " + e.getMessage()); }
        for (int i = 1; i < lines.size(); i++) {
            if (lines.get(i).trim().isEmpty()) continue;
            List<String> f = CsvUtil.split(lines.get(i));
            if (f.size() < 7) throw new StorageException("Berkas users.csv baris " + (i + 1) + " rusak.");
            out.add(new Record(f.get(0), f.get(1), f.get(2), f.get(3), f.get(4), f.get(5), f.get(6)));
        }
        return out;
    }
}
