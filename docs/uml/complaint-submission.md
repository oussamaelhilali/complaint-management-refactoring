# Complaint submission sequence diagram

Precondition: a user is logged in and selects Submit New Complaint.

The diagram focuses on the existing submission handler, service,
and file persistence. Menu command dispatch has already occurred.

```mermaid
sequenceDiagram
    actor User
    participant Console as ConsoleApplication
    participant Service as ComplaintService
    participant Validation as ValidationUtil
    participant Complaint
    participant Storage as FileManager
    participant Files as FileComplaintRepository

    Note over Service,Storage: Service depends on ComplaintRepository.<br/>Main supplies FileManager as its implementation.

    User->>Console: Enter title, description, category, priority
    Console->>Service: submitComplaint(userId, title, description, category, priority)
    Service->>Validation: Check title and description

    alt Title or description is invalid
        Service-->>Console: Throw InvalidInputException
        Console-->>User: Display validation error
        Note over Service,Files: No complaint is created or saved.
    else Input is valid and persistence succeeds
        Service->>Complaint: Construct complaint with generated ID
        Note right of Complaint: Initial status OPEN.<br/>Creation and update dates initialized.
        Service->>Service: Add complaint to in-memory list

        Service->>Storage: saveComplaints(complaints)
        Storage->>Files: saveComplaints(complaints)
        Files->>Files: Write complaints.dat
        Files-->>Storage: Complete
        Storage-->>Service: Complete

        Service->>Service: Create OPEN history entry
        Service->>Complaint: addStatusHistory(entry)
        Service->>Storage: appendStatusHistory(entry)
        Storage->>Files: appendStatusHistory(entry)
        Files->>Files: Append to status_history.dat
        Files-->>Storage: Complete
        Storage-->>Service: Complete

        Service->>Service: Log successful submission
        Service-->>Console: Return complaint
        Console-->>User: Display acknowledgement, ID, and OPEN status
    end
```

## Responsibilities

- ConsoleApplication collects input and displays the result.
- ComplaintService validates and coordinates submission.
- Complaint initializes the new complaint's domain state.
- FileManager provides the storage facade.
- FileComplaintRepository performs complaint and history file operations.

The service's declared storage dependency is ComplaintRepository.
The concrete FileManager and FileComplaintRepository participants show
the implementation selected during application startup.

## Diagram scope

Category and priority selection are summarized in the first message.
The console returns early if either selection is invalid.

Validation stops at the first invalid field. The validation message
summarizes the title and description checks rather than implying
that both checks always execute.

ID generation, individual field getters, and logging internals are
omitted for readability.

## Storage failure limitation

The successful branch assumes both persistence operations complete.

Complaint saving and history appending are separate operations.
They are not a transaction, and there is no automatic rollback.
A failure can therefore leave partially completed work.

Storage failures propagate as StorageException to Main, which reports
the failure and stops the application with a nonzero exit code.
The console does not display a successful acknowledgement when
submission throws a storage exception.

## Verification

- ComplaintWorkflowTest checks successful submission and invalid input.
- FileComplaintRepositoryTest checks complaint and history persistence.
- StorageFailureTest checks propagation of file-access failures.
- ApplicationStartupTest checks startup and fatal initialization failure.

These tests cover separate aspects of the sequence. They do not
establish transactional consistency across the two storage operations.

## Related documentation

- [Class diagrams after refactoring](class-after.md)
- [Complaint lifecycle state diagram](complaint-lifecycle.md)