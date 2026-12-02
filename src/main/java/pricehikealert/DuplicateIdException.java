package pricehikealert;

/**
 * DuplicateIdException - thrown when a new product, supplier or user uses an ID that already exists.
 */
public class DuplicateIdException extends Exception {

    /** Creates the exception with a message that can be shown to the user. */
    public DuplicateIdException(String message) {
        super(message);
    }
}
