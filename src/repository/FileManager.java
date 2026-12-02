package repository;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;
import model.User;
import utility.ValidationUtil;
/**
 * Coordinates storage initialization and delegates user persistence
 * to FileUserRepository. Complaint, history, and feedback storage
 * remain here until their extraction.
 *
 * Files use a pipe-delimited text format.
 */
public class FileManager implements UserRepository, ComplaintRepository {

    private static final String DATA_DIR = "data";
    private static final String USERS_FILE = DATA_DIR + "/users.dat";
    private static final String COMPLAINTS_FILE = DATA_DIR + "/complaints.dat";
    private static final String HISTORY_FILE = DATA_DIR + "/status_history.dat";
    private static final String FEEDBACK_FILE = DATA_DIR + "/feedback.dat";

    private static final String DELIM = "\\|";     // used for splitting (regex)
    private static final String SEP = "|";         // used for joining
    private final UserRepository userRepository =
        new FileUserRepository(Path.of(DATA_DIR));

    /** Makes sure the data folder and data files exist before the app uses them. */
    public void initStorage() {
        File dir = new File(DATA_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        createFileIfMissing(USERS_FILE);
        createFileIfMissing(COMPLAINTS_FILE);
        createFileIfMissing(HISTORY_FILE);
        createFileIfMissing(FEEDBACK_FILE);
    }

    private void createFileIfMissing(String path) {
        try {
            File f = new File(path);
            if (!f.exists()) {
                f.createNewFile();
            }
        } catch (IOException e) {
            System.out.println("Warning: could not create data file " + path + " (" + e.getMessage() + ")");
        }
    }

    // ---------------------------------------------------------------
    // USERS
    // ---------------------------------------------------------------

    /** Loads every user from data/users.dat into memory. */
    @Override
    public List<User> loadUsers() {
        return userRepository.loadUsers();
    }

    /** Overwrites data/users.dat with the full, current list of users. */
    @Override
    public void saveUsers(List<User> users) {
        userRepository.saveUsers(users);
    }

    // ---------------------------------------------------------------
    // COMPLAINTS
    // ---------------------------------------------------------------

    public List<Complaint> loadComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(COMPLAINTS_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(DELIM, -1);
                if (p.length < 11) continue; // skip corrupted/incomplete lines

                Complaint c = new Complaint(p[0], p[1], p[2], p[3],
                        ComplaintCategory.valueOf(p[4]), ComplaintPriority.valueOf(p[5]));
                // setStatus() would also stamp updatedDate to "now", so we
                // restore the true saved timestamps afterwards.
                c.setStatus(ComplaintStatus.valueOf(p[6]));
                c.restoreDates(LocalDateTime.parse(p[7]), LocalDateTime.parse(p[8]));
                c.setAssignedPerson(p[9]);
                c.setResolution(p[10]);
                complaints.add(c);
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read complaints file (" + e.getMessage() + ")");
        }
        return complaints;
    }

    public void saveComplaints(List<Complaint> complaints) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(COMPLAINTS_FILE, false))) {
            for (Complaint c : complaints) {
                writer.println(String.join(SEP,
                        c.getComplaintId(),
                        c.getUserId(),
                        ValidationUtil.sanitizeForFile(c.getTitle()),
                        ValidationUtil.sanitizeForFile(c.getDescription()),
                        c.getCategory().name(),
                        c.getPriority().name(),
                        c.getStatus().name(),
                        c.getCreatedDate().toString(),
                        c.getUpdatedDate().toString(),
                        ValidationUtil.sanitizeForFile(c.getAssignedPerson()),
                        ValidationUtil.sanitizeForFile(c.getResolution())));
            }
        } catch (IOException e) {
            System.out.println("Warning: could not save complaints file (" + e.getMessage() + ")");
        }
    }

    // ---------------------------------------------------------------
    // STATUS HISTORY
    // ---------------------------------------------------------------

    public List<StatusHistoryEntry> loadStatusHistory() {
        List<StatusHistoryEntry> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(HISTORY_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(DELIM, -1);
                if (p.length < 4) continue;
                list.add(new StatusHistoryEntry(p[0], ComplaintStatus.valueOf(p[1]),
                        LocalDateTime.parse(p[2]), p[3]));
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read status history file (" + e.getMessage() + ")");
        }
        return list;
    }

    /** Appends one new history entry without rewriting the whole file. */
    public void appendStatusHistory(StatusHistoryEntry entry) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(HISTORY_FILE, true))) {
            writer.println(String.join(SEP,
                    entry.getComplaintId(),
                    entry.getStatus().name(),
                    entry.getChangedOn().toString(),
                    ValidationUtil.sanitizeForFile(entry.getNote())));
        } catch (IOException e) {
            System.out.println("Warning: could not append to status history file (" + e.getMessage() + ")");
        }
    }

    // ---------------------------------------------------------------
    // FEEDBACK
    // ---------------------------------------------------------------

    public List<Feedback> loadFeedback() {
        List<Feedback> list = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(FEEDBACK_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) continue;
                String[] p = line.split(DELIM, -1);
                if (p.length < 4) continue;
                list.add(new Feedback(p[0], p[1], Integer.parseInt(p[2]), p[3]));
            }
        } catch (IOException e) {
            System.out.println("Warning: could not read feedback file (" + e.getMessage() + ")");
        }
        return list;
    }

    /** Appends one new feedback record without rewriting the whole file. */
    public void appendFeedback(Feedback feedback) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(FEEDBACK_FILE, true))) {
            writer.println(String.join(SEP,
                    feedback.getComplaintId(),
                    feedback.getUserId(),
                    String.valueOf(feedback.getRating()),
                    ValidationUtil.sanitizeForFile(feedback.getComment())));
        } catch (IOException e) {
            System.out.println("Warning: could not append to feedback file (" + e.getMessage() + ")");
        }
    }
}
