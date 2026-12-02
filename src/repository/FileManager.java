package repository;

import java.io.File;
import java.io.IOException;
import java.nio.file.Path;
import java.util.List;

import model.Complaint;
import model.Feedback;
import model.StatusHistoryEntry;
import model.User;

/**
 * Initializes storage and delegates persistence to focused repositories.
 */
public class FileManager implements UserRepository, ComplaintRepository {

    private static final String DATA_DIR = "data";

    private final UserRepository userRepository =
            new FileUserRepository(Path.of(DATA_DIR));

    private final ComplaintRepository complaintRepository =
            new FileComplaintRepository(Path.of(DATA_DIR));

    public void initStorage() {
        File directory = new File(DATA_DIR);
        if (!directory.exists()) {
            directory.mkdirs();
        }

        createFileIfMissing(DATA_DIR + "/users.dat");
        createFileIfMissing(DATA_DIR + "/complaints.dat");
        createFileIfMissing(DATA_DIR + "/status_history.dat");
        createFileIfMissing(DATA_DIR + "/feedback.dat");
    }

    private void createFileIfMissing(String path) {
        try {
            File file = new File(path);
            if (!file.exists()) {
                file.createNewFile();
            }
        } catch (IOException e) {
            System.out.println(
                    "Warning: could not create data file "
                            + path + " (" + e.getMessage() + ")"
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