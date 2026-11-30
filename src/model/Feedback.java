package model;

import java.time.LocalDateTime;

/**
 * Feedback represents the rating and comment a user gives after
 * their complaint has been resolved. Backs the "feedback" part
 * of the Data Layer and the "Feedback and Complaint Closure" step
 * of the complaint lifecycle.
 */
public class Feedback {

    private String complaintId;
    private String userId;
    private int rating;        // 1 (poor) to 5 (excellent)
    private String comment;
    private LocalDateTime givenOn;

    public Feedback(String complaintId, String userId, int rating, String comment) {
        this.complaintId = complaintId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
        this.givenOn = LocalDateTime.now();
    }

    public String getComplaintId() {
        return complaintId;
    }

    public String getUserId() {
        return userId;
    }

    public int getRating() {
        return rating;
    }

    public String getComment() {
        return comment;
    }

    public LocalDateTime getGivenOn() {
        return givenOn;
    }

    @Override
    public String toString() {
        return "Rating: " + rating + "/5, Comment: " + comment + " (on " + givenOn + ")";
    }
}
