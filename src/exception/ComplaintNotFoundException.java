package exception;

/**
 * Thrown when a complaint ID entered by the user/admin
 * does not exist in the system.
 */
public class ComplaintNotFoundException extends Exception {
    public ComplaintNotFoundException(String message) {
        super(message);
    }
}
