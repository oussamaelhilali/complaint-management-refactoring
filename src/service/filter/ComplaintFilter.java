package service.filter;

import model.Complaint;

/**
 * Defines the matching rule used to filter complaints.
 */
@FunctionalInterface
public interface ComplaintFilter {

    boolean matches(Complaint complaint);
}