import java.io.File;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

// Tests for the remaining syllabus topics (no MySQL needed).
// Run with:  javac *.java && java AdvancedTest
public class AdvancedTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) throws Exception {

        testAbstractAndRole();
        testComparableAndSorting();
        testWaitingListQueue();
        testPriorityQueueTopMovies();
        testStreamOperations();
        testCallableAndFuture();
        testScheduled();
        testRaceAndSynchronization();
        testProducerConsumer();
        testLambdaAndGenerics();
        testFileLessons();
        testInvalidSeatException();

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

    static ArrayList<Movie> sampleMovies() {
        ArrayList<Movie> movies = new ArrayList<>();
        movies.add(new Movie(1, "Inception", "Sci-Fi", 250, 8.8));
        movies.add(new Movie(4, "Frozen", "Animation", 180, 7.5));
        movies.add(new Movie(3, "Avengers", "Action", 200, 8.0));
        return movies;
    }

    static void testAbstractAndRole() {
        Customer c = new Customer(1, "Asha", "a@mail.com", "9999");
        check("abstract User: subclass Customer returns role", c.getRole().equals("Customer"));
        Admin a = new Admin(1, "Boss", "b@mail.com", "1");
        check("abstract User: subclass Admin returns role", a.getRole().equals("Admin"));
    }

    static void testComparableAndSorting() {
        MovieManager manager = new MovieManager();
        ArrayList<Movie> movies = sampleMovies();

        java.util.Collections.sort(movies);   // uses Comparable (natural order)
        check("Comparable: natural order puts Avengers first", movies.get(0).movieName.equals("Avengers"));

        ArrayList<Movie> byTitle = manager.sortMovies(sampleMovies(), "title");   // anonymous Comparator
        check("anonymous Comparator: title A to Z", byTitle.get(0).movieName.equals("Avengers"));

        ArrayList<Movie> byRating = manager.sortMovies(sampleMovies(), "rating");   // lambda Comparator
        check("lambda Comparator: highest rating first", byRating.get(0).movieName.equals("Inception"));
    }

    static void testWaitingListQueue() {
        WaitingList list = new WaitingList();
        list.join("Asha");
        list.join("Ravi");
        check("Queue: first joined is served first", "Asha".equals(list.serveNext()));
        check("Queue: second is served next", "Ravi".equals(list.serveNext()));
        check("Queue: empty gives null", list.serveNext() == null);
    }

    static void testPriorityQueueTopMovies() {
        ArrayList<Movie> top = ReportService.topMovies(sampleMovies(), 2);
        check("PriorityQueue: top 2 are Inception then Avengers",
              top.size() == 2 && top.get(0).movieName.equals("Inception") && top.get(1).movieName.equals("Avengers"));
    }

    static void testStreamOperations() {
        ArrayList<Movie> movies = sampleMovies();

        check("TreeSet: genres sorted (first is Action)", ReportService.sortedGenres(movies).first().equals("Action"));
        check("toSet: 3 different genres", ReportService.uniqueGenres(movies).size() == 3);
        check("joining: titles sorted and joined", ReportService.titlesJoined(movies).equals("Avengers, Frozen, Inception"));
        check("summarizingDouble: max rating 8.8", ReportService.ratingStats(movies).getMax() == 8.8);
        check("skip(1).limit(1) gives 1 movie", ReportService.page(movies, 1, 1).size() == 1);
        check("min(): cheapest price 180", ReportService.cheapestPrice(movies).get() == 180.0);
        check("findFirst(): first movie within 200 is Frozen",
              ReportService.firstWithinPrice(movies, 200).get().movieName.equals("Frozen"));

        Movie demo = new Movie(9, "Demo", "Demo", 100, 5);
        Screen full = new Screen(1, 1, "2D");
        Show fullShow = new Show(1, demo, full, "9 AM");
        fullShow.bookedSeats.add(1);
        ArrayList<Show> shows = new ArrayList<>(List.of(fullShow));
        check("anyMatch(): a full show is detected", ReportService.anyFullShow(shows));
    }

    static void testCallableAndFuture() throws Exception {
        ArrayList<Integer> results = TaskLessons.runCallables();
        check("Callable + Future: [120, 49, 5050]", results.equals(Arrays.asList(120, 49, 5050)));
    }

    static void testScheduled() throws Exception {
        String message = TaskLessons.runScheduled();
        check("ScheduledExecutorService returns the delayed result", message.startsWith("Reminder"));
    }

    static void testRaceAndSynchronization() throws Exception {
        int[] result = ThreadLessons.raceCondition();
        check("synchronized method: counter is exactly 200000", result[1] == 200000);

        int[] blocks = ThreadLessons.independentLocks();
        check("synchronized blocks: both counters are 200000", blocks[0] == 200000 && blocks[1] == 200000);
    }

    static void testProducerConsumer() throws Exception {
        check("wait/notify: producer-consumer total is 15", BoundedBuffer.demo() == 15);
    }

    static void testLambdaAndGenerics() {
        ArrayList<String> labels = LambdaLessons.highRatedLabels(sampleMovies());
        check("Predicate + Function: 2 movies rated 8.0 or more", labels.size() == 2);

        Box<String> box = new Box<>();
        box.store("CineBook");
        check("generic Box<String> stores and returns", box.get().equals("CineBook"));

        check("bounded generic method: largest of 3, 9, 4 is 9",
              Box.largest(Arrays.asList(3, 9, 4)) == 9);
        check("bounded generic method works with Strings", Box.largest(Arrays.asList("pear", "apple")).equals("pear"));
    }

    static void testFileLessons() throws Exception {
        check("byte streams: write and read back 'CineBook'",
              FileLessons.byteRoundTrip("test_bytes.bin").equals("CineBook"));
        new File("test_bytes.bin").delete();

        try (java.io.BufferedWriter w = new java.io.BufferedWriter(new java.io.FileWriter("test_numbers.txt"))) {
            w.write("10 20 30.5");
        }
        check("StreamTokenizer: 10 + 20 + 30.5 = 60.5", FileLessons.sumNumbers("test_numbers.txt") == 60.5);
        new File("test_numbers.txt").delete();

        try (java.io.BufferedWriter w = new java.io.BufferedWriter(new java.io.FileWriter("test_amounts.txt"))) {
            w.write("250\nabc\n180\n");
        }
        check("validation: 2 valid amounts, 'abc' skipped",
              FileLessons.countValidAmounts("test_amounts.txt") == 2);
        new File("test_amounts.txt").delete();
    }

    static void testInvalidSeatException() {
        InputValidator validator = new InputValidator();
        ArrayList<Integer> seats = new ArrayList<>(List.of(3, 11));
        boolean thrown = false;
        try {
            validator.checkSeats(seats, 10);
        } catch (InvalidInputException e) {
            thrown = true;
        }
        check("custom InvalidInputException is thrown for seat 11 of 10", thrown);
    }
}
