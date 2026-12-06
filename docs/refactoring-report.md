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

The latest recorded local `mvn clean verify` run passed **113 tests**, with zero failures, errors, or skipped tests. Coverage includes authentication, complaint workflows, all 36 status pairs, persistence, timestamp compatibility, storage failures, formatting, commands, filtering, and application subprocesses.

GitHub Actions completed successfully on Ubuntu and Windows for commit `8935639`, producing the application JAR, test reports, and coverage reports. [Java CI evidence](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/47700282819).

The documentation includes [after-refactoring class diagrams](uml/class-after.md), a [lifecycle state diagram](uml/complaint-lifecycle.md), and a [submission sequence diagram](uml/complaint-submission.md).

Passing tests provide regression evidence; they do not prove the absence of every defect.

### Testing approach and TDD evidence

The approach combined regression tests around existing behavior with test-first defect corrections. Feedback timestamp persistence, storage failure propagation, and standalone log-directory creation were observed failing before their fixes and passing afterward. This is evidence of selected red-green cycles, not a claim that every change followed TDD. The latest JaCoCo report measured 91.2% line coverage (804 of 882 lines) and 83.9% branch coverage (198 of 236 branches), including instrumented application subprocesses. No application classes are explicitly excluded. The additional console workflow test verifies complaint submission, filtering, assignment, resolution, feedback, closure, and persistence across restart. Sixteen additional boundary cases verify that rejected actions leave state unchanged and do not write to storage. Further tests cover rejection followed by closure and default or supplied status-history notes. Coverage is evidence of execution, not proof of correctness.

### Containerization and API applicability

A multi-stage Dockerfile packages the existing application without changing its user-facing workflows. The build stage runs Maven clean verify; the runtime stage contains the JAR and Java 17 and runs as a non-root user. A separate GitHub Actions workflow is configured to build the image, smoke-test startup and normal exit, and check data and log persistence between container runs. Container verification succeeded for commit `8935639`, including startup, normal exit, and persistence checks. [Docker CI evidence](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/47700282877). Local Docker execution has not been tested.

No HTTP API was added because the existing workflows use console input and local files. Adding network endpoints would expand the application's functionality beyond this refactoring scope. Internal Java service and repository interfaces remain available to their callers.

### CI/CD scope

GitHub Actions automatically builds, tests, and distributes build artifacts. It does not deploy a running service. This implements the professor's stated automatic build-and-test requirement without claiming a production deployment pipeline.

## 6. Results and remaining limitations

The refactored application separates startup, interaction, formatting, persistence, transition rules, dispatch, and filtering more clearly. Its Maven build and CI workflow make verification repeatable.

Remaining limitations include plaintext passwords, a demonstration administrator account, mutable data exposure, limited malformed-record handling, and file operations without transactions or automatic rollback. Complaint saving and history appending can therefore complete only partially if storage fails.

An earlier fresh-checkout verification passed Maven clean verify with all 92 tests then present. The current working copy passes 113 tests. Its packaged JAR started and exited through option 4 without logging warnings. Repository access for the professor remains to be confirmed before submission.