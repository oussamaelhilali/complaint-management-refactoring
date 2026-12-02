package repository;

import java.io.BufferedReader;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import model.User;
import model.UserRole;
import utility.ValidationUtil;

public class FileUserRepository implements UserRepository {

    private final Path usersFile;

    public FileUserRepository(Path directory) {
        this.usersFile = directory.resolve("users.dat");
    }

    @Override
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(usersFile.toFile()))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);
                if (parts.length < 5) {
                    continue;
                }

                users.add(new User(
                        parts[0],
                        parts[1],
                        parts[2],
                        parts[3],
                        UserRole.valueOf(parts[4])
                ));
            }
        } catch (IOException e) {
            System.out.println(
                    "Warning: could not read users file ("
                            + e.getMessage() + ")"
            );
        }

        return users;
    }

    @Override
    public void saveUsers(List<User> users) {
        try (PrintWriter writer =
                     new PrintWriter(new FileWriter(usersFile.toFile(), false))) {
            for (User user : users) {
                writer.println(String.join("|",
                        user.getUserId(),
                        ValidationUtil.sanitizeForFile(user.getName()),
                        ValidationUtil.sanitizeForFile(user.getEmail()),
                        user.getPassword(),
                        user.getRole().name()
                ));
            }
        } catch (IOException e) {
            System.out.println(
                    "Warning: could not save users file ("
                            + e.getMessage() + ")"
            );
        }
    }
}