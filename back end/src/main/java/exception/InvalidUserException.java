package exception;
/**
 * Thrown when user details are invalid during registration
 * (e.g. empty username, username already taken, weak password).
 */
public class InvalidUserException extends Exception {
    public InvalidUserException(String message) {
        super(message);
    }
}