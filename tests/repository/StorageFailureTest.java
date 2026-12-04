package repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import exception.StorageException;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;

class StorageFailureTest {

    @TempDir
    Path directory;

    @ParameterizedTest(name = "Reading {0} reports a storage failure")
    @ValueSource(strings = {
            "users.dat",
            "complaints.dat",
            "status_history.dat",
            "feedback.dat"
    })
    void unreadableFileReportsFailure(String filename) throws Exception {
        Files.createDirectory(directory.resolve(filename));

        FileUserRepository users = new FileUserRepository(directory);
        FileComplaintRepository complaints =
                new FileComplaintRepository(directory);

        assertThrows(StorageException.class, () -> {
            switch (filename) {
                case "users.dat" -> users.loadUsers();
                case "complaints.dat" -> complaints.loadComplaints();
                case "status_history.dat" -> complaints.loadStatusHistory();
                case "feedback.dat" -> complaints.loadFeedback();
                default -> throw new AssertionError("Unexpected filename");
            }
        });
    }

    @ParameterizedTest(name = "Writing {0} reports a storage failure")
    @ValueSource(strings = {
            "users.dat",
            "complaints.dat",
            "status_history.dat",
            "feedback.dat"
    })
    void unwritableFileReportsFailure(String filename) throws Exception {
        Files.createDirectory(directory.resolve(filename));

        FileUserRepository users = new FileUserRepository(directory);
        FileComplaintRepository complaints =
                new FileComplaintRepository(directory);

        assertThrows(StorageException.class, () -> {
            switch (filename) {
                case "users.dat" -> users.saveUsers(List.of());
                case "complaints.dat" ->
                        complaints.saveComplaints(List.of());
                case "status_history.dat" ->
                        complaints.appendStatusHistory(
                                new StatusHistoryEntry(
                                        "CMP1001",
                                        ComplaintStatus.OPEN,
                                        LocalDateTime.of(2026, 12, 4, 11, 0),
                                        "Complaint submitted."
                                )
                        );
                case "feedback.dat" ->
                        complaints.appendFeedback(
                                new Feedback(
                                        "CMP1001",
                                        "USR1002",
                                        5,
                                        "Problem resolved."
                                )
                        );
                default -> throw new AssertionError("Unexpected filename");
            }
        });
    }
}