package repository;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import exception.StorageException;
import model.Complaint;
import model.Feedback;
import model.StatusHistoryEntry;
import model.User;

/**
 * Initializes storage and delegates persistence to focused repositories.
 */
public class FileManager implements UserRepository, ComplaintRepository {

    private final Path dataDirectory;
    private final UserRepository userRepository;
    private final ComplaintRepository complaintRepository;

    public FileManager() {
        this(Path.of("data"));
    }

    public FileManager(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        this.userRepository = new FileUserRepository(dataDirectory);
        this.complaintRepository =
                new FileComplaintRepository(dataDirectory);
    }

    public void initStorage() {
        try {
            Files.createDirectories(dataDirectory);

            for (String filename : List.of(
                    "users.dat",
                    "complaints.dat",
                    "status_history.dat",
                    "feedback.dat"
            )) {
                Path file = dataDirectory.resolve(filename);

                if (Files.exists(file)) {
                    if (!Files.isRegularFile(file)) {
                        throw new IOException(
                                "Expected a regular file: " + file
                        );
                    }
                } else {
                    Files.createFile(file);
                }
            }
        } catch (IOException e) {
            throw new StorageException(
                    "Could not initialize application storage.", e
            );
        }
    }

    @Override
    public List<User> loadUsers() {
        return userRepository.loadUsers();
    }

    @Override
    public void saveUsers(List<User> users) {
        userRepository.saveUsers(users);
    }

    @Override
    public List<Complaint> loadComplaints() {
        return complaintRepository.loadComplaints();
    }

    @Override
    public void saveComplaints(List<Complaint> complaints) {
        complaintRepository.saveComplaints(complaints);
    }

    @Override
    public List<StatusHistoryEntry> loadStatusHistory() {
        return complaintRepository.loadStatusHistory();
    }

    @Override
    public void appendStatusHistory(StatusHistoryEntry entry) {
        complaintRepository.appendStatusHistory(entry);
    }

    @Override
    public List<Feedback> loadFeedback() {
        return complaintRepository.loadFeedback();
    }

    @Override
    public void appendFeedback(Feedback feedback) {
        complaintRepository.appendFeedback(feedback);
    }
}