# CineBook - Viva Notes (Modules M0 and M1)

## M0 - Housekeeping
- `.gitignore`: stops `.class` files from being uploaded to GitHub.
- `.gitattributes`: keeps line endings the same across Windows and Linux.

## M1 - Generics, Interface, IDs, HashMap, Iterator

**Identifiable (interface)**
- A contract: any class that implements it must have `getId()`.
- Movie, Customer and Booking all implement it.

**Repository<T> (generic class)**
- One class that stores Movies, Customers or Bookings. `T` is replaced by the real type.
- `ArrayList` keeps the order the items were added.
- `HashMap` lets `findById()` find an item quickly without a loop.
- `nextId()` gives unique IDs (1, 2, 3...).
- `removeById()` uses an `Iterator`, which is the safe way to remove an item while looping.
- `findAll()` returns a copy, so outside code cannot change the list by mistake.

**Changes in existing files**
- `Movie`, `Customer`, `Booking`: have an ID and `getId()`.
- `BookingManager`: now uses `Repository<Booking>`.
- `Cancellation`: uses `Repository.removeById()`.
- `Main`: movies and customers are stored in repositories. Customer and booking IDs come from `nextId()`, so they no longer stay at 1.

**Tests**
- `RepositoryTest.java` has 11 checks (run `java RepositoryTest`). All pass.

**Likely viva questions**
- Why a generic class? To write the storage code once and use it for three types.
- Why both ArrayList and HashMap? The list keeps order, the map gives fast lookup by ID.
- Why an interface? It forces every stored type to provide `getId()`.
- Why an Iterator to remove? Removing from an ArrayList inside a for-each loop throws `ConcurrentModificationException`.

## Modules added in this round

**Seats (HashSet + custom exceptions)**
- `Show.bookedSeats` is a `HashSet`, so the same seat number is never stored twice.
- `DuplicateSeatException` (custom checked exception) is thrown when a seat is taken.
- `BookingService.reserveSeats()` checks all seats first, then books them together. If one seat is taken, none are booked.

**Synchronization**
- `synchronized (show)` in `BookingService`: only one customer at a time can check and book seats for the same show.
- `ConcurrencyDemo` shows it: 10 customers, 5 seats, result is exactly 5 successes.

**ExecutorService**
- `Executors.newFixedThreadPool(4)` runs the 10 booking tasks. `shutdown()` and `awaitTermination()` wait for them to finish.

**Thread + Runnable**
- `InvoiceTask implements Runnable`: writes the invoice file in the background.
- `new Thread(task).start()` runs it. `join()` at exit waits for all invoice threads.

**Booking JDBC (transactions)**
- `BookingDao.save()`: `setAutoCommit(false)`, inserts booking and seats, then `commit()`. On error, `rollback()`.
- `BookingDao.delete()`: same transaction pattern for cancellation.
- `BookingDao.loadAll()`: rebuilds bookings and their seats from MySQL at startup.

**Lambda and Stream API**
- `MovieManager.sortMovies()`: lambda as Comparator, sort by title or rating.
- `ReportService`: `filter`, `map`, `reduce`, `groupingBy`, `counting`, `distinct`, `partitioningBy`, `max`.

**File handling**
- `BookingCsv.export()`: `BufferedWriter` with try-with-resources.
- `BookingCsv.importFile()`: `BufferedReader` with try-with-resources.

**Tests**
- `RepositoryTest` (11) and `FeatureTest` (23) run without MySQL. The database parts still need a manual test on your PC.

## Remaining syllabus topics (added in the last round)

**OOP:** `User` is an abstract class with an abstract `getRole()`. `Customer` and `Admin` must implement it. `InvalidInputException` (custom) is thrown by `InputValidator.checkSeats()` using `throws`.

**Collections:**
- `HashSet` (`emails` in Main): stops duplicate email registration.
- `HashMap` (`waitingLists`): show ID to its waiting list.
- `Queue` with `ArrayDeque` (`WaitingList`): first in, first out. `offer`, `poll`, and an `Iterator` to display.
- `PriorityQueue` (`ReportService.topMovies`): top movies by rating.
- `TreeSet` (`sortedGenres`): sorted genres.
- `ListIterator` (`displayNewestFirst`): booking history from newest to oldest.
- `Comparable` (`Movie.compareTo`) and `Comparator`: anonymous class for title, lambda for rating.

**Multithreading:**
- `ThreadLessons`: a `Thread` subclass and a `Runnable` lambda, `start`, `join`, `sleep`, `interrupt`, `getState()` (NEW, TIMED_WAITING, TERMINATED), daemon, priority, `yield`.
- Race condition: `UnsafeCounter` (wrong count) vs `SafeCounter` (synchronized method, exact count).
- `synchronized` block with two separate locks.
- `BoundedBuffer`: `wait()` and `notifyAll()` for producer-consumer.
- `TaskLessons`: `Callable` and `Future.get()`, `ScheduledExecutorService`.
- Deadlock: when two threads wait for each other's locks forever. We avoid it by always locking one thing at a time, and explain it in the viva.

**JDBC:**
- `CustomerDao.updatePhone()` (UPDATE) and `delete()` (DELETE). Delete fails if the customer still has bookings, which shows `SQLException`.
- `DbInfo`: `DatabaseMetaData` (database and driver info), `ResultSetMetaData` (columns), and a `Statement` query.
- Booking transactions: `commit()` on success, `rollback()` on error, and SQL state and error code are printed.

**Lambda and Streams:**
- `LambdaLessons`: `Predicate`, `Function`, `Consumer` (with `System.out::println`), `Supplier`.
- `ReportService`: `reduce`, `groupingBy`, `counting`, `distinct`, `partitioningBy`, `max`, `min`, `skip`, `limit`, `findFirst`, `anyMatch`, `joining`, `toSet`, `summarizingDouble`.

**Generics:** `Box<T>` stores any type. `Box.largest()` uses a bound: `T extends Comparable<T>`.

**File handling:**
- Byte streams: `FileOutputStream` and `FileInputStream` (`FileLessons.byteRoundTrip`).
- Character streams: `BufferedWriter`, `BufferedReader`, `FileReader`.
- `StreamTokenizer`: adds numbers in a text file.
- Validation with multi-catch (`IOException | IllegalStateException`) and `finally` (`countValidAmounts`).

**Tests:** `RepositoryTest` (11), `FeatureTest` (23), and `AdvancedTest` (30) run without MySQL. Database parts still need a manual test on your PC.
