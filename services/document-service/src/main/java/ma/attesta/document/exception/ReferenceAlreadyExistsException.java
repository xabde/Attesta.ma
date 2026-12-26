package ma.attesta.document.exception;

public class ReferenceAlreadyExistsException extends RuntimeException {

    public ReferenceAlreadyExistsException(String message) {
        super(message);
    }
}