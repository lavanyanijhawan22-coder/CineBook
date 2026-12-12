import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;

// Generic storage class.
// <T extends Identifiable> means: T can be Movie, Customer or Booking,
// as long as it has getId(). We write the code once and reuse it 3 times.
public class Repository<T extends Identifiable> {

    // ArrayList keeps the items in the order they were added
    private final ArrayList<T> items = new ArrayList<>();

    // HashMap lets us find an item by its ID very quickly
    private final HashMap<Integer, T> index = new HashMap<>();

    private int lastId = 0;

    // Returns the next free ID: 1, 2, 3, ...
    public int nextId() {
        lastId++;
        return lastId;
    }

    // Adds an item. Returns false if an item with the same ID already exists.
    public boolean add(T item) {
        int id = item.getId();

        if (index.containsKey(id)) {
            return false;
        }

        items.add(item);
        index.put(id, item);

        // Keep nextId() ahead of IDs that were given by hand (e.g. movies 1-4)
        if (id > lastId) {
            lastId = id;
        }
        return true;
    }

    // Finds an item by ID. Returns null if it does not exist.
    public T findById(int id) {
        return index.get(id);
    }

    // Removes an item by ID.
    // We use an Iterator here because it is the safe way to remove
    // an item from a list while looping over it.
    public boolean removeById(int id) {
        Iterator<T> it = items.iterator();

        while (it.hasNext()) {
            T item = it.next();

            if (item.getId() == id) {
                it.remove();
                index.remove(id);
                return true;
            }
        }
        return false;
    }

    // Returns a COPY of the list, so outside code cannot change our list directly.
    public ArrayList<T> findAll() {
        return new ArrayList<>(items);
    }

    public int count() {
        return items.size();
    }
}
