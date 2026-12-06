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

    @Test
    void consoleWorkflowPersistsComplaintHistoryAndFeedbackAcrossRestart()
            throws Exception {

        String input = String.join(System.lineSeparator(),
                // Register and submit a complaint.
                "1", "Workflow User", "workflow@example.com", "Test1234",
                "2", "workflow@example.com", "Test1234",
                "1", "Network unavailable",
                "The office network connection is unavailable.",
                "1", "3",
                "2",
                "3", "CMP1001",
                "5",

                // Administrator: reject premature closure, filter,
                // assign, change priority, start work, and resolve.
                "3", "admin@system.com", "Admin@123",
                "8", "CMP1001",
                "2", "1", "1",
                "3", "CMP1001", "Network Team",
                "4", "CMP1001", "4",
                "5", "CMP1001",
                "6", "CMP1001", "Replaced the faulty network cable.",
                "10",

                // Owner submits feedback while the complaint is resolved.
                "2", "workflow@example.com", "Test1234",
                "4", "CMP1001", "5", "The connection works again.",
                "5",

                // Administrator closes and inspects the complaint.
                "3", "admin@system.com", "Admin@123",
                "8", "CMP1001",
                "9", "CMP1001",
                "1",
                "10",
                "4",
                ""
        );

        ApplicationResult result = runApplication(input);

        assertEquals(0, result.exitCode(), result.output());
        assertTrue(result.output().contains(
                "Your complaint has been registered successfully."
        ));
        assertTrue(result.output().contains("Could not close complaint:"));
        assertTrue(result.output().contains(
                "Thank you! Your feedback has been recorded."
        ));
        assertTrue(result.output().contains(
                "Complaint CMP1001 has been closed."
        ));
        assertFalse(result.output().contains(
                "Warning: could not write to log file"
        ));

        var complaintRows = Files.readAllLines(
                directory.resolve("data/complaints.dat"),
                StandardCharsets.UTF_8
        );
        assertEquals(1, complaintRows.size());

        String[] complaintFields = complaintRows.get(0).split("\\|", -1);
        assertEquals(11, complaintFields.length);
        assertEquals("CMP1001", complaintFields[0]);
        assertEquals("CRITICAL", complaintFields[5]);
        assertEquals("CLOSED", complaintFields[6]);
        assertEquals("Network Team", complaintFields[9]);
        assertEquals(
                "Replaced the faulty network cable.",
                complaintFields[10]
        );

        var statuses = Files.readAllLines(
                directory.resolve("data/status_history.dat"),
                StandardCharsets.UTF_8
        ).stream()
                .map(line -> line.split("\\|", -1)[1])
                .toList();

        assertEquals(
                java.util.List.of(
                        "OPEN", "ASSIGNED", "IN_PROGRESS",
                        "RESOLVED", "CLOSED"
                ),
                statuses
        );

        var feedbackRows = Files.readAllLines(
                directory.resolve("data/feedback.dat"),
                StandardCharsets.UTF_8
        );
        assertEquals(1, feedbackRows.size());

        String[] feedbackFields = feedbackRows.get(0).split("\\|", -1);
        assertEquals(5, feedbackFields.length);
        assertEquals("CMP1001", feedbackFields[0]);
        assertEquals("5", feedbackFields[2]);
        assertEquals("The connection works again.", feedbackFields[3]);
        java.time.LocalDateTime.parse(feedbackFields[4]);

        // Start a second application process against the same saved data.
        ApplicationResult restarted = runApplication(
                String.join(System.lineSeparator(),
                        "3", "admin@system.com", "Admin@123",
                        "9", "CMP1001",
                        "10", "4", ""
                )
        );

        assertEquals(0, restarted.exitCode(), restarted.output());
        assertTrue(restarted.output().contains("Closed"));
        assertTrue(restarted.output().contains(
                "Replaced the faulty network cable."
        ));
        assertTrue(restarted.output().contains(
                "The connection works again."
        ));
        assertEquals(
                feedbackRows,
                Files.readAllLines(
                        directory.resolve("data/feedback.dat"),
                        StandardCharsets.UTF_8
                )
        );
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

        Path outputFile = Files.createTempFile(
                directory, "application-output-", ".log"
        );

        ProcessBuilder builder = new ProcessBuilder(
                javaExecutable.toString(),
                "-cp",
                applicationClasses.toString(),
                "main.Main"
        )
                .directory(directory.toFile())
                .redirectErrorStream(true)
                .redirectOutput(outputFile.toFile());

        String coverageAgent = System.getProperty("coverage.agentJar");
        String coverageData = System.getProperty("coverage.dataFile");

        if (coverageAgent != null && coverageData != null) {
            builder.command().add(
                    1,
                    "-javaagent:" + coverageAgent
                            + "=destfile=" + coverageData
                            + ",append=true"
            );
        }

        Process process = builder.start();

        try {
            try (OutputStream inputStream = process.getOutputStream()) {
                inputStream.write(input.getBytes(StandardCharsets.UTF_8));
            }

            assertTrue(
                    process.waitFor(20, TimeUnit.SECONDS),
                    "Application did not exit within 20 seconds."
            );

            String output = Files.readString(
                    outputFile, StandardCharsets.UTF_8
            );

            return new ApplicationResult(process.exitValue(), output);
        } finally {
            if (process.isAlive()) {
                process.destroyForcibly().waitFor(5, TimeUnit.SECONDS);
            }
        }
    }

    @Test
    void administratorCanRejectAndCloseAComplaint() throws Exception {
        ApplicationResult result = runApplication(
                String.join(System.lineSeparator(),
                        "1", "Rejection User",
                        "rejection@example.com", "Test1234",
                        "2", "rejection@example.com", "Test1234",
                        "1", "Duplicate invoice",
                        "The same invoice was received twice.",
                        "2", "2",
                        "5",

                        "3", "admin@system.com", "Admin@123",
                        "2", "2", "2",
                        "2", "3", "2",
                        "7", "CMP1001", "Duplicate complaint.",
                        "8", "CMP1001",
                        "9", "CMP1001",
                        "10", "4", ""
                )
        );

        assertEquals(0, result.exitCode(), result.output());
        assertTrue(result.output().contains(
                "Complaint CMP1001 has been rejected."
        ));
        assertTrue(result.output().contains(
                "Complaint CMP1001 has been closed."
        ));

        var complaintRows = Files.readAllLines(
                directory.resolve("data/complaints.dat"),
                StandardCharsets.UTF_8
        );
        assertEquals(1, complaintRows.size());

        String[] fields = complaintRows.get(0).split("\\|", -1);
        assertEquals("CLOSED", fields[6]);
        assertEquals("Rejected - Duplicate complaint.", fields[10]);

        var statuses = Files.readAllLines(
                directory.resolve("data/status_history.dat"),
                StandardCharsets.UTF_8
        ).stream()
                .map(line -> line.split("\\|", -1)[1])
                .toList();

        assertEquals(
                java.util.List.of("OPEN", "REJECTED", "CLOSED"),
                statuses
        );

        assertTrue(Files.readAllLines(
                directory.resolve("data/feedback.dat"),
                StandardCharsets.UTF_8
        ).isEmpty());
    }

    private record ApplicationResult(int exitCode, String output) {
    }
}