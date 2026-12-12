// Custom (user-defined) checked exception.
// Thrown when a customer tries to book a seat that is already taken.
public class DuplicateSeatException extends Exception {

    public DuplicateSeatException(String message) {
        super(message);
    }
}
