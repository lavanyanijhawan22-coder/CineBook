// Simple tests without any testing framework (beginner friendly).
// Run with:  javac *.java && java RepositoryTest
public class RepositoryTest {

    static int passed = 0;
    static int failed = 0;

    public static void main(String[] args) {

        testAddAndFind();
        testDuplicateIdRejected();
        testNextIdIsUnique();
        testRemoveById();
        testFindAllReturnsCopy();
        testGenericWorksForMovies();

        System.out.println("\nPassed: " + passed + "  Failed: " + failed);
    }

    static void check(String testName, boolean condition) {
        if (condition) {
            passed++;
            System.out.println("PASS: " + testName);
        } else {
            failed++;
            System.out.println("FAIL: " + testName);
        }
    }

    static void testAddAndFind() {
        Repository<Customer> repo = new Repository<>();
        Customer c = new Customer(1, "Asha", "asha@mail.com", "9999");
        repo.add(c);
        check("add then findById returns same customer", repo.findById(1) == c);
        check("findById for missing ID returns null", repo.findById(42) == null);
    }

    static void testDuplicateIdRejected() {
        Repository<Customer> repo = new Repository<>();
        repo.add(new Customer(1, "Asha", "a@mail.com", "1"));
        boolean second = repo.add(new Customer(1, "Ravi", "r@mail.com", "2"));
        check("duplicate ID is rejected", second == false);
        check("count stays 1 after duplicate", repo.count() == 1);
    }

    static void testNextIdIsUnique() {
        Repository<Customer> repo = new Repository<>();
        int first = repo.nextId();
        int second = repo.nextId();
        check("nextId gives 1 then 2", first == 1 && second == 2);
    }

    static void testRemoveById() {
        Repository<Customer> repo = new Repository<>();
        repo.add(new Customer(1, "Asha", "a@mail.com", "1"));
        repo.add(new Customer(2, "Ravi", "r@mail.com", "2"));
        check("removeById existing returns true", repo.removeById(1) == true);
        check("removed item is gone", repo.findById(1) == null);
        check("removeById missing returns false", repo.removeById(99) == false);
        check("count is 1 after removal", repo.count() == 1);
    }

    static void testFindAllReturnsCopy() {
        Repository<Customer> repo = new Repository<>();
        repo.add(new Customer(1, "Asha", "a@mail.com", "1"));
        repo.findAll().clear();
        check("changing findAll copy does not change repository", repo.count() == 1);
    }

    static void testGenericWorksForMovies() {
        Repository<Movie> repo = new Repository<>();
        repo.add(new Movie(1, "Inception", "Sci-Fi", 250, 8.8));
        check("generic repository works for Movie", repo.findById(1).movieName.equals("Inception"));
    }
}
