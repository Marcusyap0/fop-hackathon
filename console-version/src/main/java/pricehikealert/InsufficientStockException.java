package pricehikealert;

/**
 * InsufficientStockException - thrown when a sale asks for more units than are in stock.
 */
public class InsufficientStockException extends Exception {

    /** Creates the exception with a message that can be shown to the user. */
    public InsufficientStockException(String message) {
        super(message);
    }
}
