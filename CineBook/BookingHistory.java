public class BookingHistory {

    // Display booking history, newest first (uses ListIterator in BookingManager)
    void displayHistory(BookingManager manager) {

        System.out.println("===== BOOKING HISTORY (newest first) =====");

        manager.displayNewestFirst();
    }
}
