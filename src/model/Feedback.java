package model;

import java.time.LocalDateTime;

/**
 * Feedback records a complaint owner's rating, comment, and submission date.
 * Older stored records may have an unknown submission date.
 */
public class Feedback {

    private String complaintId;
    private String userId;
    private int rating;
    private String comment;
    private LocalDateTime givenOn;

    public Feedback(String complaintId, String userId,
                    int rating, String comment) {
        this(complaintId, userId, rating, comment, LocalDateTime.now());
    }

    public Feedback(String complaintId, String userId,
                    int rating, String comment, LocalDateTime givenOn) {
        this.complaintId = complaintId;
        this.userId = userId;
        this.rating = rating;
        this.comment = comment;
        this.givenOn = givenOn;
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
        String date = givenOn == null ? "Unknown" : givenOn.toString();
        return "Rating: " + rating + "/5, Comment: "
                + comment + " (on " + date + ")";
    }
}