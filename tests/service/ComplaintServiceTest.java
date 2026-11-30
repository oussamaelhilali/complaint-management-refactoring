package service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exception.UnauthorizedActionException;
import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;
import repository.FileManager;

class ComplaintServiceTest {

    private Complaint complaint;
    private ComplaintService service;

    @BeforeEach
    void setUp() {
        complaint = new Complaint(
                "CMP1001",
                "USR1002",
                "WiFi connection problem",
                "The WiFi connection is not working.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );

        service = new ComplaintService(new FileManager() {
            @Override
            public List<Complaint> loadComplaints() {
                return List.of(complaint);
            }

            @Override
            public List<StatusHistoryEntry> loadStatusHistory() {
                return List.of();
            }

            @Override
            public List<Feedback> loadFeedback() {
                return List.of();
            }
        });
    }

    @Test
    void openComplaintCannotBeClosed() {
        assertThrows(
                UnauthorizedActionException.class,
                () -> service.closeComplaint("CMP1001")
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
    }

    @Test
    void feedbackIsRejectedBeforeResolution() {
        assertThrows(
                UnauthorizedActionException.class,
                () -> service.giveFeedback(
                        "CMP1001", "USR1002", 5, "Thank you."
                )
        );

        assertNull(complaint.getFeedback());
    }

    @Test
    void feedbackFromAnotherUserIsRejected() {
        complaint.setStatus(ComplaintStatus.RESOLVED);

        assertThrows(
                UnauthorizedActionException.class,
                () -> service.giveFeedback(
                        "CMP1001", "USR9999", 5, "Thank you."
                )
        );

        assertNull(complaint.getFeedback());
    }
}