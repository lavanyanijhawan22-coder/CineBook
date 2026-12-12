import java.util.List;

// Generic class: T is replaced by the real type (String, Integer, Customer...)
public class Box<T> {

    private T item;

    void store(T item) {
        this.item = item;
    }

    T get() {
        return item;
    }

    // Generic method with a BOUND: T must be Comparable (so it can be compared)
    static <T extends Comparable<T>> T largest(List<T> items) {
        T best = items.get(0);
        for (T item : items) {
            if (item.compareTo(best) > 0) {
                best = item;
            }
        }
        return best;
    }
}
