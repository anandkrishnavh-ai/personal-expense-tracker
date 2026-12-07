
package exception;/**
 * Thrown when a login attempt fails
 * (wrong username, wrong password, or empty fields).
 */
public class AuthenticationException extends Exception {
    public AuthenticationException(String message) {
        super(message);
    }
}