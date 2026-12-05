package console;
import java.util.List;

import exception.ComplaintNotFoundException;
import exception.DuplicateUserException;
import exception.InvalidCredentialsException;
import exception.InvalidInputException;
import exception.UnauthorizedActionException;
import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.User;
import model.UserRole;
import service.ComplaintService;
import service.UserService;
import service.filter.ComplaintFilter;
import service.filter.ComplaintFilters;
import utility.AppLogger;
import utility.ConsoleUtil;

/**
 * Handles console menus and user interaction.
 * Application services are supplied through the constructor.
 */
public class ConsoleApplication {

    private final UserService userService;
    private final ComplaintService complaintService;
    private final ComplaintPrinter complaintPrinter;

    public ConsoleApplication(
            UserService userService,
            ComplaintService complaintService,
            ComplaintPrinter complaintPrinter) {

        this.userService = userService;
        this.complaintService = complaintService;
        this.complaintPrinter = complaintPrinter;
    }

    public void run() {
        AppLogger.log("Application started.");
        ConsoleUtil.printHeader("ONLINE COMPLAINT MANAGEMENT SYSTEM");

        CommandMenu menu = new CommandMenu(System.out);
        menu.register(1, "Register (New User)", this::handleRegister);
        menu.register(2, "User Login", () -> handleLogin(UserRole.USER));
        menu.register(3, "Admin Login", () -> handleLogin(UserRole.ADMIN));

        boolean running = true;
        while (running) {
            System.out.println();
            menu.printOptions();
            System.out.println("4. Exit");

            int choice = ConsoleUtil.readInt("Enter your choice: ");

            if (choice == 4) {
                running = false;
                System.out.println(
                        "Thank you for using the Complaint Management System. Goodbye!"
                );
                AppLogger.log("Application exited safely.");
            } else if (!menu.execute(choice)) {
                System.out.println(
                        "Invalid choice. Please enter a number between 1 and 4."
                );
            }
        }
    }

    // ---------------------------------------------------------------
    // REGISTRATION / LOGIN
    // ---------------------------------------------------------------

    private void handleRegister() {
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

    private void handleLogin(UserRole role) {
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

    private void userDashboard(User user) {
        CommandMenu menu = new CommandMenu(System.out);

        menu.register(1, "Submit New Complaint", () -> submitComplaint(user));
        menu.register(2, "View My Complaints", () -> viewMyComplaints(user));
        menu.register(3, "Track Complaint Status", this::trackComplaintStatus);
        menu.register(
                4,
                "Give Feedback on a Resolved Complaint",
                () -> giveFeedback(user)
        );

        boolean loggedIn = true;
        while (loggedIn) {
            ConsoleUtil.printHeader("USER DASHBOARD - " + user.getName());
            menu.printOptions();
            System.out.println("5. Logout");

            int choice = ConsoleUtil.readInt("Enter your choice: ");

            if (choice == 5) {
                loggedIn = false;
                System.out.println("Logged out successfully.");
            } else if (!menu.execute(choice)) {
                System.out.println(
                        "Invalid choice. Please enter a number between 1 and 5."
                );
            }
        }
    }

    private void submitComplaint(User user) {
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

    private void viewMyComplaints(User user) {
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

    private void trackComplaintStatus() {
        ConsoleUtil.printHeader("TRACK COMPLAINT STATUS");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        try {
            Complaint c = complaintService.requireById(id);
            printComplaintDetails(c);
        } catch (ComplaintNotFoundException e) {
            System.out.println(e.getMessage());
        }
    }

    private void giveFeedback(User user) {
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

    private void adminDashboard(User admin) {
        CommandMenu menu = new CommandMenu(System.out);

        menu.register(1, "View All Complaints", this::viewAllComplaints);
        menu.register(
                2,
                "Filter Complaints (Status / Category / Priority)",
                this::filterComplaints
        );
        menu.register(3, "Assign Complaint", this::assignComplaint);
        menu.register(4, "Change Priority", this::changePriority);
        menu.register(5, "Start Progress on a Complaint", this::startProgress);
        menu.register(6, "Add Resolution Note", this::addResolution);
        menu.register(7, "Reject Complaint", this::rejectComplaint);
        menu.register(8, "Close Complaint", this::closeComplaint);
        menu.register(
                9,
                "View Complaint History & Feedback",
                this::viewHistory
        );

        boolean loggedIn = true;
        while (loggedIn) {
            ConsoleUtil.printHeader("ADMIN DASHBOARD - " + admin.getName());
            menu.printOptions();
            System.out.println("10. Logout");

            int choice = ConsoleUtil.readInt("Enter your choice: ");

            if (choice == 10) {
                loggedIn = false;
                System.out.println("Logged out successfully.");
            } else if (!menu.execute(choice)) {
                System.out.println(
                        "Invalid choice. Please enter a number between 1 and 10."
                );
            }
        }
    }

    private void viewAllComplaints() {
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

    private void filterComplaints() {
        ConsoleUtil.printHeader("FILTER COMPLAINTS");
        System.out.println("1. Filter by Status");
        System.out.println("2. Filter by Category");
        System.out.println("3. Filter by Priority");

        int choice = ConsoleUtil.readInt("Enter your choice: ");
        ComplaintFilter strategy;

        switch (choice) {
            case 1:
                ComplaintStatus status = chooseStatus();
                if (status == null) {
                    return;
                }
                strategy = ComplaintFilters.byStatus(status);
                break;

            case 2:
                ComplaintCategory category = chooseCategory();
                if (category == null) {
                    return;
                }
                strategy = ComplaintFilters.byCategory(category);
                break;

            case 3:
                ComplaintPriority priority = choosePriority();
                if (priority == null) {
                    return;
                }
                strategy = ComplaintFilters.byPriority(priority);
                break;

            default:
                System.out.println("Invalid choice.");
                return;
        }

        List<Complaint> result = complaintService.filter(strategy);

        if (result.isEmpty()) {
            System.out.println("No matching complaints found.");
        } else {
            for (Complaint complaint : result) {
                printComplaintSummary(complaint);
            }
        }
    }

    private void assignComplaint() {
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

    private void changePriority() {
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

    private void startProgress() {
        ConsoleUtil.printHeader("START PROGRESS");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        try {
            complaintService.startProgress(id);
            System.out.println("Complaint " + id + " is now In Progress.");
        } catch (ComplaintNotFoundException | UnauthorizedActionException e) {
            System.out.println("Could not update status: " + e.getMessage());
        }
    }

    private void addResolution() {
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

    private void rejectComplaint() {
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

    private void closeComplaint() {
        ConsoleUtil.printHeader("CLOSE COMPLAINT");
        String id = ConsoleUtil.readNonEmptyLine("Enter Complaint ID: ");
        try {
            complaintService.closeComplaint(id);
            System.out.println("Complaint " + id + " has been closed.");
        } catch (ComplaintNotFoundException | UnauthorizedActionException e) {
            System.out.println("Could not close complaint: " + e.getMessage());
        }
    }

    private void viewHistory() {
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
    // SMALL MENU HELPERS
    // ---------------------------------------------------------------

    private ComplaintCategory chooseCategory() {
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

    private ComplaintPriority choosePriority() {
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

    private ComplaintStatus chooseStatus() {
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

    private void printComplaintSummary(Complaint complaint) {
        complaintPrinter.printSummary(complaint);
    }

    private void printComplaintDetails(Complaint complaint) {
        complaintPrinter.printDetails(complaint);
    }
}
