import java.io.File;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

// Tests for features that do NOT need MySQL.
// Run with:  javac *.java && java FeatureTest
public class FeatureTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) throws Exception {

        testSeatBooking();
        testDuplicateSeatInOneRequest();
        testAllOrNothing();
        testConcurrencyDemo();
        testStreamReports();
        testSortMovies();
        testCsvRoundTrip();
        testInvoiceThread();

        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
    }

    static void check(String name, boolean ok) {
        if (ok) {
            passed++;
            System.out.println("PASS: " + name);
        } else {
            failed++;
            System.out.println("FAIL: " + name);
        }
    }

    static ArrayList<Integer> seats(int... nums) {
        ArrayList<Integer> list = new ArrayList<>();
        for (int n : nums) {
            list.add(n);
        }
        return list;
    }

    // Returns true if the seats were booked, false if DuplicateSeatException was thrown
    static boolean tryReserve(BookingService service, Show show, ArrayList<Integer> seats) {
        try {
            service.reserveSeats(show, seats);
            return true;
        } catch (DuplicateSeatException e) {
            return false;
        }
    }

    static Show makeShow(Movie movie, int totalSeats) {
        return new Show(101, movie, new Screen(1, totalSeats, "2D"), "10:00 AM");
    }

    static Booking makeBooking(int id, Show show, double amount, ArrayList<Integer> seats) {
        Customer c = new Customer(id, "Asha" + id, "a@mail.com", "9999");
        return new Booking(id, c, show, seats, amount);
    }

    static void testSeatBooking() {
        BookingService service = new BookingService();
        Show show = makeShow(new Movie(1, "Inception", "Sci-Fi", 250, 8.8), 10);

        check("free seats can be booked", tryReserve(service, show, seats(1, 2)));
        check("taken seat is rejected", !tryReserve(service, show, seats(2)));
        check("available seats drop after booking", show.availableSeats() == 8);
    }

    static void testDuplicateSeatInOneRequest() {
        BookingService service = new BookingService();
        Show show = makeShow(new Movie(1, "Inception", "Sci-Fi", 250, 8.8), 10);
        check("same seat twice in one request is rejected", !tryReserve(service, show, seats(5, 5)));
        check("nothing booked after rejected request", show.bookedSeats.isEmpty());
    }

    static void testAllOrNothing() {
        BookingService service = new BookingService();
        Show show = makeShow(new Movie(1, "Inception", "Sci-Fi", 250, 8.8), 10);
        tryReserve(service, show, seats(2));
        boolean ok = tryReserve(service, show, seats(3, 2));   // 2 is taken
        check("request with one taken seat fails", !ok);
        check("seat 3 is NOT booked when request fails", !show.bookedSeats.contains(3));
    }

    static void testConcurrencyDemo() throws Exception {
        int successes = ConcurrencyDemo.run();
        check("concurrency demo: exactly 5 of 10 bookings succeed", successes == 5);
    }

    static void testStreamReports() {
        Movie inception = new Movie(1, "Inception", "Sci-Fi", 250, 8.8);
        Movie frozen = new Movie(4, "Frozen", "Animation", 180, 7.5);
        Movie interstellar = new Movie(2, "Interstellar", "Sci-Fi", 300, 8.7);

        Show s1 = makeShow(inception, 10);
        Show s2 = makeShow(frozen, 1);
        s2.bookedSeats.add(1);   // full show

        ArrayList<Booking> bookings = new ArrayList<>();
        bookings.add(makeBooking(1, s1, 250, seats(1)));
        bookings.add(makeBooking(2, s1, 500, seats(2, 3)));
        bookings.add(makeBooking(3, s2, 180, seats(4)));

        check("count() gives 3 bookings", ReportService.countBookings(bookings) == 3);
        check("reduce() gives total revenue 930", ReportService.totalRevenue(bookings) == 930.0);
        check("groupingBy gives Inception as most booked", ReportService.mostBookedMovie(bookings).equals("Inception"));

        ArrayList<Movie> movies = new ArrayList<>(List.of(inception, frozen, interstellar));
        check("distinct() gives 2 genres", ReportService.distinctGenres(movies).size() == 2);

        ArrayList<Show> shows = new ArrayList<>(List.of(s1, s2));
        check("filter() keeps only shows with free seats", ReportService.availableShows(shows).size() == 1);

        Map<Boolean, List<Booking>> parts = ReportService.splitByAmount(bookings, 500);
        check("partitioningBy: 1 booking >= 500", parts.get(true).size() == 1);
        check("partitioningBy: 2 bookings below 500", parts.get(false).size() == 2);

        check("max() gives highest rated movie", ReportService.highestRatedMovie(movies).get().movieName.equals("Inception"));
    }

    static void testSortMovies() {
        MovieManager manager = new MovieManager();
        ArrayList<Movie> movies = new ArrayList<>();
        movies.add(new Movie(1, "Inception", "Sci-Fi", 250, 8.8));
        movies.add(new Movie(4, "Frozen", "Animation", 180, 7.5));
        movies.add(new Movie(3, "Avengers", "Action", 200, 8.0));

        ArrayList<Movie> byTitle = manager.sortMovies(movies, "title");
        check("sort by title: Avengers first", byTitle.get(0).movieName.equals("Avengers"));

        ArrayList<Movie> byRating = manager.sortMovies(movies, "rating");
        check("sort by rating: Inception (8.8) first", byRating.get(0).movieName.equals("Inception"));
        check("original list is not changed by sorting", movies.get(0).movieName.equals("Inception"));
    }

    static void testCsvRoundTrip() throws Exception {
        Show show = makeShow(new Movie(1, "Inception", "Sci-Fi", 250, 8.8), 10);
        ArrayList<Booking> bookings = new ArrayList<>();
        bookings.add(makeBooking(1, show, 250, seats(1)));
        bookings.add(makeBooking(2, show, 500, seats(2, 3)));

        String file = "test_bookings.csv";
        BookingCsv.export(bookings, file);
        ArrayList<String[]> rows = BookingCsv.importFile(file);

        check("CSV import gives 2 rows (header skipped)", rows.size() == 2);
        check("first row starts with booking ID 1", rows.get(0)[0].equals("1"));
        check("second row has seats 2-3", rows.get(1)[5].equals("2-3"));
        new File(file).delete();
    }

    static void testInvoiceThread() throws Exception {
        Show show = makeShow(new Movie(1, "Inception", "Sci-Fi", 250, 8.8), 10);
        Booking booking = makeBooking(77, show, 250, seats(1));

        Thread t = new Thread(new InvoiceTask(booking, 0));
        t.start();
        t.join();

        File file = new File("invoices/invoice_77.txt");
        check("background invoice thread writes the file", file.exists());
        file.delete();
    }
}
