# Proposed architecture

Recorded on December 4, 2026, after the initial repository, lifecycle,
and console-startup refactoring.

This is a design checkpoint for the remaining work, not a diagram
created before all refactoring began. The final diagram will describe
the completed implementation.

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
    }

    class ConsoleApplication {
        +run() void
    }

    class ComplaintPrinter {
        <<planned>>
        +printSummary(Complaint complaint) void
        +printDetails(Complaint complaint) void
    }

    class UserService
    class ComplaintService

    class UserRepository {
        <<interface>>
    }

    class ComplaintRepository {
        <<interface>>
    }

    class FileManager
    class FileUserRepository
    class FileComplaintRepository

    class Complaint {
        +transitionTo(ComplaintStatus next) void
    }

    class ComplaintState {
        <<interface>>
        +canTransitionTo(ComplaintStatus next) boolean
    }

    class ComplaintStatus {
        <<enumeration>>
    }

    Main ..> FileManager : initializes storage
    Main ..> UserService : creates
    Main ..> ComplaintService : creates
    Main ..> ConsoleApplication : creates and starts

    ConsoleApplication --> UserService : uses
    ConsoleApplication --> ComplaintService : uses
    ConsoleApplication --> ComplaintPrinter : delegates display

    UserService --> UserRepository : depends on
    ComplaintService --> ComplaintRepository : depends on

    UserRepository <|.. FileUserRepository
    UserRepository <|.. FileManager
    ComplaintRepository <|.. FileComplaintRepository
    ComplaintRepository <|.. FileManager

    FileManager --> FileUserRepository : delegates
    FileManager --> FileComplaintRepository : delegates

    ComplaintService --> Complaint : manages
    Complaint --> ComplaintStatus : current state
    ComplaintState <|.. ComplaintStatus

    ComplaintPrinter ..> Complaint : reads for display
```

## Implemented at this checkpoint

- Services depend on repository interfaces.
- File storage is separated into user and complaint repositories.
- Complaint enforces transitions using enum-based state behavior.
- Main creates dependencies; ConsoleApplication handles interaction.

## Next planned change

Extract summary and detail formatting into ComplaintPrinter.
Supply its output destination through the constructor so display
can be tested without starting an interactive console session.

## Remaining work

Improve storage error handling, review remaining console responsibilities,
and update the final diagram to match the completed code.

This focused diagram omits utility classes, exceptions, and some model
classes for readability.