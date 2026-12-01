/**
 * Thrown when the user types "back" at any prompt.
 * Each menu catches it and returns to the previous screen.
 */
public class BackException extends RuntimeException {

    public BackException() {
        super("back");
    }
}
