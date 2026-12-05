# Class diagrams after refactoring

These focused diagrams describe the application after the Command and
Strategy refactorings on December 5, 2026.

They show selected operations and relationships, not every class member.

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

ConsoleApplication supplies MenuCommand implementations through method
references and lambdas that call its existing action handlers.

CommandMenu displays registered options and invokes the selected command.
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

## Filtering strategies

```mermaid
classDiagram
    class ConsoleApplication

    class ComplaintService {
        +filter(ComplaintFilter strategy) List~Complaint~
        +filterByStatus(ComplaintStatus status) List~Complaint~
        +filterByCategory(ComplaintCategory category) List~Complaint~
        +filterByPriority(ComplaintPriority priority) List~Complaint~
    }

    class ComplaintFilter {
        <<interface>>
        +matches(Complaint complaint) boolean
    }

    class ComplaintFilters {
        +byStatus(ComplaintStatus status)$ ComplaintFilter
        +byCategory(ComplaintCategory category)$ ComplaintFilter
        +byPriority(ComplaintPriority priority)$ ComplaintFilter
    }

    class Complaint

    ConsoleApplication ..> ComplaintFilters : selects a strategy
    ConsoleApplication ..> ComplaintService : supplies selected strategy
    ComplaintFilters ..> ComplaintFilter : creates lambda implementations
    ComplaintService ..> ComplaintFilter : invokes matching rule
    ComplaintFilter ..> Complaint : examines
```

ComplaintFilter defines the common matching contract.
ComplaintFilters supplies implementations using lambdas for status,
category, and priority.

ComplaintService applies the supplied strategy through one filtering
method. Its original filter methods remain as delegating wrappers.

The console retains its existing three filtering choices.
Its switch selects a strategy; the service applies that strategy.

## Changes from the original design

- Main handles startup and fatal storage errors.
- ConsoleApplication handles interactive menus and action handlers.
- CommandMenu handles registered option display and command dispatch.
- MenuCommand defines the common contract for menu actions.
- ComplaintPrinter handles complaint display.
- Services depend on focused repository interfaces.
- File storage responsibilities are separated.
- Complaint enforces lifecycle transitions using state-specific behavior.
- ComplaintService applies interchangeable filtering strategies.

## Scope and remaining limitations

Utility classes, most exceptions, User details, and unrelated enums are
omitted for readability.

ConsoleApplication still groups several menus and handlers.
Undo and command queuing are not implemented.

Filtering strategies use lambda implementations rather than separate
named classes. No additional filtering options were added to the menu.

File storage does not provide transactions or automatic rollback.
Some models and services still expose mutable data.

## Related diagrams

- [Original class diagram](class-before.md)
- [Proposed architecture checkpoint](class-proposed.md)