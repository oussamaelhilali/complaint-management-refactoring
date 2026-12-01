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

## Next steps

Expand the baseline tests for registration, login, complaint submission,
and the successful complaint lifecycle before changing the architecture.