package service;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import exception.DuplicateUserException;
import exception.InvalidCredentialsException;
import exception.InvalidInputException;
import model.User;
import model.UserRole;
import repository.UserRepository;

class UserServiceTest {

    private MemoryUserStorage storage;
    private UserService service;

    @BeforeEach
    void setUp() {
        storage = new MemoryUserStorage();
        storage.users.add(new User(
                "USR1001", "System Admin",
                "admin@system.com", "Admin@123", UserRole.ADMIN
        ));
        storage.users.add(new User(
                "USR1002", "Test User",
                "test.user@example.com", "Test1234", UserRole.USER
        ));

        service = new UserService(storage);
    }

    @Test
    void validRegistrationCreatesAndSavesNormalUser() throws Exception {
        User user = service.registerUser(
                "New User", "new.user@example.com", "Password123"
        );

        assertEquals("New User", user.getName());
        assertEquals("new.user@example.com", user.getEmail());
        assertEquals(UserRole.USER, user.getRole());
        assertNotEquals("USR1001", user.getUserId());
        assertNotEquals("USR1002", user.getUserId());
        assertTrue(storage.users.stream().anyMatch(
                saved -> saved.getUserId().equals(user.getUserId())
        ));
    }

    @Test
    void duplicateEmailIsRejectedRegardlessOfCase() {
        assertThrows(DuplicateUserException.class,
                () -> service.registerUser(
                        "Another User", "TEST.USER@example.com", "Password123"
                ));

        assertEquals(2, storage.users.size());
    }

    @Test
    void invalidEmailIsRejected() {
        assertThrows(InvalidInputException.class,
                () -> service.registerUser(
                        "New User", "invalid-email", "Password123"
                ));

        assertEquals(2, storage.users.size());
    }

    @Test
    void passwordShorterThanFourCharactersIsRejected() {
        assertThrows(InvalidInputException.class,
                () -> service.registerUser(
                        "New User", "new.user@example.com", "abc"
                ));

        assertEquals(2, storage.users.size());
    }

    @Test
    void correctCredentialsAllowLogin() throws Exception {
        User user = service.login(
                "test.user@example.com", "Test1234", UserRole.USER
        );

        assertEquals("USR1002", user.getUserId());
        assertEquals(UserRole.USER, user.getRole());
    }

    @Test
    void incorrectPasswordIsRejected() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(
                        "test.user@example.com", "wrong-password", UserRole.USER
                ));
    }

    @Test
    void unknownEmailIsRejected() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(
                        "unknown@example.com", "Test1234", UserRole.USER
                ));
    }

    @Test
    void normalUserCannotLogInAsAdmin() {
        assertThrows(InvalidCredentialsException.class,
                () -> service.login(
                        "test.user@example.com", "Test1234", UserRole.ADMIN
                ));
    }

    private static class MemoryUserStorage implements UserRepository {

        private List<User> users = new ArrayList<>();

        @Override
        public List<User> loadUsers() {
            return new ArrayList<>(users);
        }

        @Override
        public void saveUsers(List<User> users) {
            this.users = new ArrayList<>(users);
        }
    }
}