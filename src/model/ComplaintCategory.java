package model;

/**
 * ComplaintCategory classifies the type/domain of a complaint.
 */
public enum ComplaintCategory {
    TECHNICAL,
    BILLING,
    SERVICE,
    PRODUCT,
    INFRASTRUCTURE,
    OTHER;

    public String display() {
        String s = this.name();
        return s.charAt(0) + s.substring(1).toLowerCase();
    }
}
