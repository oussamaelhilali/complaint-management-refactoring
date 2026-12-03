package repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;

class FileComplaintRepositoryTest {

    @TempDir
    Path directory;

    @Test
    void savedComplaintRetainsItsDetailsAndDates() throws Exception {
        FileComplaintRepository repository =
                new FileComplaintRepository(directory);

        Complaint complaint = new Complaint(
                "CMP1001", "USR1002",
                "WiFi connection problem",
                "The WiFi connection is not working.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );

        LocalDateTime created = LocalDateTime.of(2026, 11, 30, 10, 0);
        LocalDateTime updated = created.plusHours(2);

        complaint.transitionTo(ComplaintStatus.IN_PROGRESS);
        complaint.transitionTo(ComplaintStatus.RESOLVED);
        complaint.setAssignedPerson("Network Team");
        complaint.setResolution("Restarted the router.");
        complaint.restoreDates(created, updated);

        repository.saveComplaints(List.of(complaint));

        List<Complaint> loaded =
                new FileComplaintRepository(directory).loadComplaints();

        assertEquals(1, loaded.size());

        Complaint result = loaded.get(0);
        assertEquals("CMP1001", result.getComplaintId());
        assertEquals("USR1002", result.getUserId());
        assertEquals(complaint.getTitle(), result.getTitle());
        assertEquals(complaint.getDescription(), result.getDescription());
        assertEquals(ComplaintCategory.TECHNICAL, result.getCategory());
        assertEquals(ComplaintPriority.HIGH, result.getPriority());
        assertEquals(ComplaintStatus.RESOLVED, result.getStatus());
        assertEquals("Network Team", result.getAssignedPerson());
        assertEquals("Restarted the router.", result.getResolution());
        assertEquals(created, result.getCreatedDate());
        assertEquals(updated, result.getUpdatedDate());
    }

    @Test
    void appendingHistoryPreservesEarlierEntriesAndTheirDates() {
        FileComplaintRepository repository =
                new FileComplaintRepository(directory);

        LocalDateTime submitted = LocalDateTime.of(2026, 11, 30, 10, 0);
        LocalDateTime assigned = submitted.plusMinutes(10);

        repository.appendStatusHistory(new StatusHistoryEntry(
                "CMP1001", ComplaintStatus.OPEN,
                submitted, "Complaint submitted."
        ));

        repository.appendStatusHistory(new StatusHistoryEntry(
                "CMP1001", ComplaintStatus.ASSIGNED,
                assigned, "Assigned to Network Team."
        ));

        List<StatusHistoryEntry> loaded =
                new FileComplaintRepository(directory).loadStatusHistory();

        assertEquals(2, loaded.size());

        assertEquals("CMP1001", loaded.get(0).getComplaintId());
        assertEquals(ComplaintStatus.OPEN, loaded.get(0).getStatus());
        assertEquals(submitted, loaded.get(0).getChangedOn());
        assertEquals("Complaint submitted.", loaded.get(0).getNote());

        assertEquals("CMP1001", loaded.get(1).getComplaintId());
        assertEquals(ComplaintStatus.ASSIGNED, loaded.get(1).getStatus());
        assertEquals(assigned, loaded.get(1).getChangedOn());
        assertEquals("Assigned to Network Team.", loaded.get(1).getNote());
    }

    @Test
    void appendingFeedbackPreservesEarlierRatingsAndComments() {
        FileComplaintRepository repository =
                new FileComplaintRepository(directory);

        repository.appendFeedback(new Feedback(
                "CMP1001", "USR1002", 5, "The WiFi works again."
        ));

        repository.appendFeedback(new Feedback(
                "CMP1002", "USR1003", 4, "Problem resolved."
        ));

        List<Feedback> loaded =
                new FileComplaintRepository(directory).loadFeedback();

        assertEquals(2, loaded.size());

        assertEquals("CMP1001", loaded.get(0).getComplaintId());
        assertEquals("USR1002", loaded.get(0).getUserId());
        assertEquals(5, loaded.get(0).getRating());
        assertEquals("The WiFi works again.", loaded.get(0).getComment());

        assertEquals("CMP1002", loaded.get(1).getComplaintId());
        assertEquals("USR1003", loaded.get(1).getUserId());
        assertEquals(4, loaded.get(1).getRating());
        assertEquals("Problem resolved.", loaded.get(1).getComment());
    }
    @Test
    void feedbackTimestampSurvivesSavingAndLoading() throws Exception {
        FileComplaintRepository repository =
                new FileComplaintRepository(directory);

        Feedback original = new Feedback(
                "CMP1001", "USR1002", 5, "The WiFi works again."
        );

        repository.appendFeedback(original);

        String savedLine = Files.readString(
                directory.resolve("feedback.dat")
        ).strip();

        String[] fields = savedLine.split("\\|", -1);

        assertEquals(
                5,
                fields.length,
                "Feedback storage must include the original timestamp."
        );

        assertEquals(
                original.getGivenOn().toString(),
                fields[4]
        );

        List<Feedback> loaded =
                new FileComplaintRepository(directory).loadFeedback();

        assertEquals(1, loaded.size());
        assertEquals(original.getGivenOn(), loaded.get(0).getGivenOn());
    }
    @Test
    void olderFeedbackWithoutTimestampRemainsReadable() throws Exception {
        Files.writeString(
                directory.resolve("feedback.dat"),
                "CMP1001|USR1002|5|The WiFi works again."
                        + System.lineSeparator()
        );

        List<Feedback> loaded =
                new FileComplaintRepository(directory).loadFeedback();

        assertEquals(1, loaded.size());
        assertEquals("CMP1001", loaded.get(0).getComplaintId());
        assertEquals("USR1002", loaded.get(0).getUserId());
        assertEquals(5, loaded.get(0).getRating());
        assertEquals("The WiFi works again.", loaded.get(0).getComment());
        org.junit.jupiter.api.Assertions.assertNull(
                loaded.get(0).getGivenOn()
        );
    }
}