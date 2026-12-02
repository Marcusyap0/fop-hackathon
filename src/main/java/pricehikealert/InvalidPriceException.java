package pricehikealert;

/**
 * InvalidPriceException - thrown when a price, cost or percentage is zero, negative or out of range.
 */
public class InvalidPriceException extends Exception {

    /** Creates the exception with a message that can be shown to the user. */
    public InvalidPriceException(String message) {
        super(message);
    }
}
