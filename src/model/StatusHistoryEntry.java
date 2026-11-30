package model;

import java.time.LocalDateTime;

/**
 * StatusHistoryEntry records one status change for a complaint,
 * so the full life cycle of a complaint can be traced later.
 * This backs the "status history" part of the Data Layer.
 */
public class StatusHistoryEntry {

    private String complaintId;
    private ComplaintStatus status;
    private LocalDateTime changedOn;
    private String note;

    public StatusHistoryEntry(String complaintId, ComplaintStatus status, LocalDateTime changedOn, String note) {
        this.complaintId = complaintId;
        this.status = status;
        this.changedOn = changedOn;
        this.note = note;
    }

    public String getComplaintId() {
        return complaintId;
    }

    public ComplaintStatus getStatus() {
        return status;
    }

    public LocalDateTime getChangedOn() {
        return changedOn;
    }

    public String getNote() {
        return note;
    }

    @Override
    public String toString() {
        return "[" + changedOn + "] " + status.display() + " - " + note;
    }
}
