package utility;

import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.Charset;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Writes timestamped application events to logs/app.log.
 * Creates the log directory when necessary.
 */
public class AppLogger {

    private static final Path LOG_FILE = Path.of("logs", "app.log");

    private static final DateTimeFormatter FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void log(String message) {
        try {
            Files.createDirectories(LOG_FILE.getParent());

            try (BufferedWriter writer = Files.newBufferedWriter(
                    LOG_FILE,
                    Charset.defaultCharset(),
                    StandardOpenOption.CREATE,
                    StandardOpenOption.APPEND
            )) {
                String timestamp = LocalDateTime.now().format(FORMAT);
                writer.write("[" + timestamp + "] " + message);
                writer.newLine();
            }
        } catch (IOException e) {
            System.err.println(
                    "Warning: could not write to log file ("
                            + e.getMessage() + ")"
            );
        }
    }
}