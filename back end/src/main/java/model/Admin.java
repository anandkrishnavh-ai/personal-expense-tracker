package model;

import com.fasterxml.jackson.annotation.JsonIgnore;

/**
 * An admin account - same as RegularUser, plus permission to view
 * data across all users (not wired into the UI yet, but the model
 * supports it for whenever you build an admin view).
 */
public class Admin extends User {

    public Admin() {
        super();
    }

    public Admin(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }

    @JsonIgnore
    public boolean canViewAllUsers() {
        return true;
    }
}
