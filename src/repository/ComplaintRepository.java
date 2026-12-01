package repository;

import java.util.List;

import model.Complaint;
import model.Feedback;
import model.StatusHistoryEntry;

public interface ComplaintRepository {

    List<Complaint> loadComplaints();

    void saveComplaints(List<Complaint> complaints);

    List<StatusHistoryEntry> loadStatusHistory();

    void appendStatusHistory(StatusHistoryEntry entry);

    List<Feedback> loadFeedback();

    void appendFeedback(Feedback feedback);
}