package main;

import console.ComplaintPrinter;
import console.ConsoleApplication;
import repository.FileManager;
import service.ComplaintService;
import service.UserService;

/**
 * Creates application dependencies and starts the console interface.
 */
public class Main {

    public static void main(String[] args) {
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
    }
}