package service;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

import exception.ComplaintNotFoundException;
import exception.InvalidInputException;
import exception.UnauthorizedActionException;
import model.Complaint;
import model.ComplaintCategory;
import model.ComplaintPriority;
import model.ComplaintStatus;
import model.Feedback;
import model.StatusHistoryEntry;
import repository.ComplaintRepository;
import utility.AppLogger;
import utility.IdGenerator;
import utility.ValidationUtil;

/**
 * ComplaintService contains all the BUSINESS LOGIC for the complaint
 * life cycle: submission, category/priority assignment, admin
 * assignment, status transitions, resolution, closure, search/filter
 * and feedback. Keeps an in-memory list (loaded once at startup) and
 * asks ComplaintRepository to persist every change.
 */
public class ComplaintService {

    private final List<Complaint> complaints;
    private final ComplaintRepository complaintRepository;

    public ComplaintService(ComplaintRepository complaintRepository) {
        this.complaintRepository = complaintRepository;
        this.complaints = new ArrayList<>(complaintRepository.loadComplaints());

        // Re-attach saved status history to each complaint in memory.
        for (StatusHistoryEntry entry : complaintRepository.loadStatusHistory()) {
            findById(entry.getComplaintId()).ifPresent(c -> c.addStatusHistory(entry));
        }
        // Re-attach saved feedback to each complaint in memory.
        for (Feedback fb : complaintRepository.loadFeedback()) {
            findById(fb.getComplaintId()).ifPresent(c -> c.setFeedback(fb));
        }

        int maxId = 0;
        for (Complaint c : complaints) {
            maxId = Math.max(maxId, IdGenerator.extractNumber(c.getComplaintId()));
        }
        IdGenerator.initComplaintCounter(maxId);
    }

    // ---------------------------------------------------------------
    // SUBMIT
    // ---------------------------------------------------------------

    public Complaint submitComplaint(String userId, String title, String description,
                                      ComplaintCategory category, ComplaintPriority priority)
            throws InvalidInputException {

        if (!ValidationUtil.isValidTitle(title)) {
            throw new InvalidInputException("Title must be at least 3 characters long.");
        }
        if (!ValidationUtil.isValidDescription(description)) {
            throw new InvalidInputException("Description must be at least 10 characters long.");
        }

        Complaint complaint = new Complaint(IdGenerator.nextComplaintId(), userId, title.trim(),
                description.trim(), category, priority);
        complaints.add(complaint);
        complaintRepository.saveComplaints(complaints);

        recordHistory(complaint, ComplaintStatus.OPEN, "Complaint submitted by user.");
        AppLogger.log("Complaint submitted: " + complaint.getComplaintId() + " by " + userId);
        return complaint;
    }

    // ---------------------------------------------------------------
    // LOOKUP / SEARCH / FILTER
    // ---------------------------------------------------------------

    public Optional<Complaint> findById(String complaintId) {
        return complaints.stream().filter(c -> c.getComplaintId().equalsIgnoreCase(complaintId)).findFirst();
    }

    public Complaint requireById(String complaintId) throws ComplaintNotFoundException {
        return findById(complaintId)
                .orElseThrow(() -> new ComplaintNotFoundException("No complaint found with ID: " + complaintId));
    }

    public List<Complaint> listByUser(String userId) {
        return complaints.stream()
                .filter(c -> c.getUserId().equalsIgnoreCase(userId))
                .collect(Collectors.toList());
    }

    public List<Complaint> listAll() {
        return complaints;
    }

    public List<Complaint> filterByStatus(ComplaintStatus status) {
        return complaints.stream().filter(c -> c.getStatus() == status).collect(Collectors.toList());
    }

    public List<Complaint> filterByCategory(ComplaintCategory category) {
        return complaints.stream().filter(c -> c.getCategory() == category).collect(Collectors.toList());
    }

    public List<Complaint> filterByPriority(ComplaintPriority priority) {
        return complaints.stream().filter(c -> c.getPriority() == priority).collect(Collectors.toList());
    }

    // ---------------------------------------------------------------
    // ADMIN ACTIONS
    // ---------------------------------------------------------------

    /** Assigns a complaint to a staff member and moves it to ASSIGNED. */
    public void assignComplaint(String complaintId, String assignedPerson)
            throws ComplaintNotFoundException, InvalidInputException, UnauthorizedActionException {

        if (!ValidationUtil.isValidName(assignedPerson)) {
            throw new InvalidInputException("Assigned person's name looks invalid.");
        }
        Complaint c = requireById(complaintId);
        checkTransition(c.getStatus(), ComplaintStatus.ASSIGNED);
        c.setAssignedPerson(assignedPerson.trim());
        c.setStatus(ComplaintStatus.ASSIGNED);
        persistAndRecord(c, "Assigned to " + assignedPerson.trim() + ".");
    }

    /** Changes the priority of a complaint (allowed any time before it is closed). */
    public void changePriority(String complaintId, ComplaintPriority newPriority)
            throws ComplaintNotFoundException, UnauthorizedActionException {

        Complaint c = requireById(complaintId);
        if (c.getStatus() == ComplaintStatus.CLOSED) {
            throw new UnauthorizedActionException("Cannot change priority of a closed complaint.");
        }
        c.setPriority(newPriority);
        c.touchUpdatedDate();
        complaintRepository.saveComplaints(complaints);
        AppLogger.log("Priority of " + complaintId + " changed to " + newPriority);
    }

    /** Moves a complaint into IN_PROGRESS. */
    public void startProgress(String complaintId)
            throws ComplaintNotFoundException, UnauthorizedActionException {
        Complaint c = requireById(complaintId);
        checkTransition(c.getStatus(), ComplaintStatus.IN_PROGRESS);
        c.setStatus(ComplaintStatus.IN_PROGRESS);
        persistAndRecord(c, "Work started on the complaint.");
    }

    /** Adds a resolution note and moves the complaint to RESOLVED. */
    public void addResolution(String complaintId, String resolutionText)
            throws ComplaintNotFoundException, InvalidInputException, UnauthorizedActionException {

        if (ValidationUtil.isNullOrEmpty(resolutionText)) {
            throw new InvalidInputException("Resolution note cannot be empty.");
        }
        Complaint c = requireById(complaintId);
        checkTransition(c.getStatus(), ComplaintStatus.RESOLVED);
        c.setResolution(resolutionText.trim());
        c.setStatus(ComplaintStatus.RESOLVED);
        persistAndRecord(c, "Resolution added: " + resolutionText.trim());
    }

    /** Rejects a complaint (e.g. duplicate/invalid) with a reason. */
    public void rejectComplaint(String complaintId, String reason)
            throws ComplaintNotFoundException, InvalidInputException, UnauthorizedActionException {

        if (ValidationUtil.isNullOrEmpty(reason)) {
            throw new InvalidInputException("Rejection reason cannot be empty.");
        }
        Complaint c = requireById(complaintId);
        checkTransition(c.getStatus(), ComplaintStatus.REJECTED);
        c.setResolution("Rejected - " + reason.trim());
        c.setStatus(ComplaintStatus.REJECTED);
        persistAndRecord(c, "Complaint rejected: " + reason.trim());
    }

    /** Closes a complaint. Only allowed after it has been RESOLVED or REJECTED. */
    public void closeComplaint(String complaintId)
            throws ComplaintNotFoundException, UnauthorizedActionException {
        Complaint c = requireById(complaintId);
        checkTransition(c.getStatus(), ComplaintStatus.CLOSED);
        c.setStatus(ComplaintStatus.CLOSED);
        persistAndRecord(c, "Complaint closed.");
    }

    /**
     * Generic status update used by the admin dashboard's "update status" menu.
     * Validates the transition using the same rules as the dedicated methods above.
     */
    public void updateStatus(String complaintId, ComplaintStatus newStatus, String note)
            throws ComplaintNotFoundException, UnauthorizedActionException {
        Complaint c = requireById(complaintId);
        checkTransition(c.getStatus(), newStatus);
        c.setStatus(newStatus);
        persistAndRecord(c, ValidationUtil.isNullOrEmpty(note) ? ("Status changed to " + newStatus.display()) : note);
    }

    // ---------------------------------------------------------------
    // USER ACTIONS
    // ---------------------------------------------------------------

    /** Records feedback from the user once a complaint has been resolved. */
    public Feedback giveFeedback(String complaintId, String userId, int rating, String comment)
            throws ComplaintNotFoundException, InvalidInputException, UnauthorizedActionException {

        Complaint c = requireById(complaintId);
        if (!c.getUserId().equalsIgnoreCase(userId)) {
            throw new UnauthorizedActionException("You can only give feedback on your own complaints.");
        }
        if (c.getStatus() != ComplaintStatus.RESOLVED) {
            throw new UnauthorizedActionException("Feedback can only be given once a complaint is Resolved.");
        }
        if (rating < 1 || rating > 5) {
            throw new InvalidInputException("Rating must be between 1 and 5.");
        }
        Feedback feedback = new Feedback(complaintId, userId, rating,
                ValidationUtil.sanitizeForFile(comment));
        c.setFeedback(feedback);
        complaintRepository.appendFeedback(feedback);
        AppLogger.log("Feedback recorded for " + complaintId + ": " + rating + "/5");
        return feedback;
    }

    // ---------------------------------------------------------------
    // INTERNAL HELPERS
    // ---------------------------------------------------------------

    /** Enforces a simple, valid complaint life-cycle state machine. */
    private void checkTransition(ComplaintStatus current, ComplaintStatus next) throws UnauthorizedActionException {
        boolean allowed;
        switch (current) {
            case OPEN:
                allowed = next == ComplaintStatus.ASSIGNED
                        || next == ComplaintStatus.IN_PROGRESS
                        || next == ComplaintStatus.REJECTED;
                break;
            case ASSIGNED:
                allowed = next == ComplaintStatus.IN_PROGRESS
                        || next == ComplaintStatus.RESOLVED
                        || next == ComplaintStatus.REJECTED;
                break;
            case IN_PROGRESS:
                allowed = next == ComplaintStatus.RESOLVED || next == ComplaintStatus.REJECTED;
                break;
            case RESOLVED:
                allowed = next == ComplaintStatus.CLOSED;
                break;
            case REJECTED:
                allowed = next == ComplaintStatus.CLOSED;
                break;
            case CLOSED:
            default:
                allowed = false;
        }
        if (!allowed) {
            throw new UnauthorizedActionException(
                    "Invalid status change: cannot move from " + current.display() + " to " + next.display() + ".");
        }
    }

    private void recordHistory(Complaint c, ComplaintStatus status, String note) {
        StatusHistoryEntry entry = new StatusHistoryEntry(c.getComplaintId(), status, LocalDateTime.now(), note);
        c.addStatusHistory(entry);
        complaintRepository.appendStatusHistory(entry);
    }

    private void persistAndRecord(Complaint c, String note) {
        complaintRepository.saveComplaints(complaints);
        recordHistory(c, c.getStatus(), note);
        AppLogger.log(note + " [" + c.getComplaintId() + "]");
    }
}
