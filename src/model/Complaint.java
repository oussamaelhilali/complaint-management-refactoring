package model;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import exception.UnauthorizedActionException;

/**
 * Complaint represents a single complaint raised by a user. Demonstrates
 * ENCAPSULATION (private fields + getters/setters), date/time handling, and
 * composition (holds a list of status history entries).
 */
public class Complaint {

    private String complaintId;          // unique id, e.g. CMP1001
    private String userId;               // id of the user who raised it
    private String title;
    private String description;
    private ComplaintCategory category;
    private ComplaintPriority priority;
    private ComplaintStatus status;
    private LocalDateTime createdDate;
    private LocalDateTime updatedDate;
    private String assignedPerson;       // name of staff/admin handling it
    private String resolution;           // resolution note added by admin
    private Feedback feedback;           // optional feedback given by the user

    // Keeps every status change so the user/admin can see full history.
    private List<StatusHistoryEntry> statusHistory = new ArrayList<>();

    public Complaint(String complaintId, String userId, String title, String description,
            ComplaintCategory category, ComplaintPriority priority) {
        this.complaintId = complaintId;
        this.userId = userId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.priority = priority;
        this.status = ComplaintStatus.OPEN;
        this.createdDate = LocalDateTime.now();
        this.updatedDate = this.createdDate;
        this.assignedPerson = "Not Assigned";
        this.resolution = "Pending";
    }

    /**
     * Reconstructs an existing complaint from storage. Loading saved state is
     * separate from performing a new transition.
     */
    public static Complaint fromStoredData(
            String complaintId,
            String userId,
            String title,
            String description,
            ComplaintCategory category,
            ComplaintPriority priority,
            ComplaintStatus status,
            LocalDateTime createdDate,
            LocalDateTime updatedDate,
            String assignedPerson,
            String resolution) {

        Complaint complaint = new Complaint(
                complaintId, userId, title, description, category, priority
        );

        complaint.status = java.util.Objects.requireNonNull(status, "status");
        complaint.createdDate = createdDate;
        complaint.updatedDate = updatedDate;
        complaint.assignedPerson = assignedPerson;
        complaint.resolution = resolution;

        return complaint;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public String getUserId() {
        return userId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public ComplaintCategory getCategory() {
        return category;
    }

    public void setCategory(ComplaintCategory category) {
        this.category = category;
    }

    public ComplaintPriority getPriority() {
        return priority;
    }

    public void setPriority(ComplaintPriority priority) {
        this.priority = priority;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public void transitionTo(ComplaintStatus next)
            throws UnauthorizedActionException {

        if (!status.canTransitionTo(next)) {
            String nextName = next == null ? "null" : next.display();

            throw new UnauthorizedActionException(
                    "Invalid status change: cannot move from "
                    + status.display() + " to " + nextName + "."
            );
        }

        this.status = next;
        touchUpdatedDate();
    }

    public LocalDateTime getCreatedDate() {
        return createdDate;
    }

    public LocalDateTime getUpdatedDate() {
        return updatedDate;
    }

    public void touchUpdatedDate() {
        this.updatedDate = LocalDateTime.now();
    }

    /**
     * Sets explicit timestamps when preparing complaint data.
     * Stored complaints are reconstructed through fromStoredData().
     */
    public void restoreDates(LocalDateTime createdDate, LocalDateTime updatedDate) {
        this.createdDate = createdDate;
        this.updatedDate = updatedDate;
    }

    public String getAssignedPerson() {
        return assignedPerson;
    }

    public void setAssignedPerson(String assignedPerson) {
        this.assignedPerson = assignedPerson;
    }

    public String getResolution() {
        return resolution;
    }

    public void setResolution(String resolution) {
        this.resolution = resolution;
    }

    public Feedback getFeedback() {
        return feedback;
    }

    public void setFeedback(Feedback feedback) {
        this.feedback = feedback;
    }

    public List<StatusHistoryEntry> getStatusHistory() {
        return statusHistory;
    }

    public void addStatusHistory(StatusHistoryEntry entry) {
        this.statusHistory.add(entry);
    }

    @Override
    public String toString() {
        return "Complaint{"
                + "complaintId='" + complaintId + '\''
                + ", title='" + title + '\''
                + ", category=" + category
                + ", priority=" + priority
                + ", status=" + status
                + '}';
    }
}
