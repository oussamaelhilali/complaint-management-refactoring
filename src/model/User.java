package model;

/**
 * User represents a person using the system - either a normal complaint
 * raising user, or an administrator. Demonstrates ENCAPSULATION: all
 * fields are private and accessed only through public getters/setters.
 */
public class User {

    private String userId;     // unique id, e.g. USR1001
    private String name;
    private String email;
    private String password;   // stored as plain text for this student project
    private UserRole role;     // USER or ADMIN

    public User(String userId, String name, String email, String password, UserRole role) {
        this.userId = userId;
        this.name = name;
        this.email = email;
        this.password = password;
        this.role = role;
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public UserRole getRole() {
        return role;
    }

    public void setRole(UserRole role) {
        this.role = role;
    }

    @Override
    public String toString() {
        return "User{" +
                "userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", email='" + email + '\'' +
                ", role=" + role +
                '}';
    }
}
