package console;

import java.io.PrintStream;
import java.time.format.DateTimeFormatter;

import model.Complaint;
import model.StatusHistoryEntry;

public class ComplaintPrinter {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static final String LINE =
            "------------------------------------------------------------";

    private final PrintStream output;

    public ComplaintPrinter(PrintStream output) {
        this.output = output;
    }

    public void printSummary(Complaint complaint) {
        output.println(
                complaint.getComplaintId() + " | " + complaint.getTitle()
                        + " | " + complaint.getCategory().display()
                        + " | " + complaint.getPriority().display()
                        + " | " + complaint.getStatus().display()
                        + " | Updated: "
                        + complaint.getUpdatedDate().format(DATE_FORMAT)
        );
    }

    public void printDetails(Complaint complaint) {
        output.println(LINE);
        output.println("Complaint ID   : " + complaint.getComplaintId());
        output.println("Raised By      : " + complaint.getUserId());
        output.println("Title          : " + complaint.getTitle());
        output.println("Description    : " + complaint.getDescription());
        output.println("Category       : " + complaint.getCategory().display());
        output.println("Priority       : " + complaint.getPriority().display());
        output.println("Status         : " + complaint.getStatus().display());
        output.println(
                "Created On     : "
                        + complaint.getCreatedDate().format(DATE_FORMAT)
        );
        output.println(
                "Last Updated   : "
                        + complaint.getUpdatedDate().format(DATE_FORMAT)
        );
        output.println("Assigned To    : " + complaint.getAssignedPerson());
        output.println("Resolution     : " + complaint.getResolution());

        if (complaint.getFeedback() != null) {
            output.println("Feedback       : " + complaint.getFeedback());
        }

        output.println("Status History :");

        if (complaint.getStatusHistory().isEmpty()) {
            output.println("   (no history recorded)");
        } else {
            for (StatusHistoryEntry entry : complaint.getStatusHistory()) {
                output.println("   " + entry);
            }
        }

        output.println(LINE);
    }
}