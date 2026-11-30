package exception;

/**
 * Thrown when a user tries to register with an email that
 * already exists in the system.
 */
public class DuplicateUserException extends Exception {
    public DuplicateUserException(String message) {
        super(message);
    }
}
