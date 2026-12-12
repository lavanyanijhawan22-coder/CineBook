// Custom checked exception: thrown when a booking ID does not exist.
public class BookingNotFoundException extends Exception {

    public BookingNotFoundException(String message) {
        super(message);
    }
}
