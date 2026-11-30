package model;

public enum Prioritas {
    TINGGI("Tinggi", 1),
    SEDANG("Sedang", 2),
    RENDAH("Rendah", 3);

    private final String label;
    private final int tingkat;

    Prioritas(String label, int tingkat) {
        this.label = label;
        this.tingkat = tingkat;
    }

    public int getTingkat() { 
        return tingkat; 
    }

    @Override 
    public String toString() { 
        return label; 
    }
}