package service;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import exception.InvalidInputException;
import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;
import repository.ComplaintRepository;

class ComplaintWorkflowTest {

    private MemoryComplaintStorage storage;
    private ComplaintService service;

    @BeforeEach
    void setUp() {
        storage = new MemoryComplaintStorage();
        service = new ComplaintService(storage);
    }

    @Test
    void validSubmissionCreatesAndSavesComplaint() throws Exception {
        Complaint complaint = submitValidComplaint();

        assertEquals("USR1002", complaint.getUserId());
        assertEquals("WiFi connection problem", complaint.getTitle());
        assertEquals(ComplaintCategory.TECHNICAL, complaint.getCategory());
        assertEquals(ComplaintPriority.HIGH, complaint.getPriority());
        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());

        assertEquals(1, storage.complaints.size());
        assertEquals(
                complaint.getComplaintId(),
                storage.complaints.get(0).getComplaintId()
        );
        assertEquals(1, storage.history.size());
        assertEquals(ComplaintStatus.OPEN, storage.history.get(0).getStatus());

        assertEquals(1, service.listByUser("USR1002").size());
        assertTrue(service.listByUser("USR9999").isEmpty());
    }

    @Test
    void shortTitleIsRejectedWithoutSavingComplaint() {
        assertThrows(InvalidInputException.class,
                () -> service.submitComplaint(
                        "USR1002", "Wi",
                        "The WiFi connection is not working.",
                        ComplaintCategory.TECHNICAL,
                        ComplaintPriority.HIGH
                ));

        assertTrue(service.listAll().isEmpty());
        assertTrue(storage.complaints.isEmpty());
        assertTrue(storage.history.isEmpty());
    }

    @Test
    void shortDescriptionIsRejectedWithoutSavingComplaint() {
        assertThrows(InvalidInputException.class,
                () -> service.submitComplaint(
                        "USR1002", "WiFi connection problem", "Short",
                        ComplaintCategory.TECHNICAL,
                        ComplaintPriority.HIGH
                ));

        assertTrue(service.listAll().isEmpty());
        assertTrue(storage.complaints.isEmpty());
        assertTrue(storage.history.isEmpty());
    }

    @Test
    void complaintCanCompleteItsLifecycle() throws Exception {
        Complaint complaint = submitValidComplaint();
        String id = complaint.getComplaintId();

        service.assignComplaint(id, "Network Team");
        assertEquals(ComplaintStatus.ASSIGNED, complaint.getStatus());
        assertEquals("Network Team", complaint.getAssignedPerson());

        service.startProgress(id);
        assertEquals(ComplaintStatus.IN_PROGRESS, complaint.getStatus());

        service.addResolution(id, "Restarted the router.");
        assertEquals(ComplaintStatus.RESOLVED, complaint.getStatus());
        assertEquals("Restarted the router.", complaint.getResolution());

        service.giveFeedback(id, "USR1002", 5, "The WiFi works again.");
        assertEquals(5, complaint.getFeedback().getRating());
        assertEquals(
                "The WiFi works again.",
                complaint.getFeedback().getComment()
        );
        assertEquals(1, storage.feedback.size());

        service.closeComplaint(id);
        assertEquals(ComplaintStatus.CLOSED, complaint.getStatus());

        List<ComplaintStatus> recordedStatuses = storage.history.stream()
                .map(StatusHistoryEntry::getStatus)
                .toList();

        assertEquals(
                List.of(
                        ComplaintStatus.OPEN,
                        ComplaintStatus.ASSIGNED,
                        ComplaintStatus.IN_PROGRESS,
                        ComplaintStatus.RESOLVED,
                        ComplaintStatus.CLOSED
                ),
                recordedStatuses
        );
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"Reviewed by administrator."})
    void genericStatusUpdatePersistsStatusAndAppropriateHistoryNote(
            String note) throws Exception {

        Complaint complaint = submitValidComplaint();

        service.updateStatus(
                complaint.getComplaintId(),
                ComplaintStatus.IN_PROGRESS,
                note
        );

        assertEquals(ComplaintStatus.IN_PROGRESS, complaint.getStatus());
        assertEquals(
                ComplaintStatus.IN_PROGRESS,
                storage.complaints.get(0).getStatus()
        );
        assertEquals(2, storage.history.size());

        StatusHistoryEntry entry = storage.history.get(1);
        assertEquals(complaint.getComplaintId(), entry.getComplaintId());
        assertEquals(ComplaintStatus.IN_PROGRESS, entry.getStatus());

        String expectedNote = note == null || note.isBlank()
                ? "Status changed to In Progress"
                : note;

        assertEquals(expectedNote, entry.getNote());
    }

    private Complaint submitValidComplaint() throws InvalidInputException {
        return service.submitComplaint(
                "USR1002",
                "WiFi connection problem",
                "The WiFi connection is not working.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );
    }

    private static class MemoryComplaintStorage implements ComplaintRepository {

        private List<Complaint> complaints = new ArrayList<>();
        private final List<StatusHistoryEntry> history = new ArrayList<>();
        private final List<Feedback> feedback = new ArrayList<>();

        @Override
        public List<Complaint> loadComplaints() {
            return new ArrayList<>(complaints);
        }

        @Override
        public List<StatusHistoryEntry> loadStatusHistory() {
            return new ArrayList<>(history);
        }

        @Override
        public List<Feedback> loadFeedback() {
            return new ArrayList<>(feedback);
        }

        @Override
        public void saveComplaints(List<Complaint> complaints) {
            this.complaints = new ArrayList<>(complaints);
        }

        @Override
        public void appendStatusHistory(StatusHistoryEntry entry) {
            history.add(entry);
        }

        @Override
        public void appendFeedback(Feedback entry) {
            feedback.add(entry);
        }
    }
}