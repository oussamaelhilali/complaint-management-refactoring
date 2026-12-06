package service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import exception.ComplaintNotFoundException;
import exception.InvalidInputException;
import exception.UnauthorizedActionException;
import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;
import repository.ComplaintRepository;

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

        service = new ComplaintService(new ComplaintRepository() {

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

            @Override
            public void saveComplaints(List<Complaint> complaints) {
                throw new AssertionError(
                        "A rejected action must not save complaints."
                );
            }

            @Override
            public void appendStatusHistory(StatusHistoryEntry entry) {
                throw new AssertionError(
                        "A rejected action must not record history."
                );
            }

            @Override
            public void appendFeedback(Feedback feedback) {
                throw new AssertionError(
                        "A rejected action must not save feedback."
                );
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
    void feedbackFromAnotherUserIsRejected() throws Exception {
        complaint.transitionTo(ComplaintStatus.IN_PROGRESS);
        complaint.transitionTo(ComplaintStatus.RESOLVED);

        assertThrows(
                UnauthorizedActionException.class,
                () -> service.giveFeedback(
                        "CMP1001", "USR9999", 5, "Thank you."
                )
        );

        assertNull(complaint.getFeedback());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "A"})
    void invalidStaffNameDoesNotChangeComplaint(String staffName) {
        var updatedBefore = complaint.getUpdatedDate();
        String assignedBefore = complaint.getAssignedPerson();

        assertThrows(
                InvalidInputException.class,
                () -> service.assignComplaint("CMP1001", staffName)
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
        assertEquals(assignedBefore, complaint.getAssignedPerson());
        assertEquals(updatedBefore, complaint.getUpdatedDate());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void emptyResolutionDoesNotChangeComplaint(String resolution) {
        var updatedBefore = complaint.getUpdatedDate();
        String resolutionBefore = complaint.getResolution();

        assertThrows(
                InvalidInputException.class,
                () -> service.addResolution("CMP1001", resolution)
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
        assertEquals(resolutionBefore, complaint.getResolution());
        assertEquals(updatedBefore, complaint.getUpdatedDate());
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"   "})
    void emptyRejectionReasonDoesNotChangeComplaint(String reason) {
        var updatedBefore = complaint.getUpdatedDate();
        String resolutionBefore = complaint.getResolution();

        assertThrows(
                InvalidInputException.class,
                () -> service.rejectComplaint("CMP1001", reason)
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
        assertEquals(resolutionBefore, complaint.getResolution());
        assertEquals(updatedBefore, complaint.getUpdatedDate());
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 6})
    void outOfRangeRatingDoesNotStoreFeedback(int rating) throws Exception {
        complaint.transitionTo(ComplaintStatus.IN_PROGRESS);
        complaint.transitionTo(ComplaintStatus.RESOLVED);
        var updatedBefore = complaint.getUpdatedDate();

        assertThrows(
                InvalidInputException.class,
                () -> service.giveFeedback(
                        "CMP1001", "USR1002", rating, "Feedback comment."
                )
        );

        assertNull(complaint.getFeedback());
        assertEquals(ComplaintStatus.RESOLVED, complaint.getStatus());
        assertEquals(updatedBefore, complaint.getUpdatedDate());
    }

    @Test
    void closedComplaintPriorityCannotBeChanged() throws Exception {
        complaint.transitionTo(ComplaintStatus.IN_PROGRESS);
        complaint.transitionTo(ComplaintStatus.RESOLVED);
        complaint.transitionTo(ComplaintStatus.CLOSED);

        var updatedBefore = complaint.getUpdatedDate();
        ComplaintPriority priorityBefore = complaint.getPriority();

        assertThrows(
                UnauthorizedActionException.class,
                () -> service.changePriority(
                        "CMP1001", ComplaintPriority.CRITICAL
                )
        );

        assertEquals(ComplaintStatus.CLOSED, complaint.getStatus());
        assertEquals(priorityBefore, complaint.getPriority());
        assertEquals(updatedBefore, complaint.getUpdatedDate());
    }

    @Test
    void forbiddenAssignmentDoesNotChangeAssignedPerson() throws Exception {
        complaint.transitionTo(ComplaintStatus.IN_PROGRESS);
        complaint.transitionTo(ComplaintStatus.RESOLVED);

        var updatedBefore = complaint.getUpdatedDate();
        String assignedBefore = complaint.getAssignedPerson();

        assertThrows(
                UnauthorizedActionException.class,
                () -> service.assignComplaint("CMP1001", "Different Team")
        );

        assertEquals(ComplaintStatus.RESOLVED, complaint.getStatus());
        assertEquals(assignedBefore, complaint.getAssignedPerson());
        assertEquals(updatedBefore, complaint.getUpdatedDate());
    }

    @Test
    void forbiddenResolutionDoesNotOverwriteResolutionText() {
        var updatedBefore = complaint.getUpdatedDate();
        String resolutionBefore = complaint.getResolution();

        assertThrows(
                UnauthorizedActionException.class,
                () -> service.addResolution(
                        "CMP1001", "This resolution must not be applied."
                )
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
        assertEquals(resolutionBefore, complaint.getResolution());
        assertEquals(updatedBefore, complaint.getUpdatedDate());
    }

    @Test
    void missingComplaintDoesNotChangeExistingComplaint() {
        var updatedBefore = complaint.getUpdatedDate();

        assertThrows(
                ComplaintNotFoundException.class,
                () -> service.startProgress("CMP9999")
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
        assertEquals(updatedBefore, complaint.getUpdatedDate());
    }
}