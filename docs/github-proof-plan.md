# Day-wise GitHub Proof-of-Work Plan

Commit your work in small, meaningful chunks instead of one giant upload. Suggested plan:

## Day 1 - Project setup and class design
- Files to commit: folder structure, `.gitignore`, `model/` package (User, Complaint, and
  all enums)
- Commit message: `"Initial project setup with folder structure and domain models"`
- Proof to capture: screenshot of the project folder structure in your IDE/file explorer

## Day 2 - User registration and login
- Files to commit: `service/UserService.java`, relevant `exception/` classes,
  `utility/ValidationUtil.java`
- Commit message: `"Add user registration and login with validation"`
- Proof to capture: console screenshot of a successful registration and login

## Day 3 - Complaint submission and ID generation
- Files to commit: `utility/IdGenerator.java`, first version of
  `service/ComplaintService.java` (submitComplaint only)
- Commit message: `"Add complaint submission with unique complaint ID generation"`
- Proof to capture: console screenshot of a submitted complaint and its generated ID

## Day 4 - Admin complaint handling
- Files to commit: assign/changePriority/startProgress methods in `ComplaintService.java`,
  admin dashboard menu in `Main.java`
- Commit message: `"Add admin dashboard: view, filter and assign complaints"`
- Proof to capture: screenshot of the admin dashboard menu and a filtered complaint list

## Day 5 - Status, priority, and resolution workflow
- Files to commit: `addResolution`, `rejectComplaint`, `closeComplaint`,
  `checkTransition` state machine
- Commit message: `"Implement full complaint status lifecycle and resolution workflow"`
- Proof to capture: console screenshot showing a complaint moving from Open to Resolved

## Day 6 - File handling and complaint history
- Files to commit: `repository/FileManager.java`, `model/StatusHistoryEntry.java`,
  `model/Feedback.java`, `utility/AppLogger.java`
- Commit message: `"Add file-based persistence, status history and feedback"`
- Proof to capture: screenshot of the generated `data/*.dat` files and `logs/app.log`

## Day 7 - Testing and bug fixes
- Files to commit: `docs/testing.md`, any bug-fix commits found while testing
- Commit message: `"Add manual test cases and fix edge-case bugs"`
- Proof to capture: screenshot(s) of test cases being run (duplicate email, invalid ID, etc.)

## Day 8 - README and GitHub documentation
- Files to commit: `README.md`, `docs/architecture.md`, `docs/interview-preparation.md`,
  screenshots
- Commit message: `"Add full README, architecture docs and interview preparation notes"`
- Proof to capture: screenshot of the rendered README on GitHub
