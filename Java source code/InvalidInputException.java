package pricehikealert;

/**
 * InvalidInputException - thrown for input that is badly formed or refers to something that does not exist.
 */
public class InvalidInputException extends Exception {

    /** Creates the exception with a message that can be shown to the user. */
    public InvalidInputException(String message) {
        super(message);
    }
}
