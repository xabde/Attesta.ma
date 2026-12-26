package ma.attesta.company.exception;

public class CompanyAccessDeniedException extends RuntimeException {

    public CompanyAccessDeniedException(String message) {
        super(message);
    }
}