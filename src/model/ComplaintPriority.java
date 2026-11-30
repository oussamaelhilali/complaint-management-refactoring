package model;

/**
 * ComplaintPriority represents how urgently a complaint needs attention.
 * Order (low to high): LOW < MEDIUM < HIGH < CRITICAL
 */
public enum ComplaintPriority {
    LOW,
    MEDIUM,
    HIGH,
    CRITICAL;

    public String display() {
        String s = this.name();
        return s.charAt(0) + s.substring(1).toLowerCase();
    }
}
