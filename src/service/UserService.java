package service;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import exception.DuplicateUserException;
import exception.InvalidCredentialsException;
import exception.InvalidInputException;
import model.User;
import model.UserRole;
import repository.UserRepository;
import utility.AppLogger;
import utility.IdGenerator;
import utility.ValidationUtil;

/**
 * UserService contains all the BUSINESS LOGIC around users:
 * registration, login and lookup. It keeps an in-memory list of users
 * (loaded once at startup) and asks UserRepository to persist any change,
 * so the rest of the app never talks to files directly.
 */
public class UserService {

    private final List<User> users;
    private final UserRepository userRepository;

    public UserService(UserRepository userRepository) {
        this.userRepository = userRepository;
        this.users = new ArrayList<>(userRepository.loadUsers());

        // Make sure the counter for new IDs continues after the highest
        // existing user id, even after restarting the application.
        int maxId = 0;
        for (User u : users) {
            maxId = Math.max(maxId, IdGenerator.extractNumber(u.getUserId()));
        }
        IdGenerator.initUserCounter(maxId);

        ensureDefaultAdminExists();
    }

    /** Creates a default admin account on the very first run of the app. */
    private void ensureDefaultAdminExists() {
        boolean adminExists = users.stream().anyMatch(u -> u.getRole() == UserRole.ADMIN);
        if (!adminExists) {
            User admin = new User(IdGenerator.nextUserId(), "System Admin",
                    "admin@system.com", "Admin@123", UserRole.ADMIN);
            users.add(admin);
            userRepository.saveUsers(users);
            AppLogger.log("Default admin account created (admin@system.com / Admin@123)");
            System.out.println("NOTE: A default admin account was created:");
            System.out.println("      Email: admin@system.com | Password: Admin@123");
        }
    }

    /**
     * Registers a brand-new normal user.
     * Throws InvalidInputException for bad data, DuplicateUserException for a repeated email.
     */
    public User registerUser(String name, String email, String password)
            throws InvalidInputException, DuplicateUserException {

        if (!ValidationUtil.isValidName(name)) {
            throw new InvalidInputException("Name must be at least 2 characters long.");
        }
        if (!ValidationUtil.isValidEmail(email)) {
            throw new InvalidInputException("Please enter a valid email address.");
        }
        if (!ValidationUtil.isValidPassword(password)) {
            throw new InvalidInputException("Password must be at least 4 characters long.");
        }
        if (findByEmail(email).isPresent()) {
            throw new DuplicateUserException("An account with email '" + email + "' already exists.");
        }

        User user = new User(IdGenerator.nextUserId(), name.trim(), email.trim(), password, UserRole.USER);
        users.add(user);
        userRepository.saveUsers(users);
        AppLogger.log("New user registered: " + user.getUserId() + " (" + user.getEmail() + ")");
        return user;
    }

    /**
     * Logs a user in, checking that the account role matches the
     * menu the person tried to log into (user menu vs admin menu).
     */
    public User login(String email, String password, UserRole expectedRole) throws InvalidCredentialsException {
        User user = findByEmail(email)
                .filter(u -> u.getPassword().equals(password))
                .orElseThrow(() -> new InvalidCredentialsException("Incorrect email or password."));

        if (user.getRole() != expectedRole) {
            throw new InvalidCredentialsException(
                    "This account is not registered as " + expectedRole + ". Please use the correct login menu.");
        }
        AppLogger.log("Login successful: " + user.getUserId() + " (" + user.getRole() + ")");
        return user;
    }

    public Optional<User> findByEmail(String email) {
        return users.stream().filter(u -> u.getEmail().equalsIgnoreCase(email)).findFirst();
    }

    public Optional<User> findById(String userId) {
        return users.stream().filter(u -> u.getUserId().equalsIgnoreCase(userId)).findFirst();
    }

    public List<User> getAllUsers() {
        return users;
    }
}
