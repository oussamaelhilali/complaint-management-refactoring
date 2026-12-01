# Class diagram before refactoring

This diagram shows the main classes in the original application,
before changes to its architecture. It focuses on responsibilities
and relationships rather than listing every field and method.

```mermaid
classDiagram
    class Main {
        +main(String[] args) void
        -handleRegister() void
        -handleLogin(UserRole role) void
        -userDashboard(User user) void
        -adminDashboard(User admin) void
    }

    class UserService {
        +registerUser(String name, String email, String password) User
        +login(String email, String password, UserRole role) User
    }

    class ComplaintService {
        +submitComplaint(String userId, String title, String description, ComplaintCategory category, ComplaintPriority priority) Complaint
        +assignComplaint(String complaintId, String assignedPerson) void
        +startProgress(String complaintId) void
        +addResolution(String complaintId, String resolutionText) void
        +closeComplaint(String complaintId) void
        +giveFeedback(String complaintId, String userId, int rating, String comment) Feedback
        -checkTransition(ComplaintStatus current, ComplaintStatus next) void
    }

    class FileManager {
        +initStorage() void
        +loadUsers() List~User~
        +saveUsers(List~User~ users) void
        +loadComplaints() List~Complaint~
        +saveComplaints(List~Complaint~ complaints) void
        +loadStatusHistory() List~StatusHistoryEntry~
        +appendStatusHistory(StatusHistoryEntry entry) void
        +loadFeedback() List~Feedback~
        +appendFeedback(Feedback feedback) void
    }

    class User
    class Complaint
    class Feedback
    class StatusHistoryEntry
    class ConsoleUtil
    class ValidationUtil
    class IdGenerator
    class AppLogger

    Main ..> FileManager : creates and initializes
    Main ..> UserService : creates and calls
    Main ..> ComplaintService : creates and calls
    Main ..> ConsoleUtil : reads input and prints
    Main ..> AppLogger : logs application events

    UserService --> FileManager : loads and saves users
    UserService --> "0..*" User : holds
    UserService ..> ValidationUtil : validates input
    UserService ..> IdGenerator : generates IDs
    UserService ..> AppLogger : logs events

    ComplaintService --> FileManager : loads and saves data
    ComplaintService --> "0..*" Complaint : holds
    ComplaintService ..> ValidationUtil : validates input
    ComplaintService ..> IdGenerator : generates IDs
    ComplaintService ..> AppLogger : logs events

    Complaint --> "0..1" Feedback : holds
    Complaint --> "0..*" StatusHistoryEntry : holds

    FileManager ..> User : reads and writes
    FileManager ..> Complaint : reads and writes
    FileManager ..> Feedback : reads and writes
    FileManager ..> StatusHistoryEntry : reads and writes
    FileManager ..> ValidationUtil : sanitizes stored text
```

## Main observations

- Main combines application startup, menus, input handling, and display.
- Both services depend directly on the concrete FileManager class.
- FileManager handles storage for users, complaints, history, and feedback.
- ComplaintService controls status transitions, while Complaint exposes
  a public status setter.

## Scope

This is a focused diagram of the main classes. Enum types and custom
exception classes are omitted to keep it readable. Method lists show
selected operations, not the complete API.