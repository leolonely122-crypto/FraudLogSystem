package model;

public class User {
    private String username;
    private String passwordHash;
    private String role; // "ADMIN" or "ANALYST"

    public User(String username, String passwordHash, String role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getRole() { return role; }

    @Override
    public String toString() {
        return username + "," + passwordHash + "," + role;
    }

    public static User fromString(String line) {
        String[] parts = line.split(",");
        if (parts.length != 3) return null;
        return new User(parts[0], parts[1], parts[2]);
    }
}
