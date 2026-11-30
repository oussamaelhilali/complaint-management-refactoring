package utility;

import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * AppLogger writes simple timestamped log lines to logs/app.log.
 * This demonstrates FILE HANDLING and gives the project an audit
 * trail of important events (registrations, logins, status changes).
 */
public class AppLogger {

    private static final String LOG_FILE = "logs/app.log";
    private static final DateTimeFormatter FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(String message) {
        // try-with-resources ensures the writer is always closed (EXCEPTION HANDLING)
        try (PrintWriter writer = new PrintWriter(new FileWriter(LOG_FILE, true))) {
            String timestamp = LocalDateTime.now().format(FORMAT);
            writer.println("[" + timestamp + "] " + message);
        } catch (IOException e) {
            // Logging must never crash the app; just notify on the console.
            System.out.println("Warning: could not write to log file (" + e.getMessage() + ")");
        }
    }
}
