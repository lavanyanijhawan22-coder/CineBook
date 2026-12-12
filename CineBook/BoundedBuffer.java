import java.util.LinkedList;
import java.util.Queue;

// Producer-consumer with wait() and notifyAll().
// Producer waits when the buffer is FULL, consumer waits when it is EMPTY.
public class BoundedBuffer {

    private final Queue<Integer> items = new LinkedList<>();
    private final int capacity;

    BoundedBuffer(int capacity) {
        this.capacity = capacity;
    }

    public synchronized void put(int item) throws InterruptedException {
        while (items.size() == capacity) {
            wait();   // release the lock and wait until a consumer takes something
        }
        items.add(item);
        System.out.println("Produced " + item + " (buffer size " + items.size() + ")");
        notifyAll(); // wake up waiting consumers
    }

    public synchronized int take() throws InterruptedException {
        while (items.isEmpty()) {
            wait();   // release the lock and wait until a producer adds something
        }
        int item = items.remove();
        System.out.println("Consumed " + item + " (buffer size " + items.size() + ")");
        notifyAll(); // wake up waiting producers
        return item;
    }

    // Demo: producer makes 1..5, consumer takes 5 items. Returns the sum (expected 15).
    public static int demo() throws InterruptedException {

        BoundedBuffer buffer = new BoundedBuffer(2);
        int[] total = new int[1];

        Thread producer = new Thread(() -> {
            try {
                for (int i = 1; i <= 5; i++) {
                    buffer.put(i);
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        Thread consumer = new Thread(() -> {
            try {
                for (int i = 0; i < 5; i++) {
                    total[0] += buffer.take();
                }
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
        });

        producer.start();
        consumer.start();
        producer.join();
        consumer.join();

        return total[0];
    }
}
