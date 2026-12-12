import java.sql.SQLException;
import java.util.ArrayList;
import java.util.ListIterator;

// Central place for bookings: keeps them in memory (Repository) and in MySQL (BookingDao).
public class BookingManager {

    private final Repository<Booking> repository = new Repository<>();
    private final BookingDao bookingDao = new BookingDao();
    private final BookingService bookingService = new BookingService();

    // Next booking ID (1, 2, 3, ...)
    int nextBookingId() {
        return repository.nextId();
    }

    // Reserve seats, save to MySQL, then keep in memory.
    // If the database save fails, the seats are released again.
    void createBooking(Booking booking) throws DuplicateSeatException, SQLException {

        bookingService.reserveSeats(booking.show, booking.seatNumbers);

        try {
            bookingDao.save(booking);
        } catch (SQLException e) {
            bookingService.releaseSeats(booking.show, booking.seatNumbers);
            throw e;
        }

        repository.add(booking);
        System.out.println("Booking added successfully!");
    }

    // Cancel a booking: delete from MySQL, free the seats, remove from memory
    void cancelBooking(int bookingId) throws BookingNotFoundException, SQLException {

        Booking booking = repository.findById(bookingId);
        if (booking == null) {
            throw new BookingNotFoundException("Booking ID " + bookingId + " not found!");
        }

        bookingDao.delete(bookingId);
        bookingService.releaseSeats(booking.show, booking.seatNumbers);
        repository.removeById(bookingId);

        System.out.println("Booking cancelled successfully!");
    }

    // Load saved bookings when the program starts
    void loadFromDatabase(Repository<Customer> customers, ArrayList<Show> shows) throws SQLException {
        for (Booking b : bookingDao.loadAll(customers, shows)) {
            repository.add(b);
        }
    }

    // Find one booking by its ID
    Booking findBooking(int bookingId) {
        return repository.findById(bookingId);
    }

    // Copy of all bookings (used by reports and CSV)
    ArrayList<Booking> getAllBookings() {
        return repository.findAll();
    }

    // Display all bookings (used by Booking History)
    void displayAllBookings() {

        for (Booking b : repository.findAll()) {

            b.displayBooking();

            System.out.println("--------------------");
        }
    }

    // Display bookings from the last one to the first (ListIterator can walk backwards)
    void displayNewestFirst() {

        ArrayList<Booking> list = repository.findAll();
        ListIterator<Booking> it = list.listIterator(list.size());

        while (it.hasPrevious()) {
            Booking b = it.previous();
            b.displayBooking();
            System.out.println("--------------------");
        }
    }
}
