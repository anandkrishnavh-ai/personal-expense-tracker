package exception;
/**
 * Thrown when an expense or income amount is invalid
 * (e.g. zero, negative, or not a real number).
 */
public class InvalidAmountException extends Exception {
    public InvalidAmountException(String message) {
        super(message);
    }
}