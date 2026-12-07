
package service;
import exception.InvalidUserException;
import exception.AuthenticationException;

/**
 * Contract for anything that can register, log in, and log out.
 * Implemented by User (and inherited by its subclasses).
 */
public interface UserOperations {
    void register() throws InvalidUserException;
    void login(String enteredPassword) throws AuthenticationException;
    void logout();
}