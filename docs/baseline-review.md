# Baseline review and refactoring plan

## Application

The Online Complaint Management System is a Java console application.
Users register, log in, submit complaints, track their progress,
and provide feedback after resolution. Administrators manage complaints.
Data is stored in local text files.

## Manual baseline checks — November 30, 2026

The following scenario was exercised successfully:

1. Register a user.
2. Reject registration with an existing email address.
3. Log in as the registered user.
4. Submit a Technical complaint with High priority.
5. Log in as the default administrator.
6. Assign the complaint to Network Team.
7. Move the complaint to In Progress.
8. Add a resolution note, changing its status to Resolved.
9. Log in as the owner and submit feedback.
10. Exit and restart the application.
11. Confirm that login, complaint details, assignment, resolution,
    feedback rating and comment, and status history remain available.

This check does not establish that every stored field is restored correctly.

## Initial automated tests

Command: `mvn test`

Observed result: 4 tests, 0 failures, 0 errors, 0 skipped.

The tests verify:

- A new complaint starts with Open status.
- An Open complaint cannot be closed immediately.
- Feedback is rejected before resolution.
- Feedback from another user is rejected.

These are initial checks, not complete test coverage.
The service tests replace loading methods with sample data in memory.

## Identified design problems

| Problem | Location | Planned improvement |
|---|---|---|
| Startup, menus, input, and display are combined | Main.java | Separate console responsibilities and simplify startup |
| Services depend directly on concrete file storage | UserService.java and ComplaintService.java | Introduce repository interfaces |
| Status rules can be bypassed through a public setter | ComplaintService.checkTransition() and Complaint.setStatus() | Establish a controlled path for status changes |
| Storage failures print warnings without notifying callers | FileManager.java | Propagate storage failures and report them accurately |

## Confirmed persistence concern

Feedback dates are not written by FileManager.appendFeedback().
Loading feedback constructs a new Feedback object without restoring
its original date. This needs a regression test and a correction.

## SOLID and design approach

- Apply Single Responsibility by separating unrelated responsibilities.
- Apply Dependency Inversion by making services depend on repository interfaces.
- Supply repository implementations through constructors.
- Use the Repository pattern to separate application rules from storage.
- Choose further patterns only where they solve a demonstrated problem.

## Supporting diagram

[Original class diagram](uml/class-before.md)

## Expanded baseline tests — December 1, 2026

Command: `mvn test`

Observed result: 16 tests, 0 failures, 0 errors, 0 skipped.

| Test class | Tests | Behavior checked |
|---|---:|---|
| ComplaintTest | 1 | Initial Open status |
| ComplaintServiceTest | 3 | Invalid closure and feedback restrictions |
| UserServiceTest | 8 | Registration, validation, duplicate email, login, and role restrictions |
| ComplaintWorkflowTest | 4 | Submission, invalid input, and the successful complaint lifecycle |

The successful lifecycle covers submission, assignment, progress,
resolution, owner feedback, closure, and recorded status history.

These tests establish the initial behavior baseline before refactoring.
They use substitutes for data storage and do not verify actual file
persistence. Persistence tests will accompany the storage changes.

## Storage refactoring decision

Currently, UserService and ComplaintService depend directly on FileManager.

We will introduce two focused interfaces:

- UserRepository: loads and saves users.
- ComplaintRepository: loads and saves complaints, status history,
  and feedback.

Complaint history and feedback remain grouped with complaint storage
because they support the same complaint lifecycle.

FileManager will initially implement both interfaces. Services will
receive the interface they need through their constructors.

This first step applies Dependency Inversion and Interface Segregation:
services depend on focused contracts rather than the complete FileManager.

Tests will implement these interfaces with storage in memory.
A later step will separate file storage responsibilities and improve
storage error handling.

This is a planned design, not an implemented change.

## First storage refactoring — December 1, 2026

Implemented UserRepository and ComplaintRepository interfaces.

UserService and ComplaintService now receive repository interfaces
through their constructors. FileManager implements both interfaces,
while test storage classes implement the interfaces directly.

This applies Dependency Inversion and Interface Segregation.
Constructor injection supplies the chosen storage implementation.

All 16 baseline tests passed after the changes. Rejection tests also
check that forbidden operations do not attempt to write data.

FileManager still handles all file storage. Separating its responsibilities
and improving persistence reliability remain future tasks.

## User storage extraction — December 2, 2026

Extracted user-file reading and writing into FileUserRepository.
FileManager now delegates its user operations to this class.

FileUserRepository receives a directory through its constructor.
The application uses the existing data directory, while persistence
tests use JUnit temporary directories.

This improves Single Responsibility by separating user persistence
from complaint, history, and feedback storage.

Three persistence tests verify:

- Saved user fields can be loaded by a new repository instance.
- Saving again replaces previously saved users.
- Saving an empty list clears previously saved users.

Observed result: 19 tests, 0 failures, 0 errors, 0 skipped.

The existing file format and error handling are preserved.
Storage error handling still needs improvement.

## Complaint storage extraction — December 2, 2026

Moved complaint, status history, and feedback persistence into
FileComplaintRepository. Its constructor receives the storage directory.

FileManager now initializes storage and delegates persistence to
FileUserRepository and FileComplaintRepository.

This continues the Single Responsibility refactoring while preserving
the existing file formats and behavior.

Three new temporary-file tests verify:

- Complaint details and original timestamps survive saving and loading.
- Appending history preserves earlier entries and their timestamps.
- Appending feedback preserves earlier ratings and comments.

Observed result: 22 tests, 0 failures, 0 errors, 0 skipped.

The feedback timestamp defect remains unfixed at this checkpoint.
It will be addressed separately with a regression test.

## Feedback timestamp correction — December 3, 2026

A regression test first reproduced the defect: feedback storage contained
four fields instead of five, omitting the submission timestamp.

Added a Feedback constructor that accepts the original timestamp.
FileComplaintRepository now writes that timestamp as a fifth field
and restores it when loading.

Older four-field records remain readable. Their missing timestamps
are represented as unknown and displayed as "Unknown", because the
original date cannot be recovered.

Before correction: 23 tests, 1 failure, 0 errors.
After correction: 24 tests, 0 failures, 0 errors.

The regression test protects timestamp persistence, and a compatibility
test protects loading older records.

## State-specific transition rules — December 3, 2026

Introduced ComplaintState and moved transition behavior into the
ComplaintStatus enum constants.

ComplaintService now delegates transition permission checks to the
current status instead of maintaining a large switch statement.

This is the first step toward an enum-based State implementation.
The next step will make Complaint enforce transitions itself,
replacing unrestricted status mutation.

A parameterized test checks all 36 status pairs against the original
lifecycle rules: 10 allowed transitions and 26 forbidden transitions.

Observed result: 60 tests, 0 failures, 0 errors.

## Complaint-controlled transitions — December 3, 2026

Replaced the unrestricted status setter with Complaint.transitionTo().
The complaint delegates transition permission to its current status,
rejects forbidden changes, and updates its timestamp after acceptance.

This completes the enum-based State implementation:

- Complaint is the context.
- ComplaintState defines transition behavior.
- ComplaintStatus constants provide state-specific implementations.

Enum states suit this small, fixed lifecycle and avoid six separate
state classes. Adding another state still requires updating the enum
and its transition tests.

File loading uses Complaint.fromStoredData() to reconstruct an existing
state and its original timestamps without replaying lifecycle actions.

Services no longer contain a separate transition-validation helper.
Tests now prepare resolved complaints through allowed transitions.

Four additional domain tests verify accepted transitions, rejected
transitions, null rejection, and restoration of a Closed complaint.
Rejected transitions preserve status and the update timestamp.

Observed result: 64 tests, 0 failures, 0 errors.

## Console startup separation — December 3, 2026

Moved console menus and interaction handlers from Main into
ConsoleApplication.

Main now creates storage and services, supplies the services to
ConsoleApplication through its constructor, and starts the interface.

This separates application startup from console interaction,
supporting Single Responsibility and constructor injection.

Verification:

- Clean Maven package completed successfully.
- All 64 automated tests passed.
- The packaged JAR displayed the main menu and exited through option 4.

The manual check covered startup and exit. It did not exercise every
menu action. Complaint display remains inside ConsoleApplication
and is the next extraction task.

## Complaint display extraction — December 4, 2026

Extracted complaint summary and detail formatting into ComplaintPrinter.
ConsoleApplication delegates display to this class.

Main supplies the printer through the ConsoleApplication constructor.
ComplaintPrinter receives a PrintStream, allowing tests to capture output
without replacing System.out or launching interactive menus.

This separates display formatting from menu interaction, supporting
Single Responsibility and constructor injection.

Three output tests cover:

- Complaint summary fields and formatted update date.
- Details without feedback or recorded history.
- Details containing feedback and status history.

Observed result: 67 tests, 0 failures, 0 errors.

A proposed architecture checkpoint was recorded before this extraction:
[Proposed architecture](uml/class-proposed.md).

The final architecture diagram remains a separate deliverable.

## Storage failure handling — December 4, 2026

Introduced StorageException so repositories report I/O failures
to callers instead of printing warnings and continuing.

Replaced PrintWriter with BufferedWriter so write and close failures
can propagate as exceptions. Record separators remain unchanged.

FileManager now reports initialization failures and rejects directories
where data files are expected. Initialization preserves existing files.

Main catches storage failures, reports the error, closes console input,
and exits with code 1. Normal exit returns code 0.

Verification includes:

- Eight parameterized repository read/write failure cases.
- Three storage initialization tests.
- Two application-process tests for normal exit and startup failure.

The eight repository failure tests were observed failing before
the correction and passing afterward.

Observed result: 80 tests, 0 failures, 0 errors.

Limitations: this change does not provide transactional writes,
automatic rollback, or recovery of partially written files.
Malformed record handling also remains a separate limitation.

## CI configuration — December 4, 2026

Added .github/workflows/java-ci.yml.

The workflow is configured for pushes to main, pull requests targeting
main, and manual execution.

It builds with Java 17 and runs Maven clean verify on Windows and Linux.
Test reports are uploaded for inspection. Successful Linux builds from
pushes or manual runs also upload the application JAR.

Artifacts are retained for 14 days.

At this documentation checkpoint, the configuration has been reviewed
locally. Its first GitHub-hosted execution remains to be verified.

This provides continuous integration and build-artifact distribution.
It does not deploy a running application.

## CI verification and standalone logging fix — December 5, 2026

The first GitHub Actions run succeeded on Windows and Linux.
It produced the application JAR and test-report artifacts.

Evidence:
[First successful CI run](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/47452757298)

The downloaded JAR started and exited, but running it in a fresh
directory exposed missing-log-directory warnings.

Strengthened the application startup test to require logs/app.log
and the application start and exit entries. The test failed before
the correction.

AppLogger now creates its parent directory before appending entries.
Logging failures remain nonfatal warnings.

After correction, the clean package build passed all 80 tests.

CI succeeded on Windows and Linux for commit bee8c5c:
[Verified CI run](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/47463203761).

The JAR downloaded from that run started and exited successfully
in a fresh directory without logging warnings. It created logs/app.log
containing application start and exit events.

## Final architecture documentation — December 5, 2026

Documented the implemented application and storage structure, plus
the complaint lifecycle structure, in uml/class-after.md.

The original and proposed diagrams remain available for comparison.
The final diagrams describe application code at commit bee8c5c.

Documented Repository, enum-based State, and FileManager's Facade role
in patterns-and-solid.md, including evidence, tradeoffs, and the
practical limits of SOLID application.

## Command refactoring — December 5, 2026

Introduced MenuCommand and CommandMenu to separate menu dispatch
from existing action handlers.

The main, user, and administrator menus now register callbacks.
Their existing choices and actions are preserved.
Exit and logout remain under loop control.

Added five CommandMenu tests and one application process test.
The complete Maven test run passed: 86 tests, no failures or errors.

Updated the architecture diagrams and pattern assessment.
Strategy for the existing complaint filters is the next refactoring.

## Strategy refactoring — December 5, 2026

Introduced ComplaintFilter and ComplaintFilters for the existing
status, category, and priority matching rules.

ComplaintService now applies strategies through one filtering method.
Its original filter methods remain available as delegating wrappers.

The console selects a strategy using its existing filtering choices.
No new user-facing filtering feature was introduced.

Added six tests covering matching criteria, result order, empty results,
strategy substitution, and compatibility with the original methods.

Maven clean package succeeded:
92 tests, no failures, no errors, and no skipped tests.

Updated the class diagrams and pattern assessment to include Strategy.

## Behavior diagrams and CI verification — December 5, 2026

Added a complaint lifecycle state diagram showing the ten permitted
status transitions and the initial OPEN state.

Added a submission sequence diagram showing validation, complaint
creation, storage delegation, history recording, and acknowledgement.

The sequence documentation explicitly records that complaint saving
and history appending are separate, nontransactional operations.

GitHub Actions succeeded on Ubuntu and Windows for commit 1a7850e,
producing the application JAR and both test-report artifacts.

Evidence:
[Successful cross-platform CI run](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/4752670092)

The latest local clean package build passed all 92 tests.

## Coverage and container preparation — December 6, 2026

Added JaCoCo coverage measurement, including application subprocesses.

Added a console workflow regression test covering submission, filtering,
assignment, priority changes, resolution, feedback, closure, and
persistence across an application restart.

Maven clean verify passed all 93 tests.

Measured coverage:
- Lines: 772 of 882, or 87.5%.
- Branches: 181 of 236, or 76.7%.

No application classes are explicitly excluded from the coverage report.

Added a multi-stage Dockerfile and a separate workflow for container
startup, normal exit, and data/log persistence checks.
Container verification is pending its first GitHub Actions result.

Java CI now uploads coverage reports for both Windows and Ubuntu.
The report documents selected test-first corrections without claiming
strict TDD throughout the project.

## Expanded regression tests — December 6, 2026

Added 16 service boundary cases checking that invalid or forbidden
actions preserve complaint state and do not write to storage.

Added an application-process test for rejection and closure, including
category and priority filtering and verification of persisted history.

Added three parameterized cases for generic status updates with
default or supplied history notes.

Maven clean verify passed all 113 tests, with no failures, errors,
or skipped tests.

JaCoCo measured:
- Line coverage: 91.2% (804 of 882 lines).
- Branch coverage: 83.9% (198 of 236 branches).

These additions are regression tests for existing behavior.
They are not claimed as test-first implementation.

Java CI and Docker verification succeeded for commit 8935639.
Both Ubuntu and Windows builds passed. The Docker workflow passed image
build, startup, normal exit, and persistent data/log checks.

Evidence:
- [Java CI](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/47700282819)
- [Docker verification](https://github.com/oussamaelhilali/complaint-management-refactoring/actions/runs/47700282877)

Updated the README and both report versions with the final local test
counts, measured coverage, and verified workflow results.
Earlier pending statements above describe their historical checkpoints.
Repository access and Canvas submission remain administrative tasks.