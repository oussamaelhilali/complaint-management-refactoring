package service.filter;

import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;

/**
 * Supplies strategies for the existing complaint filters.
 */
public final class ComplaintFilters {

    private ComplaintFilters() {
    }

    public static ComplaintFilter byStatus(ComplaintStatus status) {
        return complaint -> complaint.getStatus() == status;
    }

    public static ComplaintFilter byCategory(ComplaintCategory category) {
        return complaint -> complaint.getCategory() == category;
    }

    public static ComplaintFilter byPriority(ComplaintPriority priority) {
        return complaint -> complaint.getPriority() == priority;
    }
}