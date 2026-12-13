package model;

public enum Kategori {
    ELEKTRONIK("Elektronik"),
    PENDIDIKAN("Pendidikan"),
    LIBURAN("Liburan"),
    FASHION("Fashion"),
    KESEHATAN("Kesehatan"),
    LAINNYA("Lainnya");

    private final String label;

    Kategori(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}