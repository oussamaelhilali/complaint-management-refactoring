package repository;

import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import model.User;
import model.UserRole;

class FileUserRepositoryTest {

    @TempDir
    Path directory;

    @Test
    void savedUserCanBeLoadedByANewRepositoryInstance() {
        FileUserRepository repository = new FileUserRepository(directory);

        repository.saveUsers(List.of(new User(
                "USR1002",
                "Test User",
                "test.user@example.com",
                "Test1234",
                UserRole.USER
        )));

        FileUserRepository reopened = new FileUserRepository(directory);
        List<User> loaded = reopened.loadUsers();

        assertEquals(1, loaded.size());

        User user = loaded.get(0);
        assertEquals("USR1002", user.getUserId());
        assertEquals("Test User", user.getName());
        assertEquals("test.user@example.com", user.getEmail());
        assertEquals("Test1234", user.getPassword());
        assertEquals(UserRole.USER, user.getRole());
    }

    @Test
    void savingAgainReplacesPreviousUsers() {
        FileUserRepository repository = new FileUserRepository(directory);

        repository.saveUsers(List.of(new User(
                "USR1002", "First User",
                "first@example.com", "First123", UserRole.USER
        )));

        repository.saveUsers(List.of(new User(
                "USR1003", "Second User",
                "second@example.com", "Second123", UserRole.USER
        )));

        List<User> loaded =
                new FileUserRepository(directory).loadUsers();

        assertEquals(1, loaded.size());
        assertEquals("USR1003", loaded.get(0).getUserId());
        assertEquals("second@example.com", loaded.get(0).getEmail());
    }

    @Test
    void savingEmptyListClearsPreviouslySavedUsers() {
        FileUserRepository repository = new FileUserRepository(directory);

        repository.saveUsers(List.of(new User(
                "USR1002", "Test User",
                "test@example.com", "Test1234", UserRole.USER
        )));

        repository.saveUsers(List.of());

        assertTrue(Files.exists(directory.resolve("users.dat")));
        assertTrue(
                new FileUserRepository(directory).loadUsers().isEmpty()
        );
    }
}