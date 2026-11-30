# Project Architecture

## 1. Text-based Architecture Diagram

```
                        +-----------------------------+
                        |          main/Main.java      |
                        |  (Console menus, dashboards, |
                        |   input & error handling)    |
                        +---------------+---------------+
                                        |
                +-----------------------+------------------------+
                |                                                 |
     +----------v-----------+                       +-------------v------------+
     |  service/UserService  |                       | service/ComplaintService |
     |  - registerUser        |                       |  - submitComplaint       |
     |  - login                |                       |  - assign / changePriority|
     |  - findByEmail / Id     |                       |  - startProgress          |
     +----------+-----------+                       |  - addResolution          |
                |                                    |  - rejectComplaint        |
                |                                    |  - closeComplaint         |
                |                                    |  - updateStatus           |
                |                                    |  - search / filter        |
                |                                    |  - giveFeedback           |
                |                                    +-------------+------------+
                |                                                  |
                +-----------------------+------------------------+
                                        |
                         +--------------v---------------+
                         |     repository/FileManager     |
                         |  (only class that touches the  |
                         |   file system - reads/writes)  |
                         +--------------+---------------+
                                        |
                     +------------------+-------------------+
                     |                  |                    |
              data/users.dat   data/complaints.dat   data/status_history.dat
                                                       data/feedback.dat
```

Supporting packages used throughout the layers above:

```
model/       -> User, Complaint, UserRole, ComplaintStatus,
                ComplaintPriority, ComplaintCategory,
                StatusHistoryEntry, Feedback
utility/     -> IdGenerator, ValidationUtil, ConsoleUtil, AppLogger
exception/   -> DuplicateUserException, InvalidCredentialsException,
                ComplaintNotFoundException, InvalidInputException,
                UnauthorizedActionException
```

## 2. Class Relationship (simplified)

```
User "1" ----------- "0..*" Complaint      (a user raises many complaints)
Complaint "1" ------ "0..*" StatusHistoryEntry  (a complaint has many history entries)
Complaint "1" ------ "0..1" Feedback        (a complaint has at most one feedback)

Complaint --uses--> ComplaintCategory (enum)
Complaint --uses--> ComplaintPriority (enum)
Complaint --uses--> ComplaintStatus   (enum)
User      --uses--> UserRole          (enum)

UserService       --depends on--> FileManager, User, UserRole
ComplaintService  --depends on--> FileManager, Complaint, StatusHistoryEntry, Feedback
Main              --depends on--> UserService, ComplaintService (never touches FileManager directly)
```

## 3. Complaint Lifecycle

```
   OPEN
     |
     |--------------------------+
     v                          v
  ASSIGNED                 REJECTED
     |                          |
     v                          |
 IN_PROGRESS                    |
     |                          |
     v                          |
  RESOLVED                      |
     |                          |
     +------------+-------------+
                  v
               CLOSED
```

Rules enforced in `ComplaintService.checkTransition()`:
- OPEN -> ASSIGNED, IN_PROGRESS, or REJECTED
- ASSIGNED -> IN_PROGRESS, RESOLVED, or REJECTED
- IN_PROGRESS -> RESOLVED or REJECTED
- RESOLVED -> CLOSED
- REJECTED -> CLOSED
- CLOSED -> no further changes allowed

## 4. Data Flow (a single complaint's journey)

```
User submits complaint
        |
        v
Main.submitComplaint() -> ComplaintService.submitComplaint()
        |                        |
        |                        +--> IdGenerator.nextComplaintId() (unique ID)
        |                        +--> new Complaint(...) added to in-memory list
        |                        +--> FileManager.saveComplaints() (persists to complaints.dat)
        |                        +--> FileManager.appendStatusHistory() (OPEN entry)
        v
Complaint ID shown to user (acknowledgement)
        |
        v
Admin assigns / progresses / resolves / rejects
        |     (each action re-validates the transition, updates the
        |      in-memory object, re-saves complaints.dat, and appends
        |      one line to status_history.dat + logs/app.log)
        v
User gives feedback (once RESOLVED) -> feedback.dat
        |
        v
Admin closes complaint -> status = CLOSED, final history entry written
```
