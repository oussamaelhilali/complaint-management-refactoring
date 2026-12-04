package main;

import console.ComplaintPrinter;
import console.ConsoleApplication;
import exception.StorageException;
import repository.FileManager;
import service.ComplaintService;
import service.UserService;
import utility.ConsoleUtil;

/**
 * Creates application dependencies and handles fatal storage failures.
 */
public class Main {

    public static void main(String[] args) {
        int exitCode = 0;

        try {
            FileManager fileManager = new FileManager();
            fileManager.initStorage();

            UserService userService = new UserService(fileManager);
            ComplaintService complaintService =
                    new ComplaintService(fileManager);

            ComplaintPrinter complaintPrinter =
                    new ComplaintPrinter(System.out);

            ConsoleApplication application = new ConsoleApplication(
                    userService,
                    complaintService,
                    complaintPrinter
            );

            application.run();
        } catch (StorageException e) {
            System.err.println("Storage error: " + e.getMessage());

            if (e.getCause() != null) {
                System.err.println("Reason: " + e.getCause().getMessage());
            }

            System.err.println(
                    "Application stopped. Check the data files before restarting."
            );
            exitCode = 1;
        } finally {
            ConsoleUtil.closeScanner();
        }

        if (exitCode != 0) {
            System.exit(exitCode);
        }
    }
}