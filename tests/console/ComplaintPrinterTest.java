package console;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.time.LocalDateTime;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;

class ComplaintPrinterTest {

    private ByteArrayOutputStream output;
    private ComplaintPrinter printer;

    @BeforeEach
    void setUp() {
        output = new ByteArrayOutputStream();

        printer = new ComplaintPrinter(
                new PrintStream(output, true, StandardCharsets.UTF_8)
        );
    }

    @Test
    void summaryShowsComplaintIdentityClassificationAndStatus() {
        printer.printSummary(sampleComplaint());

        assertEquals(
                "CMP1001 | WiFi connection problem"
                        + " | Technical | High | Resolved"
                        + " | Updated: 03-12-2026 11:00",
                printedText().strip()
        );
    }

    @Test
    void detailsShowComplaintDataAndEmptyHistoryWithoutFeedback() {
        printer.printDetails(sampleComplaint());

        String text = printedText();

        assertTrue(text.contains("Complaint ID   : CMP1001"));
        assertTrue(text.contains("Raised By      : USR1002"));
        assertTrue(text.contains("Title          : WiFi connection problem"));
        assertTrue(text.contains(
                "Description    : The WiFi connection is not working."
        ));
        assertTrue(text.contains("Category       : Technical"));
        assertTrue(text.contains("Priority       : High"));
        assertTrue(text.contains("Status         : Resolved"));
        assertTrue(text.contains("Created On     : 03-12-2026 10:00"));
        assertTrue(text.contains("Last Updated   : 03-12-2026 11:00"));
        assertTrue(text.contains("Assigned To    : Network Team"));
        assertTrue(text.contains("Resolution     : Restarted the router."));
        assertTrue(text.contains("(no history recorded)"));
        assertFalse(text.contains("Feedback       :"));
    }

    @Test
    void detailsIncludeFeedbackAndRecordedHistoryWhenPresent() {
        Complaint complaint = sampleComplaint();

        complaint.setFeedback(new Feedback(
                "CMP1001",
                "USR1002",
                5,
                "The WiFi works again.",
                LocalDateTime.of(2026, 12, 3, 12, 0)
        ));

        complaint.addStatusHistory(new StatusHistoryEntry(
                "CMP1001",
                ComplaintStatus.RESOLVED,
                LocalDateTime.of(2026, 12, 3, 11, 0),
                "Resolution added: Restarted the router."
        ));

        printer.printDetails(complaint);

        String text = printedText();

        assertTrue(text.contains("Feedback       : Rating: 5/5"));
        assertTrue(text.contains("The WiFi works again."));
        assertTrue(text.contains("2026-12-03T12:00"));
        assertTrue(text.contains("Status History :"));
        assertTrue(text.contains(
                "[2026-12-03T11:00] Resolved"
                        + " - Resolution added: Restarted the router."
        ));
        assertFalse(text.contains("(no history recorded)"));
    }

    private String printedText() {
        return output.toString(StandardCharsets.UTF_8);
    }

    private Complaint sampleComplaint() {
        return Complaint.fromStoredData(
                "CMP1001",
                "USR1002",
                "WiFi connection problem",
                "The WiFi connection is not working.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH,
                ComplaintStatus.RESOLVED,
                LocalDateTime.of(2026, 12, 3, 10, 0),
                LocalDateTime.of(2026, 12, 3, 11, 0),
                "Network Team",
                "Restarted the router."
        );
    }
}