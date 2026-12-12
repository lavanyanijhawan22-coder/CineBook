import java.io.IOException;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.DoubleSummaryStatistics;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.Set;

public class Main {

    static Scanner sc = new Scanner(System.in);

    // Invoice threads started during bookings (we wait for them before exit)
    static ArrayList<Thread> invoiceThreads = new ArrayList<>();

    public static void main(String[] args) {

        // Movies (IDs 1 to 4)
        Repository<Movie> movieRepo = new Repository<>();
        movieRepo.add(new Movie(1, "Inception", "Sci-Fi", 250, 8.8));
        movieRepo.add(new Movie(2, "Interstellar", "Sci-Fi", 300, 8.7));
        movieRepo.add(new Movie(3, "Avengers", "Action", 200, 8.0));
        movieRepo.add(new Movie(4, "Frozen", "Animation", 180, 7.5));

        // Customers. HashSet keeps every email once, so duplicates are caught.
        Repository<Customer> customerRepo = new Repository<>();
        CustomerDao customerDao = new CustomerDao();
        Set<String> emails = new HashSet<>();

        try {
            for (Customer saved : customerDao.findAll()) {
                customerRepo.add(saved);
                emails.add(saved.email);
            }
            System.out.println("Loaded " + customerRepo.count() + " customer(s) from database.");
        } catch (SQLException e) {
            System.out.println("Could not load customers from database: " + e.getMessage());
        }

        // Screens, theatre and shows
        Screen screen1 = new Screen(1, 100, "2D");
        Screen screen2 = new Screen(2, 80, "3D");

        Theatre theatre = new Theatre("CineBook Cinema", "Chandigarh", 2);

        ArrayList<Show> shows = new ArrayList<>();
        shows.add(new Show(101, movieRepo.findById(1), screen1, "10:00 AM"));
        shows.add(new Show(102, movieRepo.findById(2), screen2, "1:00 PM"));
        shows.add(new Show(103, movieRepo.findById(3), screen1, "4:00 PM"));
        shows.add(new Show(104, movieRepo.findById(4), screen2, "7:00 PM"));

        // One waiting list (Queue) per show. HashMap: show ID -> its waiting list.
        HashMap<Integer, WaitingList> waitingLists = new HashMap<>();

        // Managers and helpers
        MovieManager movieManager = new MovieManager();
        MovieSearch movieSearch = new MovieSearch();
        ShowManager showManager = new ShowManager();
        BookingManager bookingManager = new BookingManager();
        BookingHistory history = new BookingHistory();
        TicketGenerator ticketGenerator = new TicketGenerator();
        InputValidator validator = new InputValidator();

        // Load saved bookings (and their seats) from MySQL
        try {
            bookingManager.loadFromDatabase(customerRepo, shows);
            System.out.println("Loaded " + bookingManager.getAllBookings().size() + " booking(s) from database.");
        } catch (SQLException e) {
            System.out.println("Could not load bookings from database: " + e.getMessage());
        }

        Customer customer = null;

        int paymentId = 1;
        int choice = 0;

        while (choice != 8) {

            System.out.println("\n========== CINEBOOK ==========");
            System.out.println("1. View Movies");
            System.out.println("2. Search Movie");
            System.out.println("3. Register Customer");
            System.out.println("4. View Shows");
            System.out.println("5. Book Tickets");
            System.out.println("6. Booking History (newest first)");
            System.out.println("7. Cancel Booking");
            System.out.println("8. Exit");
            System.out.println("9. Sort Movies (title / rating / natural)");
            System.out.println("10. Reports (Stream API)");
            System.out.println("11. Export Booking History to CSV");
            System.out.println("12. Import CSV and show rows");
            System.out.println("13. Concurrency Demo (ExecutorService + synchronization)");
            System.out.println("14. Waiting List for a show (Queue)");
            System.out.println("15. Thread Lessons (lifecycle, race, block, wait/notify)");
            System.out.println("16. Callable, Future and Scheduled tasks");
            System.out.println("17. Lambda and Generics demo");
            System.out.println("18. Update or Delete Customer (JDBC)");
            System.out.println("19. Database Info (metadata)");
            System.out.println("20. File Lessons (byte streams, StreamTokenizer)");
            System.out.print("Enter your choice: ");

            choice = readInt();

            switch (choice) {

                case 1:
                    movieManager.displayAllMovies(movieRepo.findAll());
                    break;

                case 2:
                    System.out.print("Enter movie name: ");
                    String name = sc.nextLine();

                    movieSearch.searchMovie(movieRepo.findAll(), name);
                    break;

                case 3:
                    System.out.print("Enter your name: ");
                    String customerName = sc.nextLine();

                    System.out.print("Enter your email: ");
                    String email = sc.nextLine();

                    System.out.print("Enter your phone: ");
                    String phone = sc.nextLine();

                    if (!validator.validateName(customerName) || !validator.validateEmail(email)) {
                        System.out.println("Invalid customer details!");
                        break;
                    }

                    if (emails.contains(email)) {
                        System.out.println("This email is already registered!");
                        break;
                    }

                    customer = new Customer(customerRepo.nextId(), customerName, email, phone);
                    customerRepo.add(customer);
                    emails.add(email);

                    try {
                        customerDao.save(customer);
                        System.out.println("Customer registered successfully!");
                    } catch (SQLException e) {
                        System.out.println("Could not save customer to database: " + e.getMessage());
                    }

                    customer.displayCustomer();
                    break;

                case 4:
                    theatre.displayTheatre();

                    System.out.println("\nAVAILABLE SHOWS");
                    showManager.displayAllShows(shows);
                    break;

                case 5:

                    if (customer == null) {
                        System.out.println("Please register first!");
                        break;
                    }

                    System.out.println("\nAVAILABLE SHOWS");
                    showManager.displayAllShows(shows);

                    System.out.print("Enter Show ID: ");
                    int showId = readInt();

                    Show selectedShow = findShow(shows, showId);

                    if (selectedShow == null) {
                        System.out.println("Invalid Show ID!");
                        break;
                    }

                    System.out.print("Enter number of tickets: ");
                    int tickets = readInt();

                    if (!validator.validateTickets(tickets)) {
                        System.out.println("Invalid ticket quantity!");
                        break;
                    }

                    System.out.print("Enter " + tickets + " seat number(s), separated by commas (e.g. 3,4): ");
                    ArrayList<Integer> seats = readSeats();

                    if (seats == null) {
                        System.out.println("Seat numbers must be numbers!");
                        break;
                    }

                    if (seats.size() != tickets) {
                        System.out.println("Number of seats must match number of tickets!");
                        break;
                    }

                    // throws + custom exception: checkSeats() throws InvalidInputException
                    try {
                        validator.checkSeats(seats, selectedShow.screen.totalSeats);
                    } catch (InvalidInputException e) {
                        System.out.println("Invalid seat: " + e.getMessage());
                        break;
                    }

                    double amount = selectedShow.movie.price * tickets;
                    double discount = 0;

                    System.out.print("Apply MOVIE10 coupon? (yes/no): ");
                    String answer = sc.nextLine();

                    if (answer.equalsIgnoreCase("yes")) {
                        Coupon coupon = new Coupon("MOVIE10", 10);
                        discount = coupon.calculateDiscount(amount);
                        System.out.println("Coupon applied!");
                    }

                    double finalAmount = amount - discount;

                    System.out.println("\n1. UPI");
                    System.out.println("2. Card");
                    System.out.println("3. Cash");
                    System.out.print("Choose payment method: ");

                    int paymentChoice = readInt();

                    Payment payment;

                    if (paymentChoice == 1) {

                        System.out.print("Enter UPI ID: ");
                        String upi = sc.nextLine();
                        payment = new UpiPayment(paymentId, finalAmount, upi);

                    } else if (paymentChoice == 2) {

                        System.out.print("Enter demo card number: ");
                        String card = sc.nextLine();
                        payment = new CardPayment(paymentId, finalAmount, card);

                    } else if (paymentChoice == 3) {

                        System.out.print("Enter cash received: ");
                        double cash = readDouble();

                        if (cash < finalAmount) {
                            System.out.println("Insufficient cash!");
                            break;
                        }
                        payment = new CashPayment(paymentId, finalAmount, cash);

                    } else {
                        System.out.println("Invalid payment method!");
                        break;
                    }

                    // Reserve seats (synchronized) and save to MySQL (transaction)
                    int bookingId = bookingManager.nextBookingId();
                    Booking booking = new Booking(bookingId, customer, selectedShow, seats, finalAmount);

                    try {
                        bookingManager.createBooking(booking);
                    } catch (DuplicateSeatException e) {
                        System.out.println("Booking failed: " + e.getMessage());
                        System.out.println("Tip: use option 14 to join the waiting list for this show.");
                        break;
                    } catch (SQLException e) {
                        System.out.println("Booking failed, could not save to database: " + e.getMessage());
                        break;
                    }

                    payment.displayPayment();

                    Ticket ticket = ticketGenerator.generateTicket(booking);
                    ticket.displayTicket();

                    Invoice invoice = new Invoice(bookingId, booking, discount);
                    invoice.displayInvoice();

                    // Invoice file is written in a background thread
                    Thread invoiceThread = new Thread(new InvoiceTask(booking, discount));
                    invoiceThread.start();
                    invoiceThreads.add(invoiceThread);

                    new Notification("Your movie booking is successful!").sendNotification();

                    paymentId++;
                    break;

                case 6:
                    history.displayHistory(bookingManager);
                    break;

                case 7:
                    System.out.print("Enter Booking ID to cancel: ");
                    int cancelId = readInt();

                    try {
                        bookingManager.cancelBooking(cancelId);
                    } catch (BookingNotFoundException e) {
                        System.out.println(e.getMessage());
                    } catch (SQLException e) {
                        System.out.println("Could not cancel in database: " + e.getMessage());
                    }
                    break;

                case 8:
                    System.out.println("Thank you for using CineBook!");
                    break;

                case 9:
                    System.out.print("Sort by (title / rating / natural): ");
                    String sortBy = sc.nextLine();

                    movieManager.displayAllMovies(movieManager.sortMovies(movieRepo.findAll(), sortBy));
                    break;

                case 10:
                    showReports(bookingManager, movieRepo, shows);
                    break;

                case 11:
                    try {
                        BookingCsv.export(bookingManager.getAllBookings(), "booking_history.csv");
                        System.out.println("Exported to booking_history.csv");
                    } catch (IOException e) {
                        System.out.println("Export failed: " + e.getMessage());
                    }
                    break;

                case 12:
                    try {
                        ArrayList<String[]> rows = BookingCsv.importFile("booking_history.csv");
                        System.out.println("Rows read: " + rows.size());
                        for (String[] row : rows) {
                            System.out.println(Arrays.toString(row));
                        }
                    } catch (IOException | IllegalStateException e) {
                        System.out.println("Import failed (run option 11 first): " + e.getMessage());
                    }
                    break;

                case 13:
                    try {
                        ConcurrencyDemo.run();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.out.println("Demo was interrupted.");
                    }
                    break;

                case 14:
                    System.out.print("Enter Show ID for the waiting list: ");
                    int waitShowId = readInt();

                    if (findShow(shows, waitShowId) == null) {
                        System.out.println("Invalid Show ID!");
                        break;
                    }

                    waitingListMenu(waitingLists, waitShowId);
                    break;

                case 15:
                    try {
                        ThreadLessons.basicThreads();
                        ThreadLessons.lifecycle();
                        ThreadLessons.raceCondition();
                        ThreadLessons.independentLocks();
                        System.out.println("Producer-consumer total: " + BoundedBuffer.demo() + " (expected 15)");
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        System.out.println("Thread lesson was interrupted.");
                    }
                    break;

                case 16:
                    try {
                        System.out.println("Callable results (factorial 5, square 7, sum 1..100): " + TaskLessons.runCallables());
                        System.out.println("Scheduled: " + TaskLessons.runScheduled());
                    } catch (Exception e) {
                        System.out.println("Task failed: " + e.getMessage());
                    }
                    break;

                case 17:
                    ArrayList<String> highRated = LambdaLessons.highRatedLabels(movieRepo.findAll());
                    LambdaLessons.printLabels(highRated);

                    Box<String> box = new Box<>();
                    box.store("Hello generics");
                    System.out.println("Box<String>: " + box.get());
                    System.out.println("Largest number: " + Box.largest(Arrays.asList(3, 9, 4)));
                    break;

                case 18:
                    updateOrDeleteCustomer(customerDao, customerRepo, emails);
                    break;

                case 19:
                    try {
                        DbInfo.show();
                    } catch (SQLException e) {
                        System.out.println("Could not read database info: " + e.getMessage());
                    }
                    break;

                case 20:
                    try {
                        FileLessons.demo();
                    } catch (IOException e) {
                        System.out.println("File lesson failed: " + e.getMessage());
                    }
                    break;

                default:
                    System.out.println("Invalid choice!");
            }
        }

        // Wait for all background invoice threads to finish before closing
        for (Thread t : invoiceThreads) {
            try {
                t.join();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        }

        sc.close();
    }

    // Find a show by ID
    static Show findShow(ArrayList<Show> shows, int showId) {
        for (Show s : shows) {
            if (s.showId == showId) {
                return s;
            }
        }
        return null;
    }

    // Waiting list for one show (Queue)
    static void waitingListMenu(HashMap<Integer, WaitingList> lists, int showId) {

        WaitingList list = lists.computeIfAbsent(showId, id -> new WaitingList());

        System.out.println("1. Join waiting list   2. Serve next customer   3. Show list");
        System.out.print("Choose: ");
        int option = readInt();

        if (option == 1) {
            System.out.print("Enter customer name: ");
            list.join(sc.nextLine());
            System.out.println("Added. People waiting: " + list.size());
        } else if (option == 2) {
            String next = list.serveNext();
            System.out.println(next == null ? "Nobody is waiting." : "Now serving: " + next);
        } else {
            System.out.println("Waiting list for show " + showId + ":");
            list.display();
        }
    }

    // Update a customer's phone or delete the customer (JDBC UPDATE and DELETE)
    static void updateOrDeleteCustomer(CustomerDao dao, Repository<Customer> customers, Set<String> emails) {

        System.out.print("Enter Customer ID: ");
        int id = readInt();

        Customer found = customers.findById(id);
        if (found == null) {
            System.out.println("Customer not found!");
            return;
        }

        System.out.println("1. Update phone   2. Delete customer");
        System.out.print("Choose: ");
        int option = readInt();

        try {
            if (option == 1) {
                System.out.print("New phone: ");
                String newPhone = sc.nextLine();
                int rows = dao.updatePhone(id, newPhone);
                found.phone = newPhone;
                System.out.println("Rows updated: " + rows);

            } else if (option == 2) {
                int rows = dao.delete(id);
                customers.removeById(id);
                emails.remove(found.email);
                System.out.println("Rows deleted: " + rows);
            }
        } catch (SQLException e) {
            // Usually a foreign key error: the customer still has bookings
            System.out.println("Database error: " + e.getMessage());
        }
    }

    // Stream API reports
    static void showReports(BookingManager bookingManager, Repository<Movie> movieRepo, ArrayList<Show> shows) {

        ArrayList<Booking> all = bookingManager.getAllBookings();
        ArrayList<Movie> movies = movieRepo.findAll();

        System.out.println("Total bookings: " + ReportService.countBookings(all));
        System.out.println("Total revenue: Rs. " + ReportService.totalRevenue(all));
        System.out.println("Most booked movie: " + ReportService.mostBookedMovie(all));

        System.out.println("Top 2 movies (PriorityQueue): " + ReportService.topMovies(movies, 2));
        System.out.println("Genres sorted (TreeSet): " + ReportService.sortedGenres(movies));
        System.out.println("All titles (joining): " + ReportService.titlesJoined(movies));

        DoubleSummaryStatistics stats = ReportService.ratingStats(movies);
        System.out.println("Ratings: average " + stats.getAverage() + ", max " + stats.getMax());

        System.out.println("Second movie only (skip 1, limit 1): " + ReportService.page(movies, 1, 1).get(0).movieName);
        System.out.println("Any show full? " + ReportService.anyFullShow(shows));
        System.out.println("Cheapest ticket: Rs. " + ReportService.cheapestPrice(movies).orElse(0.0));
        ReportService.firstWithinPrice(movies, 200)
                .ifPresent(m -> System.out.println("First movie within Rs. 200: " + m.movieName));

        System.out.println("Shows with free seats:");
        for (Show s : ReportService.availableShows(shows)) {
            System.out.println("  " + s.movie.movieName + " at " + s.showTime + " (" + s.availableSeats() + " seats free)");
        }

        Map<Boolean, List<Booking>> parts = ReportService.splitByAmount(all, 500);
        System.out.println("Bookings of Rs. 500 or more: " + parts.get(true).size());
        System.out.println("Bookings below Rs. 500: " + parts.get(false).size());
    }

    // Reads seat numbers like "3,4,5". Returns null if input is not numbers.
    static ArrayList<Integer> readSeats() {

        String line = sc.nextLine();
        ArrayList<Integer> seats = new ArrayList<>();

        try {
            for (String part : line.split(",")) {
                seats.add(Integer.parseInt(part.trim()));
            }
        } catch (NumberFormatException e) {
            return null;
        }
        return seats;
    }

    // Read integer safely
    static int readInt() {

        while (true) {
            try {
                return Integer.parseInt(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid number: ");
            }
        }
    }

    // Read decimal number safely
    static double readDouble() {

        while (true) {
            try {
                return Double.parseDouble(sc.nextLine());
            } catch (NumberFormatException e) {
                System.out.print("Enter a valid amount: ");
            }
        }
    }
}
