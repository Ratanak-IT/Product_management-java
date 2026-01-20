// package model;
// User.java
// Model class for User
// Represents a user entity with role
package model;

public class User {
    private String username;
    private String password; // Plain text for simplicity - Use hashing in production
    private Role role;

    public User(String username, String password, Role role) {
        this.username = username;
        this.password = password;
        this.role = role;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }

    public Role getRole() {
        return role;
    }
}