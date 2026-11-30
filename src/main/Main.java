package main;

import exception.*;
import model.*;
import repository.FileManager;
import service.ComplaintService;
import service.UserService;
import utility.AppLogger;
import utility.ConsoleUtil;

import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Main is the single entry point of the Online Complaint Management System.
 * It shows the console menus (main / user dashboard / admin dashboard),
 * reads and validates input, and delegates every real action to
 * UserService / ComplaintService. All expected error situations are
 * caught here and shown as friendly messages instead of crashing.
 */
public class Main {

    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm");

    private static UserService userService;
    private static ComplaintService complaintService;

    public static void main(String[] args) {
        FileManager fileManager = new FileManager();
        fileManager.initStorage();
        userService = new UserService(fileManager);
        complaintService = new ComplaintService(fileManager);

        AppLogger.log("Application started.");
        ConsoleUtil.printHeader("ONLINE COMPLAINT MANAGEMENT SYSTEM");

        boolean running = true;
        while (running) {
            System.out.println();
            System.out.println("1. Register (New User)");
            System.out.println("2. User Login");
            System.out.println("3. Admin Login");
            System.out.println("4. Exit");
            int choice = ConsoleUtil.readInt("Enter your choice: ");

            switch (choice) {
                case 1:
                    handleRegister();
                    break;
                case 2:
                    handleLogin(UserRole.USER);
                    break;
                case 3:
                    handleLogin(UserRole.ADMIN);
                    break;
                case 4:
                    running = false;
                    System.out.println("Thank you for using the Complaint Management System. Goodbye!");
                    AppLogger.log("Application exited safely.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 4.");
            }
        }
        ConsoleUtil.closeScanner();
    }

    // ---------------------------------------------------------------
    // REGISTRATION / LOGIN
    // ---------------------------------------------------------------

    private static void handleRegister() {
        ConsoleUtil.printHeader("USER REGISTRATION");
        String name = ConsoleUtil.readNonEmptyLine("Full Name: ");
        String email = ConsoleUtil.readNonEmptyLine("Email: ");
        String password = ConsoleUtil.readNonEmptyLine("Password (min 4 characters): ");
        try {
            User user = userService.registerUser(name, email, password);
            System.out.println("Registration successful! Your User ID is: " + user.getUserId());
            System.out.println("You can now log in using the 'User Login' menu option.");
        } catch (InvalidInputException | DuplicateUserException e) {
            System.out.println("Registration failed: " + e.getMessage());
        }
    }

    private static void handleLogin(UserRole role) {
        ConsoleUtil.printHeader((role == UserRole.ADMIN ? "ADMIN" : "USER") + " LOGIN");
        String email = ConsoleUtil.readNonEmptyLine("Email: ");
        String password = ConsoleUtil.readNonEmptyLine("Password: ");
        try {
            User user = userService.login(email, password, role);
            System.out.println("Login successful. Welcome, " + user.getName() + "!");
            if (role == UserRole.ADMIN) {
                adminDashboard(user);
            } else {
                userDashboard(user);
            }
        } catch (InvalidCredentialsException e) {
            System.out.println("Login failed: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // USER DASHBOARD
    // ---------------------------------------------------------------

    private static void userDashboard(User user) {
        boolean loggedIn = true;
        while (loggedIn) {
            ConsoleUtil.printHeader("USER DASHBOARD - " + user.getName());
            System.out.println("1. Submit New Complaint");
            System.out.println("2. View My Complaints");
            System.out.println("3. Track Complaint Status");
            System.out.println("4. Give Feedback on a Resolved Complaint");
            System.out.println("5. Logout");
            int choice = ConsoleUtil.readInt("Enter your choice: ");

            switch (choice) {
                case 1: submitComplaint(user); break;
                case 2: viewMyComplaints(user); break;
                case 3: trackComplaintStatus(); break;
                case 4: giveFeedback(user); break;
                case 5:
                    loggedIn = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 5.");
            }
        }
    }

    private static void submitComplaint(User user) {
        ConsoleUtil.printHeader("SUBMIT NEW COMPLAINT");
        String title = ConsoleUtil.readNonEmptyLine("Complaint Title: ");
        String description = ConsoleUtil.readNonEmptyLine("Complaint Description: ");
        ComplaintCategory category = chooseCategory();
        if (category == null) return;
        ComplaintPriority priority = choosePriority();
        if (priority == null) return;

        try {
            Complaint c = complaintService.submitComplaint(user.getUserId(), title, description, category, priority);
            ConsoleUtil.printLine();
            System.out.println("COMPLAINT ACKNOWLEDGEMENT");
            System.out.println("Your complaint has been registered successfully.");
            System.out.println("Complaint ID : " + c.getComplaintId());
            System.out.println("Status       : " + c.getStatus().display());
            System.out.println("Please keep this Complaint ID safe to track its status later.");
            ConsoleUtil.printLine();
        } catch (InvalidInputException e) {
            System.out.println("Could not submit complaint: " + e.getMessage());
        }
    }

    private static void viewMyComplaints(User user) {
        ConsoleUtil.printHeader("MY COMPLAINTS");
        List<Complaint> list = complaintService.listByUser(user.getUserId());
        if (list.isEmpty()) {
            System.out.println("You have not submitted any complaints yet.");
            return;
        }
        for (Complaint c : list) {
            printComplaintSummary(c);
        }
    }

    private static void trackComplaintStatus() {
        ConsoleUtil.printHeader("TRACK COMPLAINT STATUS");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        try {
            Complaint c = complaintService.requireById(id);
            printComplaintDetails(c);
        } catch (ComplaintNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private static void giveFeedback(User user) {
        ConsoleUtil.printHeader("GIVE FEEDBACK");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        int rating = ConsoleUtil.readInt("Rating (1 to 5): ");
        String comment = ConsoleUtil.readNonEmptyLine("Comment: ");
        try {
            complaintService.giveFeedback(id, user.getUserId(), rating, comment);
            System.out.println("Thank you! Your feedback has been recorded.");
        } catch (ComplaintNotFoundException | InvalidInputException | UnauthorizedActionException e) {
            System.out.println("Could not save feedback: " + e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // ADMIN DASHBOARD
    // ---------------------------------------------------------------

    private static void adminDashboard(User admin) {
        boolean loggedIn = true;
        while (loggedIn) {
            ConsoleUtil.printHeader("ADMIN DASHBOARD - " + admin.getName());
            System.out.println("1. View All Complaints");
            System.out.println("2. Filter Complaints (Status / Category / Priority)");
            System.out.println("3. Assign Complaint");
            System.out.println("4. Change Priority");
            System.out.println("5. Start Progress on a Complaint");
            System.out.println("6. Add Resolution Note");
            System.out.println("7. Reject Complaint");
            System.out.println("8. Close Complaint");
            System.out.println("9. View Complaint History & Feedback");
            System.out.println("10. Logout");
            int choice = ConsoleUtil.readInt("Enter your choice: ");

            switch (choice) {
                case 1: viewAllComplaints(); break;
                case 2: filterComplaints(); break;
                case 3: assignComplaint(); break;
                case 4: changePriority(); break;
                case 5: startProgress(); break;
                case 6: addResolution(); break;
                case 7: rejectComplaint(); break;
                case 8: closeComplaint(); break;
                case 9: viewHistory(); break;
                case 10:
                    loggedIn = false;
                    System.out.println("Logged out successfully.");
                    break;
                default:
                    System.out.println("Invalid choice. Please enter a number between 1 and 10.");
            }
        }
    }

    private static void viewAllComplaints() {
        ConsoleUtil.printHeader("ALL COMPLAINTS");
        List<Complaint> list = complaintService.listAll();
        if (list.isEmpty()) {
            System.out.println("No complaints have been submitted yet.");
            return;
        }
        for (Complaint c : list) {
            printComplaintSummary(c);
        }
    }

    private static void filterComplaints() {
        ConsoleUtil.printHeader("FILTER COMPLAINTS");
        System.out.println("1. Filter by Status");
        System.out.println("2. Filter by Category");
        System.out.println("3. Filter by Priority");
        int choice = ConsoleUtil.readInt("Enter your choice: ");
        List<Complaint> result;
        switch (choice) {
            case 1:
                ComplaintStatus status = chooseStatus();
                if (status == null) return;
                result = complaintService.filterByStatus(status);
                break;
            case 2:
                ComplaintCategory category = chooseCategory();
                if (category == null) return;
                result = complaintService.filterByCategory(category);
                break;
            case 3:
                ComplaintPriority priority = choosePriority();
                if (priority == null) return;
                result = complaintService.filterByPriority(priority);
                break;
            default:
                System.out.println("Invalid choice.");
                return;
        }
        if (result.isEmpty()) {
            System.out.println("No matching complaints found.");
        } else {
            for (Complaint c : result) printComplaintSummary(c);
        }
    }

    private static void assignComplaint() {
        ConsoleUtil.printHeader("ASSIGN COMPLAINT");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        String person = ConsoleUtil.readNonEmptyLine("Assign to (staff name): ");
        try {
            complaintService.assignComplaint(id, person);
            System.out.println("Complaint " + id + " assigned to " + person + ".");
        } catch (ComplaintNotFoundException | InvalidInputException | UnauthorizedActionException e) {
            System.out.println("Could not assign complaint: " + e.getMessage());
        }
    }

    private static void changePriority() {
        ConsoleUtil.printHeader("CHANGE PRIORITY");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        ComplaintPriority priority = choosePriority();
        if (priority == null) return;
        try {
            complaintService.changePriority(id, priority);
            System.out.println("Priority updated successfully.");
        } catch (ComplaintNotFoundException | UnauthorizedActionException e) {
            System.out.println("Could not change priority: " + e.getMessage());
        }
    }

    private static void startProgress() {
        ConsoleUtil.printHeader("START PROGRESS");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        try {
            complaintService.startProgress(id);
            System.out.println("Complaint " + id + " is now In Progress.");
        } catch (ComplaintNotFoundException | UnauthorizedActionException e) {
            System.out.println("Could not update status: " + e.getMessage());
        }
    }

    private static void addResolution() {
        ConsoleUtil.printHeader("ADD RESOLUTION NOTE");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        String resolution = ConsoleUtil.readNonEmptyLine("Resolution Note: ");
        try {
            complaintService.addResolution(id, resolution);
            System.out.println("Resolution added. Complaint " + id + " marked as Resolved.");
        } catch (ComplaintNotFoundException | InvalidInputException | UnauthorizedActionException e) {
            System.out.println("Could not add resolution: " + e.getMessage());
        }
    }

    private static void rejectComplaint() {
        ConsoleUtil.printHeader("REJECT COMPLAINT");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        String reason = ConsoleUtil.readNonEmptyLine("Reason for rejection: ");
        try {
            complaintService.rejectComplaint(id, reason);
            System.out.println("Complaint " + id + " has been rejected.");
        } catch (ComplaintNotFoundException | InvalidInputException | UnauthorizedActionException e) {
            System.out.println("Could not reject complaint: " + e.getMessage());
        }
    }

    private static void closeComplaint() {
        ConsoleUtil.printHeader("CLOSE COMPLAINT");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        try {
            complaintService.closeComplaint(id);
            System.out.println("Complaint " + id + " has been closed.");
        } catch (ComplaintNotFoundException | UnauthorizedActionException e) {
            System.out.println("Could not close complaint: " + e.getMessage());
        }
    }

    private static void viewHistory() {
        ConsoleUtil.printHeader("COMPLAINT HISTORY & FEEDBACK");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        try {
            Complaint c = complaintService.requireById(id);
            printComplaintDetails(c);
        } catch (ComplaintNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    // ---------------------------------------------------------------
    // SMALL MENU HELPERS (kept private to Main so services stay UI-free)
    // ---------------------------------------------------------------

    private static ComplaintCategory chooseCategory() {
        System.out.println("Select Category:");
        ComplaintCategory[] values = ComplaintCategory.values();
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + ". " + values[i].display());
        }
        int choice = ConsoleUtil.readInt("Enter choice: ");
        if (choice < 1 || choice > values.length) {
            System.out.println("Invalid category choice. Action cancelled.");
            return null;
        }
        return values[choice - 1];
    }

    private static ComplaintPriority choosePriority() {
        System.out.println("Select Priority:");
        ComplaintPriority[] values = ComplaintPriority.values();
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + ". " + values[i].display());
        }
        int choice = ConsoleUtil.readInt("Enter choice: ");
        if (choice < 1 || choice > values.length) {
            System.out.println("Invalid priority choice. Action cancelled.");
            return null;
        }
        return values[choice - 1];
    }

    private static ComplaintStatus chooseStatus() {
        System.out.println("Select Status:");
        ComplaintStatus[] values = ComplaintStatus.values();
        for (int i = 0; i < values.length; i++) {
            System.out.println((i + 1) + ". " + values[i].display());
        }
        int choice = ConsoleUtil.readInt("Enter choice: ");
        if (choice < 1 || choice > values.length) {
            System.out.println("Invalid status choice. Action cancelled.");
            return null;
        }
        return values[choice - 1];
    }

    private static void printComplaintSummary(Complaint c) {
        System.out.println(c.getComplaintId() + " | " + c.getTitle()
                + " | " + c.getCategory().display() + " | " + c.getPriority().display()
                + " | " + c.getStatus().display() + " | Updated: " + c.getUpdatedDate().format(DATE_FORMAT));
    }

    private static void printComplaintDetails(Complaint c) {
        ConsoleUtil.printLine();
        System.out.println("Complaint ID   : " + c.getComplaintId());
        System.out.println("Raised By      : " + c.getUserId());
        System.out.println("Title          : " + c.getTitle());
        System.out.println("Description    : " + c.getDescription());
        System.out.println("Category       : " + c.getCategory().display());
        System.out.println("Priority       : " + c.getPriority().display());
        System.out.println("Status         : " + c.getStatus().display());
        System.out.println("Created On     : " + c.getCreatedDate().format(DATE_FORMAT));
        System.out.println("Last Updated   : " + c.getUpdatedDate().format(DATE_FORMAT));
        System.out.println("Assigned To    : " + c.getAssignedPerson());
        System.out.println("Resolution     : " + c.getResolution());
        if (c.getFeedback() != null) {
            System.out.println("Feedback       : " + c.getFeedback());
        }
        System.out.println("Status History :");
        if (c.getStatusHistory().isEmpty()) {
            System.out.println("   (no history recorded)");
        } else {
            for (StatusHistoryEntry entry : c.getStatusHistory()) {
                System.out.println("   " + entry);
            }
        }
        ConsoleUtil.printLine();
    }
}
