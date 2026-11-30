package utility;

import java.util.regex.Pattern;

/**
 * ValidationUtil centralises all input-validation rules so the same
 * checks are used consistently everywhere (registration, login,
 * complaint submission, etc.).
 */
public class ValidationUtil {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    public static boolean isNullOrEmpty(String value) {
        return value == null || value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return !isNullOrEmpty(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        // Beginner-friendly rule: at least 4 characters.
        return !isNullOrEmpty(password) && password.length() >= 4;
    }

    public static boolean isValidName(String name) {
        return !isNullOrEmpty(name) && name.trim().length() >= 2;
    }

    public static boolean isValidTitle(String title) {
        return !isNullOrEmpty(title) && title.trim().length() >= 3;
    }

    public static boolean isValidDescription(String description) {
        return !isNullOrEmpty(description) && description.trim().length() >= 10;
    }

    /**
     * Removes characters that would break our simple pipe-delimited
     * file format ("|" and newlines) from user-entered text before saving.
     */
    public static String sanitizeForFile(String value) {
        if (value == null) return "";
        return value.replace("|", "/").replace("\n", " ").replace("\r", " ").trim();
    }
}
