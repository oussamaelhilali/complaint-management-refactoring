package model;

/**
 * ComplaintStatus represents every stage a complaint can be in
 * during its lifecycle, from creation to closure.
 *
 * Lifecycle (typical path):
 * OPEN -> ASSIGNED -> IN_PROGRESS -> RESOLVED -> CLOSED
 * (A complaint can also be REJECTED instead of being resolved.)
 */
public enum ComplaintStatus {
    OPEN,          // complaint has just been submitted by the user
    ASSIGNED,      // admin has assigned the complaint to a person
    IN_PROGRESS,   // work on the complaint has started
    RESOLVED,      // admin has provided a resolution
    CLOSED,        // complaint is fully closed (after resolution/rejection)
    REJECTED;      // admin has rejected the complaint as invalid/duplicate

    /**
     * Nicely formats the enum name for console display,
     * e.g. IN_PROGRESS -> "In Progress".
     */
    public String display() {
        String[] parts = this.name().split("_");
        StringBuilder sb = new StringBuilder();
        for (String p : parts) {
            sb.append(Character.toUpperCase(p.charAt(0)))
              .append(p.substring(1).toLowerCase())
              .append(" ");
        }
        return sb.toString().trim();
    }
}
