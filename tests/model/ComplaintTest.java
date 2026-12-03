package model;

import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;

import exception.UnauthorizedActionException;

class ComplaintTest {

    @Test
    void newComplaintStartsWithOpenStatus() {
        assertEquals(ComplaintStatus.OPEN, newComplaint().getStatus());
    }

    @Test
    void allowedTransitionChangesStatus() throws Exception {
        Complaint complaint = newComplaint();

        complaint.transitionTo(ComplaintStatus.ASSIGNED);

        assertEquals(ComplaintStatus.ASSIGNED, complaint.getStatus());
    }

    @Test
    void forbiddenTransitionPreservesStatusAndUpdatedDate() {
        Complaint complaint = newComplaint();
        LocalDateTime originalDate = complaint.getUpdatedDate();

        assertThrows(
                UnauthorizedActionException.class,
                () -> complaint.transitionTo(ComplaintStatus.CLOSED)
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
        assertEquals(originalDate, complaint.getUpdatedDate());
    }

    @Test
    void nullTransitionIsRejectedWithoutChangingComplaint() {
        Complaint complaint = newComplaint();
        LocalDateTime originalDate = complaint.getUpdatedDate();

        assertThrows(
                UnauthorizedActionException.class,
                () -> complaint.transitionTo(null)
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
        assertEquals(originalDate, complaint.getUpdatedDate());
    }

    @Test
    void restoredClosedComplaintRetainsDatesAndCannotBeReopened() {
        LocalDateTime created = LocalDateTime.of(2026, 11, 30, 10, 0);
        LocalDateTime updated = created.plusDays(1);

        Complaint complaint = Complaint.fromStoredData(
                "CMP1001",
                "USR1002",
                "WiFi connection problem",
                "The WiFi connection is not working.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH,
                ComplaintStatus.CLOSED,
                created,
                updated,
                "Network Team",
                "Restarted the router."
        );

        assertEquals(ComplaintStatus.CLOSED, complaint.getStatus());
        assertEquals(created, complaint.getCreatedDate());
        assertEquals(updated, complaint.getUpdatedDate());
        assertEquals("Network Team", complaint.getAssignedPerson());
        assertEquals("Restarted the router.", complaint.getResolution());

        assertThrows(
                UnauthorizedActionException.class,
                () -> complaint.transitionTo(ComplaintStatus.OPEN)
        );

        assertEquals(ComplaintStatus.CLOSED, complaint.getStatus());
        assertEquals(updated, complaint.getUpdatedDate());
    }

    private Complaint newComplaint() {
        return new Complaint(
                "CMP1001",
                "USR1002",
                "WiFi connection problem",
                "The WiFi connection is not working.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );
    }
}