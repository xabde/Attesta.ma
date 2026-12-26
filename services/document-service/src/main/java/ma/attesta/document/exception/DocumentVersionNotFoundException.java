package ma.attesta.document.exception;

public class DocumentVersionNotFoundException extends RuntimeException {

    public DocumentVersionNotFoundException(String message) {
        super(message);
    }
}