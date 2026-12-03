package pricehikealert;

/**
 * AIServiceException - thrown by AIHelper when the AI cannot be reached (no key, no internet, or a bad reply).
 */
public class AIServiceException extends Exception {

    /** Creates the exception with a message that can be shown to the user. */
    public AIServiceException(String message) {
        super(message);
    }
}
