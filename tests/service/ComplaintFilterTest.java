package service;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;
import repository.ComplaintRepository;
import service.filter.ComplaintFilters;

class ComplaintFilterTest {

    private ComplaintService service;

    @BeforeEach
    void setUp() throws Exception {
        Complaint first = new Complaint(
                "CMP1001", "USR1001",
                "Connection problem",
                "The internet connection is unavailable.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );

        Complaint second = new Complaint(
                "CMP1002", "USR1002",
                "Incorrect invoice",
                "The invoice contains an incorrect charge.",
                ComplaintCategory.BILLING,
                ComplaintPriority.LOW
        );

        Complaint third = new Complaint(
                "CMP1003", "USR1001",
                "Printer problem",
                "The shared office printer is unavailable.",
                ComplaintCategory.TECHNICAL,
                ComplaintPriority.HIGH
        );
        third.transitionTo(ComplaintStatus.IN_PROGRESS);

        service = new ComplaintService(
                new ReadOnlyStorage(List.of(first, second, third))
        );
    }

    @Test
    void statusStrategyReturnsMatchingComplaintsInOriginalOrder() {
        assertEquals(
                List.of("CMP1001", "CMP1002"),
                ids(service.filter(
                        ComplaintFilters.byStatus(ComplaintStatus.OPEN)
                ))
        );
    }

    @Test
    void categoryStrategyReturnsMatchingComplaintsInOriginalOrder() {
        assertEquals(
                List.of("CMP1001", "CMP1003"),
                ids(service.filter(
                        ComplaintFilters.byCategory(
                                ComplaintCategory.TECHNICAL
                        )
                ))
        );
    }

    @Test
    void priorityStrategyExcludesOtherPriorities() {
        assertEquals(
                List.of("CMP1002"),
                ids(service.filter(
                        ComplaintFilters.byPriority(ComplaintPriority.LOW)
                ))
        );
    }

    @Test
    void unmatchedStrategyReturnsAnEmptyList() {
        assertTrue(service.filter(
                ComplaintFilters.byStatus(ComplaintStatus.CLOSED)
        ).isEmpty());
    }

    @Test
    void serviceAcceptsAnAlternativeStrategyWithoutModification() {
        assertEquals(
                List.of("CMP1002"),
                ids(service.filter(
                        complaint -> complaint.getUserId().equals("USR1002")
                ))
        );
    }

    @Test
    void originalFilterMethodsRemainCompatibleWithStrategies() {
        assertEquals(
                service.filter(
                        ComplaintFilters.byStatus(ComplaintStatus.OPEN)
                ),
                service.filterByStatus(ComplaintStatus.OPEN)
        );

        assertEquals(
                service.filter(
                        ComplaintFilters.byCategory(
                                ComplaintCategory.TECHNICAL
                        )
                ),
                service.filterByCategory(ComplaintCategory.TECHNICAL)
        );

        assertEquals(
                service.filter(
                        ComplaintFilters.byPriority(ComplaintPriority.HIGH)
                ),
                service.filterByPriority(ComplaintPriority.HIGH)
        );
    }

    private static List<String> ids(List<Complaint> complaints) {
        return complaints.stream()
                .map(Complaint::getComplaintId)
                .toList();
    }

    /**
     * Filtering may read storage during service construction,
     * but must never write to it.
     */
    private static class ReadOnlyStorage implements ComplaintRepository {

        private final List<Complaint> complaints;

        ReadOnlyStorage(List<Complaint> complaints) {
            this.complaints = complaints;
        }

        @Override
        public List<Complaint> loadComplaints() {
            return complaints;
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
            throw new AssertionError("Filtering must not save complaints.");
        }

        @Override
        public void appendStatusHistory(StatusHistoryEntry entry) {
            throw new AssertionError("Filtering must not change history.");
        }

        @Override
        public void appendFeedback(Feedback feedback) {
            throw new AssertionError("Filtering must not add feedback.");
        }
    }
}