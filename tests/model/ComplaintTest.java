package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;

class ComplaintTest {

    @Test
    void newComplaintStartsWithOpenStatus() {
        Complaint complaint = new Complaint(
                "CMP1001",
                "USR1002",
                "WiFi connection problem",
                "The WiFi connection is not working.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );

        assertEquals(ComplaintStatus.OPEN, complaint.getStatus());
    }
}