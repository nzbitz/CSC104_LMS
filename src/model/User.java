package model;

// Parent class (Lecture 6: Class vs Object, Encapsulation, Constructor, 'this', Method Overloading)
public class User {
    // Encapsulation: private attributes
    private String userId;
    private String name;
    private String username;
    private String password;

    // Constructor using 'this' keyword
    public User(String userId, String name, String username, String password) {
        this.userId = userId;
        this.name = name;
        this.username = username;
        this.password = password;
    }

    // Public getters and setters
    public String getUserId() { return userId; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPassword() { return password; }
    public void setPassword(String password) { this.password = password; }

    // Method Overloading #1: login without parameters
    public boolean login() {
        return true;
    }

    // Method Overloading #2: login with username and password (case-insensitive username)
    public boolean login(String username, String password) {
        if (username == null || password == null) {
            return false;
        }
        return this.username.equalsIgnoreCase(username.trim()) && this.password.equals(password);
    }

    public void logout() {
        // Session ended by UI
    }

    // Methods overridden by Admin and Librarian
    public String getRole() {
        return "User";
    }

    public String displayInfo() {
        return name + " (" + userId + ")";
    }
}
