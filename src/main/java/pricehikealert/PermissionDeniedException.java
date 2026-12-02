package pricehikealert;

/**
 * PermissionDeniedException - thrown when a Staff user tries to do something only the Owner may do.
 */
public class PermissionDeniedException extends Exception {

    /** Creates the exception with a message that can be shown to the user. */
    public PermissionDeniedException(String message) {
        super(message);
    }
}
