package ma.attesta.document.exception;

public class InvalidDocumentStatusException extends RuntimeException {

    public InvalidDocumentStatusException(String message) {
        super(message);
    }
}