// Thread basics, lifecycle, race condition and synchronization.
public class ThreadLessons {

    // 1. A class that EXTENDS Thread
    static class PrintThread extends Thread {

        PrintThread(String name) {
            super(name);
        }

        @Override
        public void run() {
            for (int i = 1; i <= 3; i++) {
                System.out.println(getName() + " step " + i);
            }
        }
    }

    // 2. Thread (extends) and Runnable (implements, or a lambda)
    static void basicThreads() throws InterruptedException {

        Thread t1 = new PrintThread("Thread-A");
        Thread t2 = new Thread(() -> {
            for (int i = 1; i <= 3; i++) {
                System.out.println(Thread.currentThread().getName() + " step " + i);
            }
        }, "Runnable-B");

        t1.start();   // start() creates a new thread and calls run()
        t2.start();

        t1.join();    // join() waits until the thread finishes
        t2.join();
        System.out.println("Both threads finished.");
    }

    // 3. sleep, interrupt, getState, daemon and priority
    static void lifecycle() throws InterruptedException {

        Thread sleeper = new Thread(() -> {
            try {
                Thread.sleep(5000);
                System.out.println("Sleeper woke up normally");
            } catch (InterruptedException e) {
                System.out.println("Sleeper was interrupted while sleeping!");
            }
        });

        System.out.println("State before start: " + sleeper.getState());   // NEW
        sleeper.start();
        Thread.sleep(200);
        System.out.println("State while sleeping: " + sleeper.getState()); // TIMED_WAITING
        sleeper.interrupt();
        sleeper.join();
        System.out.println("State after finish: " + sleeper.getState());   // TERMINATED

        // Daemon thread: runs in the background and does not keep the program alive
        Thread daemon = new Thread(() -> {
            while (true) {
                try {
                    Thread.sleep(1000);
                } catch (InterruptedException e) {
                    return;
                }
            }
        });
        daemon.setDaemon(true);
        daemon.setPriority(Thread.MAX_PRIORITY);
        System.out.println("Daemon: " + daemon.isDaemon() + ", priority: " + daemon.getPriority());
        daemon.start();
        Thread.yield();   // hint to let other threads run
        daemon.interrupt();
    }

    // Shared counters
    static class UnsafeCounter {
        int count = 0;
        void increment() {
            count++;   // NOT atomic: two threads can overwrite each other
        }
    }

    static class SafeCounter {
        private int count = 0;
        synchronized void increment() {   // only one thread at a time
            count++;
        }
        synchronized int get() {
            return count;
        }
    }

    // 4. Race condition: returns {unsafe result, safe result}. Expected 200000 for both if correct.
    static int[] raceCondition() throws InterruptedException {

        UnsafeCounter unsafe = new UnsafeCounter();
        Thread a = new Thread(() -> { for (int i = 0; i < 100000; i++) unsafe.increment(); });
        Thread b = new Thread(() -> { for (int i = 0; i < 100000; i++) unsafe.increment(); });
        a.start();
        b.start();
        a.join();
        b.join();

        SafeCounter safe = new SafeCounter();
        Thread c = new Thread(() -> { for (int i = 0; i < 100000; i++) safe.increment(); });
        Thread d = new Thread(() -> { for (int i = 0; i < 100000; i++) safe.increment(); });
        c.start();
        d.start();
        c.join();
        d.join();

        System.out.println("Without synchronization: " + unsafe.count + " (expected 200000, often less)");
        System.out.println("With synchronized method: " + safe.get() + " (expected 200000)");
        return new int[] { unsafe.count, safe.get() };
    }

    // 5. synchronized BLOCK: only the critical part is locked, with two separate locks
    static class TwoCounters {
        private final Object lockA = new Object();
        private final Object lockB = new Object();
        int a = 0;
        int b = 0;

        void incrementA() {
            synchronized (lockA) {
                a++;
            }
        }

        void incrementB() {
            synchronized (lockB) {
                b++;
            }
        }
    }

    // Returns {a, b}. Expected 200000 each.
    static int[] independentLocks() throws InterruptedException {

        TwoCounters counters = new TwoCounters();
        Thread t1 = new Thread(() -> { for (int i = 0; i < 100000; i++) counters.incrementA(); });
        Thread t2 = new Thread(() -> { for (int i = 0; i < 100000; i++) counters.incrementB(); });
        Thread t3 = new Thread(() -> { for (int i = 0; i < 100000; i++) counters.incrementA(); });
        Thread t4 = new Thread(() -> { for (int i = 0; i < 100000; i++) counters.incrementB(); });
        t1.start();
        t2.start();
        t3.start();
        t4.start();
        t1.join();
        t2.join();
        t3.join();
        t4.join();

        return new int[] { counters.a, counters.b };
    }
}
