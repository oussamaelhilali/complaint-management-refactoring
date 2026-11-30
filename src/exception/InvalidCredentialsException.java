package exception;

/**
 * Thrown when login email/password does not match any stored user,
 * or the role selected does not match the account's actual role.
 */
public class InvalidCredentialsException extends Exception {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
