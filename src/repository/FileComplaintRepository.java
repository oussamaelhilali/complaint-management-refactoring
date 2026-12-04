package repository;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import exception.StorageException;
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

    @Override
    public List<Complaint> loadComplaints() {
        List<Complaint> complaints = new ArrayList<>();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(complaintsFile))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(DELIM, -1);
                if (parts.length < 11) {
                    continue;
                }

                Complaint complaint = Complaint.fromStoredData(
                        parts[0],
                        parts[1],
                        parts[2],
                        parts[3],
                        ComplaintCategory.valueOf(parts[4]),
                        ComplaintPriority.valueOf(parts[5]),
                        ComplaintStatus.valueOf(parts[6]),
                        LocalDateTime.parse(parts[7]),
                        LocalDateTime.parse(parts[8]),
                        parts[9],
                        parts[10]
                );

                complaints.add(complaint);
            }
        } catch (IOException e) {
            throw new StorageException(
                    "Could not access complaint storage.", e
            );
        }

        return complaints;
    }

    @Override
    public void saveComplaints(List<Complaint> complaints) {
        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(complaintsFile, false)
                     )) {

            for (Complaint complaint : complaints) {
                writer.write(String.join(SEP,
                        complaint.getComplaintId(),
                        complaint.getUserId(),
                        ValidationUtil.sanitizeForFile(complaint.getTitle()),
                        ValidationUtil.sanitizeForFile(
                                complaint.getDescription()
                        ),
                        complaint.getCategory().name(),
                        complaint.getPriority().name(),
                        complaint.getStatus().name(),
                        complaint.getCreatedDate().toString(),
                        complaint.getUpdatedDate().toString(),
                        ValidationUtil.sanitizeForFile(
                                complaint.getAssignedPerson()
                        ),
                        ValidationUtil.sanitizeForFile(
                                complaint.getResolution()
                        )
                ));
                writer.newLine();
            }
        } catch (IOException e) {
            throw new StorageException(
                    "Could not access complaint storage.", e
            );
        }
    }

    @Override
    public List<StatusHistoryEntry> loadStatusHistory() {
        List<StatusHistoryEntry> history = new ArrayList<>();

        try (BufferedReader reader =
                     new BufferedReader(new FileReader(historyFile))) {
            String line;

            while ((line = reader.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }

                String[] parts = line.split(DELIM, -1);
                if (parts.length < 4) {
                    continue;
                }

                history.add(new StatusHistoryEntry(
                        parts[0],
                        ComplaintStatus.valueOf(parts[1]),
                        LocalDateTime.parse(parts[2]),
                        parts[3]
                ));
            }
        } catch (IOException e) {
            throw new StorageException(
                    "Could not access complaint storage.", e
            );
        }

        return history;
    }

    @Override
    public void appendStatusHistory(StatusHistoryEntry entry) {
        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(historyFile, true)
                     )) {

            writer.write(String.join(SEP,
                    entry.getComplaintId(),
                    entry.getStatus().name(),
                    entry.getChangedOn().toString(),
                    ValidationUtil.sanitizeForFile(entry.getNote())
            ));
            writer.newLine();
        } catch (IOException e) {
            throw new StorageException(
                    "Could not access complaint storage.", e
            );
        }
    }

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
            throw new StorageException(
                    "Could not access complaint storage.", e
            );
        }

        return feedback;
    }

    @Override
    public void appendFeedback(Feedback feedback) {
        try (BufferedWriter writer =
                     new BufferedWriter(
                             new FileWriter(feedbackFile, true)
                     )) {

            String date = feedback.getGivenOn() == null
                    ? ""
                    : feedback.getGivenOn().toString();

            writer.write(String.join(SEP,
                    feedback.getComplaintId(),
                    feedback.getUserId(),
                    String.valueOf(feedback.getRating()),
                    ValidationUtil.sanitizeForFile(feedback.getComment()),
                    date
            ));
            writer.newLine();
        } catch (IOException e) {
            throw new StorageException(
                    "Could not access complaint storage.", e
            );
        }
    }
}