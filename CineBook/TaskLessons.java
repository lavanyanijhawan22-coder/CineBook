import java.util.ArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.ScheduledFuture;
import java.util.concurrent.TimeUnit;

// Callable (returns a value), Future (holds the result) and ScheduledExecutorService (delayed task).
public class TaskLessons {

    static int factorial(int n) {
        int result = 1;
        for (int i = 2; i <= n; i++) {
            result *= i;
        }
        return result;
    }

    static int square(int n) {
        return n * n;
    }

    static int sumUpTo(int n) {
        int sum = 0;
        for (int i = 1; i <= n; i++) {
            sum += i;
        }
        return sum;
    }

    // Returns [120, 49, 5050]
    static ArrayList<Integer> runCallables() throws Exception {

        ExecutorService pool = Executors.newFixedThreadPool(3);

        // A lambda that returns a value is a Callable<Integer>
        Future<Integer> f1 = pool.submit(() -> factorial(5));
        Future<Integer> f2 = pool.submit(() -> square(7));
        Future<Integer> f3 = pool.submit(() -> sumUpTo(100));

        ArrayList<Integer> results = new ArrayList<>();
        results.add(f1.get());   // get() waits for the result
        results.add(f2.get());
        results.add(f3.get());

        pool.shutdown();
        pool.awaitTermination(5, TimeUnit.SECONDS);
        return results;
    }

    // Runs a task after a delay and returns its message
    static String runScheduled() throws Exception {

        ScheduledExecutorService scheduler = Executors.newScheduledThreadPool(1);
        ScheduledFuture<String> future = scheduler.schedule(
            () -> "Reminder sent after 500 ms", 500, TimeUnit.MILLISECONDS);

        String message = future.get();
        scheduler.shutdown();
        return message;
    }
}
