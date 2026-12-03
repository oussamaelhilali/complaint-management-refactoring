package model;

import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

class ComplaintStatusTest {

    @ParameterizedTest(name = "{0} -> {1}: allowed={2}")
    @CsvSource({
            "OPEN, OPEN, false",
            "OPEN, ASSIGNED, true",
            "OPEN, IN_PROGRESS, true",
            "OPEN, RESOLVED, false",
            "OPEN, CLOSED, false",
            "OPEN, REJECTED, true",

            "ASSIGNED, OPEN, false",
            "ASSIGNED, ASSIGNED, false",
            "ASSIGNED, IN_PROGRESS, true",
            "ASSIGNED, RESOLVED, true",
            "ASSIGNED, CLOSED, false",
            "ASSIGNED, REJECTED, true",

            "IN_PROGRESS, OPEN, false",
            "IN_PROGRESS, ASSIGNED, false",
            "IN_PROGRESS, IN_PROGRESS, false",
            "IN_PROGRESS, RESOLVED, true",
            "IN_PROGRESS, CLOSED, false",
            "IN_PROGRESS, REJECTED, true",

            "RESOLVED, OPEN, false",
            "RESOLVED, ASSIGNED, false",
            "RESOLVED, IN_PROGRESS, false",
            "RESOLVED, RESOLVED, false",
            "RESOLVED, CLOSED, true",
            "RESOLVED, REJECTED, false",

            "CLOSED, OPEN, false",
            "CLOSED, ASSIGNED, false",
            "CLOSED, IN_PROGRESS, false",
            "CLOSED, RESOLVED, false",
            "CLOSED, CLOSED, false",
            "CLOSED, REJECTED, false",

            "REJECTED, OPEN, false",
            "REJECTED, ASSIGNED, false",
            "REJECTED, IN_PROGRESS, false",
            "REJECTED, RESOLVED, false",
            "REJECTED, CLOSED, true",
            "REJECTED, REJECTED, false"
    })
    void transitionMatchesOriginalLifecycleRules(
            ComplaintStatus current,
            ComplaintStatus next,
            boolean expectedAllowed) {

        assertEquals(expectedAllowed, current.canTransitionTo(next));
    }
}