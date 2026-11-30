package exception;

/**
 * Thrown when an action is not allowed - e.g. a normal user trying to
 * perform an admin-only action, or an invalid complaint status transition
 * (such as closing a complaint that has not been resolved yet).
 */
public class UnauthorizedActionException extends Exception {
    public UnauthorizedActionException(String message) {
        super(message);
    }
}
