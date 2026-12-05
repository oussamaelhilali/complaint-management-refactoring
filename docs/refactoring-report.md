# Refactoring Report — Online Complaint Management System

## 1. Objective and scope

This project refactors an existing Java console application to improve maintainability, testability, and separation of responsibilities. The existing registration, authentication, complaint management, filtering, history, and feedback workflows remain available.

The work preserves the console interface and file-based storage. Structural refactorings are distinguished from bug corrections, which deliberately correct faulty behavior.

The original application README credits Shravani Margal. The source project is [online-complaint-management-system-java](https://github.com/shravani358/online-complaint-management-system-java). This submission documents the subsequent refactoring and verification work.

## 2. Initial design problems

The initial review identified several concerns:

- Services depended on a concrete class containing multiple storage responsibilities.
- Application startup and console interaction were combined.
- Complaint formatting was mixed with interaction logic.
- Transition rules were separate from unrestricted complaint status mutation.
- Menu dispatch and filtering contained repeated structures.
- Storage failures could be hidden from callers.
- Automated regression tests and a reproducible Maven build were needed.

The original structure is recorded in [class-before.md](uml/class-before.md). The [baseline review](baseline-review.md) records the incremental changes and their verification.

## 3. Refactoring approaches

### Separate responsibilities and introduce abstractions

UserRepository and ComplaintRepository provide focused persistence contracts. Services receive these dependencies through constructors, allowing tests to supply in-memory substitutes.

FileUserRepository and FileComplaintRepository separate file operations. FileManager remains a facade that initializes storage and delegates persistence.

ConsoleApplication contains interaction handlers, ComplaintPrinter formats complaint output, and Main assembles dependencies and handles fatal storage errors.

### Encapsulate complaint transitions

Complaint.transitionTo() checks state-specific transition rules before changing the status or updated timestamp. ComplaintStatus implements ComplaintState through enum-specific behavior.

A separate named factory, Complaint.fromStoredData(), reconstructs saved complaints without replaying business transitions. This preserves persisted status and timestamps.

### Extract interchangeable commands and filtering rules

MenuCommand and CommandMenu separate registered menu actions from dispatch. Existing handlers are supplied through method references and lambdas. Exit and logout remain controlled by their menu loops.

ComplaintFilter defines a matching contract. ComplaintFilters supplies status, category, and priority strategies. ComplaintService applies them through one filtering pipeline, while the original filtering methods remain as delegating wrappers.

### Correct persistence and startup defects

Feedback persistence now retains its original timestamp while supporting older records without timestamps.

File-access failures propagate as StorageException. Fatal storage failures reach Main, which reports the problem and stops the application.

A standalone JAR check exposed a missing log-directory problem. A strengthened startup test reproduced it, and AppLogger was corrected to create the directory before writing.

## 4. Patterns and SOLID

| Pattern | Application |
|---|---|
| Repository — architectural | Persistence contracts separate services from file implementations. |
| State — GoF behavioral | Complaint delegates transition permission to its current enum state. |
| Facade — GoF structural | FileManager coordinates initialization and delegates storage operations. |
| Command — GoF behavioral | Registered callbacks represent executable menu actions. |
| Strategy — GoF behavioral | Interchangeable callbacks supply complaint matching rules. |

Constructor injection and the reconstruction factory are supporting techniques, not additional GoF patterns.

Single Responsibility and Dependency Inversion improve through the extracted classes and repository contracts. Focused interfaces support Interface Segregation. Repository substitution and filtering strategies provide extension points without changing service algorithms.

These improvements have limits: the fixed status enum still requires modification when extended, ConsoleApplication contains several handlers, and tests provide evidence of substitution rather than a formal proof of all Liskov contracts.

Further evidence and tradeoffs appear in [patterns-and-solid.md](patterns-and-solid.md).

## 5. Verification and design documentation

Tests were added around existing behavior and expanded alongside the refactorings.

The latest recorded local `mvn clean package` run passed **92 tests**, with zero failures, errors, or skipped tests. Coverage includes authentication, complaint workflows, all 36 status pairs, persistence, timestamp compatibility, storage failures, formatting, commands, filtering, and application subprocesses.

GitHub Actions also completed successfully on Ubuntu and Windows for commit `1a7850e`, producing the application JAR and test reports. [CI evidence](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/4752670092).

The documentation includes [after-refactoring class diagrams](uml/class-after.md), a [lifecycle state diagram](uml/complaint-lifecycle.md), and a [submission sequence diagram](uml/complaint-submission.md).

Passing tests provide regression evidence; they do not prove the absence of every defect.

## 6. Results and remaining limitations

The refactored application separates startup, interaction, formatting, persistence, transition rules, dispatch, and filtering more clearly. Its Maven build and CI workflow make verification repeatable.

Remaining limitations include plaintext passwords, a demonstration administrator account, mutable data exposure, limited malformed-record handling, and file operations without transactions or automatic rollback. Complaint saving and history appending can therefore complete only partially if storage fails.

The final submission check must confirm a clean source checkout builds successfully, the application runs as documented, and the professor can access the repository.