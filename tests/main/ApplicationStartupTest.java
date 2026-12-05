package main;

import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ApplicationStartupTest {

    @TempDir
    Path directory;

    @Test
    void applicationStartsAndExitsNormally() throws Exception {
        ApplicationResult result = runApplication(
                "4" + System.lineSeparator()
        );

        assertEquals(0, result.exitCode(), result.output());
        assertTrue(result.output().contains(
                "ONLINE COMPLAINT MANAGEMENT SYSTEM"
        ));
        assertTrue(result.output().contains("Goodbye!"));
        assertFalse(result.output().contains("Storage error:"));

        Path logFile = directory.resolve("logs/app.log");

        assertTrue(
                Files.isRegularFile(logFile),
                "Startup must create logs/app.log in a fresh directory."
        );

        String log = Files.readString(logFile);
        assertTrue(log.contains("Application started."));
        assertTrue(log.contains("Application exited safely."));
    }

    @Test
    void storageFailureReportsErrorAndExitsWithoutShowingMenu()
            throws Exception {

        Files.createDirectories(directory.resolve("data/users.dat"));

        ApplicationResult result = runApplication("");

        assertEquals(1, result.exitCode(), result.output());
        assertTrue(result.output().contains("Storage error:"));
        assertTrue(result.output().contains("Application stopped."));
        assertFalse(result.output().contains(
                "ONLINE COMPLAINT MANAGEMENT SYSTEM"
        ));
    }

    @Test
    void registeredCommandsReachUserAndAdminActions() throws Exception {
        String input = String.join(
                System.lineSeparator(),
                "0",
                "1",
                "Command User",
                "command.user@example.com",
                "Test1234",
                "2",
                "command.user@example.com",
                "Test1234",
                "2",
                "5",
                "3",
                "admin@system.com",
                "Admin@123",
                "1",
                "10",
                "4",
                ""
        );

        ApplicationResult result = runApplication(input);

        assertEquals(0, result.exitCode(), result.output());
        assertTrue(result.output().contains(
                "Invalid choice. Please enter a number between 1 and 4."
        ));
        assertTrue(result.output().contains("Registration successful!"));
        assertTrue(result.output().contains("USER DASHBOARD - Command User"));
        assertTrue(result.output().contains(
                "You have not submitted any complaints yet."
        ));
        assertTrue(result.output().contains("ADMIN DASHBOARD - System Admin"));
        assertTrue(result.output().contains(
                "No complaints have been submitted yet."
        ));
        assertTrue(result.output().contains("Goodbye!"));
    }

    private ApplicationResult runApplication(String input) throws Exception {
        String executable = System.getProperty("os.name")
                .startsWith("Windows") ? "java.exe" : "java";

        Path javaExecutable = Path.of(
                System.getProperty("java.home"),
                "bin",
                executable
        );

        Path applicationClasses = Path.of(
                Main.class.getProtectionDomain()
                        .getCodeSource()
                        .getLocation()
                        .toURI()
        );

        Process process = new ProcessBuilder(
                javaExecutable.toString(),
                "-cp",
                applicationClasses.toString(),
                "main.Main"
        )
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .start();

        try {
            try (OutputStream inputStream = process.getOutputStream()) {
                if (!input.isEmpty()) {
                    inputStream.write(
                            input.getBytes(StandardCharsets.UTF_8)
                    );
                }
            }

            assertTrue(
                    process.waitFor(20, TimeUnit.SECONDS),
                    "Application did not exit within 20 seconds."
            );

            String output = new String(
                    process.getInputStream().readAllBytes(),
                    StandardCharsets.UTF_8
            );

            return new ApplicationResult(process.exitValue(), output);
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly().waitFor(5, TimeUnit.SECONDS);
            }
        }
    }

    private record ApplicationResult(int exitCode, String output) {
    }
}