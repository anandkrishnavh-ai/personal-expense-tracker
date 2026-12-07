package model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;
import service.UserOperations;
import exception.InvalidUserException;
import exception.AuthenticationException;

/**
 * Base class for anyone who can use the tracker.
 * Fields are private (encapsulation) - only reachable through
 * getters/setters or the methods below.
 *
 * RegularUser and Admin extend this class (inheritance).
 */
@JsonTypeInfo(
        use = JsonTypeInfo.Id.NAME,
        include = JsonTypeInfo.As.PROPERTY,
        property = "role",
        defaultImpl = RegularUser.class
)
@JsonSubTypes({
        @JsonSubTypes.Type(value = RegularUser.class, name = "REGULAR_USER"),
        @JsonSubTypes.Type(value = Admin.class, name = "ADMIN")
})
public abstract class User implements UserOperations {

    private int id;
    private String username;
    private String password;
    private double salary;
    private double budget;
    private boolean loggedIn;

    public User() {
        this.loggedIn = false;
    }

    public User(String username, String password) {
        this.username = username;
        this.password = password;
        this.loggedIn = false;
    }

    // --- UserOperations implementation ---

    @Override
    public void register() throws InvalidUserException {
        if (username == null || username.trim().isEmpty()) {
            throw new InvalidUserException("Username cannot be empty");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new InvalidUserException("Password cannot be empty");
        }
    }

    @Override
    public void login(String enteredPassword) throws AuthenticationException {
        if (enteredPassword == null || !enteredPassword.equals(this.password)) {
            throw new AuthenticationException("Invalid username or password");
        }
        this.loggedIn = true;
    }

    @Override
    public void logout() {
        this.loggedIn = false;
    }

    /** Every kind of user gets a description; subclasses override this (polymorphism). */
    public abstract String getRole();

    public void setRole(String role) {
        // Handled by polymorphism / Jackson subtype resolution
    }

    // --- Getters / setters (encapsulation) ---

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPassword() {
        return password;
    }

    public void setPassword(String password) {
        this.password = password;
    }

    public double getSalary() {
        return salary;
    }

    public void setSalary(double salary) {
        this.salary = salary;
    }

    public double getBudget() {
        return budget;
    }

    public void setBudget(double budget) {
        this.budget = budget;
    }

    @JsonIgnore
    public boolean isLoggedIn() {
        return loggedIn;
    }

    public void setLoggedIn(boolean loggedIn) {
        this.loggedIn = loggedIn;
    }
}
