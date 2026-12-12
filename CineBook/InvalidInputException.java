// Custom checked exception for bad user input (for example, a seat that does not exist)
public class InvalidInputException extends Exception {

    public InvalidInputException(String message) {
        super(message);
    }
}
