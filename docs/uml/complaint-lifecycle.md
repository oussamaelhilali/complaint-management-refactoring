# Complaint lifecycle state diagram

This diagram describes the transition rules implemented by
ComplaintStatus and enforced by Complaint.transitionTo().

```mermaid
stateDiagram-v2
    [*] --> OPEN : New complaint

    OPEN --> ASSIGNED
    OPEN --> IN_PROGRESS
    OPEN --> REJECTED

    ASSIGNED --> IN_PROGRESS
    ASSIGNED --> RESOLVED
    ASSIGNED --> REJECTED

    IN_PROGRESS --> RESOLVED
    IN_PROGRESS --> REJECTED

    RESOLVED --> CLOSED
    REJECTED --> CLOSED

    note right of CLOSED
        No outgoing status transitions.
        The complaint remains stored.
    end note
```

## Interpretation

A newly submitted complaint starts in OPEN.

Assignment is optional: an OPEN complaint can move directly to
IN_PROGRESS. An ASSIGNED complaint can move directly to RESOLVED.
These paths preserve the existing transition rules.

RESOLVED and REJECTED complaints can move to CLOSED.
CLOSED complaints cannot change status.

Arrows without labels represent permitted status changes, rather than
specific menu commands. A permitted transition does not imply that
every menu action exposes that transition directly.

Priority changes, feedback, and history recording are not separate
complaint states.

## Enforcement

Complaint.transitionTo(next) asks the current ComplaintStatus whether
the requested transition is allowed.

A forbidden transition, including a null target, throws
UnauthorizedActionException before changing the status or updated date.

Loading an existing complaint uses Complaint.fromStoredData().
Restoration preserves the saved state and dates without replaying
the lifecycle.

## Verification

- ComplaintStatusTest checks all 36 pairs of the six statuses.
- ComplaintTest checks accepted, forbidden, and null transitions,
  plus restoration of an existing closed complaint.
- ComplaintWorkflowTest exercises a complete successful workflow.

## Related documentation

- [Class diagrams after refactoring](class-after.md)
- [Complaint submission sequence](complaint-submission.md)