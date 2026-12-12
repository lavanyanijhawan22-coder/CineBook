import java.util.ArrayList;
import java.util.HashSet;

// Seat reservation logic.
// synchronized (show) = only ONE customer at a time can check and book seats for the same show.
public class BookingService {

    // Reserve all seats or none of them
    public void reserveSeats(Show show, ArrayList<Integer> seats) throws DuplicateSeatException {

        // Same seat twice in one request is also a duplicate
        if (new HashSet<>(seats).size() != seats.size()) {
            throw new DuplicateSeatException("You entered the same seat more than once!");
        }

        synchronized (show) {
            // Step 1: check ALL seats first
            for (int seat : seats) {
                if (show.bookedSeats.contains(seat)) {
                    throw new DuplicateSeatException("Seat " + seat + " is already booked for this show!");
                }
            }
            // Step 2: all are free, so book them together
            show.bookedSeats.addAll(seats);
        }
    }

    // Free seats again (used when a booking is cancelled or saving failed)
    public void releaseSeats(Show show, ArrayList<Integer> seats) {

        synchronized (show) {
            show.bookedSeats.removeAll(seats);
        }
    }
}
