package model;

/**
 * An ordinary account - can manage their own expenses/budget only.
 */
public class RegularUser extends User {

    public RegularUser() {
        super();
    }

    public RegularUser(String username, String password) {
        super(username, password);
    }

    @Override
    public String getRole() {
        return "REGULAR_USER";
    }
}
