# Interview Preparation

## 1. Explain your project.
I built a console-based Online Complaint Management System in Core Java. Users can register,
log in, submit complaints with a category and priority, and track their status. Admins can log
in separately, view and filter all complaints, assign them to staff, move them through a
status workflow (Open -> Assigned -> In Progress -> Resolved -> Closed, or Rejected), add
resolution notes, and close complaints. Users can then leave feedback on resolved complaints.
Everything is persisted to plain text files, so data survives an application restart.

## 2. What problem does this project solve?
It replaces unorganized, manual complaint handling (emails, phone calls, paper registers) with
a structured system where every complaint gets a unique ID, a clear owner, a visible status,
and a traceable history - similar to how help desks and ticketing systems work in the real world.

## 3. Which Java concepts did you use?
Classes and objects, encapsulation (private fields with getters/setters), enums (for role,
status, category, priority), collections (ArrayList, and Streams for filtering/searching),
constructors, custom checked exceptions, file handling (BufferedReader/PrintWriter), date/time
handling (java.time.LocalDateTime), input validation, and role-based access control.

## 4. What classes did you create, and why?
- `model` package: `User`, `Complaint`, `StatusHistoryEntry`, `Feedback`, and the enums
  `UserRole`, `ComplaintStatus`, `ComplaintPriority`, `ComplaintCategory` - these represent the
  data.
- `service` package: `UserService` and `ComplaintService` - these hold all the business rules,
  completely separate from the console UI.
- `repository` package: `FileManager` - the only class allowed to read/write files, so file
  format details are isolated from business logic.
- `utility` package: `IdGenerator`, `ValidationUtil`, `ConsoleUtil`, `AppLogger` - small reusable
  helpers.
- `exception` package: five custom checked exceptions so every failure has a clear, specific type.
- `main` package: `Main` - the console entry point that ties everything together.

## 5. How did you generate unique complaint IDs?
`IdGenerator` keeps an `AtomicInteger` counter that starts at 1000 and is incremented for every
new complaint, producing IDs like `CMP1001`, `CMP1002`, and so on. On startup, the counter is
initialised from the highest ID already found in `complaints.dat`, so IDs stay unique even
across restarts.

## 6. How does the complaint status workflow work?
A complaint starts as `OPEN`. An admin can `ASSIGN` it to staff, move it to `IN_PROGRESS`, then
`RESOLVED` once a resolution note is added, and finally `CLOSED`. At any point before resolution
the admin can `REJECT` it instead, and a rejected complaint can also be closed. Every transition
is checked against an explicit set of allowed "next statuses" in
`ComplaintService.checkTransition()`, so, for example, you cannot jump straight from `OPEN` to
`CLOSED`.

## 7. How did you implement role-based access?
Every `User` has a `UserRole` (`USER` or `ADMIN`). The login menu is split into "User Login"
and "Admin Login", and `UserService.login()` rejects the attempt if the account's actual role
does not match the menu the person used. Once logged in, `Main` sends the user to either the
user dashboard or the admin dashboard, so each role only ever sees the actions it is allowed
to perform.

## 8. How did you store complaint data?
Using file handling: `FileManager` saves users, complaints, status history, and feedback as
pipe-delimited (`|`) lines in text files under the `data/` folder. This was the recommended
approach for this project (Core Java + file handling, no external database). It could later be
upgraded to JDBC/MySQL for real persistence.

## 9. What challenges did you face?
Keeping complaint IDs unique across restarts, designing a valid status state-machine (and
rejecting illegal jumps), restoring exact timestamps when reloading complaints from disk instead
of resetting them to "now", restricting admin-only actions, and validating all user input
without letting bad data crash the console loop.

## 10. How can this project be improved further?
By adding MySQL/JDBC for real persistent storage, a Swing or JavaFX GUI instead of the console,
email notifications when status changes, complaint escalation after an SLA deadline, an
analytics dashboard, and AI-based automatic complaint categorization.
