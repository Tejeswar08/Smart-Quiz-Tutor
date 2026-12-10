package backend;

/** Thrown when no valid answer option is selected. */
public class InvalidAnswerException extends Exception {
    public InvalidAnswerException(String message) {
        super(message);
    }
}
