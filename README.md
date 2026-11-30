# Online Complaint Management System (Java)

A console-based complaint management system built in **Core Java**, demonstrating
Object-Oriented Programming, Collections, file handling, role-based access control,
and a full complaint life cycle - built as a placement-ready, GitHub-ready student project.

---

## Table of Contents
1. [Project Overview](#project-overview)
2. [Problem Statement](#problem-statement)
3. [Industry Relevance](#industry-relevance)
4. [Tech Stack Options Considered](#tech-stack-options-considered)
5. [Java Concepts Used](#java-concepts-used)
6. [Features](#features)
7. [Complaint Lifecycle](#complaint-lifecycle)
8. [Architecture](#architecture)
9. [Folder Structure](#folder-structure)
10. [How to Run](#how-to-run)
11. [Sample Menus & Output](#sample-menus--output)
12. [Common Error Solutions](#common-error-solutions)
13. [Virtual Simulation Walkthrough](#virtual-simulation-walkthrough)
14. [Testing](#testing)
15. [GitHub Strategy](#github-strategy)
16. [Screenshots](#screenshots)
17. [Limitations](#limitations)
18. [Future Improvements](#future-improvements)
19. [Learning Outcomes](#learning-outcomes)
20. [Interview Preparation](#interview-preparation)
21. [Author](#author)

---

## Project Overview

**Simple explanation:** Imagine a suggestion/complaint box, but digital. A user types up a
problem, the system hands them a receipt (a Complaint ID), and an admin picks it up, works on
it, and closes it out - with a paper trail the whole way.

**Technical explanation:** This is a layered, console-driven Java application. Users and
admins are both `User` objects distinguished by a `UserRole` enum. Complaints are `Complaint`
objects that move through a validated state machine (`ComplaintStatus`). All business rules
live in a `service` layer, all file I/O lives in a `repository` layer, and `Main.java` is a
thin console UI on top - a simplified version of the layering used in real backend systems.

Why this is a strong Java OOP project: it exercises classes/objects, encapsulation, enums,
collections, custom exceptions, file handling, and role-based access control - all the
fundamentals interviewers look for - while staying small enough to fully explain in an
interview.

## Problem Statement

Manual complaint handling (phone calls, emails, paper registers, verbal follow-ups) is slow,
easy to lose track of, and hard to hold anyone accountable for. There is no single place to
check "what is the status of my complaint?" This project solves that by giving every complaint
a unique, trackable ID and a visible, auditable status.

Similar systems are used by:
- Companies (customer support ticketing)
- Colleges/universities (student grievance portals)
- Housing societies (maintenance requests)
- Government departments (public grievance redressal)
- Customer service teams (call center ticketing)

**Workflow:**
```
User Registration/Login
        v
Complaint Submission
        v
Complaint ID Generation
        v
Category and Priority Assignment
        v
Admin Review
        v
Status Update
        v
Resolution
        v
Feedback and Complaint Closure
```

## Industry Relevance

| Sector | How a system like this is used |
|--------|----------------------------------|
| Customer support | Ticketing, SLA tracking, agent assignment |
| Colleges/universities | Student grievance and facility complaint portals |
| Housing societies | Maintenance and facility issue tracking |
| Government grievance portals | Public complaint registration and redressal tracking |
| Telecom companies | Service outage/billing complaint tracking |
| Banking | Dispute and service-request tracking |
| IT service desks | Incident/ticket tracking (ITSM-style workflow) |
| HR / employee support | Internal grievance handling |

**Why Java, even in today's AI-driven era:** Java remains dominant in enterprise backend
systems and REST APIs, has mature database/cloud integration (JDBC, Spring, cloud SDKs), and
can sit comfortably alongside AI services (e.g. an AI model auto-categorizing a complaint) while
still needing the same reliable workflow, authentication, storage and reporting foundations
this project demonstrates.

## Tech Stack Options Considered

| Option | Stack | Difficulty | Expected Output |
|--------|-------|------------|------------------|
| A - Easy | Core Java, console app, `ArrayList`, in-memory only (no persistence) | Beginner | Works only during a single run; data lost on exit |
| **B - Recommended (used here)** | Core Java, OOP, Collections, **file handling**, user/admin roles, complaint history, status tracking | Intermediate | Fully working console app with data that survives a restart |
| C - Advanced | Java, JDBC, MySQL, Swing/JavaFX, admin dashboard, email notifications, reporting | Advanced | GUI desktop app backed by a real database |

**This project implements Option B**, as recommended for students: it is realistic enough to
show real engineering (persistence, validation, role-based access, a life-cycle state
machine) without requiring a database server or GUI framework to be installed.

## Java Concepts Used

| Concept | Where it's used | Purpose |
|---------|-------------------|---------|
| Classes & Objects | `model` package | Represent users, complaints, history, feedback |
| Encapsulation | All model classes | Private fields + public getters/setters protect internal state |
| Enums | `UserRole`, `ComplaintStatus`, `ComplaintPriority`, `ComplaintCategory` | Type-safe, fixed sets of values instead of error-prone Strings |
| Collections (`ArrayList`, Streams) | `service` package | Store and query users/complaints in memory |
| Constructors | Every model class | Guarantee objects are created in a valid state |
| Methods | Everywhere | Encapsulate behaviour (submit, assign, resolve, close...) |
| Exception Handling | `exception` package + try/catch in `Main` | Turn expected failures into clear messages, not crashes |
| File Handling | `repository/FileManager.java` | Persist users/complaints/history/feedback as text files |
| Date & Time Handling | `java.time.LocalDateTime` in `Complaint`, `StatusHistoryEntry`, `Feedback` | Track created/updated/changed timestamps |
| Input Validation | `utility/ValidationUtil.java` | Reject empty/malformed input before it reaches business logic |
| Role-based Access | `UserRole` + login checks in `UserService` | Separates what a User vs an Admin is allowed to do |

(JDBC is intentionally **not** used - it belongs to Option C, the Advanced tier, which this
project does not implement.)

## Features

**Mandatory** (all implemented):
user registration - user login - admin login - register complaint - generate unique complaint
ID - assign category - assign priority - view complaint details - track status - update
complaint status - add resolution note - close complaint - exit safely.

**Recommended** (all implemented):
- Complaint statuses: `Open`, `Assigned`, `In Progress`, `Resolved`, `Closed`, `Rejected`
- Priorities: `Low`, `Medium`, `High`, `Critical`
- Categories: `Technical`, `Billing`, `Service`, `Product`, `Infrastructure`, `Other`
- Complaint history (every status change is timestamped and kept)
- Search by complaint ID
- Filter by status / category / priority
- File-based data persistence (survives restarts)
- User feedback (rating + comment on a resolved complaint)

**Optional / not implemented** (left for future upgrades - see [Future Improvements](#future-improvements)):
JDBC/MySQL, Swing/JavaFX GUI, email notifications, complaint escalation, analytics dashboard,
SLA tracking, AI-based complaint categorization. These belong to Option C (Advanced) and are
intentionally out of scope for Option B.

### How each mandatory feature works
- **Register/Login:** `UserService` validates input, checks for duplicate emails, and matches
  email+password+role on login.
- **Register complaint / generate ID:** `ComplaintService.submitComplaint()` validates the
  title/description and calls `IdGenerator.nextComplaintId()` for a fresh `CMPxxxx` ID.
- **Assign category & priority:** chosen by the user from a numbered menu at submission time.
- **View / track status:** `Main` prints the full complaint record, including its status
  history, by complaint ID.
- **Update status / resolution / close:** admin-only dashboard actions in `ComplaintService`,
  each validated against the life-cycle state machine.
- **Exit safely:** every change is saved to disk immediately (not just on exit), so choosing
  "Exit" never risks losing data; the Scanner is closed cleanly.

## Complaint Lifecycle

```
   OPEN
     |
     |------------------------+
     v                        v
  ASSIGNED                REJECTED
     |                        |
     v                        |
 IN_PROGRESS                  |
     |                        |
     v                        |
  RESOLVED                    |
     |                        |
     +------------+-----------+
                  v
               CLOSED
```
See `docs/architecture.md` for the full text-based architecture diagram, class relationships,
and data-flow diagram.

## Architecture

```
Main.java (console UI)
   |
   +--> UserService        --> FileManager --> data/users.dat
   +--> ComplaintService   --> FileManager --> data/complaints.dat
                                            --> data/status_history.dat
                                            --> data/feedback.dat
```
Full diagrams: [`docs/architecture.md`](docs/architecture.md)

## Folder Structure

```
Online-Complaint-Management-System-Java/
│
├── src/
│   ├── model/       User, Complaint, StatusHistoryEntry, Feedback, and all enums
│   ├── service/     UserService, ComplaintService (business logic)
│   ├── repository/  FileManager (all file I/O)
│   ├── utility/      IdGenerator, ValidationUtil, ConsoleUtil, AppLogger
│   ├── exception/    Custom checked exceptions
│   └── main/          Main.java (entry point / console menus)
├── data/              Generated .dat files (users, complaints, history, feedback)
├── logs/              app.log - timestamped audit trail of key events
├── outputs/           Sample simulation transcript + sample data snapshot
├── screenshots/       Put your screenshots here (see docs/screenshots-checklist.md)
├── docs/              architecture.md, testing.md, interview-preparation.md, etc.
├── README.md
├── .gitignore
└── pom.xml            optional - only needed if you prefer building with Maven
```

## How to Run

### A. Command Line (no IDE needed)
```bash
# From the project root folder:
mkdir -p bin
javac -d bin -sourcepath src src/main/Main.java
java -cp bin main.Main
```

### B. IntelliJ IDEA
1. `File -> New -> Project from Existing Sources...` and select this project folder.
2. When asked, choose **"Create project from existing sources"** (not Maven, unless you want
   to use the provided `pom.xml`).
3. Right-click the `src` folder -> `Mark Directory as` -> `Sources Root`.
4. Locate `src/main/Main.java`, right-click it, and choose **Run 'Main.main()'**.
5. IntelliJ runs the app with its working directory set to the project root, so the `data/`
   and `logs/` folders will be created/used correctly.

### C. Eclipse
1. `File -> New -> Java Project`. Name it (e.g. `OnlineComplaintManagementSystem`) and click
   **Finish** (untick "Use default location" only if you want to point it at this exact folder).
2. Right-click the new project -> `Import -> General -> File System`, and import everything
   from this project's `src/` folder into the project's `src` folder (or simply copy the
   `model`, `service`, `repository`, `utility`, `exception`, and `main` folders into the
   project's existing `src` folder using your file explorer, then press F5 in Eclipse to
   refresh).
3. Also copy the `data/`, `logs/`, `outputs/`, `docs/` folders into the Eclipse project's root
   folder (next to `src`) so file paths like `data/users.dat` resolve correctly at runtime.
4. In the Package Explorer, expand `src/main`, right-click `Main.java`, and choose
   **Run As -> Java Application**.
5. Eclipse's console panel becomes the interactive menu - type your menu choices there.

## Sample Menus & Output

### Main Menu
```
1. Register (New User)
2. User Login
3. Admin Login
4. Exit
Enter your choice:
```

### User Dashboard
```
1. Submit New Complaint
2. View My Complaints
3. Track Complaint Status
4. Give Feedback on a Resolved Complaint
5. Logout
```

### Admin Dashboard
```
1. View All Complaints
2. Filter Complaints (Status / Category / Priority)
3. Assign Complaint
4. Change Priority
5. Start Progress on a Complaint
6. Add Resolution Note
7. Reject Complaint
8. Close Complaint
9. View Complaint History & Feedback
10. Logout
```

### Sample Complaint Acknowledgement Output
```
------------------------------------------------------------
COMPLAINT ACKNOWLEDGEMENT
Your complaint has been registered successfully.
Complaint ID : CMP1001
Status       : Open
Please keep this Complaint ID safe to track its status later.
------------------------------------------------------------
```

### Sample Full Complaint Detail Output (after resolution + feedback)
```
------------------------------------------------------------
Complaint ID   : CMP1001
Raised By      : USR1002
Title          : WiFi not working in hostel block C
Description    : The WiFi router in hostel block C has been down since yesterday evening...
Category       : Technical
Priority       : High
Status         : Resolved
Created On     : 18-07-2026 06:58
Last Updated   : 18-07-2026 06:58
Assigned To    : Rajesh Kumar - Network Team
Resolution     : Restarted the router and replaced a faulty network cable...
Feedback       : Rating: 5/5, Comment: Issue was fixed quickly...
Status History :
   [2026-07-18T06:58:15...] Open - Complaint submitted by user.
   [2026-07-18T06:58:15...] Assigned - Assigned to Rajesh Kumar - Network Team.
   [2026-07-18T06:58:15...] In Progress - Work started on the complaint.
   [2026-07-18T06:58:15...] Resolved - Resolution added: Restarted the router...
------------------------------------------------------------
```
The full, real captured transcript of an end-to-end run is saved at
[`outputs/sample_simulation_transcript.txt`](outputs/sample_simulation_transcript.txt), and the
resulting data files are saved at `outputs/sample-data-snapshot/` for reference.

## Common Error Solutions

| Problem | Cause | Solution |
|---------|-------|----------|
| `javac` / `java` not recognized | JDK not installed or not on PATH | Install a JDK (17+ recommended) and ensure `bin` folder is on your PATH |
| `error: package model does not exist` | Compiled from the wrong folder | Always compile from the project root using `-sourcepath src`, or mark `src` as Sources Root in your IDE |
| `NoClassDefFoundError: main/Main` | Ran `java` from the wrong folder, or `bin` not on classpath | Run `java -cp bin main.Main` from the project root |
| Data doesn't persist between runs | App run from a different working directory each time | Always run from the project root so it finds the same `data/` folder each time |
| "Warning: could not save users file..." | `data/` folder missing or not writable | Make sure `data/` exists and is writable (delete any read-only flag) |
| Login says wrong role | Logged into the wrong menu (User vs Admin) | Use "Admin Login" for the admin account and "User Login" for normal accounts |
| Menu seems to skip a step | An earlier prompt received a non-numeric value on a numeric menu | Enter a number for menu choices; text entered where a number is expected is treated as "Invalid choice" and the next prompt reads the following line |

## Virtual Simulation Walkthrough

Follow this exact sequence to simulate a real complaint end-to-end (matches
`outputs/sample_simulation_transcript.txt`):

1. **Register:** name `Asha Verma`, email `asha.verma@example.com`, password `pass123`
2. **User Login** with the same email/password
3. **Submit New Complaint:** title `WiFi not working in hostel block C`, a description of at
   least 10 characters, category `Technical`, priority `High` -> note the returned Complaint ID
   (e.g. `CMP1001`)
4. **Logout**, then **Admin Login** with `admin@system.com` / `Admin@123` (this default admin
   account is auto-created the very first time the app runs)
5. **Assign Complaint** -> enter the complaint ID and a staff name
6. **Start Progress** -> enter the complaint ID
7. **Add Resolution Note** -> enter the complaint ID and a resolution message
8. **Logout**, then **User Login** again as Asha
9. **Give Feedback** -> enter the complaint ID, a rating (1-5), and a comment
10. **Logout**, then **Admin Login** again
11. **Close Complaint** -> enter the complaint ID
12. **Exit**

**What to capture as screenshots/console outputs while doing this:** see
[`docs/screenshots-checklist.md`](docs/screenshots-checklist.md).

**Data files to include on GitHub:** the sample snapshot under `outputs/sample-data-snapshot/`
(safe, non-sensitive demo data only - see [GitHub Strategy](#github-strategy)).

## Testing

Full manual test cases and expected results, plus optional JUnit ideas, are in
[`docs/testing.md`](docs/testing.md).

## GitHub Strategy

- **Suggested repository name:** `online-complaint-management-system-java`
- **Suggested description:** "A console-based Online Complaint Management System in Core Java
  demonstrating OOP, collections, file handling, role-based access, and a full complaint
  life cycle."
- **Suggested tags/topics:** `java`, `oop`, `console-application`, `file-handling`,
  `complaint-management`, `student-project`, `java-collections`, `enums`
- **Commit strategy:** commit in small, logical steps (see the day-wise plan in
  [`docs/github-proof-plan.md`](docs/github-proof-plan.md)) rather than one single upload -
  this shows a real, incremental development history.
- **Do not upload real user passwords or personal data** - only the sample/demo data provided
  in `outputs/sample-data-snapshot/` (or your own clearly-fake test data).
- **Do not upload unnecessary IDE files** - `.gitignore` already excludes `bin/`, `.idea/`,
  `.classpath`, `.project`, `target/`, etc.
- Keep `data/*.dat` and `logs/*.log` out of the main repository history (also excluded by
  `.gitignore`) so the live `data/` folder always starts empty for anyone who clones the repo.

## Screenshots

See [`docs/screenshots-checklist.md`](docs/screenshots-checklist.md) for exactly what to
capture, and place the image files in the `screenshots/` folder.

## Limitations

- Passwords are stored as plain text in `data/users.dat` (acceptable for a student/learning
  project, but never do this in a real production system).
- Single-user console access only - no concurrent multi-user network access (this is an
  Option B console app, not a client-server system).
- No database - uses flat text files, so it will not scale to large data volumes.
- No GUI - console-only interface.

## Future Improvements

- Replace file storage with JDBC + MySQL for real relational persistence (Option C).
- Add a Swing or JavaFX GUI instead of the console.
- Add email notifications when a complaint's status changes.
- Add complaint escalation after an SLA deadline is missed.
- Add an analytics dashboard (complaints by category/priority/resolution time).
- Add AI-based automatic complaint categorization.

## Learning Outcomes

Building this project reinforces: designing a clean layered architecture (model / service /
repository / UI), enforcing a valid state machine, working with Java's Collections and
Streams, custom exception design, file-based persistence, and writing beginner-friendly,
well-commented, and testable code - all directly relevant to Java Developer, Backend
Developer, Software Engineer, and Application Developer roles.

## Interview Preparation

10 predicted interview questions with strong answers (including "Explain your project") are in
[`docs/interview-preparation.md`](docs/interview-preparation.md).

## Author
**Name:** *Shravani Margal*
**Course:** *Electronic & Telecommunication engineering*
**GitHub:** https://github.com/shravani358/To-Do-List-Manager-Local-Storage
**LinkedIn:** *https://www.linkedin.com/in/shravani-margal-80a520316?utm_source=share_via&utm_content=profile&utm_medium=member_android*

Project submitted as a Java course project and portfolio proof of work.

**Project:** Online Complaint Management System (Java)
```
