package model;

/**
 * UserRole distinguishes a normal complaint-raising user from an admin
 * who manages/resolves complaints. Used for role-based access control.
 */
public enum UserRole {
    USER,
    ADMIN
}
