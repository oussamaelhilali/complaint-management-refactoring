package repository;

import java.io.BufferedReader;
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
import utility.ValidationUtil;
/**
 * Stores complaints, status history, and feedback in local text files.
 * The storage directory is supplied through the constructor.
 */
public class FileComplaintRepository implements ComplaintRepository {

    private final String complaintsFile;
    private final String historyFile;
    private final String feedbackFile;

    private static final String DELIM = "\\|";
    private static final String SEP = "|";

    public FileComplaintRepository(Path directory) {
        this.complaintsFile = directory.resolve("complaints.dat").toString();
        this.historyFile = directory.resolve("status_history.dat").toString();
        this.feedbackFile = directory.resolve("feedback.dat").toString();
    }


    // ---------------------------------------------------------------
    // COMPLAINTS
    // ---------------------------------------------------------------

    public List<Complaint> loadComplaints() {
        List<Complaint> complaints = new ArrayList<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(complaintsFile))) {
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
        try (PrintWriter writer = new PrintWriter(new FileWriter(complaintsFile, false))) {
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
        try (BufferedReader reader = new BufferedReader(new FileReader(historyFile))) {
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
        try (PrintWriter writer = new PrintWriter(new FileWriter(historyFile, true))) {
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

    @Override
    public List<Feedback> loadFeedback() {
        List<Feedback> feedback = new ArrayList<>();

        try (BufferedReader reader =
                    new BufferedReader(new FileReader(feedbackFile))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(DELIM, -1);
                if (parts.length < 4) {
                    continue;
                }

                LocalDateTime givenOn = null;
                if (parts.length >= 5 && !parts[4].isBlank()) {
                    givenOn = LocalDateTime.parse(parts[4]);
                }

                feedback.add(new Feedback(
                        parts[0],
                        parts[1],
                        Integer.parseInt(parts[2]),
                        parts[3],
                        givenOn
                ));
            }
        } catch (IOException e) {
            System.out.println(
                    "Warning: could not read feedback file ("
                            + e.getMessage() + ")"
            );
        }

        return feedback;
    }

    /** Appends one new feedback record without rewriting the whole file. */
    @Override
    public void appendFeedback(Feedback feedback) {
        try (PrintWriter writer =
                    new PrintWriter(new FileWriter(feedbackFile, true))) {
            String date = feedback.getGivenOn() == null
                    ? ""
                    : feedback.getGivenOn().toString();

            writer.println(String.join(SEP,
                    feedback.getComplaintId(),
                    feedback.getUserId(),
                    String.valueOf(feedback.getRating()),
                    ValidationUtil.sanitizeForFile(feedback.getComment()),
                    date
            ));
        } catch (IOException e) {
            System.out.println(
                    "Warning: could not append to feedback file ("
                            + e.getMessage() + ")"
            );
        }
    }
}
