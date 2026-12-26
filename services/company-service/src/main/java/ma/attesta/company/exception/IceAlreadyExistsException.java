package ma.attesta.company.exception;

public class IceAlreadyExistsException extends RuntimeException {

    public IceAlreadyExistsException(String message) {
        super(message);
    }
}