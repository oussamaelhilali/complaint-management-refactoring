# Testing Strategy

## Manual Test Cases

| # | Test Case | Steps | Expected Result |
|---|-----------|-------|------------------|
| 1 | Valid user registration | Register with a new name/email/password | "Registration successful!" with a new User ID (e.g. USR1002) |
| 2 | Duplicate email | Register again with the same email | "Registration failed: An account with email '...' already exists." |
| 3 | Invalid login | Login with wrong password | "Login failed: Incorrect email or password." |
| 4 | Wrong-role login | Log into User Login with an admin's email | "Login failed: This account is not registered as USER..." |
| 5 | Empty complaint title | Submit a complaint with a blank title | Re-prompted ("This field cannot be empty") until a value is given |
| 6 | Invalid complaint ID | Track status with an ID that doesn't exist | "No complaint found with ID: CMPxxxx" |
| 7 | Status update (valid) | Admin: Start Progress on an OPEN/ASSIGNED complaint | Status becomes "In Progress"; history entry added |
| 8 | Status update (invalid) | Admin: try to Close a complaint that is still OPEN | "Invalid status change: cannot move from Open to Closed." |
| 9 | Complaint filtering | Admin: Filter Complaints by Status/Category/Priority | Only matching complaints are listed |
| 10 | Complaint closure | Admin: Close a RESOLVED complaint | "Complaint ... has been closed."; status becomes Closed |
| 11 | Unauthorized admin action | Try an admin-only action while logged in as a normal user | Not reachable through the menu (user dashboard has no admin actions); enforced by UserService.login() role check at login time |
| 12 | File read/write failure | Manually make `data/` read-only, then try to register | A warning is printed ("Warning: could not save users file...") instead of the app crashing |
| 13 | Duplicate complaint handling | Submit two complaints with identical titles | Both are accepted with two different Complaint IDs (titles are not required to be unique - only the ID is) |
| 14 | Feedback submission | Give feedback on a complaint that is not yet Resolved | "Feedback can only be given once a complaint is Resolved." |
| 15 | Feedback on someone else's complaint | Log in as a different user and try to give feedback on the first user's complaint ID | "You can only give feedback on your own complaints." |
| 16 | Restart persistence | Close the app, restart it, and log in again | All users/complaints/history/feedback previously saved are still present |
| 17 | Exit safely | Choose "Exit" from the main menu | Prints a goodbye message and closes without an exception |

## Expected Result Table (quick reference)

| Action | Valid Input | Expected Console Output |
|--------|-------------|--------------------------|
| Register | Name, valid email, password >= 4 chars | `Registration successful! Your User ID is: USR100X` |
| Login | Correct email/password/role | `Login successful. Welcome, <Name>!` |
| Submit Complaint | Title >= 3 chars, Description >= 10 chars | `Complaint ID : CMP100X` + `Status : Open` |
| Assign | Valid complaint ID + staff name | `Complaint CMPxxxx assigned to <name>.` |
| Add Resolution | Valid complaint ID + note | `Resolution added. Complaint CMPxxxx marked as Resolved.` |
| Give Feedback | Rating 1-5 on a Resolved complaint | `Thank you! Your feedback has been recorded.` |
| Close | Valid complaint ID, status Resolved/Rejected | `Complaint CMPxxxx has been closed.` |

## Optional JUnit Test Ideas

If you want to add automated tests later (JUnit 5 is the standard, common choice):

- `UserServiceTest`
  - `registerUser_createsUserWithIncrementingId()`
  - `registerUser_throwsOnDuplicateEmail()`
  - `login_throwsOnWrongPassword()`
  - `login_throwsOnWrongRole()`
- `ComplaintServiceTest`
  - `submitComplaint_generatesUniqueSequentialIds()`
  - `checkTransition_rejectsInvalidStatusJump()` (e.g. OPEN -> CLOSED directly)
  - `giveFeedback_throwsIfComplaintNotResolved()`
  - `closeComplaint_throwsIfNotResolvedOrRejected()`
- `FileManagerTest`
  - `saveAndLoadUsers_roundTripsCorrectly()`
  - `saveAndLoadComplaints_preservesTimestamps()`

These are optional (per Option B scope) but are good talking points in interviews to show you understand testability.
