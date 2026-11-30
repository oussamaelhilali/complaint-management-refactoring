package utility;

import java.util.Scanner;

/**
 * ConsoleUtil wraps a single shared Scanner and provides small helper
 * methods so Main.java does not repeat input-reading/validation code.
 */
public class ConsoleUtil {

    private static final Scanner SCANNER = new Scanner(System.in);

    public static String readLine(String prompt) {
        System.out.print(prompt);
        return SCANNER.nextLine().trim();
    }

    /** Keeps asking until the user types a non-empty value. */
    public static String readNonEmptyLine(String prompt) {
        String value;
        do {
            value = readLine(prompt);
            if (ValidationUtil.isNullOrEmpty(value)) {
                System.out.println("This field cannot be empty. Please try again.");
            }
        } while (ValidationUtil.isNullOrEmpty(value));
        return value;
    }

    /** Reads an integer menu choice; returns -1 if the input was not a number. */
    public static int readInt(String prompt) {
        String raw = readLine(prompt);
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            return -1;
        }
    }

    public static void printLine() {
        System.out.println("------------------------------------------------------------");
    }

    public static void printHeader(String title) {
        printLine();
        System.out.println(title);
        printLine();
    }

    public static void closeScanner() {
        SCANNER.close();
    }
}
