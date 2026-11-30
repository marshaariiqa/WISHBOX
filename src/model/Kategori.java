package model;

public enum Kategori {
    ELEKTRONIK("Elektronik"),
    PENDIDIKAN("Pendidikan"),
    TRAVEL("Travel"),
    FASHION("Fashion"),
    HOBI("Hobi");

    private final String label;
    Kategori(String label) { 
        this.label = label; 
    }

    @Override 
    public String toString() { 
        return label; 
    }
}