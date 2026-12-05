# Class diagrams after refactoring

These focused diagrams describe the application after the Command
refactoring on December 5, 2026.

They show selected operations and relationships, not every class member.
Strategy for complaint filtering is still planned and is not shown here.

## Application and storage structure

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class ConsoleApplication {
        +run() void
    }

    class MenuCommand {
        <<interface>>
        +execute() void
    }

    class CommandMenu {
        +register(int choice, String label, MenuCommand command) void
        +printOptions() void
        +execute(int choice) boolean
    }

    class ComplaintPrinter {
        +printSummary(Complaint complaint) void
        +printDetails(Complaint complaint) void
    }

    class UserService
    class ComplaintService

    class UserRepository {
        <<interface>>
        +loadUsers() List~User~
        +saveUsers(List~User~ users) void
    }

    class ComplaintRepository {
        <<interface>>
        +loadComplaints() List~Complaint~
        +saveComplaints(List~Complaint~ complaints) void
        +loadStatusHistory() List~StatusHistoryEntry~
        +appendStatusHistory(StatusHistoryEntry entry) void
        +loadFeedback() List~Feedback~
        +appendFeedback(Feedback feedback) void
    }

    class FileManager {
        +initStorage() void
    }

    class FileUserRepository
    class FileComplaintRepository

    Main ..> FileManager : creates and initializes
    Main ..> UserService : creates
    Main ..> ComplaintService : creates
    Main ..> ComplaintPrinter : creates
    Main ..> ConsoleApplication : creates and starts

    ConsoleApplication --> UserService : uses
    ConsoleApplication --> ComplaintService : uses
    ConsoleApplication --> ComplaintPrinter : delegates formatting

    ConsoleApplication ..> CommandMenu : creates and registers actions
    ConsoleApplication ..> MenuCommand : supplies callbacks
    CommandMenu --> MenuCommand : stores and invokes

    UserService --> UserRepository : constructor dependency
    ComplaintService --> ComplaintRepository : constructor dependency

    UserRepository <|.. FileManager
    UserRepository <|.. FileUserRepository
    ComplaintRepository <|.. FileManager
    ComplaintRepository <|.. FileComplaintRepository

    FileManager --> FileUserRepository : delegates user storage
    FileManager --> FileComplaintRepository : delegates complaint storage
```

Main supplies the same FileManager instance to both services.
FileManager implements both repository contracts and delegates
persistence to the focused file repositories.

The repository fields inside FileManager are declared using interfaces;
the diagram shows their concrete implementations selected at construction.

ConsoleApplication creates a CommandMenu for each interactive menu.
It supplies MenuCommand implementations through method references
and lambdas that call its existing action handlers.

CommandMenu stores the registered commands, displays their labels,
and invokes the command associated with the selected number.
Exit and logout remain controlled by the menu loops.

## Complaint lifecycle structure

```mermaid
classDiagram
    class ComplaintService

    class Complaint {
        -ComplaintStatus status
        +transitionTo(ComplaintStatus next) void
    }

    class ComplaintState {
        <<interface>>
        +canTransitionTo(ComplaintStatus next) boolean
    }

    class ComplaintStatus {
        <<enumeration>>
        OPEN
        ASSIGNED
        IN_PROGRESS
        RESOLVED
        CLOSED
        REJECTED
        +canTransitionTo(ComplaintStatus next) boolean
        +display() String
    }

    class Feedback {
        -LocalDateTime givenOn
    }

    class StatusHistoryEntry

    ComplaintService --> "0..*" Complaint : holds and manages
    Complaint --> ComplaintStatus : current state
    ComplaintState <|.. ComplaintStatus
    Complaint --> "0..1" Feedback : holds
    Complaint --> "0..*" StatusHistoryEntry : holds
```

Each ComplaintStatus constant implements its own transition behavior.
Complaint.transitionTo() checks that behavior before changing status.

FileComplaintRepository reconstructs saved complaints through
Complaint.fromStoredData(), preserving saved status and timestamps.
Restoration creates an object; it does not replay a lifecycle action.

## Changes from the original design

- Main handles startup and fatal storage errors.
- ConsoleApplication handles interactive menus and action handlers.
- CommandMenu handles registered option display and command dispatch.
- MenuCommand defines the common contract for menu actions.
- ComplaintPrinter handles complaint display.
- Services depend on focused repository interfaces.
- File storage responsibilities are separated.
- Complaint enforces lifecycle transitions using state-specific behavior.

## Scope and remaining limitations

Utility classes, most exceptions, User details, and unrelated enums are
omitted for readability.

ConsoleApplication still groups several menus and handlers.
Command callbacks delegate to those existing handlers.
Undo and command queuing are not implemented.

File storage does not provide transactions or automatic rollback.
Some models and services still expose mutable data.

The diagrams will be updated after the planned Strategy refactoring.

## Related diagrams

- [Original class diagram](class-before.md)
- [Proposed architecture checkpoint](class-proposed.md)