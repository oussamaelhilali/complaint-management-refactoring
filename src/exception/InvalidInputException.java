package exception;

/**
 * Thrown when user-provided input fails validation rules
 * (empty fields, bad email format, invalid menu choice, etc.).
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
