package exception;


/** Input wajib dikosongkan (nama, kategori, prioritas, username, password, dst). */
public class EmptyFieldException extends WishboxException {
    private final String fieldName;
    public EmptyFieldException(String fieldName) {
        super(fieldName + " wajib diisi.");
        this.fieldName = fieldName;
    }
    public String getFieldName() { return fieldName; }
}
