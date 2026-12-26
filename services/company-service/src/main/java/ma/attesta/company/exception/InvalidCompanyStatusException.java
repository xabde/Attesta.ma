package ma.attesta.company.exception;

public class InvalidCompanyStatusException extends RuntimeException {

    public InvalidCompanyStatusException(String message) {
        super(message);
    }
}